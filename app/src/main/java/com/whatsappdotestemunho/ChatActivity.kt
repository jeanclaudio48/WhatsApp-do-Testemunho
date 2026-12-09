package com.whatsappdotestemunho

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatActivity : Activity() {

    companion object {
        const val EXTRA_CHARACTER_ID = "character_id"
        const val EXTRA_SITUATION_ID = "situation_id"
    }

    private val green = Color.rgb(0, 128, 105)
    private val darkGreen = Color.rgb(0, 105, 88)
    private val sentColor = Color.rgb(217, 253, 211)
    private val receivedColor = Color.WHITE
    private val chatBackground = Color.rgb(236, 229, 221)
    private val dark = Color.rgb(35, 45, 40)

    private lateinit var messagesContainer: LinearLayout
    private lateinit var messageInput: EditText
    private lateinit var scrollView: ScrollView
    private lateinit var sendButton: TextView
    private lateinit var finishButton: TextView

    private lateinit var character: Character
    private lateinit var situation: Situation

    private val messages = mutableListOf<ChatMessage>()
    private var responsePending = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val characterId = intent.getStringExtra(EXTRA_CHARACTER_ID)
            ?: CharacterData.characters.first().id

        val situationId = intent.getStringExtra(EXTRA_SITUATION_ID)

        character = CharacterData.characters.firstOrNull {
            it.id == characterId
        } ?: CharacterData.characters.first()

        situation = SituationData.situations.firstOrNull {
            it.id == situationId && it.characterId == character.id
        } ?: SituationData.situations.firstOrNull {
            it.characterId == character.id
        } ?: SituationData.situations.first()

        window.statusBarColor = darkGreen
        window.navigationBarColor = Color.rgb(245, 245, 245)
        window.setSoftInputMode(
            android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        )

        createScreen()
        startConversation()
    }

    private fun createScreen() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(chatBackground)
        }

        // Cabeçalho
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 10, 10, 10)
            setBackgroundColor(green)
        }

        val backButton = TextView(this).apply {
            text = "‹"
            textSize = 34f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            isFocusable = true
            setPadding(6, 0, 12, 0)
            setOnClickListener { finish() }
        }

        header.addView(backButton)

        val avatar = TextView(this).apply {
            text = character.avatar
            textSize = 27f
            gravity = Gravity.CENTER
            background = circleBackground(Color.WHITE)
        }

        header.addView(
            avatar,
            LinearLayout.LayoutParams(46, 46)
        )

        val nameArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 0, 0, 0)
        }

        nameArea.addView(TextView(this).apply {
            text = character.name
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        })

        nameArea.addView(TextView(this).apply {
            text = "online"
            textSize = 12f
            setTextColor(Color.rgb(220, 240, 230))
        })

        header.addView(
            nameArea,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        finishButton = TextView(this).apply {
            text = "⋮"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            isFocusable = true
            isClickable = true
            setPadding(12, 4, 12, 4)
            setOnClickListener {
                showChatMenu()
            }
        }

        header.addView(finishButton)
        root.addView(header)

        // Identificação da situação
        val situationLabel = TextView(this).apply {
            text = "  ${situation.title}  "
            textSize = 12f
            setTextColor(Color.rgb(95, 85, 65))
            gravity = Gravity.CENTER
            setPadding(8, 9, 8, 9)
            background = roundedBackground(
                Color.rgb(250, 242, 218),
                18
            )
        }

        val situationArea = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            setPadding(8, 8, 8, 4)
            setBackgroundColor(chatBackground)
        }

        situationArea.addView(situationLabel)
        root.addView(situationArea)

        // Área de mensagens
        scrollView = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(chatBackground)
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        messagesContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 14, 12, 14)
        }

        scrollView.addView(messagesContainer)

        root.addView(
            scrollView,
            LinearLayout.LayoutParams(
                -1,
                0,
                1f
            )
        )

        // Área de digitação
        val composer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(8, 9, 8, 9)
            setBackgroundColor(Color.rgb(245, 245, 245))
        }

        val inputArea = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBackground(Color.WHITE, 28)
            setPadding(14, 0, 10, 0)
        }

        val smile = TextView(this).apply {
            text = "☺"
            textSize = 25f
            setTextColor(Color.rgb(130, 140, 135))
            gravity = Gravity.CENTER
        }

        inputArea.addView(smile)

        messageInput = EditText(this).apply {
            hint = "Mensagem"
            textSize = 16f
            setTextColor(dark)
            setHintTextColor(Color.rgb(145, 150, 145))
            setSingleLine(false)
            maxLines = 4
            imeOptions = EditorInfo.IME_ACTION_SEND
            setPadding(10, 10, 10, 10)
            background = null
        }

        inputArea.addView(
            messageInput,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        composer.addView(
            inputArea,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        sendButton = TextView(this).apply {
            text = "➤"
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = circleBackground(green)
            isFocusable = true
            isClickable = true
            setOnClickListener { sendMessage() }
        }

        val sendParams = LinearLayout.LayoutParams(52, 52)
        sendParams.marginStart = 8

        composer.addView(sendButton, sendParams)

        root.addView(composer)

        messageInput.setOnEditorActionListener { _, actionId, event ->

            val sendByEnter =
                event?.keyCode == KeyEvent.KEYCODE_ENTER &&
                event.action == KeyEvent.ACTION_DOWN &&
                !event.isShiftPressed

            if (
                actionId == EditorInfo.IME_ACTION_SEND ||
                sendByEnter
            ) {
                sendMessage()
                true
            } else {
                false
            }
        }

        setContentView(root)
    }

    private fun startConversation() {
        addMessage(
            ChatMessage(
                text = character.openingMessage,
                sender = MessageSender.CHARACTER,
                time = currentTime()
            )
        )
    }

    private fun sendMessage() {

        if (responsePending) return

        val text = messageInput.text.toString().trim()

        if (text.isBlank()) {
            Toast.makeText(
                this,
                "Digite uma mensagem primeiro.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        addMessage(
            ChatMessage(
                text = text,
                sender = MessageSender.PLAYER,
                time = currentTime()
            )
        )

        messageInput.text.clear()
        responsePending = true
        messageInput.isEnabled = false
        sendButton.isEnabled = false
        sendButton.alpha = 0.5f

        val response = ConversationEngine.generateResponse(
            character = character,
            situation = situation,
            playerMessage = text,
            messageCount = messages.size
        )

        messageInput.postDelayed({

            if (isFinishing || isDestroyed) return@postDelayed

            addMessage(
                ChatMessage(
                    text = response,
                    sender = MessageSender.CHARACTER,
                    time = currentTime()
                )
            )

            responsePending = false
            messageInput.isEnabled = true
            sendButton.isEnabled = true
            sendButton.alpha = 1f

        }, 700)
    }

    private fun showChatMenu() {

        val options = arrayOf(
            "Encerrar conversa",
            "Voltar"
        )

        android.app.AlertDialog.Builder(this)
            .setItems(options) { _, which ->
                if (which == 0) {
                    finishConversation()
                }
            }
            .show()
    }

    private fun finishConversation() {

        if (responsePending) {
            Toast.makeText(
                this,
                "Aguarde a resposta antes de encerrar.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val playerMessages = messages.filter {
            it.sender == MessageSender.PLAYER
        }

        if (playerMessages.isEmpty()) {
            Toast.makeText(
                this,
                "Envie pelo menos uma mensagem antes de encerrar.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val evaluationIntent = Intent(
            this,
            EvaluationActivity::class.java
        ).apply {

            putStringArrayListExtra(
                EvaluationActivity.EXTRA_MESSAGES,
                ArrayList(messages.map { it.text })
            )

            putStringArrayListExtra(
                EvaluationActivity.EXTRA_SENDERS,
                ArrayList(messages.map { it.sender.name })
            )

            putStringArrayListExtra(
                EvaluationActivity.EXTRA_TIMES,
                ArrayList(messages.map { it.time })
            )

            putExtra(
                EvaluationActivity.EXTRA_SITUATION_ID,
                situation.id
            )
        }

        startActivity(evaluationIntent)
    }

    private fun addMessage(message: ChatMessage) {

        messages.add(message)

        val isPlayer = message.sender == MessageSender.PLAYER

        val bubble = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 9, 12, 7)
            background = roundedBackground(
                if (isPlayer) sentColor else receivedColor,
                12
            )
        }

        val messageText = TextView(this).apply {
            text = message.text
            textSize = 16f
            setTextColor(dark)
            setLineSpacing(2f, 1f)
        }

        bubble.addView(messageText)

        val timeView = TextView(this).apply {
            text = message.time + if (isPlayer) "  ✓✓" else ""
            textSize = 10f
            setTextColor(Color.rgb(110, 120, 115))
            gravity = Gravity.END
            setPadding(0, 4, 0, 0)
        }

        bubble.addView(timeView)

        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = if (isPlayer) Gravity.END else Gravity.START
        }

        wrapper.addView(
            bubble,
            LinearLayout.LayoutParams(
                (resources.displayMetrics.widthPixels * 0.78f).toInt(),
                -2
            )
        )

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = 9

        messagesContainer.addView(wrapper, params)

        scrollView.post {
            scrollView.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun currentTime(): String {
        return SimpleDateFormat(
            "HH:mm",
            Locale.getDefault()
        ).format(Date())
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
}
