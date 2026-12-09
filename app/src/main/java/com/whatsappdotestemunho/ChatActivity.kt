package com.whatsappdotestemunho

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.text.InputType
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

    private lateinit var characterNameView: TextView
    private lateinit var reactionView: TextView
    private lateinit var characterAvatarView: TextView

    private lateinit var character: Character
    private lateinit var situation: Situation

    private val messages = mutableListOf<ChatMessage>()

    private var localAiManager: LocalAiManager? = null
    private var responsePending = false
    private var typingRow: View? = null

    private val wideScreen: Boolean
        get() = resources.configuration.smallestScreenWidthDp >= 600

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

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
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        )

        localAiManager = LocalAiManager(
            this,
            """
            Você é o morador. O visitante é uma Testemunha de Jeová e conduz a conversa.
            Fale como uma pessoa real em uma conversa cotidiana. Use português brasileiro simples, natural e direto.
            Normalmente responda em uma ou duas frases curtas. Seja breve, mas não superficial: demonstre que entendeu a ideia e reaja ao que ela significa.
            Se o visitante fizer uma pergunta, responda ao que foi perguntado como o morador responderia. Se compartilhar uma ideia, expresse uma reação ou opinião própria.
            Não transforme toda resposta em pergunta. Pergunte algo somente quando houver uma dúvida genuína ou quando isso fizer a conversa avançar naturalmente.
            Evite frases prontas, elogios automáticos e expressões genéricas como "interessante" ou "me conte mais" em turnos consecutivos.
            Não repita nem reformule as palavras do visitante. Não repita também a mesma reação ou estrutura de resposta usada há pouco.
            Considere o histórico da conversa: mantenha o que o morador já demonstrou pensar, sentir ou saber. Não mude de opinião sem um motivo apresentado na conversa.
            Responda com a personalidade e a experiência de vida do morador, sem exagerar emoções nem inventar fatos sobre sua vida.
            Não pregue, não ensine a Bíblia por iniciativa própria e não cite textos bíblicos espontaneamente. O visitante conduz a conversa e apresenta a mensagem bíblica.
            Continue exatamente do ponto em que a conversa está. Nunca deixe de ser o morador.

            Pessoa: ${character.name}
            Descrição: ${character.description}
            Personalidade: ${character.personality}
            Situação: ${situation.title}
            Contexto: ${situation.context}
            Mensagem inicial já enviada: ${character.openingMessage}
            """.trimIndent()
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
            setPadding(dp(12), dp(8), dp(10), dp(8))
            setBackgroundColor(green)
            minimumHeight = dp(if (wideScreen) 76 else 62)
        }

        val backButton = TextView(this).apply {
            text = "‹"
            textSize = if (wideScreen) 42f else 36f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            isFocusable = true
            isClickable = true
            contentDescription = "Voltar"
            setPadding(dp(8), 0, dp(14), 0)
            setOnClickListener { finish() }
        }

        header.addView(
            backButton,
            LinearLayout.LayoutParams(dp(42), -1)
        )

        characterAvatarView = TextView(this).apply {
            text = character.avatar
            textSize = if (wideScreen) 32f else 27f
            gravity = Gravity.CENTER
            background = circleBackground(Color.WHITE)
            contentDescription = "Expressão de ${character.name}"
        }

        header.addView(
            characterAvatarView,
            LinearLayout.LayoutParams(
                dp(if (wideScreen) 54 else 46),
                dp(if (wideScreen) 54 else 46)
            )
        )

        val nameArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }

        characterNameView = TextView(this).apply {
            text = character.name
            textSize = if (wideScreen) 20f else 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            maxLines = 1
        }

        nameArea.addView(characterNameView)

        reactionView = TextView(this).apply {
            text = "😐 Está ouvindo você"
            textSize = if (wideScreen) 14f else 12f
            setTextColor(Color.rgb(220, 240, 230))
            maxLines = 1
        }

        nameArea.addView(reactionView)

        header.addView(
            nameArea,
            LinearLayout.LayoutParams(0, -1, 1f)
        )

        finishButton = TextView(this).apply {
            text = "⋮"
            textSize = if (wideScreen) 36f else 30f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            isFocusable = true
            isClickable = true
            contentDescription = "Opções da conversa"
            setPadding(dp(12), dp(4), dp(12), dp(4))
            setOnClickListener { showChatMenu() }
        }

        header.addView(
            finishButton,
            LinearLayout.LayoutParams(dp(48), -1)
        )

        root.addView(header)

        val situationLabel = TextView(this).apply {
            text = situation.title
            textSize = if (wideScreen) 15f else 12f
            setTextColor(Color.rgb(95, 85, 65))
            gravity = Gravity.CENTER
            maxLines = 2
            setPadding(dp(14), dp(8), dp(14), dp(8))
            background = roundedBackground(
                Color.rgb(250, 242, 218),
                dp(18)
            )
        }

        val situationArea = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(8), dp(10), dp(6))
            setBackgroundColor(chatBackground)
        }

        situationArea.addView(situationLabel)
        root.addView(situationArea)

        scrollView = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(chatBackground)
            overScrollMode = View.OVER_SCROLL_NEVER
            clipToPadding = false
        }

        messagesContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(if (wideScreen) 24 else 12),
                dp(14),
                dp(if (wideScreen) 24 else 12),
                dp(14)
            )
        }

        scrollView.addView(
            messagesContainer,
            LinearLayout.LayoutParams(-1, -2)
        )

        root.addView(
            scrollView,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val composer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(
                dp(if (wideScreen) 14 else 8),
                dp(9),
                dp(if (wideScreen) 14 else 8),
                dp(9)
            )
            setBackgroundColor(Color.rgb(245, 245, 245))
        }

        val inputArea = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBackground(Color.WHITE, dp(28))
            setPadding(dp(14), dp(2), dp(10), dp(2))
            minimumHeight = dp(if (wideScreen) 60 else 50)
        }

        messageInput = EditText(this).apply {
            hint = "Mensagem"
            textSize = if (wideScreen) 18f else 16f
            setTextColor(dark)
            setHintTextColor(Color.rgb(145, 150, 145))
            setSingleLine(false)
            maxLines = 4
            minLines = 1
            imeOptions = EditorInfo.IME_ACTION_SEND
            inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or
                InputType.TYPE_TEXT_FLAG_MULTI_LINE
            setPadding(dp(10), dp(10), dp(10), dp(10))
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
            textSize = if (wideScreen) 27f else 22f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = circleBackground(green)
            isFocusable = true
            isClickable = true
            contentDescription = "Enviar mensagem"
            setOnClickListener { sendMessage() }
        }

        val sendSize = dp(if (wideScreen) 60 else 50)

        val sendParams = LinearLayout.LayoutParams(
            sendSize,
            sendSize
        ).apply {
            marginStart = dp(8)
        }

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

        ConversationEngine.startConversation(
            character,
            situation
        )

        updateReactionDisplay()

        addMessage(
            ChatMessage(
                text = character.openingMessage,
                sender = MessageSender.CHARACTER,
                time = currentTime()
            )
        )
    }

    private fun updateReactionDisplay() {
        // Mantém o avatar original do personagem, sem alterações emocionais.
        characterAvatarView.animate().cancel()
        characterAvatarView.alpha = 1f
        characterAvatarView.text = character.avatar
        characterAvatarView.contentDescription = "Avatar de ${character.name}"

        // Texto fixo, sem indicar mudanças de emoção.
        reactionView.text = "Conversa em andamento"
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

        showTypingIndicator()

        // A Conversation do LiteRT-LM já mantém o histórico entre os turnos.
        // Reenviar o transcript inteiro duplica o contexto e pode incentivar eco/repetição.
        val prompt = """
            Responda à última mensagem como o morador, em português brasileiro.
            Leve em conta tudo o que já foi conversado e mantenha a personalidade, as opiniões e os sentimentos que você demonstrou.
            Reaja ao significado da mensagem, não às palavras usadas. Se houver uma pergunta, responda diretamente; se for uma afirmação, dê uma reação ou opinião própria.
            Seja simples, inteligente e natural, geralmente em uma ou duas frases. Não use uma pergunta só para manter a conversa.
            Evite respostas genéricas, frases feitas, repetições e qualquer cópia ou reformulação da mensagem do visitante.
            Mensagem do visitante: $text
        """.trimIndent()

        localAiManager?.generateResponse(prompt) { aiResponse, aiError ->
            if (isFinishing || isDestroyed) return@generateResponse

            if (aiResponse.isNullOrBlank() && aiError != null) {
                Toast.makeText(
                    this,
                    "Falha na IA local: $aiError",
                    Toast.LENGTH_LONG
                ).show()
            }

            val generatedResponse = aiResponse?.takeIf { it.isNotBlank() }
            val response = if (
                generatedResponse == null || isEchoOfVisitor(text, generatedResponse)
            ) {
                // Modelos pequenos podem copiar a fala do visitante.
                // Nesse caso, usamos a resposta contextual local em vez de mostrar o eco.
                ConversationEngine.generateResponse(
                    character = character,
                    situation = situation,
                    playerMessage = text,
                    messageCount = messages.size
                )
            } else {
                generatedResponse
            }

            updateReactionDisplay()
            removeTypingIndicator()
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
        }
    }

    private fun isEchoOfVisitor(visitorMessage: String, modelResponse: String): Boolean {
        fun normalizeForComparison(value: String): String {
            return java.text.Normalizer.normalize(
                value.lowercase(Locale.ROOT),
                java.text.Normalizer.Form.NFD
            )
                .replace(Regex("\\p{Mn}+"), "")
                .replace(Regex("[^a-z0-9\\s]"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        val visitor = normalizeForComparison(visitorMessage)
        val response = normalizeForComparison(modelResponse)

        if (visitor.isBlank() || response.isBlank()) return false
        if (response == visitor || response.contains(visitor) || visitor.contains(response)) {
            return true
        }

        val visitorWords = visitor.split(" ").filter { it.length > 3 }.toSet()
        val responseWords = response.split(" ").filter { it.length > 3 }.toSet()
        if (visitorWords.isEmpty() || responseWords.isEmpty()) return false

        val overlap = visitorWords.intersect(responseWords).size
        val union = visitorWords.union(responseWords).size
        val similarity = overlap.toDouble() / union.toDouble()

        return similarity >= 0.72
    }

    override fun onDestroy() {
        localAiManager?.close()
        localAiManager = null
        super.onDestroy()
    }

    private fun showTypingIndicator() {

        removeTypingIndicator()

        val bubble = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(
                dp(15),
                dp(10),
                dp(15),
                dp(10)
            )
            background = roundedBackground(
                receivedColor,
                dp(12)
            )
        }

        val typingText = TextView(this).apply {
            text = "digitando..."
            textSize = if (wideScreen) 16f else 14f
            setTextColor(Color.rgb(110, 120, 115))
            typeface = Typeface.create(
                Typeface.DEFAULT,
                Typeface.ITALIC
            )
        }

        bubble.addView(typingText)

        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.START
        }

        wrapper.addView(
            bubble,
            LinearLayout.LayoutParams(dp(125), -2)
        )

        val params = LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(9)
        }

        messagesContainer.addView(wrapper, params)

        typingRow = wrapper

        scrollToBottom()
    }

    private fun removeTypingIndicator() {
        typingRow?.let { row ->
            messagesContainer.removeView(row)
        }

        typingRow = null
    }

    private fun showChatMenu() {

        val options = arrayOf(
            "Encerrar conversa",
            "Voltar"
        )

        AlertDialog.Builder(this)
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
            setPadding(dp(12), dp(9), dp(12), dp(7))
            background = roundedBackground(
                if (isPlayer) sentColor else receivedColor,
                dp(12)
            )
        }

        val messageText = TextView(this).apply {
            text = message.text
            textSize = if (wideScreen) 18f else 16f
            setTextColor(dark)
            setLineSpacing(dp(2).toFloat(), 1f)
            includeFontPadding = true
        }

        bubble.addView(messageText)

        val timeView = TextView(this).apply {
            text = message.time + if (isPlayer) "  ✓✓" else ""
            textSize = if (wideScreen) 12f else 10f
            setTextColor(Color.rgb(110, 120, 115))
            gravity = Gravity.END
            setPadding(0, dp(4), 0, 0)
        }

        bubble.addView(timeView)

        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = if (isPlayer) Gravity.END else Gravity.START
        }

        val screenWidth = resources.displayMetrics.widthPixels
        val bubbleRatio = if (wideScreen) 0.68f else 0.82f
        val bubbleWidth = (screenWidth * bubbleRatio).toInt()

        wrapper.addView(
            bubble,
            LinearLayout.LayoutParams(bubbleWidth, -2)
        )

        val params = LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(9)
        }

        messagesContainer.addView(wrapper, params)

        scrollToBottom()
    }

    private fun scrollToBottom() {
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
