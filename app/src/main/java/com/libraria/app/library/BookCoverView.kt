package com.libraria.app.library

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

class BookCoverView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val palettes = listOf(
        intArrayOf(0xFFFAEEDA.toInt(), 0xFFBA7517.toInt(), 0xFF412402.toInt()),
        intArrayOf(0xFFE1F5EE.toInt(), 0xFF0F6E56.toInt(), 0xFF04342C.toInt()),
        intArrayOf(0xFFE6F1FB.toInt(), 0xFF185FA5.toInt(), 0xFF042C53.toInt()),
        intArrayOf(0xFFFAECE7.toInt(), 0xFF993C1D.toInt(), 0xFF4A1B0C.toInt()),
        intArrayOf(0xFFEEEDFE.toInt(), 0xFF534AB7.toInt(), 0xFF26215C.toInt()),
        intArrayOf(0xFFEAF3DE.toInt(), 0xFF3B6D11.toInt(), 0xFF173404.toInt()),
        intArrayOf(0xFFFBEAF0.toInt(), 0xFF993556.toInt(), 0xFF4B1528.toInt()),
    )

    private val bgPaint    = Paint(Paint.ANTI_ALIAS_FLAG)
    private val spinePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 4f }
    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface  = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }
    private val authorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface  = Typeface.DEFAULT
    }

    private var palette = palettes[0]
    private var title  = ""
    private var author = ""

    fun setBook(title: String, author: String) {
        this.title  = title
        this.author = author
        var h = 5381L
        for (c in title) h = (h shl 5) + h xor c.code.toLong()
        palette = palettes[(Math.abs(h) % palettes.size).toInt()]
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val radius = 12f

        // Background
        bgPaint.color = palette[0]
        canvas.drawRoundRect(0f, 0f, w, h, radius, radius, bgPaint)

        // Top spine stripe
        spinePaint.color = palette[1]
        canvas.drawRoundRect(0f, 0f, w, 10f, radius, radius, spinePaint)
        canvas.drawRect(0f, radius, w, 10f, spinePaint)

        // Border
        borderPaint.color = palette[1]
        canvas.drawRoundRect(2f, 2f, w - 2f, h - 2f, radius, radius, borderPaint)

        // Title text
        val displayTitle = if (title.length > 40) title.take(38) + "…" else title
        val words = displayTitle.split(" ")
        val lines = mutableListOf<String>()
        var current = ""
        titlePaint.textSize = w * 0.12f
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (titlePaint.measureText(candidate) < w - 24f) {
                current = candidate
            } else {
                if (current.isNotEmpty()) lines.add(current)
                current = word
            }
            if (lines.size >= 4) break
        }
        if (current.isNotEmpty() && lines.size < 4) lines.add(current)

        titlePaint.color = palette[2]
        val lineHeight = titlePaint.textSize * 1.3f
        val totalH = lines.size * lineHeight
        var y = h * 0.42f - totalH / 2 + titlePaint.textSize
        for (line in lines) {
            canvas.drawText(line, w / 2f, y, titlePaint)
            y += lineHeight
        }

        // Author text
        if (author.isNotBlank()) {
            authorPaint.textSize = w * 0.09f
            authorPaint.color = palette[1]
            val shortAuthor = if (author.length > 22) author.take(20) + "…" else author
            canvas.drawText(shortAuthor, w / 2f, h - 16f, authorPaint)
        }
    }
}
