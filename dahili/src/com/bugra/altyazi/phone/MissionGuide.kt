package com.bugra.altyazi.phone

import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock
import com.ninotranslator.core.reading.live.LiveLine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Görev tarifleri ayrı bir kartta (başlık + numaralı adımlar) çıkar, kısa süre sonra kendiliğinden kalkar:
 * hedef yazısına göre kısa ipucu ("Lose the cops"), görev adı ekrana gelince görevin tarifi.
 * Çevrimdışı tarif yoksa Gemini'ye sorulur (anahtar varsa); bulunan tarif telefonda saklanır.
 */
object MissionGuide {
    private const val SOURCE = "tarif"
    private const val TIP_MS = 16_000L
    private const val MISSION_MS = 45_000L
    private const val TIP_REPEAT_MS = 10 * 60_000L
    private const val ASK_RETRY_MS = 2 * 60_000L
    private const val QUIET_MS = 20_000L
    private const val MISSION_ACCENT = "#F5A524"
    private const val TIP_ACCENT = "#3DDC97"

    private const val SYSTEM = """Sen Türk oyunculara yardım eden bir oyun rehberisin.
Kullanıcı bir oyunun adını ve bir görevin (bölümün) adını verir. Bu görevi geçmek için en çok 4 kısa adım yaz.
- Her adım ayrı satırda, "- " ile başlasın, en çok 90 karakter olsun.
- Türkçe yaz; tuşları PlayStation kumandasına göre ver (R2, L2, R1, Kare, Üçgen, Daire, X).
- Giriş, açıklama ya da kapanış cümlesi yazma; yalnız adımlar.
- Görevi tanımıyorsan ya da emin değilsen yalnızca BOS yaz. Asla uydurma."""

    @Volatile private var store: SharedPreferences? = null
    @Volatile private var book: GuideBook? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val tipShownAt = HashMap<String, Long>()
    private val askedAt = HashMap<String, Long>()
    private val unknown = HashSet<String>() // Gemini'nin bilmediği görevler (bu oturumda yeniden sorulmaz)
    private var hideJob: Job? = null
    private var showSeq = 0
    private var missionUntil = 0L
    private var quietUntil = 0L
    private var candidate = ""
    private var candidateCount = 0
    private var currentMission = ""
    private var missionSeq = 0

    fun load(context: Context) {
        if (book != null) return
        store = context.applicationContext.getSharedPreferences("tarifler", Context.MODE_PRIVATE)
        book = runCatching {
            GuideBook(context.assets.open("gorev_tarifleri.json").bufferedReader(Charsets.UTF_8).use { it.readText() })
        }.getOrNull()
    }

    /** Altyazı şeridindeki satır (GTA'da görev hedefleri burada yazar). */
    fun onSubtitle(en: String) {
        if (!Prefs.missionGuides) return
        val b = book ?: return
        b.tipFor(GameProfile.current.id, en)?.let { showTip(it) }
    }

    /** Ekran taraması (1,3 sn'de bir): görev sonu yazısı, görev adı ve hedef yazıları. */
    fun onScreenLines(lines: List<LiveLine>) {
        if (!Prefs.missionGuides) return
        val b = book ?: return
        val p = GameProfile.current
        val game = p.id
        if (lines.any { b.isEnd(it.text) }) {
            endMission()
            return
        }
        // görev adı oyunun gösterdiği bölgede aranır; liste/menüde birden çok ad görünürse görev başlamamıştır
        val zone = p.titleZone
        val titles = lines.mapNotNull { l ->
            if (zone != null) {
                val box = l.box ?: return@mapNotNull null
                val cx = (box.left + box.right) / 2
                val cy = (box.top + box.bottom) / 2
                if (cx < zone[0] || cx > zone[2] || cy < zone[1] || cy > zone[3]) return@mapNotNull null
            }
            b.missionFor(game, l.text)?.takeIf { it.auto }
        }.distinctBy { it.key }
        trackTitle(titles.singleOrNull())
        for (l in lines) b.tipFor(game, l.text)?.let { showTip(it); return }
    }

    /** Oyun değişti ya da akış kapandı. */
    @Synchronized
    fun clear() {
        candidate = ""
        candidateCount = 0
        currentMission = ""
        missionSeq++
        missionUntil = 0L
        hide(showSeq)
    }

    /**
     * Uygulamadaki "Görev tarifi ara": önce çevrimdışı tarifler, sonra Gemini (Google aramasıyla, anahtar izin veriyorsa).
     * Bulunan tarif ekrana da çıkar; telefonda gösterilecek metni döndürür.
     */
    suspend fun search(query: String): String {
        val q = query.trim()
        if (q.length < 3) return "Görev adını yazın."
        val b = book ?: return "Tarifler yükleniyor, birazdan yeniden deneyin."
        val p = GameProfile.current
        val m = b.missionFor(p.id, q)
        if (m != null && m.steps.isNotEmpty()) return found("Görev: ${m.title}", m.steps)
        b.tipFor(p.id, q)?.let { return found("İpucu: ${it.title}", it.steps) }
        val title = m?.title ?: q
        val key = "${p.id}|${GuideBook.norm(title)}"
        cached(key)?.let { return found("Görev: $title (Gemini)", it) }
        if (!Prefs.geminiEnabled || Prefs.geminiKey.isBlank())
            return "Bu görevin tarifi telefonda yok. Gemini anahtarı eklerseniz her görev için tarif sorulur."
        return try {
            val steps = askGemini(key, p.title, title)
            if (steps.isEmpty()) "\"$title\" için güvenilir tarif bulunamadı. Görev adını oyunda yazdığı gibi yazmayı deneyin."
            else found("Görev: $title (Gemini)", steps)
        } catch (e: Exception) {
            "✗ ${Translator.explain(e)}"
        }
    }

    private fun found(head: String, steps: List<String>): String {
        synchronized(this) {
            missionUntil = SystemClock.elapsedRealtime() + MISSION_MS
            show(head, steps, MISSION_ACCENT, MISSION_MS)
        }
        return steps.mapIndexed { i, s -> "${i + 1}. $s" }.joinToString("\n")
    }

    // ---------------------------------------------------------------- görev akışı

    @Synchronized
    private fun endMission() {
        quietUntil = SystemClock.elapsedRealtime() + QUIET_MS // sonuç ekranındaki görev adı yeni görev sanılmasın
        if (currentMission.isNotEmpty()) {
            currentMission = ""
            missionSeq++
            missionUntil = 0L
            hide(showSeq)
        }
        candidate = ""
        candidateCount = 0
    }

    /** Aynı görev adı iki taramada üst üste görülünce görev başlamış sayılır. */
    @Synchronized
    private fun trackTitle(m: GuideBook.Mission?) {
        if (m == null) {
            candidate = ""
            candidateCount = 0
            return
        }
        if (m.key == candidate) candidateCount++ else { candidate = m.key; candidateCount = 1 }
        if (candidateCount == 2 && SystemClock.elapsedRealtime() >= quietUntil && m.key != currentMission) startMission(m)
    }

    private fun startMission(m: GuideBook.Mission) {
        currentMission = m.key
        val seq = ++missionSeq
        if (m.steps.isNotEmpty()) return showMission("Görev: ${m.title}", m.steps)
        val key = "${m.game}|${m.key}"
        cached(key)?.let { return showMission("Görev: ${m.title} (Gemini)", it) }
        if (!Prefs.geminiEnabled || Prefs.geminiKey.isBlank() || key in unknown) return
        val now = SystemClock.elapsedRealtime()
        askedAt[key]?.let { if (now - it < ASK_RETRY_MS) return }
        askedAt[key] = now
        scope.launch {
            val steps = try {
                askGemini(key, GameProfile.of(m.game).title, m.title)
            } catch (e: Exception) {
                return@launch // bağlantı/kota: görev adı yeniden görülünce 2 dk sonra tekrar sorulur
            }
            synchronized(this@MissionGuide) {
                if (steps.isEmpty()) unknown += key
                else if (seq == missionSeq) showMission("Görev: ${m.title} (Gemini)", steps)
            }
        }
    }

    /** Gemini'ye sorar; bilmiyorsa boş liste. Bulunan tarif telefonda saklanır. Bağlantı/anahtar sorununda hata atar. */
    private suspend fun askGemini(key: String, gameTitle: String, title: String): List<String> {
        val raw = withContext(Dispatchers.IO) {
            GeminiClient.ask(Prefs.geminiKey, Prefs.geminiModel, SYSTEM, "Oyun: $gameTitle\nGörev: $title", search = true, maxTokens = 800)
        }
        val steps = GuideBook.parseSteps(raw)
        if (steps.isNotEmpty()) store?.edit()?.putString(key, steps.joinToString("\n"))?.apply()
        return steps
    }

    private fun cached(key: String): List<String>? =
        store?.getString(key, null)?.split('\n')?.filter { it.isNotBlank() }?.takeIf { it.isNotEmpty() }

    // ---------------------------------------------------------------- ekrana çizme

    @Synchronized
    private fun showTip(t: GuideBook.Tip) {
        val now = SystemClock.elapsedRealtime()
        if (now < missionUntil) return // görev tarifi ekranda: ipucu onu kapatmasın
        tipShownAt[t.id]?.let { if (now - it < TIP_REPEAT_MS) return }
        tipShownAt[t.id] = now
        show("İpucu: ${t.title}", t.steps, TIP_ACCENT, TIP_MS)
    }

    @Synchronized
    private fun showMission(head: String, steps: List<String>) {
        missionUntil = SystemClock.elapsedRealtime() + MISSION_MS
        show(head, steps, MISSION_ACCENT, MISSION_MS)
    }

    @Synchronized
    private fun show(head: String, steps: List<String>, accent: String, ms: Long) {
        val items = GuideBook.card(head, steps, GameProfile.current.guideBox, accent)
        val token = ++showSeq
        hideJob?.cancel()
        CevirixEngine.setScreen(SOURCE, items, (ms + 3000).toInt())
        hideJob = scope.launch {
            delay(ms)
            hide(token)
        }
    }

    @Synchronized
    private fun hide(token: Int) {
        if (token != showSeq) return // bu arada yeni kart çıktı
        hideJob?.cancel()
        hideJob = null
        CevirixEngine.setScreen(SOURCE, emptyList())
    }
}
