package com.whatsappdotestemunho

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val backgroundColor = Color.rgb(245, 247, 246)
    private val greenColor = Color.rgb(7, 94, 84)
    private val darkColor = Color.rgb(31, 41, 38)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = greenColor
        window.navigationBarColor = backgroundColor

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
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(darkColor)
        }

        content.addView(welcome)

        val description = TextView(this).apply {
            text = "Escolha uma pessoa e pratique uma conversa sobre situações do dia a dia."
            textSize = 15f
            setTextColor(Color.DKGRAY)
            setPadding(0, 10, 0, 20)
        }

        content.addView(description)

        addSectionTitle(content, "COMECE A JOGAR")

        addOption(
            content,
            "🎲  Situação aleatória",
            "Receba uma situação surpresa."
        ) {
            startRandomConversation()
        }

        addSectionTitle(content, "ESCOLHA UMA PESSOA")

        CharacterData.characters.forEach { character ->

            addCharacter(
                content,
                character.avatar,
                character.name,
                character.description
            ) {
                openConversation(character.id)
            }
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

    private fun addSectionTitle(
        parent: LinearLayout,
        text: String
    ) {
        val label = TextView(this).apply {
            this.text = text
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(greenColor)
            setPadding(0, 18, 0, 14)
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

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = 12

        parent.addView(card, params)
    }

    private fun addCharacter(
        parent: LinearLayout,
        avatar: String,
        name: String,
        description: String,
        action: () -> Unit
    ) {

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(18, 16, 18, 16)
            background = roundedBackground(Color.WHITE, 16)
            isFocusable = true
            isClickable = true
            setOnClickListener { action() }
        }

        val avatarView = TextView(this).apply {
            text = avatar
            textSize = 32f
            gravity = Gravity.CENTER
            background = circleBackground(Color.rgb(235, 242, 238))
        }

        card.addView(
            avatarView,
            LinearLayout.LayoutParams(54, 54)
        )

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 0, 0, 0)
        }

        val nameView = TextView(this).apply {
            text = name
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(darkColor)
        }

        val descriptionView = TextView(this).apply {
            text = description
            textSize = 13f
            setTextColor(Color.DKGRAY)
            setPadding(0, 5, 0, 0)
        }

        details.addView(nameView)
        details.addView(descriptionView)

        card.addView(
            details,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val arrow = TextView(this).apply {
            text = "›"
            textSize = 30f
            setTextColor(greenColor)
        }

        card.addView(arrow)

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = 12

        parent.addView(card, params)
    }

    private fun openConversation(characterId: String) {

        val situation = SituationData.situations.firstOrNull {
            it.characterId == characterId
        }

        if (situation == null) {
            showMessage("Nenhuma situação cadastrada para essa pessoa.")
            return
        }

        val intent = Intent(this, ChatActivity::class.java).apply {
            putExtra(ChatActivity.EXTRA_CHARACTER_ID, characterId)
            putExtra(ChatActivity.EXTRA_SITUATION_ID, situation.id)
        }

        startActivity(intent)
    }

    private fun startRandomConversation() {

        val situation = SituationData.situations.random()

        val intent = Intent(this, ChatActivity::class.java).apply {
            putExtra(
                ChatActivity.EXTRA_CHARACTER_ID,
                situation.characterId
            )
            putExtra(
                ChatActivity.EXTRA_SITUATION_ID,
                situation.id
            )
        }

        startActivity(intent)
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

    private fun circleBackground(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            shape = GradientDrawable.OVAL
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
