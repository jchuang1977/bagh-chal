package com.jchua.baghchal

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import android.graphics.drawable.GradientDrawable
import kotlin.math.min
import kotlin.math.hypot

class MainActivity : Activity() {
    private var game = Game()
    private lateinit var boardView: BoardView
    private lateinit var status: TextView
    private lateinit var detail: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(23, 32, 35)
        window.navigationBarColor = Color.rgb(23, 32, 35)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20.dp, 22.dp, 20.dp, 16.dp); setBackgroundColor(Color.rgb(23, 32, 35)) }
        fun label(text: String, size: Float, color: Int) = TextView(this).apply { this.text = text; textSize = size; setTextColor(color) }
        root.addView(label("BAGH CHAL  /  尼泊爾虎棋", 24f, Color.rgb(244, 211, 153)))
        root.addView(label("四虎 · 二十羊", 14f, Color.rgb(169, 184, 177)))
        status = label("", 22f, Color.WHITE).apply { setPadding(0, 26.dp, 0, 4.dp) }; root.addView(status)
        detail = label("", 15f, Color.rgb(185, 200, 190)); root.addView(detail)
        boardView = BoardView().apply { layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) }; root.addView(boardView)
        val hint = label("點選棋子，再點亮起的交點；羊入場時直接點空點。", 14f, Color.rgb(186, 199, 190)); root.addView(hint)
        val row = LinearLayout(this).apply { setPadding(0, 14.dp, 0, 0) }; root.addView(row)
        fun button(title: String, action: () -> Unit) = Button(this).apply { text = title; setTextColor(Color.rgb(23, 32, 35)); background = GradientDrawable().apply { setColor(Color.rgb(244, 211, 153)); cornerRadius = 12.dp.toFloat() }; setOnClickListener { action() }; row.addView(this, LinearLayout.LayoutParams(0, 48.dp, 1f).apply { marginEnd = 8.dp }) }
        button("重新開始") { game = Game(); boardView.selected = null; update() }
        button("規則說明") { startActivity(Intent(this, RulesActivity::class.java)) }
        setContentView(root); update()
    }
    private val Int.dp get() = (this * resources.displayMetrics.density).toInt()
    private fun update() {
        status.text = when (game.result) { Result.TIGERS -> "老虎獲勝"; Result.GOATS -> "羊群獲勝"; Result.DRAW -> "和局"; Result.PLAYING -> if (game.turn == Piece.GOAT) "羊群回合" else "老虎回合" }
        detail.text = "羊已放 ${game.goatsPlaced}/20     虎已吃 ${game.goatsCaptured}/5"
        boardView.invalidate()
    }
    inner class BoardView : View(this) {
        var selected: Int? = null
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private var side = 0f; private var left = 0f; private var top = 0f
        private fun x(c: Int) = left + side * c / 4
        private fun y(r: Int) = top + side * r / 4
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            side = min(width.toFloat() - 12.dp, height.toFloat() - 28.dp).coerceAtLeast(0f)
            left = (width - side) / 2; top = (height - side) / 2
            val pad = 20.dp.toFloat(); val cell = side / 4
            p.color = Color.rgb(48, 67, 62); p.style = Paint.Style.FILL
            canvas.drawRoundRect(left - pad, top - pad, left + side + pad, top + side + pad, 22.dp.toFloat(), 22.dp.toFloat(), p)
            p.color = Color.rgb(77, 98, 82); p.strokeWidth = 1.dp.toFloat()
            for (i in 0..4) { canvas.drawLine(x(0), y(i), x(4), y(i), p); canvas.drawLine(x(i), y(0), x(i), y(4), p) }
            p.color = Color.rgb(205, 165, 105); p.strokeWidth = 2.dp.toFloat()
            for (r in 0..4) for (c in 0..4) if ((r + c) % 2 == 0) for (dc in listOf(-1, 1)) {
                if (r < 4 && c + dc in 0..4) canvas.drawLine(x(c), y(r), x(c + dc), y(r + 1), p)
            }
            val targets = if (game.turn == Piece.GOAT && game.goatsPlaced < 20) game.legalMoves() else game.legalMoves().filter { it.from == selected }
            for (i in 0..24) {
                val cx = x(i % 5); val cy = y(i / 5); val radius = cell * .31f
                p.style = Paint.Style.FILL; p.color = Color.rgb(232, 197, 140); canvas.drawCircle(cx, cy, 4.dp.toFloat(), p)
                if (targets.any { it.to == i }) { p.color = Color.rgb(125, 202, 166); canvas.drawCircle(cx, cy, radius * .27f, p) }
                val piece = game.board[i]; if (piece == Piece.EMPTY) continue
                p.color = if (piece == Piece.TIGER) Color.rgb(218, 139, 67) else Color.rgb(226, 229, 210)
                canvas.drawCircle(cx, cy, radius, p)
                p.color = if (piece == Piece.TIGER) Color.rgb(61, 46, 37) else Color.rgb(67, 86, 75)
                p.style = Paint.Style.STROKE; p.strokeWidth = 2.dp.toFloat(); canvas.drawCircle(cx, cy, radius * .83f, p)
                if (piece == Piece.TIGER) {
                    p.style = Paint.Style.FILL
                    for (offset in listOf(-.43f, 0f, .43f)) canvas.drawRoundRect(cx + offset * radius - radius * .07f, cy - radius * .58f, cx + offset * radius + radius * .07f, cy + radius * .55f, 2f, 2f, p)
                } else {
                    val path = Path().apply { moveTo(cx - radius * .52f, cy - radius * .25f); quadTo(cx - radius * .85f, cy - radius * .8f, cx - radius * .27f, cy - radius * .55f); quadTo(cx, cy - radius * .2f, cx + radius * .27f, cy - radius * .55f); quadTo(cx + radius * .85f, cy - radius * .8f, cx + radius * .52f, cy - radius * .25f) }
                    p.strokeWidth = 3.dp.toFloat(); canvas.drawPath(path, p)
                    p.style = Paint.Style.FILL; canvas.drawCircle(cx, cy + radius * .22f, radius * .14f, p)
                }
                if (selected == i) { p.color = Color.rgb(130, 218, 177); p.style = Paint.Style.STROKE; p.strokeWidth = 3.dp.toFloat(); canvas.drawCircle(cx, cy, radius + 5.dp, p) }
            }
        }
        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (event.action != MotionEvent.ACTION_UP) return true
            var hit: Int? = null; var distance = Float.MAX_VALUE
            for (i in 0..24) { val d = hypot(event.x - x(i % 5), event.y - y(i / 5)); if (d < distance) { distance = d; hit = i } }
            if (distance > side / 9 || hit == null || game.result != Result.PLAYING) return true
            val i = hit
            if (selected == i) selected = null
            else if (game.board[i] == game.turn && !(game.turn == Piece.GOAT && game.goatsPlaced < 20)) selected = i
            else {
                val move = game.legalMoves().firstOrNull { it.from == selected && it.to == i }
                if (move != null && game.play(move)) selected = null
            }
            update(); return true
        }
    }
}
