package com.bugra.altyazi.phone

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.ceil
import kotlin.math.max

/**
 * Görev tarifleri (assets/gorev_tarifleri.json), Android'e bağlı değil:
 * hedef yazısına göre kısa ipucu ("Lose the cops" → polisten kurtulma), görev adına göre tarif
 * ve ekrana çizilecek kart (başlık + numaralı adımlar).
 */
class GuideBook(json: String) {
    class Tip(val id: String, val games: Set<String>, val rx: Regex, val title: String, val steps: List<String>)
    /** auto=false: ad harita/semt/kişi adıyla aynı; ekranda görülünce açılmaz, yalnız elle aranır. */
    class Mission(val game: String, val title: String, val key: String, val steps: List<String>, val auto: Boolean = true)

    val tips: List<Tip>
    private val missions: Map<String, Mission> // "oyun|anahtar" → görev
    private val ends: Set<String>

    init {
        val root = JSONObject(json)
        tips = objects(root.optJSONArray("tips")).mapNotNull { o ->
            val rx = runCatching { Regex(o.getString("match"), RegexOption.IGNORE_CASE) }.getOrNull() ?: return@mapNotNull null
            Tip(o.optString("id"), strings(o.optJSONArray("games")).toSet(), rx, o.optString("title"), strings(o.optJSONArray("steps")))
        }
        val m = HashMap<String, Mission>()
        root.optJSONObject("missions")?.let { all ->
            for (game in all.keys()) for (o in objects(all.optJSONArray(game))) {
                val title = o.optString("title")
                val key = norm(title)
                if (key.length >= 4) m["$game|$key"] = Mission(game, title, key, strings(o.optJSONArray("steps")), o.optBoolean("auto", true))
            }
        }
        missions = m
        ends = strings(root.optJSONArray("ends")).map { norm(it) }.toSet()
    }

    /** Hedef ya da diyalog yazısına uyan ilk ipucu (seçili oyuna göre). */
    fun tipFor(game: String, text: String): Tip? = tips.firstOrNull { game in it.games && it.rx.containsMatchIn(text) }

    /** Satır tek başına bir görev adıysa o görev. */
    fun missionFor(game: String, line: String): Mission? = missions["$game|${norm(line)}"]

    /** "Mission Passed", "Wasted" gibi görev sonu yazısı mı? */
    fun isEnd(line: String): Boolean = norm(line) in ends

    companion object {
        private const val HEAD_LINE = 0.03
        private const val BODY_LINE = 0.027

        fun norm(s: String): String = s.lowercase().filter { it.isLetterOrDigit() }

        private fun objects(a: JSONArray?): List<JSONObject> =
            if (a == null) emptyList() else (0 until a.length()).mapNotNull { a.optJSONObject(it) }

        private fun strings(a: JSONArray?): List<String> =
            if (a == null) emptyList() else (0 until a.length()).map { a.optString(it).trim() }.filter { it.isNotEmpty() }

        /** Gemini yanıtındaki adımlar; "BOS" ya da boş yanıt → boş liste. Madde işaretleri ve numaralar atılır. */
        fun parseSteps(raw: String): List<String> {
            val n = norm(raw)
            if (n.isEmpty() || n == "bos" || n == "boş") return emptyList()
            return raw.lines()
                .map { it.replace("**", "").trim().trimStart('-', '*', '•', ' ').replace(Regex("^\\d+[.)]\\s*"), "").trim() }
                .filter { it.length >= 3 && !it.endsWith(":") && norm(it) !in setOf("bos", "boş") } // "İşte adımlar:" gibi girişler atılır
                .take(5)
                .map { if (it.length > 140) it.take(137) + "…" else it }
        }

        /** Kart: başlık ve numaralı adımlar; [box] = sol, üst, sağ, en alt (0–1, 16:9 kareye göre). */
        fun card(head: String, steps: List<String>, box: FloatArray, accent: String): List<Map<String, Any?>> {
            val left = box[0].toDouble()
            val right = box[2].toDouble()
            val maxBottom = box[3].toDouble()
            var top = box[1].toDouble()
            val w = right - left
            val out = ArrayList<Map<String, Any?>>()
            val headH = rows(head, w, HEAD_LINE) * HEAD_LINE * 1.3 + 0.012
            out += item(head, left, top, right, top + headH, HEAD_LINE, accent, "#14110A", 0.96)
            top += headH + 0.006
            if (steps.isNotEmpty() && top < maxBottom - 0.03) {
                val body = steps.mapIndexed { i, s -> "${i + 1}. $s" }
                // shortcut: kutuya sığmayan son satırlar kesilir; tarifler 3-4 kısa adım olduğu için yetiyor
                val h = (body.sumOf { rows(it, w, BODY_LINE) } * BODY_LINE * 1.3 + 0.016).coerceAtMost(maxBottom - top)
                out += item(body.joinToString("\n"), left, top, right, top + h, BODY_LINE, "#101A33", "#FFFFFF", 0.93)
            }
            return out
        }

        /** Bir metnin kaç satır tutacağı (ScreenTextReader'daki gibi: karakter eni ≈ 0,219 × satır yüksekliği). */
        private fun rows(s: String, w: Double, line: Double): Int {
            val perLine = max(8, ((w - 0.02) / (0.219 * line)).toInt())
            return s.split('\n').sumOf { ceil(it.length / perLine.toDouble()).toInt().coerceAtLeast(1) }
        }

        private fun item(
            text: String, l: Double, t: Double, r: Double, b: Double, line: Double, fill: String, ink: String, alpha: Double,
        ): Map<String, Any?> = mapOf(
            "text" to text,
            "box" to mapOf("left" to l, "top" to t, "right" to r, "bottom" to b),
            "line" to line, "fill" to fill, "ink" to ink, "alpha" to alpha, "side" to true,
        )
    }
}
