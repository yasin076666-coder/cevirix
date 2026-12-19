package com.bugra.altyazi.phone

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * Çevrimdışı sokak dili katmanı (assets/sokak_sozlugu.json):
 * 1) Hazır kalıplar: oyunlarda sık geçen cümleler doğrudan sokak ağzıyla eşleşir.
 * 2) İngilizce sokak ağzı düzeltme: gonna/wanna/ain't/cops... çeviriden önce düz İngilizceye çevrilir.
 * 3) Türkçe sokak ağzı: çeviri çıktısındaki resmî dil (Siz, -misiniz, dostum, Kahretsin...) samimileşir.
 * 4) Hitaplar: "bro, man, dude" cümleden ayrılır, Türkçeye "kanka, lan, abi" olarak geri eklenir.
 * Üsluplar ("styles"): oyuna göre ek kurallar. GTA'da sokak ağzı ("sokak"), Call of Duty ve Battlefield'da
 * askerî telsiz dili ("asker": "Roger" → anlaşıldı, "sir" → komutanım), F1 ve Assetto Corsa'da yarış telsizi ("yaris":
 * "Box, box" → pite gir), Mortal Kombat'ta spiker sözleri ("dovus"). Üslubun kalıpları genel kalıplardan önce gelir.
 */
object OfflineSlang {

    private val TR = Locale("tr", "TR")

    private class Style(
        val phrases: Map<String, String>,
        val pre: List<Pair<Regex, String>>,
        val post: List<Pair<Regex, String>>,
        val vocatives: Map<String, String>,
    ) {
        val leadingVoc: Regex?
        val trailingVoc: Regex?

        init {
            val alt = vocatives.keys.sortedByDescending { it.length }.joinToString("|") { Regex.escape(it) }
            leadingVoc = if (alt.isEmpty()) null else Regex("^($alt)[,!]?\\s+(.+)$", RegexOption.IGNORE_CASE)
            trailingVoc = if (alt.isEmpty()) null else Regex("^(.+?),\\s*($alt)([.!?]*)$", RegexOption.IGNORE_CASE)
        }
    }

    @Volatile private var loaded = false
    private var base = Style(emptyMap(), emptyList(), emptyList(), emptyMap())
    /** Üslup adı → genel kurallara eklenen kurallar (hitaplar genel listeyle birleşik). */
    private var styles: Map<String, Style> = emptyMap()

    private val gDrop = Regex("\\b([A-Za-z]+)in'(?![A-Za-z])")
    private val speakerRx = Regex("^([A-Z][A-Za-z0-9 .'\\-]{0,24}):\\s+(.+)$")
    private val sentenceSplit = Regex("(?<=[.!?])\\s+")

    val size: Int get() = base.phrases.size + styles.values.sumOf { it.phrases.size }

    @Synchronized
    fun load(context: Context) {
        if (loaded) return
        try {
            val text = context.assets.open("sokak_sozlugu.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val root = JSONObject(text)
            val b = parseStyle(root, null)
            val st = root.optJSONObject("styles")
            val map = HashMap<String, Style>()
            if (st != null) {
                val it = st.keys()
                while (it.hasNext()) {
                    val name = it.next()
                    map[name] = parseStyle(st.getJSONObject(name), b.vocatives)
                }
            }
            base = b
            styles = map
            loaded = true
        } catch (e: Exception) {
            loaded = false
        }
    }

    private fun parseStyle(o: JSONObject, baseVocatives: Map<String, String>?): Style {
        val phrases = HashMap<String, String>()
        o.optJSONObject("phrases")?.let { p ->
            val it = p.keys()
            while (it.hasNext()) {
                val k = it.next()
                phrases[k] = p.getString(k)
            }
        }
        val voc = HashMap<String, String>(baseVocatives ?: emptyMap())
        o.optJSONObject("vocatives")?.let { v ->
            val it = v.keys()
            while (it.hasNext()) {
                val k = it.next()
                voc[k.lowercase(Locale.ROOT)] = v.getString(k)
            }
        }
        return Style(phrases, rules(o.optJSONArray("pre"), true), rules(o.optJSONArray("post"), false), voc)
    }

    private fun rules(arr: JSONArray?, ignoreCase: Boolean): List<Pair<Regex, String>> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val pair = arr.getJSONArray(i)
            runCatching {
                val rx = if (ignoreCase) Regex(pair.getString(0), RegexOption.IGNORE_CASE) else Regex(pair.getString(0))
                rx to pair.getString(1)
            }.getOrNull()
        }
    }

    /** Seçili oyunun üslubu (GameProfile.style: sokak, asker, yaris, dovus); ayarlar henüz okunamıyorsa yok. */
    private fun style(): Style? {
        val name = runCatching { GameProfile.current.style }.getOrNull() ?: return null
        return styles[name]
    }

    // ---------------------------------------------------------------- İngilizce tarafı

    private fun applyPre(s: String, st: Style?): String {
        var t = s
        for ((rx, rep) in base.pre) t = rx.replace(t, rep)
        if (st != null) for ((rx, rep) in st.pre) t = rx.replace(t, rep)
        return t
    }

    private fun expandContractions(s: String): String {
        var t = s
        t = Regex("\\b([Cc])an't\\b").replace(t) { m -> m.groupValues[1] + "annot" }
        t = Regex("\\b([Ww])on't\\b").replace(t) { m -> m.groupValues[1] + "ill not" }
        t = Regex("n't\\b", RegexOption.IGNORE_CASE).replace(t, " not")
        t = Regex("'re\\b", RegexOption.IGNORE_CASE).replace(t, " are")
        t = Regex("'m\\b", RegexOption.IGNORE_CASE).replace(t, " am")
        t = Regex("'ll\\b", RegexOption.IGNORE_CASE).replace(t, " will")
        t = Regex("'ve\\b", RegexOption.IGNORE_CASE).replace(t, " have")
        t = Regex("'d\\b", RegexOption.IGNORE_CASE).replace(t, " would")
        return t
    }

    /** Anahtar: küçük harf, sokak ağzı düzeltilmiş, kısaltmalar açılmış, noktalamasız. */
    private fun key(s: String, st: Style?): String {
        val q = if (s.trim().endsWith("?")) "?" else ""
        var t = s.lowercase(Locale.ROOT).replace('’', '\'').replace('‘', '\'')
        t = applyPre(t, st)
        t = gDrop.replace(t) { m -> m.groupValues[1] + "ing" }
        t = expandContractions(t).replace("'", "")
        val k = t.replace(Regex("[^a-z0-9 ]"), " ").replace(Regex("\\s+"), " ").trim()
        return if (k.isEmpty()) "" else k + q
    }

    private fun find(map: Map<String, String>, k: String): String? =
        map[k] ?: if (k.endsWith("?")) map[k.dropLast(1)] else null

    /**
     * Önce üslubun kalıpları, sonra genel kalıplar. Anahtar önce üslup kurallarıyla ("Tango down" → "enemy down"),
     * bulunamazsa yalnız genel kurallarla aranır (sözlük anahtarları genel kurallarla üretilir).
     */
    private fun lookup(sentence: String, st: Style?): String? {
        val plain = key(sentence, null)
        if (plain.isEmpty()) return null
        if (st == null) return find(base.phrases, plain)
        val styled = if (st.pre.isEmpty()) plain else key(sentence, st)
        return find(st.phrases, styled) ?: find(st.phrases, plain) ?: find(base.phrases, styled) ?: find(base.phrases, plain)
    }

    /** Çeviri modeline gidecek metin: büyük/küçük harf korunur, sokak ağzı düzeltilir. */
    private fun prepareForTranslation(s: String, st: Style?): String {
        var t = applyPre(s.replace('’', '\'').replace('‘', '\''), st)
        t = gDrop.replace(t) { m -> m.groupValues[1] + "ing" }
        return expandContractions(t)
    }

    // ---------------------------------------------------------------- Türkçe tarafı

    private fun applyPost(s: String, st: Style?): String {
        var t = s
        for ((rx, rep) in base.post) t = rx.replace(t, rep)
        if (st != null) for ((rx, rep) in st.post) t = rx.replace(t, rep)
        t = t.replace(Regex("\\s+"), " ").replace(Regex("\\s+([,.!?])"), "$1").trim()
        return capitalizeFirst(t)
    }

    private fun capitalizeFirst(s: String): String =
        if (s.isEmpty()) s else s.substring(0, 1).uppercase(TR) + s.substring(1)

    private fun lowerFirst(s: String): String =
        if (s.isEmpty()) s else s.substring(0, 1).lowercase(TR) + s.substring(1)

    // ---------------------------------------------------------------- çeviri

    /**
     * Bir altyazıyı sokak diliyle çevirir. [machine]: bilinmeyen cümleler için çevrimdışı çeviri.
     * Kalıp sözlüğünde olmayan bir cümle çevrilemezse null döner.
     */
    suspend fun translate(en: String, machine: suspend (String) -> String?): String? {
        if (!loaded) return machine(en)
        val st = style()
        val trimmed = en.trim()
        val sm = speakerRx.find(trimmed)
        val speaker = sm?.groupValues?.get(1)
        val body = sm?.groupValues?.get(2) ?: trimmed

        val sentences = sentenceSplit.split(body).map { it.trim() }.filter { it.isNotEmpty() }
        if (sentences.isEmpty()) return null
        val parts = ArrayList<String>(sentences.size)
        for (s in sentences) {
            parts += translateSentence(s, st, machine) ?: return null
        }
        val joined = parts.joinToString(" ")
        return if (speaker != null) "$speaker: $joined" else joined
    }

    /** Sadece kalıp sözlüğüyle (çeviri modeli olmadan) çevrilebiliyorsa döndürür. */
    fun translateFromPhrasesOnly(en: String): String? {
        if (!loaded) return null
        val st = style()
        val trimmed = en.trim()
        val sm = speakerRx.find(trimmed)
        val speaker = sm?.groupValues?.get(1)
        val body = sm?.groupValues?.get(2) ?: trimmed
        val sentences = sentenceSplit.split(body).map { it.trim() }.filter { it.isNotEmpty() }
        if (sentences.isEmpty()) return null
        val parts = sentences.map { s -> phraseWithVocative(s, st) ?: return null }
        val joined = parts.joinToString(" ")
        return if (speaker != null) "$speaker: $joined" else joined
    }

    private fun phraseWithVocative(s: String, st: Style?): String? {
        lookup(s, st)?.let { return it }
        val v = splitVocative(s, st) ?: return null
        val hit = lookup(v.core, st) ?: return null
        return attachVocative(hit, v)
    }

    private suspend fun translateSentence(s: String, st: Style?, machine: suspend (String) -> String?): String? {
        lookup(s, st)?.let { return it }
        val v = splitVocative(s, st)
        if (v != null) {
            lookup(v.core, st)?.let { return attachVocative(it, v) }
            val tr = machine(prepareForTranslation(v.core, st)) ?: return null
            return attachVocative(applyPost(tr, st), v)
        }
        val tr = machine(prepareForTranslation(s, st)) ?: return null
        return applyPost(tr, st)
    }

    private data class Vocative(val core: String, val word: String, val leading: Boolean, val punct: String)

    private fun splitVocative(s: String, st: Style?): Vocative? {
        val voc = st ?: base
        voc.leadingVoc?.find(s)?.let { m ->
            val core = m.groupValues[2].trim()
            if (core.length >= 2) {
                val tr = voc.vocatives[m.groupValues[1].lowercase(Locale.ROOT)] ?: return@let
                return Vocative(core, tr, leading = true, punct = "")
            }
        }
        voc.trailingVoc?.find(s)?.let { m ->
            val core = m.groupValues[1].trim()
            if (core.length >= 2) {
                val tr = voc.vocatives[m.groupValues[2].lowercase(Locale.ROOT)] ?: return@let
                val punct = m.groupValues[3].ifEmpty { "." }
                return Vocative(core + punct.take(1), tr, leading = false, punct = punct)
            }
        }
        return null
    }

    private fun attachVocative(tr: String, v: Vocative): String {
        if (v.word.isBlank()) return tr
        return if (v.leading) {
            capitalizeFirst(v.word) + ", " + lowerFirstUnlessName(tr)
        } else {
            val end = tr.takeLastWhile { it == '.' || it == '!' || it == '?' }
            val bodyTr = tr.dropLast(end.length).trimEnd(',', ' ')
            "$bodyTr ${v.word}${end.ifEmpty { v.punct }}"
        }
    }

    /** Cümle bir özel isimle başlamıyorsa ilk harfi küçült (ör. "Kanka, hadi gidelim"). */
    private fun lowerFirstUnlessName(s: String): String {
        val first = s.substringBefore(' ')
        val names = setOf("Lucia", "Jason", "Vice", "Leonida", "Port", "Kirk", "Allah'ım")
        return if (first.trimEnd(',', '!', '?', '.') in names) s else lowerFirst(s)
    }
}
