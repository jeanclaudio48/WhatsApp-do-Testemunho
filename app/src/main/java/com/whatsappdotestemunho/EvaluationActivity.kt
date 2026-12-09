package com.whatsappdotestemunho

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.content.Intent

class EvaluationActivity : Activity() {

    private val green = Color.rgb(0, 128, 105)
    private val darkGreen = Color.rgb(0, 105, 88)
    private val backgroundColor = Color.rgb(245, 247, 246)
    private val dark = Color.rgb(35, 45, 40)
    private val gray = Color.rgb(105, 115, 110)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = darkGreen
        window.navigationBarColor = backgroundColor

        val messages = intent.getStringArrayListExtra(EXTRA_MESSAGES) ?: arrayListOf()
        val senders = intent.getStringArrayListExtra(EXTRA_SENDERS) ?: arrayListOf()
        val times = intent.getStringArrayListExtra(EXTRA_TIMES) ?: arrayListOf()
        val situationId = intent.getStringExtra(EXTRA_SITUATION_ID)

        val chatMessages = messages.mapIndexed { index, text ->
            ChatMessage(
                text = text,
                sender = if (senders.getOrNull(index) == "PLAYER") {
                    MessageSender.PLAYER
                } else {
                    MessageSender.CHARACTER
                },
                time = times.getOrNull(index) ?: ""
            )
        }

        val situation = SituationData.situations.firstOrNull {
            it.id == situationId
        } ?: SituationData.situations.first()

        val evaluation = ConversationEvaluator.evaluate(
            chatMessages,
            situation
        )

        createScreen(situation, evaluation)
    }

    private fun createScreen(
        situation: Situation,
        evaluation: ConversationEvaluation
    ) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
        }

        // Cabeçalho
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(green)
        }

        val titleArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        titleArea.addView(TextView(this).apply {
            text = "Avaliação da conversa"
            textSize = 21f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        })

        titleArea.addView(TextView(this).apply {
            text = "Veja seu desempenho e como melhorar"
            textSize = 13f
            setTextColor(Color.rgb(220, 240, 230))
        })

        header.addView(titleArea)
        root.addView(header)

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 20)
        }

        // Situação
        content.addView(sectionLabel("SITUAÇÃO PRATICADA"))

        content.addView(card().apply {
            addView(TextView(this@EvaluationActivity).apply {
                text = situation.title
                textSize = 17f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(dark)
            })
            addView(TextView(this@EvaluationActivity).apply {
                text = "${situation.category} • ${situation.difficulty}"
                textSize = 13f
                setTextColor(gray)
                setPadding(0, 6, 0, 0)
            })
        })

        // Pontuação geral
        content.addView(sectionLabel("SEU RESULTADO"))

        val scoreCard = card().apply {
            gravity = Gravity.CENTER
            setPadding(20, 24, 20, 24)
        }

        scoreCard.addView(TextView(this).apply {
            text = evaluation.total.toString()
            textSize = 52f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(green)
            gravity = Gravity.CENTER
        })

        scoreCard.addView(TextView(this).apply {
            text = "de 100 pontos"
            textSize = 14f
            setTextColor(gray)
            gravity = Gravity.CENTER
        })

        val grade = when {
            evaluation.total >= 90 -> "Excelente conversa!"
            evaluation.total >= 75 -> "Muito bom!"
            evaluation.total >= 60 -> "Bom trabalho!"
            evaluation.total >= 40 -> "Você está progredindo!"
            else -> "Continue praticando!"
        }

        scoreCard.addView(TextView(this).apply {
            text = grade
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(dark)
            gravity = Gravity.CENTER
            setPadding(0, 14, 0, 0)
        })

        content.addView(scoreCard)

        // Critérios
        content.addView(sectionLabel("CRITÉRIOS DE AVALIAÇÃO"))

        addCriterion(
            content,
            "💚  Empatia",
            evaluation.empathy,
            "Demonstrar interesse e consideração pelos sentimentos."
        )

        addCriterion(
            content,
            "💬  Naturalidade",
            evaluation.naturalness,
            "Manter uma conversa espontânea e agradável."
        )

        addCriterion(
            content,
            "📖  Uso da Bíblia",
            evaluation.bibleUse,
            "Utilizar pensamentos bíblicos relacionados ao assunto."
        )

        addCriterion(
            content,
            "🎯  Aplicação prática",
            evaluation.practicalApplication,
            "Mostrar como os ensinamentos podem ajudar na vida."
        )

        // Pontos positivos
        content.addView(sectionLabel("PONTOS POSITIVOS"))

        content.addView(card().apply {
            if (evaluation.strengths.isEmpty()) {
                addView(bodyText("Continue praticando para desenvolver seus pontos fortes."))
            } else {
                evaluation.strengths.forEach {
                    addView(bulletText("✓", it, green))
                }
            }
        })

        // Melhorias
        content.addView(sectionLabel("O QUE PODE MELHORAR"))

        content.addView(card().apply {
            if (evaluation.improvements.isEmpty()) {
                addView(bodyText("Muito bem! Continue desenvolvendo suas habilidades."))
            } else {
                evaluation.improvements.forEach {
                    addView(bulletText("•", it, Color.rgb(190, 130, 35)))
                }
            }
        })

        // Sugestões
        content.addView(sectionLabel("DICAS PARA A PRÓXIMA CONVERSA"))

        content.addView(card().apply {
            if (evaluation.suggestions.isEmpty()) {
                addView(bodyText("Continue colocando em prática o que aprendeu."))
            } else {
                evaluation.suggestions.forEach {
                    addView(bulletText("→", it, green))
                }
            }
        })

        // Aviso
        content.addView(TextView(this).apply {
            text = "Esta avaliação é automática e considera as palavras e a participação na conversa. Ela serve como orientação para seus treinamentos, não como uma avaliação definitiva."
            textSize = 12f
            setTextColor(gray)
            setPadding(8, 16, 8, 18)
            gravity = Gravity.CENTER
        })

        // Botão voltar
        val homeButton = TextView(this).apply {
            text = "⌂   VOLTAR AO INÍCIO"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(20, 17, 20, 17)
            background = roundedBackground(green, 30)
            isFocusable = true
            isClickable = true
            setOnClickListener {
                finishAffinity()
            }
        }

        content.addView(homeButton)

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        setContentView(root)
    }

    private fun addCriterion(
        parent: LinearLayout,
        title: String,
        score: Int,
        description: String
    ) {
        parent.addView(card().apply {

            val top = LinearLayout(this@EvaluationActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            top.addView(TextView(this@EvaluationActivity).apply {
                text = title
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(dark)
            }, LinearLayout.LayoutParams(0, -2, 1f))

            top.addView(TextView(this@EvaluationActivity).apply {
                text = "$score/25"
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(green)
            })

            addView(top)

            addView(TextView(this@EvaluationActivity).apply {
                text = description
                textSize = 13f
                setTextColor(gray)
                setPadding(0, 7, 0, 10)
            })

            val progressBackground = roundedBackground(
                Color.rgb(230, 235, 232),
                8
            )

            val progressFill = View(this@EvaluationActivity).apply {
                background = roundedBackground(green, 8)
            }

            val progressContainer = LinearLayout(this@EvaluationActivity).apply {
                background = progressBackground
                clipToOutline = true
                addView(
                    progressFill,
                    LinearLayout.LayoutParams(
                        0,
                        8
                    )
                )
            }

            progressContainer.post {
                val width = progressContainer.width
                val fillWidth = (width * score.coerceIn(0, 25) / 25f).toInt()
                val params = progressFill.layoutParams
                params.width = fillWidth
                progressFill.layoutParams = params
            }

            addView(
                progressContainer,
                LinearLayout.LayoutParams(-1, 8)
            )
        })
    }

    private fun sectionLabel(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(gray)
            setPadding(4, 20, 4, 9)
        }
    }

    private fun card(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            background = roundedBackground(Color.WHITE, 16)

            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = 10
            layoutParams = params
        }
    }

    private fun bodyText(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 14f
            setTextColor(dark)
        }
    }

    private fun bulletText(
        symbol: String,
        text: String,
        color: Int
    ): TextView {
        return TextView(this).apply {
            this.text = "$symbol  $text"
            textSize = 14f
            setTextColor(dark)
            setPadding(0, 5, 0, 7)
        }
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

    companion object {
        const val EXTRA_MESSAGES = "extra_messages"
        const val EXTRA_SENDERS = "extra_senders"
        const val EXTRA_TIMES = "extra_times"
        const val EXTRA_SITUATION_ID = "extra_situation_id"
    }
}
