package com.jchua.baghchal

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class RulesActivity : Activity() {
    private val Int.dp get() = (this * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(23, 32, 35)
        window.navigationBarColor = Color.rgb(23, 32, 35)
        val background = Color.rgb(23, 32, 35)
        val gold = Color.rgb(244, 211, 153)
        val light = Color.rgb(229, 235, 223)
        val muted = Color.rgb(177, 193, 181)
        val scroll = ScrollView(this).apply { setBackgroundColor(background); isFillViewport = true }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24.dp, 24.dp, 24.dp, 32.dp)
        }
        scroll.addView(content)
        fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
            setLineSpacing(4.dp.toFloat(), 1f)
        }
        val back = text("‹  返回遊戲", 17f, gold, true).apply {
            setPadding(0, 0, 0, 24.dp)
            setOnClickListener { finish() }
            contentDescription = "返回遊戲"
        }
        content.addView(back)
        content.addView(text("規則說明", 30f, gold, true))
        content.addView(text("BAGH CHAL  ·  尼泊爾虎棋", 14f, muted).apply { setPadding(0, 2.dp, 0, 24.dp) })
        fun section(title: String, body: String) {
            content.addView(text(title, 20f, gold, true).apply { setPadding(0, 16.dp, 0, 6.dp) })
            content.addView(text(body, 16f, light))
        }
        section("01  棋盤與開局", "棋盤有 5×5 個交叉點。棋子只能沿著畫出的線移動，斜線僅連接部分交叉點。4 隻老虎一開始位於四個角落；20 隻羊從棋盤外進場。羊先走，雙方輪流行動。")
        section("02  羊的回合", "每回合把 1 隻羊放在任一空交叉點。20 隻羊全部放完後，羊才可以沿線移到相鄰的空交叉點。")
        section("03  虎的回合", "老虎可以沿線走到相鄰的空交叉點。若相鄰點有羊，且同一直線上的下一個交叉點是空的，老虎可以跳過那隻羊並落在空點，吃掉被跳過的羊。每回合最多吃 1 隻。")
        section("04  勝負與和局", "老虎吃掉 5 隻羊就獲勝。羊讓全部老虎都無法移動或跳吃就獲勝。同一局面（包含輪到哪一方與已放羊數）出現第 3 次時，判為和局。")
        content.addView(View(this).apply { layoutParams = LinearLayout.LayoutParams(-1, 20.dp) })
        content.addView(text("操作方式", 20f, gold, true))
        content.addView(text("羊入場時，直接點空交叉點。移動棋子時，先點自己的棋子，再點亮起的目標點。", 16f, light).apply { setPadding(0, 8.dp, 0, 0) })
        setContentView(scroll)
    }
}
