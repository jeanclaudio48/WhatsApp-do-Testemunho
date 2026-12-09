package com.whatsappdotestemunho

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val backgroundColor = Color.rgb(245, 247, 246)
    private val greenColor = Color.rgb(18, 140, 75)
    private val darkColor = Color.rgb(31, 41, 38)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        showHome()
    }

    private fun showHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 28)
            setBackgroundColor(greenColor)
        }

        val title = TextView(this).apply {
            text = "WhatsApp do Testemunho"
            textSize = 25f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }

        val subtitle = TextView(this).apply {
            text = "Aprenda a conversar e compartilhar sua fé."
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(0, 10, 0, 0)
        }

        header.addView(title)
        header.addView(subtitle)
        root.addView(header)

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 32)
        }

        val welcome = TextView(this).apply {
            text = "Suas conversas"
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(darkColor)
        }

        content.addView(welcome)

        val description = TextView(this).apply {
            text = "Pratique situações do dia a dia e descubra como responder de maneira natural, respeitosa e usando a Bíblia."
            textSize = 15f
            setTextColor(Color.DKGRAY)
            setPadding(0, 10, 0, 22)
        }

        content.addView(description)

        addSectionTitle(content, "COMECE A JOGAR")

        addOption(
            content,
            "🎲  Situação aleatória",
            "Receba uma situação surpresa e comece uma conversa."
        ) {
            showMessage("Em breve: situações aleatórias!")
        }

        addOption(
            content,
            "💬  Escolher uma conversa",
            "Escolha com quem você gostaria de conversar."
        ) {
            showMessage("Em breve: lista de personagens!")
        }

        addOption(
            content,
            "📚  Categorias",
            "Família, trabalho, vizinhança, amizades e outras situações."
        ) {
            showMessage("Em breve: categorias de conversas!")
        }

        addSectionTitle(content, "SEU PROGRESSO")

        val progress = TextView(this).apply {
            text = "🏆  Suas avaliações e conversas realizadas aparecerão aqui."
            textSize = 15f
            setTextColor(darkColor)
            setPadding(18, 20, 18, 20)
            background = roundedBackground(Color.WHITE, 16)
        }

        content.addView(progress)

        scroll.addView(content)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)
    }

    private fun addSectionTitle(parent: LinearLayout, text: String) {
        val label = TextView(this).apply {
            this.text = text
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(greenColor)
            setPadding(0, 14, 0, 14)
        }

        parent.addView(label)
    }

    private fun addOption(
        parent: LinearLayout,
        title: String,
        description: String,
        action: () -> Unit
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 18, 20, 18)
            background = roundedBackground(Color.WHITE, 16)
            isFocusable = true
            isClickable = true
            setOnClickListener { action() }
        }

        val titleView = TextView(this).apply {
            text = title
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(darkColor)
        }

        val descriptionView = TextView(this).apply {
            text = description
            textSize = 14f
            setTextColor(Color.DKGRAY)
            setPadding(0, 8, 0, 0)
        }

        card.addView(titleView)
        card.addView(descriptionView)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.bottomMargin = 14

        parent.addView(card, params)
    }

    private fun roundedBackground(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
