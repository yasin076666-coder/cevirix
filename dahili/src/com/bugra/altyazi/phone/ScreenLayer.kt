package com.bugra.altyazi.phone

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.widget.FrameLayout
import android.widget.TextView

/** Ekran öğelerini (menü balonları, oyun içi telefon, görev tarifi) bir katmana TV'deki oranlarla çizer. */
object ScreenLayer {
    /** [maxTextPx]: yazı boyunun üst sınırı (küçük pencerede 40, tam ekranda daha büyük). */
    fun render(layer: FrameLayout, items: List<Map<String, Any?>>, maxTextPx: Float) {
        layer.tag = items
        layer.post { draw(layer, maxTextPx) } // ölçüler belli olsun; arka arkaya gelirse en son liste çizilir
    }

    private fun draw(layer: FrameLayout, maxTextPx: Float) {
        @Suppress("UNCHECKED_CAST")
        val items = layer.tag as? List<Map<String, Any?>> ?: return
        layer.removeAllViews()
        val w = layer.width
        val h = layer.height
        if (items.isEmpty() || w <= 0 || h <= 0) return
        fun d(m: Map<*, *>?, k: String) = (m?.get(k) as? Number)?.toDouble() ?: 0.0
        fun color(v: Any?, fb: Int) = try { (v as? String)?.takeIf { it.isNotBlank() }?.let { Color.parseColor(it) } ?: fb } catch (e: Exception) { fb }
        for (it in items) {
            val b = it["box"] as? Map<*, *> ?: continue
            val l = (d(b, "left") * w).toInt()
            val t = (d(b, "top") * h).toInt()
            val r = (d(b, "right") * w).toInt()
            val bt = (d(b, "bottom") * h).toInt()
            if (r - l < 2 || bt - t < 2) continue
            val card = it["card"] == true
            val plain = it["plain"] == true
            val fill = color(it["fill"], if (card) Color.parseColor("#1B1B22") else Color.BLACK)
            val ink = color(it["ink"], Color.WHITE)
            val alpha = ((it["alpha"] as? Number)?.toDouble() ?: if (card) 1.0 else 0.85).coerceIn(0.0, 1.0)
            val line = (it["line"] as? Number)?.toDouble() ?: 0.03
            val v = TextView(layer.context).apply {
                text = (it["text"] as? String).orEmpty().replace("⟦", "").replace("⟧", "")
                setTextColor(ink)
                setTextSize(TypedValue.COMPLEX_UNIT_PX, (line * h * 0.78).toFloat().coerceIn(6f, maxTextPx))
                setPadding(3, 1, 3, 1)
                if (!plain) background = GradientDrawable().apply {
                    cornerRadius = 6f
                    setColor(Color.argb((alpha * 255).toInt(), Color.red(fill), Color.green(fill), Color.blue(fill)))
                }
            }
            val lp = FrameLayout.LayoutParams(r - l, bt - t)
            lp.leftMargin = l
            lp.topMargin = t
            layer.addView(v, lp)
        }
    }
}
