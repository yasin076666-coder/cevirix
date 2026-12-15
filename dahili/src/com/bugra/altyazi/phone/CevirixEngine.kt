package com.bugra.altyazi.phone

import android.content.Context
import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

/**
 * Çeviri hattının tek merkezi: TV bağlantı sunucusu, çeviri ve seslendirme.
 * Dahili Remote Play ve ekran okuma modu aynı motoru paylaşır (aynı anda biri açık olsa da çakışmaz).
 */
object CevirixEngine {

    private var users = 0
    private var server: SubtitleServer? = null
    @Volatile private var ownClients = 0
    @Volatile private var ninoClients = 0

    private fun publishClients() {
        AppState.update { it.copy(tvClients = ownClients + ninoClients) }
    }
    private var speaker: Speaker? = null
    private val translator = Translator().apply { onNotice = { notice(it) } }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val reqSeq = AtomicLong(0)
    private val emitLock = Any()
    private var lastEmitted = 0L

    val isRunning: Boolean
        get() = synchronized(this) { users > 0 }

    @Synchronized
    fun acquire(context: Context, source: String) {
        Prefs.init(context)
        HistoryStore.init(context.applicationContext)
        users++
        if (users == 1) {
            val app = context.applicationContext
            server = SubtitleServer(app).apply {
                onClientsChanged = { n -> ownClients = n; publishClients() }
                onNotice = { msg -> notice(msg) }
                start()
            }
            speaker = Speaker(app).apply { onNotice = { msg -> notice(msg) } }
            if (Prefs.ninoTv) {
                NinoBridge.onCountChanged = { n -> ninoClients = n; publishClients() }
                NinoBridge.start(app)
            }
            if (!Prefs.geminiEnabled || Prefs.geminiKey.isBlank()) OfflineTranslator.download()
        }
        AppState.update {
            it.copy(running = true, phoneIp = NetUtil.localIp(), message = "Çalışıyor ($source)")
        }
    }

    @Synchronized
    fun release() {
        if (users == 0) return
        users--
        if (users == 0) {
            server?.stop()
            NinoBridge.stop()
            HistoryStore.flush()
            ownClients = 0
            ninoClients = 0
            speaker?.shutdown()
            server = null
            speaker = null
            AppState.update { it.copy(running = false, tvClients = 0, message = "Durduruldu") }
        }
    }

    fun notice(msg: String) {
        AppState.update { it.copy(message = msg) }
    }

    private var lastFinal = true

    /**
     * Yeni altyazı: önbellekte varsa anında; yoksa (açıksa) önce hızlı çevrimdışı çeviri gösterilir,
     * Gemini'nin sokak dili çevirisi gelince aynı satırın yerine geçer.
     */
    fun onSubtitleText(en: String) {
        val seq = reqSeq.incrementAndGet()
        val t0 = SystemClock.elapsedRealtime()
        scope.launch {
            MissionGuide.onSubtitle(en)
            translator.cached(en)?.let {
                emit(seq, en, it, "Önbellek", final = true, t0 = t0)
                return@launch
            }
            val useGemini = translator.geminiAvailable
            val fastJob = if (!useGemini || Prefs.instantTranslate) {
                launch {
                    val fast = runCatching { translator.offline(en) }.getOrNull()
                    if (fast != null) emit(seq, en, fast, "Hızlı", final = !useGemini, t0 = t0)
                }
            } else null

            if (useGemini) {
                val g = runCatching { translator.gemini(en) }.getOrNull()
                when {
                    g == null -> {
                        // Gemini kullanılamadı: hızlı çeviri yoksa şimdi yap
                        if (fastJob == null) {
                            val fast = runCatching { translator.offline(en) }.getOrNull()
                            if (fast != null) emit(seq, en, fast, "Çevrimdışı", final = true, t0 = t0)
                        } else {
                            fastJob.join()
                            finalizeFast(seq)
                        }
                    }
                    g.isBlank() -> {
                        // Diyalog değil: hızlı çeviri ekrana çıktıysa kaldır
                        fastJob?.cancel()
                        clearIfCurrent(seq)
                    }
                    else -> emit(seq, en, g, "Gemini", final = true, t0 = t0)
                }
            }
        }
    }

    private fun emit(seq: Long, en: String, tr: String, engine: String, final: Boolean, t0: Long) {
        synchronized(emitLock) {
            if (seq < lastEmitted) return // daha yeni bir satır gösteriliyor
            if (seq == lastEmitted && lastFinal) return // kesin çeviri zaten gösterildi
            lastEmitted = seq
            lastFinal = final
        }
        server?.sendSubtitle(tr, en, seq)
        NinoBridge.show(seq, tr, en)
        AppState.subtitle.value = tr
        if (final) HistoryStore.add(en, tr, engine)
        if (final && Prefs.dubbing) speaker?.speak(tr)
        val ms = SystemClock.elapsedRealtime() - t0
        AppState.update {
            it.copy(lastEn = en, lastTr = tr, latencyMs = ms, engine = engine, lineCount = it.lineCount + 1)
        }
    }

    /** Gemini başarısız olduysa hızlı çeviriyi kesin say (seslendirme için). */
    private fun finalizeFast(seq: Long) {
        val speak: Boolean
        synchronized(emitLock) {
            speak = seq == lastEmitted && !lastFinal
            if (speak) lastFinal = true
        }
        if (speak && Prefs.dubbing) speaker?.speak(AppState.status.value.lastTr)
    }

    private fun clearIfCurrent(seq: Long) {
        val clear: Boolean
        synchronized(emitLock) { clear = seq == lastEmitted }
        if (clear) {
            server?.sendClear()
            NinoBridge.clear(seq)
            AppState.subtitle.value = ""
        }
    }

    fun sendClear() {
        server?.sendClear()
        NinoBridge.clear()
        AppState.subtitle.value = ""
    }

    fun sendTest(): Boolean {
        val s = server ?: return false
        val tr = "Vice City'ye hoş geldin kanka! Her şey tıkırında."
        val en = "Welcome to Vice City, bro! Everything's running smooth."
        val seq = reqSeq.incrementAndGet()
        s.sendSubtitle(tr, en, seq)
        NinoBridge.show(seq, tr, en)
        AppState.subtitle.value = tr
        if (Prefs.dubbing) speaker?.speak(tr)
        AppState.update { it.copy(lastEn = en, lastTr = tr, engine = "Test") }
        return true
    }

    /** Oyun içi telefon / harita kartı yazısı için tek satır çeviri (Gemini varsa o, yoksa çevrimdışı). */
    suspend fun translateLine(en: String): String? {
        translator.cached(en)?.let { return it }
        if (translator.geminiAvailable) {
            val g = runCatching { translator.gemini(en) }.getOrNull()
            if (!g.isNullOrBlank()) return g
        }
        return runCatching { translator.offline(en) }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    /**
     * Hızlı tek satır çeviri: önce sözlük / internetsiz çeviri anında döner, Gemini arkada çalışır ve daha iyi
     * çeviri gelince [onBetter] ile bildirilir. İnternetsiz model hazır değilse Gemini beklenir.
     */
    suspend fun translateLineFast(en: String, onBetter: (String) -> Unit): String? {
        translator.cached(en)?.let { return it }
        OfflineSlang.translateFromPhrasesOnly(en)?.let { return it }
        val off = runCatching { translator.offline(en) }.getOrNull()?.takeIf { it.isNotBlank() }
        if (!translator.geminiAvailable) return off
        if (off == null) return runCatching { translator.gemini(en) }.getOrNull()?.takeIf { it.isNotBlank() }
        scope.launch {
            val g = runCatching { translator.gemini(en) }.getOrNull()
            if (!g.isNullOrBlank() && g != off) onBetter(g)
        }
        return off
    }

    // Ekran örtüleri birden çok kaynaktan gelir (GTA telefon/harita, menü balonları); TV'ye tek liste gider.
    private val screenSources = java.util.concurrent.ConcurrentHashMap<String, List<Map<String, Any?>>>()

    @Synchronized // kaynaklar farklı thread'lerden yazar; eski liste yenisinin üstüne gönderilmesin
    fun setScreen(source: String, items: List<Map<String, Any?>>, durationMs: Int = 120_000) {
        if (items.isEmpty()) {
            if (screenSources.remove(source) == null) return
        } else screenSources[source] = items
        val all = screenSources.values.flatten()
        AppState.screenItems.value = all
        if (all.isEmpty()) {
            server?.sendScreenClear()
            NinoBridge.screenClear()
        } else {
            server?.sendScreen(toJsonArray(all), durationMs)
            NinoBridge.screen(all, durationMs)
        }
    }

    fun sendScreen(items: List<Map<String, Any?>>, durationMs: Int) = setScreen("gta", items, durationMs)

    fun sendScreenClear() = setScreen("gta", emptyList())

    private fun toJson(v: Any?): Any? = when (v) {
        null -> org.json.JSONObject.NULL
        is Map<*, *> -> org.json.JSONObject().also { o -> v.forEach { (k, x) -> o.put(k.toString(), toJson(x)) } }
        is List<*> -> org.json.JSONArray().also { a -> v.forEach { a.put(toJson(it)) } }
        else -> v
    }

    private fun toJsonArray(items: List<Map<String, Any?>>): org.json.JSONArray =
        org.json.JSONArray().also { a -> items.forEach { a.put(toJson(it)) } }

    /** Sesli okuma denemesi: sorun varsa açıklaması, yoksa null. */
    fun testSpeech(): String? {
        val sp = speaker ?: return "Çeviri motoru kapalı. Uygulamayı yeniden aç."
        return sp.test("Sesli okuma çalışıyor kanka.")
    }

    fun pushStyle(): Boolean {
        val s = server ?: return false
        s.sendStyle(preview = true)
        NinoBridge.pushStyle()
        return true
    }
}
