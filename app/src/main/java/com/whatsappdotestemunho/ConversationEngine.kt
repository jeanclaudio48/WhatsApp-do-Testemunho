package com.whatsappdotestemunho

import java.text.Normalizer
import java.util.Locale

object ConversationEngine {

    private data class ResponseRule(
        val id: String,
        val keywords: List<String>,
        val responses: List<String>
    )

    // Guarda as respostas recentes para evitar repetições.
    private val recentResponses =
        mutableMapOf<String, MutableList<String>>()

    private val empathyRules = listOf(
        ResponseRule(
            "empathy",
            listOf(
                "sinto muito", "imagino como", "deve ser dificil",
                "entendo", "compreendo", "lamento", "que pena"
            ),
            listOf(
                "Obrigado por me ouvir. É bom poder conversar com alguém que demonstra compreensão.",
                "Agradeço por entender como estou me sentindo. Isso significa muito para mim.",
                "É muito bom encontrar alguém disposto a escutar sem julgar.",
                "Você parece realmente se importar. Obrigado por conversar comigo.",
                "Às vezes, tudo que a gente precisa é de alguém que nos escute."
            )
        ),
        ResponseRule(
            "comfort",
            listOf("deus se importa", "deus nos ama", "deus me ama"),
            listOf(
                "É reconfortante pensar que Deus se importa com cada um de nós.",
                "Eu gostaria muito de sentir essa certeza. Como posso ter essa confiança?",
                "Nunca tinha pensado que Deus pudesse se importar tanto com as pessoas.",
                "Isso me dá um pouco de esperança. Você pode me mostrar onde a Bíblia fala sobre isso?"
            )
        )
    )

    private val bibleRules = listOf(
        ResponseRule(
            "bible",
            listOf(
                "biblia", "texto biblico", "versiculo",
                "escritura", "palavra de deus", "na biblia"
            ),
            listOf(
                "Gosto de conhecer o que a Bíblia diz. Você pode me explicar melhor?",
                "Interessante! Nunca tinha pensado nesse assunto dessa maneira.",
                "E como esse conselho bíblico pode ser aplicado na vida?",
                "Você poderia me mostrar esse texto e explicar o significado?",
                "É interessante ver como a Bíblia aborda assuntos tão importantes."
            )
        ),
        ResponseRule(
            "bible_reference",
            listOf("joao", "salmo", "isaias", "mateus", "romanos", "apocalipse"),
            listOf(
                "Gostaria de entender melhor esse texto. O que ele quer dizer?",
                "Esse texto parece interessante. Como ele se relaciona com o que estamos conversando?",
                "Nunca tinha observado esse ensinamento. Pode explicar um pouco mais?",
                "E o que esse trecho nos ensina sobre Deus?"
            )
        )
    )

    private val hopeRules = listOf(
        ResponseRule(
            "hope",
            listOf(
                "esperanca", "ressurreicao", "paraiso",
                "novo mundo", "futuro melhor", "vida eterna"
            ),
            listOf(
                "Essa esperança é muito bonita. Como podemos ter certeza de que ela vai se cumprir?",
                "Eu gostaria muito que isso fosse possível. Onde posso aprender mais?",
                "Pensar num futuro assim realmente traz alívio.",
                "Nunca tinha ouvido uma explicação tão esperançosa sobre o futuro.",
                "Isso me faz pensar que talvez exista uma solução para tantos problemas."
            )
        )
    )

    private val doubtRules = listOf(
        ResponseRule(
            "doubt",
            listOf(
                "nao acredito", "nao concordo", "tenho duvida",
                "nao sei", "mas e se", "discordo", "nao entendo"
            ),
            listOf(
                "Entendo o que você está dizendo, mas ainda tenho algumas dúvidas.",
                "É um assunto interessante. Confesso que não tenho certeza do que pensar.",
                "Nunca tinha considerado esse ponto de vista. Pode explicar melhor?",
                "Tenho dificuldade para entender isso. Como você chegou a essa conclusão?",
                "Acho que preciso pensar um pouco mais sobre esse assunto."
            )
        )
    )

    private val questionRules = listOf(
        ResponseRule(
            "question",
            listOf(
                "quer saber", "posso mostrar", "posso explicar",
                "gostaria de conhecer", "o que acha", "posso ler"
            ),
            listOf(
                "Sim, gostaria de saber mais.",
                "Pode me explicar. Estou ouvindo.",
                "Claro! Gosto de aprender coisas novas.",
                "Pode mostrar. Fiquei curioso para entender melhor.",
                "Sim, vamos conversar sobre isso."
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

        val allRules = listOf(
            empathyRules,
            doubtRules,
            bibleRules,
            hopeRules,
            questionRules
        ).flatten()

        // Reconhece referências bíblicas como João 3:16.
        val hasBibleReference = Regex(
            """\b\d?\s*(genesis|exodo|salmos?|proverbios|isaias|mateus|marcos|lucas|joao|atos|romanos|corintios|gálatas|efesios|filipenses|colossenses|tessalonicenses|timoteo|hebreus|tiago|pedro|apocalipse)\s+\d+\s*:\s*\d+""",
            RegexOption.IGNORE_CASE
        ).containsMatchIn(message)

        if (hasBibleReference) {
            return chooseResponse(
                character.id,
                bibleRules.last()
            )
        }

        for (rule in allRules) {
            if (rule.keywords.any { message.contains(normalize(it)) }) {
                return chooseResponse(character.id, rule)
            }
        }

        return generateContextualResponse(character, situation)
    }

    private fun chooseResponse(
        characterId: String,
        rule: ResponseRule
    ): String {

        val key = "$characterId-${rule.id}"

        val recent = recentResponses.getOrPut(key) {
            mutableListOf()
        }

        val available = rule.responses.filter {
            it !in recent
        }

        val selected = (available.ifEmpty {
            rule.responses
        }).random()

        recent.add(selected)

        // Guarda somente as últimas três respostas dessa categoria.
        while (recent.size > 3) {
            recent.removeAt(0)
        }

        return selected
    }

    private fun generateContextualResponse(
        character: Character,
        situation: Situation
    ): String {

        val responses = when (situation.category) {

            "Sentimentos e dificuldades" -> listOf(
                "Entendo... Mas como esse conselho poderia me ajudar no dia a dia?",
                "Gostaria de encontrar uma maneira de lidar melhor com tudo isso.",
                "Você acha que a Bíblia pode realmente ajudar alguém que está passando por isso?",
                "É bom conversar sobre esse assunto. O que mais você poderia me dizer?"
            )

            "Bíblia e fé" -> listOf(
                "Interessante. Você poderia dar um exemplo para eu entender melhor?",
                "Nunca tinha pensado nisso dessa forma. Onde posso aprender mais?",
                "E como você explicaria isso para alguém que pensa diferente?",
                "Gostaria de entender melhor de onde vem essa explicação."
            )

            "Esperança e futuro" -> listOf(
                "Seria muito bom se isso realmente acontecesse.",
                "Essa ideia me dá esperança. Como podemos ter certeza disso?",
                "É difícil imaginar um futuro assim, mas seria maravilhoso.",
                "O que a Bíblia diz sobre quando essas coisas vão acontecer?"
            )

            else -> listOf(
                "Entendi. Pode me contar um pouco mais?",
                "Nunca tinha pensado nisso dessa maneira.",
                "E como você explicaria isso de um jeito simples?",
                "Interessante. Gostaria de saber mais sobre esse assunto."
            )
        }

        val key = "${character.id}-context-${situation.id}"
        val recent = recentResponses.getOrPut(key) {
            mutableListOf()
        }

        val available = responses.filter { it !in recent }

        val selected = (available.ifEmpty {
            responses
        }).random()

        recent.add(selected)

        while (recent.size > 3) {
            recent.removeAt(0)
        }

        return selected
    }

    private fun normalize(text: String): String {
        return Normalizer.normalize(
            text.lowercase(Locale.ROOT),
            Normalizer.Form.NFD
        ).replace(Regex("\\p{Mn}+"), "")
    }
}
