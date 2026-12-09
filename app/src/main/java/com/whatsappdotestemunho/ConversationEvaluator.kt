package com.whatsappdotestemunho

import java.text.Normalizer
import java.util.Locale

data class ConversationEvaluation(
    val empathy: Int,
    val naturalness: Int,
    val bibleUse: Int,
    val practicalApplication: Int,
    val strengths: List<String>,
    val improvements: List<String>,
    val suggestions: List<String>
) {
    val total: Int
        get() = empathy + naturalness + bibleUse + practicalApplication
}

object ConversationEvaluator {

    fun evaluate(
        messages: List<ChatMessage>,
        situation: Situation
    ): ConversationEvaluation {

        val playerMessages = messages.filter {
            it.sender == MessageSender.PLAYER
        }

        val characterMessages = messages.filter {
            it.sender == MessageSender.CHARACTER
        }

        val conversation = normalize(
            playerMessages.joinToString(" ") { it.text }
        )

        val empathyWords = listOf(
            "entendo", "compreendo", "sinto muito",
            "imagino", "lamento", "deve ser dificil",
            "obrigado por compartilhar", "como voce se sente",
            "estou aqui", "posso imaginar"
        )

        val bibleWords = listOf(
            "biblia", "texto biblico", "versiculo",
            "escritura", "joao", "salmo", "isaias",
            "mateus", "romanos", "apostolos", "deus"
        )

        val applicationWords = listOf(
            "podemos", "voce pode", "podemos fazer",
            "no dia a dia", "na pratica", "isso ajuda",
            "aplicar", "conselho", "aprender",
            "como podemos", "tente"
        )

        val empathyCount = countMatches(conversation, empathyWords)
        val bibleCount = countMatches(conversation, bibleWords)
        val applicationCount = countMatches(conversation, applicationWords)

        val messageCount = playerMessages.size
        val averageLength = if (messageCount > 0) {
            playerMessages.map { it.text.length }.average()
        } else {
            0.0
        }

        val empathyScore = score(
            when {
                empathyCount >= 3 -> 25
                empathyCount == 2 -> 21
                empathyCount == 1 -> 16
                else -> 7
            }
        )

        val naturalnessScore = score(
            when {
                messageCount >= 4 && averageLength in 25.0..350.0 -> 25
                messageCount >= 3 -> 21
                messageCount >= 2 -> 17
                messageCount == 1 -> 12
                else -> 5
            }
        )

        val bibleScore = score(
            when {
                bibleCount >= 4 -> 25
                bibleCount >= 2 -> 21
                bibleCount == 1 -> 16
                else -> 5
            }
        )

        val applicationScore = score(
            when {
                applicationCount >= 3 -> 25
                applicationCount == 2 -> 21
                applicationCount == 1 -> 16
                else -> 6
            }
        )

        val strengths = mutableListOf<String>()
        val improvements = mutableListOf<String>()
        val suggestions = mutableListOf<String>()

        if (empathyScore >= 16) {
            strengths.add("Você demonstrou consideração pelos sentimentos da pessoa.")
        } else {
            improvements.add("Procure demonstrar mais empatia antes de apresentar uma explicação.")
            suggestions.add("Comece ouvindo e reconhecendo os sentimentos da pessoa.")
        }

        if (naturalnessScore >= 17) {
            strengths.add("Você manteve uma conversa com boa participação.")
        } else {
            improvements.add("Procure desenvolver melhor suas respostas e manter o diálogo.")
            suggestions.add("Faça perguntas naturais e evite transformar a conversa em um discurso.")
        }

        if (bibleScore >= 16) {
            strengths.add("Você incluiu referências bíblicas na conversa.")
        } else {
            improvements.add("Procure utilizar um pensamento bíblico relacionado ao assunto.")
            suggestions.add("Escolha um texto bíblico adequado e explique seu significado.")
        }

        if (applicationScore >= 16) {
            strengths.add("Você procurou mostrar como o assunto pode ajudar na prática.")
        } else {
            improvements.add("Procure relacionar o ensinamento à realidade da pessoa.")
            suggestions.add("Explique como aquele conselho pode fazer diferença no dia a dia.")
        }

        if (playerMessages.isEmpty()) {
            improvements.add("Nenhuma mensagem foi enviada.")
        }

        if (characterMessages.size <= 1) {
            improvements.add("A conversa ainda teve pouca interação.")
            suggestions.add("Procure fazer perguntas e desenvolver o assunto com calma.")
        }

        return ConversationEvaluation(
            empathy = empathyScore,
            naturalness = naturalnessScore,
            bibleUse = bibleScore,
            practicalApplication = applicationScore,
            strengths = strengths,
            improvements = improvements,
            suggestions = suggestions
        )
    }

    private fun countMatches(
        text: String,
        words: List<String>
    ): Int {
        return words.count { text.contains(normalize(it)) }
    }

    private fun score(value: Int): Int {
        return value.coerceIn(0, 25)
    }

    private fun normalize(text: String): String {
        return Normalizer.normalize(
            text.lowercase(Locale.ROOT),
            Normalizer.Form.NFD
        ).replace(Regex("\\p{Mn}+"), "")
    }
}
