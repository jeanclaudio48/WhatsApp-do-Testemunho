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

class EvaluationActivity : Activity() {

    private val green = Color.rgb(0, 128, 105)
    private val darkGreen = Color.rgb(0, 105, 88)
    private val backgroundColor = Color.rgb(245, 247, 246)
    private val dark = Color.rgb(35, 45, 40)
    private val gray = Color.rgb(105, 115, 110)

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = darkGreen
        window.navigationBarColor = backgroundColor

        val messages =
            intent.getStringArrayListExtra(EXTRA_MESSAGES) ?: arrayListOf()

        val senders =
            intent.getStringArrayListExtra(EXTRA_SENDERS) ?: arrayListOf()

        val times =
            intent.getStringArrayListExtra(EXTRA_TIMES) ?: arrayListOf()

        val situationId =
            intent.getStringExtra(EXTRA_SITUATION_ID)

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
            setPadding(dp(18), dp(15), dp(18), dp(15))
            setBackgroundColor(green)
        }

        val titleArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        titleArea.addView(TextView(this).apply {
            text = "Avaliação da conversa"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        })

        titleArea.addView(TextView(this).apply {
            text = "Veja seu desempenho e como melhorar"
            textSize = 13f
            setTextColor(Color.rgb(220, 240, 230))
            setPadding(0, dp(3), 0, 0)
        })

        header.addView(titleArea)
        root.addView(header)

        // Conteúdo com rolagem
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(18))
        }

        // Situação praticada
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
                setPadding(0, dp(5), 0, 0)
            })
        })

        // Resultado geral
        content.addView(sectionLabel("SEU RESULTADO"))

        val scoreCard = card().apply {
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }

        scoreCard.addView(TextView(this).apply {
            text = evaluation.total.toString()
            textSize = 50f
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
            setPadding(0, dp(12), 0, 0)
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
                addView(bodyText(
                    "Continue praticando para desenvolver seus pontos fortes."
                ))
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
                addView(bodyText(
                    "Muito bem! Continue desenvolvendo suas habilidades."
                ))
            } else {
                evaluation.improvements.forEach {
                    addView(bulletText(
                        "•",
                        it,
                        Color.rgb(190, 130, 35)
                    ))
                }
            }
        })

        // Sugestões
        content.addView(sectionLabel("DICAS PARA A PRÓXIMA CONVERSA"))

        content.addView(card().apply {

            if (evaluation.suggestions.isEmpty()) {
                addView(bodyText(
                    "Continue colocando em prática o que aprendeu."
                ))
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
            setPadding(dp(8), dp(14), dp(8), dp(16))
            gravity = Gravity.CENTER
        })

        // Botão voltar ao início
        val homeButton = TextView(this).apply {
            text = "⌂   VOLTAR AO INÍCIO"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(16), dp(20), dp(16))
            background = roundedBackground(green, 30)
            isFocusable = true
            isClickable = true

            setOnClickListener {
                val homeIntent = Intent(
                    this@EvaluationActivity,
                    MainActivity::class.java
                ).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                }

                startActivity(homeIntent)
                finish()
            }
        }

        content.addView(homeButton)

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

    private fun addCriterion(
        parent: LinearLayout,
        title: String,
        score: Int,
        description: String
    ) {

        val criterionCard = card()

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        top.addView(
            TextView(this).apply {
                text = title
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(dark)
            },
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        top.addView(TextView(this).apply {
            text = "$score/25"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(green)
        })

        criterionCard.addView(top)

        criterionCard.addView(TextView(this).apply {
            text = description
            textSize = 13f
            setTextColor(gray)
            setPadding(0, dp(7), 0, dp(10))
        })

        val progressContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = roundedBackground(
                Color.rgb(230, 235, 232),
                8
            )
            clipToOutline = true
        }

        val progressFill = View(this).apply {
            background = roundedBackground(green, 8)
        }

        progressContainer.addView(
            progressFill,
            LinearLayout.LayoutParams(0, dp(8))
        )

        criterionCard.addView(
            progressContainer,
            LinearLayout.LayoutParams(-1, dp(8))
        )

        progressContainer.post {
            val width = progressContainer.width
            val fillWidth = (
                width * score.coerceIn(0, 25) / 25f
            ).toInt()

            val params = progressFill.layoutParams
            params.width = fillWidth
            progressFill.layoutParams = params
        }

        parent.addView(criterionCard)
    }

    private fun sectionLabel(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(gray)
            setPadding(dp(4), dp(18), dp(4), dp(9))
        }
    }

    private fun card(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(15), dp(15), dp(15))
            background = roundedBackground(Color.WHITE, 16)

            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(10)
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
            setPadding(0, dp(5), 0, dp(7))
        }
    }

    private fun roundedBackground(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    companion object {
        const val EXTRA_MESSAGES = "extra_messages"
        const val EXTRA_SENDERS = "extra_senders"
        const val EXTRA_TIMES = "extra_times"
        const val EXTRA_SITUATION_ID = "extra_situation_id"
    }
}
