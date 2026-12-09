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
        val residentMessages = messages.filter {
            it.sender == MessageSender.CHARACTER
        }

        val conversation = normalize(
            playerMessages.joinToString(" ") { it.text }
        )
        val individualMessages = playerMessages.map { normalize(it.text) }

        val empathySignals = listOf(
            "entendo", "compreendo", "sinto muito", "imagino",
            "lamento", "deve ser dificil", "obrigado por compartilhar",
            "como voce se sente", "posso imaginar", "deve ser complicado",
            "consigo entender", "agradeco por me contar"
        )
        val empathyCount = empathySignals.count { conversation.contains(it) }

        val bibleReferencePattern = Regex(
            """\b(?:[1-3]\s*)?(?:genesis|exodo|levitico|numeros|deuteronomio|josue|juizes|rute|samuel|reis|cronicas|esdras|neemias|ester|jo|salmos?|proverbios|eclesiastes|isaias|jeremias|ezequiel|daniel|oseias|mateus|marcos|lucas|joao|atos|romanos|corintios|galatas|efesios|filipenses|colossenses|tessalonicenses|timoteo|tito|filemom|hebreus|tiago|pedro|judas|apocalipse)\s+\d{1,3}(?::\s*\d{1,3})?"""
        )
        val hasBibleReference = bibleReferencePattern.containsMatchIn(conversation)
        val hasBibleExplanation = containsAny(
            conversation,
            "esse texto mostra", "esse versiculo mostra", "o texto ensina",
            "essa passagem mostra", "isso significa", "podemos aprender",
            "a ideia principal", "o que esse texto quer dizer",
            "esse conselho nos ajuda"
        )
        val explicitlyDiscussedBible = containsAny(
            conversation,
            "a biblia diz", "a biblia ensina", "texto biblico",
            "versiculo", "passagem biblica", "vamos ler na biblia",
            "vamos abrir a biblia"
        )

        val applicationSignals = listOf(
            "na pratica", "no dia a dia", "podemos aplicar",
            "isso pode ajudar", "voce pode", "uma maneira de",
            "por exemplo", "na sua situacao", "na sua vida",
            "colocar em pratica", "isso nos ajuda", "pode ser util"
        )
        val applicationCount = applicationSignals.count { conversation.contains(it) }

        val messageCount = playerMessages.size
        val averageLength = if (messageCount > 0) {
            playerMessages.map { it.text.trim().length }.average()
        } else {
            0.0
        }
        val questionCount = individualMessages.count {
            it.contains("?") || it.startsWith("como ") || it.startsWith("voce ")
        }

        val empathyScore = when {
            empathyCount >= 3 -> 25
            empathyCount == 2 -> 21
            empathyCount == 1 -> 16
            else -> 8
        }

        val naturalnessScore = when {
            messageCount >= 4 && averageLength in 20.0..420.0 && questionCount >= 1 -> 25
            messageCount >= 4 && averageLength in 20.0..420.0 -> 22
            messageCount >= 3 -> 19
            messageCount == 2 -> 15
            messageCount == 1 -> 10
            else -> 5
        }

        val bibleScore = when {
            hasBibleReference && hasBibleExplanation -> 25
            hasBibleReference || explicitlyDiscussedBible -> 20
            containsAny(conversation, "biblia", "escrituras", "palavra de deus") -> 14
            else -> 5
        }

        val applicationScore = when {
            applicationCount >= 3 -> 25
            applicationCount == 2 -> 21
            applicationCount == 1 -> 16
            else -> 7
        }

        val strengths = mutableListOf<String>()
        val improvements = mutableListOf<String>()
        val suggestions = mutableListOf<String>()

        if (empathyScore >= 16) {
            strengths.add("Você demonstrou consideração pelos sentimentos e pela situação da pessoa.")
        } else {
            improvements.add("Procure reconhecer os sentimentos da pessoa antes de apresentar uma explicação.")
            suggestions.add("Escute com atenção e mostre que compreendeu o que a pessoa está passando.")
        }

        if (naturalnessScore >= 19) {
            strengths.add("Você manteve uma conversa participativa e natural.")
        } else {
            improvements.add("A conversa poderia ter sido mais desenvolvida e espontânea.")
            suggestions.add("Faça perguntas relacionadas ao que a pessoa acabou de dizer e evite transformar a conversa em um discurso.")
        }

        if (bibleScore >= 20) {
            strengths.add(
                if (hasBibleExplanation) {
                    "Você apresentou um pensamento bíblico e ajudou a explicar seu significado."
                } else {
                    "Você introduziu um texto ou pensamento bíblico relacionado à conversa."
                }
            )
        } else {
            improvements.add("O pensamento bíblico poderia ter sido apresentado ou explicado com mais clareza.")
            suggestions.add("Escolha um texto relacionado à dúvida da pessoa, leia-o e destaque uma ideia simples.")
        }

        if (applicationScore >= 16) {
            strengths.add("Você relacionou o assunto com situações práticas da vida.")
        } else {
            improvements.add("Faltou mostrar com mais clareza como o assunto pode ajudar na vida da pessoa.")
            suggestions.add("Explique de maneira simples como o princípio bíblico pode ser útil no dia a dia daquela pessoa.")
        }

        if (playerMessages.isEmpty()) {
            improvements.add("Nenhuma mensagem foi enviada.")
        }
        if (residentMessages.size <= 1) {
            improvements.add("A conversa teve pouca troca de mensagens para avaliar a continuidade.")
            suggestions.add("Procure desenvolver o diálogo com calma, respeitando o interesse e o ritmo da pessoa.")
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

    private fun containsAny(text: String, vararg phrases: String): Boolean {
        return phrases.any { text.contains(normalize(it)) }
    }

    private fun normalize(text: String): String {
        return Normalizer.normalize(
            text.lowercase(Locale.ROOT),
            Normalizer.Form.NFD
        ).replace(Regex("\\p{Mn}+"), "")
    }
}
