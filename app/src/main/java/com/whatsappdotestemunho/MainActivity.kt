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
    private lateinit var tabs: LinearLayout

    private var selectedTab = 0

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun isWideScreen(): Boolean {
        return resources.configuration.smallestScreenWidthDp >= 600
    }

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
            setPadding(
                dp(if (isWideScreen()) 24 else 16),
                dp(12),
                dp(12),
                dp(12)
            )
            setBackgroundColor(green)
        }

        val title = TextView(this).apply {
            text = "WhatsApp do Testemunho"
            textSize = if (isWideScreen()) 23f else 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            maxLines = 1
        }

        header.addView(
            title,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        header.addView(
            headerIcon("⌕") {
                searchInput.visibility =
                    if (searchInput.visibility == View.VISIBLE) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }

                if (searchInput.visibility == View.VISIBLE) {
                    searchInput.requestFocus()
                }
            }
        )

        header.addView(
            headerIcon("⋮") {
                showMenu()
            }
        )

        root.addView(header)

        // Pesquisa
        searchInput = EditText(this).apply {
            hint = "Pesquisar conversas ou situações"
            textSize = 15f
            setSingleLine(true)
            setPadding(dp(16), dp(8), dp(16), dp(8))
            setTextColor(dark)
            setHintTextColor(secondary)
            setBackground(rounded(Color.rgb(245, 247, 246), 24))
            visibility = View.GONE

            addTextChangedListener(SimpleTextWatcher {
                renderContent()
            })
        }

        val searchParams = LinearLayout.LayoutParams(
            -1,
            dp(50)
        ).apply {
            setMargins(dp(14), dp(10), dp(14), dp(5))
        }

        root.addView(searchInput, searchParams)

        // Abas
        tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(green)
        }

        addTab(tabs, "CONVERSAS", 0)
        addTab(tabs, "SITUAÇÕES", 1)

        updateTabs()

        root.addView(tabs)

        // Área de conteúdo
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
            setBackgroundColor(Color.WHITE)
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        // Área do botão nova conversa
        val randomArea = LinearLayout(this).apply {
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
            setPadding(
                dp(16),
                dp(10),
                dp(16),
                dp(12)
            )
            setBackgroundColor(Color.WHITE)
        }

        val randomButton = TextView(this).apply {
            text = "🎲   Nova conversa"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(15), dp(24), dp(15))
            setBackground(rounded(green, 30))
            isFocusable = true
            isClickable = true
            contentDescription = "Iniciar uma conversa aleatória"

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
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(dp(10), dp(16), dp(10), dp(16))
            isFocusable = true
            isClickable = true
            tag = index
            contentDescription = label

            setOnClickListener {
                selectedTab = index
                updateTabs()
                renderContent()
            }
        }

        parent.addView(
            tab,
            LinearLayout.LayoutParams(0, -2, 1f)
        )
    }

    private fun updateTabs() {

        for (i in 0 until tabs.childCount) {

            val tab = tabs.getChildAt(i) as TextView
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

        val query = searchInput.text.toString().trim()

        addSectionLabel("ESCOLHA UMA SITUAÇÃO")

        val filtered = SituationData.situations.filter {
            it.title.contains(query, ignoreCase = true) ||
            it.category.contains(query, ignoreCase = true) ||
            it.difficulty.contains(query, ignoreCase = true)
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

        val horizontalPadding = if (isWideScreen()) 22 else 14
        val avatarSize = if (isWideScreen()) 62 else 54

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(
                dp(horizontalPadding),
                dp(13),
                dp(horizontalPadding),
                dp(13)
            )
            setBackgroundColor(Color.WHITE)
            isFocusable = true
            isClickable = true

            setOnClickListener {
                action()
            }

            setOnFocusChangeListener { view, hasFocus ->
                view.setBackgroundColor(
                    if (hasFocus) Color.rgb(240, 248, 244)
                    else Color.WHITE
                )
            }
        }

        val avatarView = TextView(this).apply {
            text = avatar
            textSize = if (isWideScreen()) 34f else 30f
            gravity = Gravity.CENTER
            setBackground(
                circleBackground(Color.rgb(235, 242, 238))
            )
        }

        row.addView(
            avatarView,
            LinearLayout.LayoutParams(
                dp(avatarSize),
                dp(avatarSize)
            )
        )

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(13), 0, dp(6), 0)
        }

        val nameView = TextView(this).apply {
            text = name
            textSize = if (isWideScreen()) 19f else 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(dark)
            maxLines = 1
        }

        val previewView = TextView(this).apply {
            text = preview
            textSize = 13f
            setTextColor(secondary)
            maxLines = 2
            setPadding(0, dp(5), 0, 0)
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
            maxLines = 1
        }

        row.addView(timeView)

        content.addView(row)

        val line = View(this).apply {
            setBackgroundColor(divider)
        }

        val lineParams = LinearLayout.LayoutParams(-1, dp(1))
        lineParams.marginStart = dp(horizontalPadding + avatarSize + 13)

        content.addView(line, lineParams)
    }

    private fun addSectionLabel(text: String) {

        val label = TextView(this).apply {
            this.text = text
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(green)
            setPadding(dp(18), dp(18), dp(18), dp(12))
        }

        content.addView(label)
    }

    private fun addEmptyMessage(text: String) {

        val view = TextView(this).apply {
            this.text = text
            textSize = 15f
            setTextColor(secondary)
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(50), dp(20), dp(50))
        }

        content.addView(view)
    }

    private fun headerIcon(
        symbol: String,
        action: () -> Unit
    ): TextView {

        return TextView(this).apply {
            text = symbol
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            isFocusable = true
            isClickable = true
            setPadding(dp(9), dp(5), dp(9), dp(5))
            contentDescription = when (symbol) {
                "⌕" -> "Pesquisar"
                "⋮" -> "Mais opções"
                else -> symbol
            }
            setOnClickListener {
                action()
            }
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

    private fun startRandomConversation() {

        val situation = SituationData.situations.random()
        openSituation(situation.id)
    }

    private fun showMenu() {

        val options = arrayOf(
            "Nova conversa aleatória",
            "Pesquisar",
            "Sobre o aplicativo",
            "Gerenciar modelos de IA"
        )

        android.app.AlertDialog.Builder(this)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> startRandomConversation()
                    1 -> {
                        searchInput.visibility = View.VISIBLE
                        searchInput.requestFocus()
                    }
                    2 -> showMessage("WhatsApp do Testemunho")
                    3 -> startActivity(Intent(this, LocalAiSettingsActivity::class.java))
                }
            }
            .show()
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
            cornerRadius = dp(radius).toFloat()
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
