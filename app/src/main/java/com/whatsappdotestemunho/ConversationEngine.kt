package com.whatsappdotestemunho

import java.text.Normalizer
import java.util.Locale

object ConversationEngine {

    private data class ResponseRule(
        val keywords: List<String>,
        val responses: List<String>
    )

    private val empathyRules = listOf(
        ResponseRule(
            keywords = listOf(
                "sinto muito", "imagino como", "deve ser dificil",
                "entendo", "compreendo", "lamento"
            ),
            responses = listOf(
                "Obrigado por me ouvir. É bom poder conversar com alguém que demonstra compreensão.",
                "Agradeço por entender como estou me sentindo. Isso significa muito para mim."
            )
        )
    )

    private val bibleRules = listOf(
        ResponseRule(
            keywords = listOf(
                "biblia", "texto biblico", "versiculo",
                "escritura", "palavra de deus"
            ),
            responses = listOf(
                "Gosto de conhecer o que a Bíblia diz. Você pode me explicar melhor?",
                "Interessante! Nunca tinha pensado nesse assunto dessa maneira."
            )
        )
    )

    private val hopeRules = listOf(
        ResponseRule(
            keywords = listOf(
                "esperanca", "ressurreicao", "paraiso",
                "novo mundo", "futuro melhor"
            ),
            responses = listOf(
                "Essa esperança é muito bonita. Como podemos ter certeza de que ela vai se cumprir?",
                "Eu gostaria muito que isso fosse possível. Onde posso aprender mais?"
            )
        )
    )

    private val questionRules = listOf(
        ResponseRule(
            keywords = listOf(
                "quer saber", "posso mostrar", "posso explicar",
                "gostaria de conhecer", "o que acha"
            ),
            responses = listOf(
                "Sim, gostaria de saber mais.",
                "Pode me explicar. Estou ouvindo."
            )
        )
    )

    private val doubtRules = listOf(
        ResponseRule(
            keywords = listOf(
                "nao acredito", "nao concordo", "tenho duvida",
                "nao sei", "mas e se", "discordo"
            ),
            responses = listOf(
                "Entendo o que você está dizendo, mas ainda tenho algumas dúvidas.",
                "É um assunto interessante. Confesso que não tenho certeza do que pensar."
            )
        )
    )

    fun generateResponse(
        character: Character,
        situation: Situation,
        playerMessage: String,
        messageCount: Int
    ): String {

        val message = normalize(playerMessage)

        if (message.isBlank()) {
            return "Desculpe, não consegui entender. Você pode explicar melhor?"
        }

        if (message.length < 8) {
            return "Pode me explicar um pouco mais? Quero entender melhor o que você está dizendo."
        }

        val rules = listOf(
            empathyRules,
            doubtRules,
            bibleRules,
            hopeRules,
            questionRules
        )

        for (group in rules) {
            for (rule in group) {
                if (rule.keywords.any { message.contains(normalize(it)) }) {
                    return selectResponse(rule, messageCount)
                }
            }
        }

        return when (character.id) {

            "mariana" ->
                "Entendo... Mas como esse conselho poderia me ajudar com o que estou passando?"

            "roberto" ->
                "Interessante. Você consegue me dar um exemplo prático disso?"

            "ana" ->
                "É difícil falar sobre esse assunto, mas gostaria de entender melhor."

            "paulo" ->
                "Entendi seu ponto de vista. Mas onde você encontrou essa explicação na Bíblia?"

            "lucas" ->
                "Seria muito bom se isso acontecesse. O que faz você ter essa esperança?"

            else ->
                "Estou acompanhando o que você está dizendo. Pode me contar mais?"
        }
    }

    private fun selectResponse(
        rule: ResponseRule,
        messageCount: Int
    ): String {
        val index = messageCount % rule.responses.size
        return rule.responses[index]
    }

    private fun normalize(text: String): String {
        return Normalizer.normalize(
            text.lowercase(Locale.ROOT),
            Normalizer.Form.NFD
        ).replace(Regex("\\p{Mn}+"), "")
    }
}
