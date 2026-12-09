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
import android.widget.Button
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

    private val green = Color.rgb(7, 94, 84)
    private val sentColor = Color.rgb(217, 253, 211)
    private val receivedColor = Color.WHITE
    private val chatBackground = Color.rgb(232, 226, 216)

    private lateinit var messagesContainer: LinearLayout
    private lateinit var messageInput: EditText
    private lateinit var scrollView: ScrollView

    private lateinit var character: Character
    private lateinit var situation: Situation

    private val messages = mutableListOf<ChatMessage>()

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

        window.statusBarColor = green
        window.navigationBarColor = Color.rgb(240, 240, 240)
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

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(18, 14, 18, 14)
            setBackgroundColor(green)
        }

        val avatar = TextView(this).apply {
            text = character.avatar
            textSize = 30f
            gravity = Gravity.CENTER
            background = circleBackground(Color.WHITE)
        }

        header.addView(
            avatar,
            LinearLayout.LayoutParams(48, 48)
        )

        val nameArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 0, 0, 0)
        }

        val name = TextView(this).apply {
            text = character.name
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }

        val status = TextView(this).apply {
            text = "conversa"
            textSize = 12f
            setTextColor(Color.rgb(220, 240, 230))
        }

        nameArea.addView(name)
        nameArea.addView(status)

        header.addView(
            nameArea,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val finishButton = TextView(this).apply {
            text = "Encerrar"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 12)
            isFocusable = true
            isClickable = true
            setOnClickListener {
                finishConversation()
            }
        }

        header.addView(finishButton)

        root.addView(header)

        val situationLabel = TextView(this).apply {
            text = situation.title
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(80, 80, 80))
            gravity = Gravity.CENTER
            setPadding(10, 10, 10, 10)
            setBackgroundColor(Color.rgb(245, 240, 220))
        }

        root.addView(situationLabel)

        scrollView = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(chatBackground)
        }

        messagesContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 16, 14, 16)
        }

        scrollView.addView(messagesContainer)

        root.addView(
            scrollView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val composer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(10, 8, 10, 8)
            setBackgroundColor(Color.rgb(240, 240, 240))
        }

        messageInput = EditText(this).apply {
            hint = "Mensagem"
            textSize = 16f
            setSingleLine(false)
            maxLines = 4
            imeOptions = EditorInfo.IME_ACTION_SEND
            setPadding(16, 10, 16, 10)
            background = roundedBackground(Color.WHITE, 28)
        }

        composer.addView(
            messageInput,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val sendButton = Button(this).apply {
            text = "Enviar"
            textSize = 13f
            setTextColor(Color.WHITE)
            background = roundedBackground(green, 28)
            isFocusable = true
            setOnClickListener {
                sendMessage()
            }
        }

        val buttonParams = LinearLayout.LayoutParams(-2, 48)
        buttonParams.marginStart = 8

        composer.addView(sendButton, buttonParams)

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

        val response = ConversationEngine.generateResponse(
            character = character,
            situation = situation,
            playerMessage = text,
            messageCount = messages.size
        )

        messageInput.isEnabled = false

        messageInput.postDelayed({

            addMessage(
                ChatMessage(
                    text = response,
                    sender = MessageSender.CHARACTER,
                    time = currentTime()
                )
            )

            messageInput.isEnabled = true

        }, 600)
    }

    private fun finishConversation() {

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
            setPadding(14, 10, 14, 8)
            background = roundedBackground(
                if (isPlayer) sentColor else receivedColor,
                16
            )
        }

        val messageText = TextView(this).apply {
            text = message.text
            textSize = 16f
            setTextColor(Color.rgb(35, 35, 35))
            setLineSpacing(2f, 1f)
        }

        bubble.addView(messageText)

        val timeView = TextView(this).apply {
            text = message.time + if (isPlayer) "  ✓✓" else ""
            textSize = 10f
            setTextColor(Color.rgb(110, 120, 115))
            gravity = Gravity.END
            setPadding(0, 5, 0, 0)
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
        params.bottomMargin = 12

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
