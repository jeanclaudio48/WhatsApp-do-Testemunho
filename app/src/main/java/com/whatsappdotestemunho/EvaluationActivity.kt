package com.whatsappdotestemunho

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class EvaluationActivity : Activity() {

    companion object {
        const val EXTRA_MESSAGES = "evaluation_messages"
        const val EXTRA_SENDERS = "evaluation_senders"
        const val EXTRA_TIMES = "evaluation_times"
        const val EXTRA_SITUATION_ID = "evaluation_situation_id"
    }

    private val green = Color.rgb(7, 94, 84)
    private val backgroundColor = Color.rgb(245, 247, 246)
    private val dark = Color.rgb(35, 45, 40)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = green
        window.navigationBarColor = backgroundColor

        showEvaluation()
    }

    private fun showEvaluation() {

        val texts = intent.getStringArrayListExtra(EXTRA_MESSAGES)
            ?: arrayListOf()

        val senders = intent.getStringArrayListExtra(EXTRA_SENDERS)
            ?: arrayListOf()

        val times = intent.getStringArrayListExtra(EXTRA_TIMES)
            ?: arrayListOf()

        val situationId = intent.getStringExtra(EXTRA_SITUATION_ID)

        val chatMessages = texts.mapIndexed { index, text ->
            ChatMessage(
                text = text,
                sender = if (
                    senders.getOrNull(index) == "PLAYER"
                ) MessageSender.PLAYER else MessageSender.CHARACTER,
                time = times.getOrNull(index) ?: ""
            )
        }

        val situation = SituationData.situations.firstOrNull {
            it.id == situationId
        } ?: SituationData.situations.first()

        val result = ConversationEvaluator.evaluate(
            chatMessages,
            situation
        )

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 28, 24, 28)
            setBackgroundColor(green)
        }

        header.addView(TextView(this).apply {
            text = "Avaliação da conversa"
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        })

        header.addView(TextView(this).apply {
            text = situation.title
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
        })

        root.addView(header)

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 28)
        }

        val scoreCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(20, 24, 20, 24)
            background = rounded(Color.WHITE, 18)
        }

        scoreCard.addView(TextView(this).apply {
            text = "SUA NOTA"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(green)
        })

        scoreCard.addView(TextView(this).apply {
            text = "${result.total}/100"
            textSize = 42f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(dark)
            setPadding(0, 8, 0, 4)
        })

        scoreCard.addView(TextView(this).apply {
            text = when {
                result.total >= 85 -> "Excelente conversa!"
                result.total >= 70 -> "Muito bom! Continue praticando."
                result.total >= 50 -> "Bom começo! Há pontos para desenvolver."
                else -> "Continue praticando. Você pode melhorar!"
            }
            textSize = 15f
            setTextColor(Color.DKGRAY)
        })

        content.addView(scoreCard)

        addSection(content, "SEUS RESULTADOS")

        addScore(
            content,
            "Empatia",
            result.empathy,
            "Demonstrar interesse e compreensão."
        )

        addScore(
            content,
            "Naturalidade",
            result.naturalness,
            "Manter uma conversa espontânea."
        )

        addScore(
            content,
            "Uso da Bíblia",
            result.bibleUse,
            "Utilizar pensamentos bíblicos relacionados ao assunto."
        )

        addScore(
            content,
            "Aplicação prática",
            result.practicalApplication,
            "Mostrar como o ensinamento pode ajudar."
        )

        addSection(content, "PONTOS POSITIVOS")

        if (result.strengths.isEmpty()) {
            addBullet(content, "Continue praticando para desenvolver seus pontos fortes.")
        } else {
            result.strengths.forEach {
                addBullet(content, "✓  $it")
            }
        }

        addSection(content, "O QUE PODE MELHORAR")

        if (result.improvements.isEmpty()) {
            addBullet(content, "Continue desenvolvendo suas habilidades.")
        } else {
            result.improvements.forEach {
                addBullet(content, "•  $it")
            }
        }

        addSection(content, "DICAS PARA A PRÓXIMA CONVERSA")

        result.suggestions.forEach {
            addBullet(content, "→  $it")
        }

        val note = TextView(this).apply {
            text = "Esta avaliação é automática e serve como orientação para sua prática. Uma boa conversa também depende de ouvir com atenção, respeitar a pessoa e demonstrar interesse sincero."
            textSize = 13f
            setTextColor(Color.DKGRAY)
            setPadding(16, 18, 16, 18)
            background = rounded(Color.WHITE, 14)
        }

        val noteParams = LinearLayout.LayoutParams(-1, -2)
        noteParams.topMargin = 16
        content.addView(note, noteParams)

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val footer = LinearLayout(this).apply {
            setPadding(16, 10, 16, 14)
            setBackgroundColor(Color.WHITE)
        }

        val finishButton = Button(this).apply {
            text = "Voltar ao início"
            textSize = 15f
            setTextColor(Color.WHITE)
            background = rounded(green, 12)
            isFocusable = true
            setOnClickListener {
                finishAffinity()
            }
        }

        footer.addView(
            finishButton,
            LinearLayout.LayoutParams(-1, 52)
        )

        root.addView(footer)

        setContentView(root)
    }

    private fun addSection(
        parent: LinearLayout,
        title: String
    ) {
        val view = TextView(this).apply {
            text = title
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(green)
            setPadding(2, 22, 2, 12)
        }

        parent.addView(view)
    }

    private fun addScore(
        parent: LinearLayout,
        title: String,
        score: Int,
        description: String
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 14, 16, 14)
            background = rounded(Color.WHITE, 14)
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        top.addView(TextView(this).apply {
            text = title
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(dark)
        }, LinearLayout.LayoutParams(0, -2, 1f))

        top.addView(TextView(this).apply {
            text = "$score/25"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(green)
        })

        card.addView(top)

        card.addView(TextView(this).apply {
            text = description
            textSize = 13f
            setTextColor(Color.DKGRAY)
            setPadding(0, 6, 0, 0)
        })

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = 10
        parent.addView(card, params)
    }

    private fun addBullet(
        parent: LinearLayout,
        text: String
    ) {
        val view = TextView(this).apply {
            this.text = text
            textSize = 14f
            setTextColor(dark)
            setPadding(14, 12, 14, 12)
            background = rounded(Color.WHITE, 12)
        }

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = 8
        parent.addView(view, params)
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
}
