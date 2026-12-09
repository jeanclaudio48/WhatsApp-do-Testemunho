package com.whatsappdotestemunho

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val green = Color.rgb(0, 128, 105)
    private val darkGreen = Color.rgb(0, 105, 88)
    private val dark = Color.rgb(35, 45, 40)
    private val secondary = Color.rgb(110, 120, 115)
    private val divider = Color.rgb(235, 238, 236)

    private lateinit var content: LinearLayout
    private lateinit var searchInput: EditText

    private var selectedTab = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = darkGreen
        window.navigationBarColor = Color.WHITE

        showHome()
    }

    private fun showHome() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        // Cabeçalho
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(20, 18, 20, 18)
            setBackgroundColor(green)
        }

        val title = TextView(this).apply {
            text = "WhatsApp do Testemunho"
            textSize = 21f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }

        header.addView(
            title,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val searchButton = headerIcon("⌕") {
            searchInput.visibility =
                if (searchInput.visibility == View.VISIBLE) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
        }

        header.addView(searchButton)

        header.addView(
            headerIcon("⋮") {
                showMenu()
            }
        )

        root.addView(header)

        // Pesquisa
        searchInput = EditText(this).apply {
            hint = "Pesquisar conversas"
            textSize = 15f
            setSingleLine(true)
            setPadding(18, 8, 18, 8)
            setTextColor(dark)
            setBackground(rounded(Color.rgb(245, 247, 246), 28))
            visibility = View.GONE

            addTextChangedListener(SimpleTextWatcher {
                renderContent()
            })
        }

        val searchParams = LinearLayout.LayoutParams(-1, 48)
        searchParams.setMargins(14, 10, 14, 4)
        root.addView(searchInput, searchParams)

        // Abas
        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(green)
        }

        addTab(tabs, "CONVERSAS", 0)
        addTab(tabs, "SITUAÇÕES", 1)

        updateTabs(tabs)

        root.addView(tabs)

        // Conteúdo
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(Color.WHITE)
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        // Botão nova conversa
        val randomArea = LinearLayout(this).apply {
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
            setPadding(16, 10, 20, 16)
            setBackgroundColor(Color.WHITE)
        }

        val randomButton = TextView(this).apply {
            text = "🎲  Nova conversa"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(22, 16, 22, 16)
            setBackground(rounded(green, 30))
            isFocusable = true
            isClickable = true

            setOnClickListener {
                startRandomConversation()
            }
        }

        randomArea.addView(randomButton)
        root.addView(randomArea)

        setContentView(root)

        renderContent()
    }

    private fun addTab(
        parent: LinearLayout,
        label: String,
        index: Int
    ) {

        val tab = TextView(this).apply {
            text = label
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(12, 17, 12, 15)
            isFocusable = true
            isClickable = true

            setOnClickListener {
                selectedTab = index
                updateTabs(parent)
                renderContent()
            }

            tag = index
        }

        parent.addView(
            tab,
            LinearLayout.LayoutParams(0, -2, 1f)
        )
    }

    private fun updateTabs(parent: LinearLayout) {

        for (i in 0 until parent.childCount) {

            val tab = parent.getChildAt(i) as TextView
            val index = tab.tag as Int

            tab.setTextColor(
                if (index == selectedTab) {
                    Color.WHITE
                } else {
                    Color.rgb(205, 230, 222)
                }
            )

            tab.background = if (index == selectedTab) {
                underlineBackground()
            } else {
                null
            }
        }
    }

    private fun renderContent() {

        content.removeAllViews()

        if (selectedTab == 0) {
            showConversations()
        } else {
            showSituations()
        }
    }

    private fun showConversations() {

        val query = searchInput.text.toString().trim()

        if (query.isEmpty()) {
            addSectionLabel("SUAS CONVERSAS")
        }

        val filtered = CharacterData.characters.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.description.contains(query, ignoreCase = true)
        }

        if (filtered.isEmpty()) {
            addEmptyMessage("Nenhuma conversa encontrada.")
            return
        }

        filtered.forEach { character ->

            val situation = SituationData.situations.firstOrNull {
                it.characterId == character.id
            }

            addConversationRow(
                character.avatar,
                character.name,
                situation?.title ?: character.description,
                "Toque para conversar"
            ) {
                openConversation(character.id)
            }
        }
    }

    private fun showSituations() {

        addSectionLabel("ESCOLHA UMA SITUAÇÃO")

        val query = searchInput.text.toString().trim()

        val filtered = SituationData.situations.filter {
            it.title.contains(query, ignoreCase = true) ||
            it.category.contains(query, ignoreCase = true)
        }

        if (filtered.isEmpty()) {
            addEmptyMessage("Nenhuma situação encontrada.")
            return
        }

        filtered.forEach { situation ->

            val character = CharacterData.characters.firstOrNull {
                it.id == situation.characterId
            }

            addConversationRow(
                character?.avatar ?: "💬",
                situation.title,
                situation.category,
                situation.difficulty
            ) {
                openSituation(situation.id)
            }
        }
    }

    private fun addConversationRow(
        avatar: String,
        name: String,
        preview: String,
        time: String,
        action: () -> Unit
    ) {

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(16, 12, 16, 12)
            setBackgroundColor(Color.WHITE)
            isFocusable = true
            isClickable = true
            setOnClickListener { action() }
        }

        val avatarView = TextView(this).apply {
            text = avatar
            textSize = 30f
            gravity = Gravity.CENTER
            setBackground(circleBackground(Color.rgb(235, 242, 238)))
        }

        row.addView(
            avatarView,
            LinearLayout.LayoutParams(54, 54)
        )

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 0, 8, 0)
        }

        val nameView = TextView(this).apply {
            text = name
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(dark)
            maxLines = 1
        }

        val previewView = TextView(this).apply {
            text = preview
            textSize = 13f
            setTextColor(secondary)
            maxLines = 1
            setPadding(0, 5, 0, 0)
        }

        details.addView(nameView)
        details.addView(previewView)

        row.addView(
            details,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val timeView = TextView(this).apply {
            text = time
            textSize = 11f
            setTextColor(green)
            gravity = Gravity.END
        }

        row.addView(timeView)

        content.addView(row)

        val line = View(this).apply {
            setBackgroundColor(divider)
        }

        val lineParams = LinearLayout.LayoutParams(-1, 1)
        lineParams.marginStart = 82

        content.addView(line, lineParams)
    }

    private fun addSectionLabel(text: String) {

        val label = TextView(this).apply {
            this.text = text
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(green)
            setPadding(18, 18, 18, 12)
        }

        content.addView(label)
    }

    private fun addEmptyMessage(text: String) {

        val view = TextView(this).apply {
            this.text = text
            textSize = 15f
            setTextColor(secondary)
            gravity = Gravity.CENTER
            setPadding(20, 50, 20, 50)
        }

        content.addView(view)
    }

    private fun headerIcon(
        symbol: String,
        action: () -> Unit
    ): TextView {

        return TextView(this).apply {
            text = symbol
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            isFocusable = true
            isClickable = true
            setPadding(10, 4, 10, 4)
            setOnClickListener { action() }
        }
    }

    private fun openConversation(characterId: String) {

        val situation = SituationData.situations.firstOrNull {
            it.characterId == characterId
        }

        if (situation == null) {
            showMessage("Nenhuma situação cadastrada para essa pessoa.")
            return
        }

        openSituation(situation.id)
    }

    private fun openSituation(situationId: String) {

        val situation = SituationData.situations.firstOrNull {
            it.id == situationId
        } ?: return

        val intent = Intent(this, ChatActivity::class.java).apply {
            putExtra(ChatActivity.EXTRA_CHARACTER_ID, situation.characterId)
            putExtra(ChatActivity.EXTRA_SITUATION_ID, situation.id)
        }

        startActivity(intent)
    }

    private fun startRandomConversation() {

        val situation = SituationData.situations.random()
        openSituation(situation.id)
    }

    private fun showMenu() {

        Toast.makeText(
            this,
            "WhatsApp do Testemunho",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun underlineBackground(): GradientDrawable {
        return GradientDrawable().apply {
            setColor(darkGreen)
        }
    }

    private fun rounded(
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

    private class SimpleTextWatcher(
        private val onChanged: () -> Unit
    ) : android.text.TextWatcher {

        override fun beforeTextChanged(
            s: CharSequence?,
            start: Int,
            count: Int,
            after: Int
        ) {}

        override fun onTextChanged(
            s: CharSequence?,
            start: Int,
            before: Int,
            count: Int
        ) {
            onChanged()
        }

        override fun afterTextChanged(
            s: android.text.Editable?
        ) {}
    }
}
