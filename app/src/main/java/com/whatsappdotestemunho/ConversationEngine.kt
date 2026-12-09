package com.whatsappdotestemunho

import java.text.Normalizer
import java.util.Locale

object ConversationEngine {

    private data class ResponseRule(
        val id: String,
        val keywords: List<String>,
        val responses: List<String>
    )

    private data class ConversationMemory(
        val recentPlayerMessages: MutableList<String> = mutableListOf(),
        val recentCharacterResponses: MutableList<String> = mutableListOf(),
        val discussedTopics: MutableSet<String> = mutableSetOf(),
        var lastIntent: String = "",
        var messageCount: Int = 0
    )

    private val memories =
        mutableMapOf<String, ConversationMemory>()

    private val recentResponses =
        mutableMapOf<String, MutableList<String>>()

    private fun sessionKey(
        character: Character,
        situation: Situation
    ) = "${character.id}-${situation.id}"

    // Deve ser chamado quando uma nova conversa começa.
    fun startConversation(
        character: Character,
        situation: Situation
    ) {
        memories[sessionKey(character, situation)] =
            ConversationMemory()
    }

    private val empathyRules = listOf(
        ResponseRule(
            "empathy",
            listOf(
                "sinto muito", "imagino como", "deve ser dificil",
                "entendo", "compreendo", "lamento", "que pena",
                "deve ser complicado", "consigo imaginar"
            ),
            listOf(
                "Obrigado por me ouvir. É bom conversar com alguém que demonstra compreensão.",
                "Agradeço por entender como estou me sentindo. Isso significa muito para mim.",
                "É muito bom encontrar alguém disposto a escutar sem julgar.",
                "Você parece realmente se importar. Obrigado por conversar comigo.",
                "Às vezes, tudo que a gente precisa é de alguém que nos escute."
            )
        ),
        ResponseRule(
            "comfort",
            listOf(
                "deus se importa", "deus nos ama",
                "deus me ama", "amor de deus"
            ),
            listOf(
                "É reconfortante pensar que Deus se importa com cada um de nós. Como posso ter essa certeza?",
                "Eu gostaria muito de sentir essa confiança. Como posso desenvolvê-la?",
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
                "escritura", "palavra de deus",
                "na biblia", "conselho biblico"
            ),
            listOf(
                "Gosto de conhecer o que a Bíblia diz. Você pode me explicar melhor?",
                "Interessante! Nunca tinha pensado nesse assunto dessa maneira.",
                "E como esse conselho bíblico pode ser aplicado na vida?",
                "Você poderia me mostrar esse texto e explicar o significado?",
                "É interessante ver como a Bíblia aborda assuntos tão importantes."
            )
        )
    )

    private val hopeRules = listOf(
        ResponseRule(
            "hope",
            listOf(
                "esperanca", "ressurreicao", "paraiso",
                "novo mundo", "futuro melhor", "vida eterna",
                "terra paradisiaca"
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
                "nao sei", "mas e se", "discordo",
                "nao entendo", "tenho dificuldade",
                "nao faz sentido"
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
                "gostaria de conhecer", "o que acha",
                "posso ler", "posso fazer uma pergunta",
                "gostaria de mostrar"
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

    private val topicKeywords = mapOf(
        "sofrimento" to listOf(
            "sofrimento", "triste", "problema", "dificuldade",
            "ansiedade", "preocupacao", "dor"
        ),
        "deus" to listOf(
            "deus", "criador", "amor de deus", "oracao"
        ),
        "biblia" to listOf(
            "biblia", "versiculo", "escritura", "texto biblico"
        ),
        "esperanca" to listOf(
            "esperanca", "futuro", "paraiso", "ressurreicao",
            "vida eterna", "novo mundo"
        ),
        "familia" to listOf(
            "familia", "casamento", "filhos", "pais"
        ),
        "morte" to listOf(
            "morte", "morreu", "falecimento", "luto",
            "perdi alguem"
        ),
        "religiao" to listOf(
            "religiao", "igreja", "religioes", "fe"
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

        val key = sessionKey(character, situation)

        val memory = memories.getOrPut(key) {
            ConversationMemory()
        }

        memory.messageCount++

        val previousMessages = memory.recentPlayerMessages.toList()

        memory.recentPlayerMessages.add(message)

        while (memory.recentPlayerMessages.size > 8) {
            memory.recentPlayerMessages.removeAt(0)
        }

        // Identifica os assuntos mencionados.
        topicKeywords.forEach { (topic, keywords) ->
            if (keywords.any { message.contains(normalize(it)) }) {
                memory.discussedTopics.add(topic)
            }
        }

        // Identifica referências bíblicas.
        val hasBibleReference = Regex(
            """\b\d?\s*(genesis|exodo|levitico|numeros|deuteronomio|josue|juizes|rute|samuel|reis|cronicas|esdras|neemias|ester|jo|salmos?|proverbios|eclesiastes|cantico|isaias|jeremias|lamentacoes|ezequiel|daniel|oseias|joel|amos|obadias|jonas|miqueias|naum|habacuque|sofonias|ageu|zacarias|malaquias|mateus|marcos|lucas|joao|atos|romanos|corintios|galatas|efesios|filipenses|colossenses|tessalonicenses|timoteo|tito|filemom|hebreus|tiago|pedro|judas|apocalipse)\s+\d+\s*:\s*\d+""",
            RegexOption.IGNORE_CASE
        ).containsMatchIn(message)

        if (hasBibleReference) {
            memory.lastIntent = "bible_reference"
            return rememberResponse(
                key,
                memory,
                chooseResponse(character.id, "bible_reference", listOf(
                    "Gostaria de entender melhor esse texto. O que ele quer dizer?",
                    "Esse texto parece interessante. Como ele se relaciona com o que estamos conversando?",
                    "Nunca tinha observado esse ensinamento. Pode explicar um pouco mais?",
                    "E o que esse trecho nos ensina sobre Deus?"
                ))
            )
        }

        // Se o usuário repetir a mesma ideia, o personagem demonstra atenção.
        val repeatedIdea = previousMessages.any {
            similarity(it, message) >= 0.75
        }

        if (repeatedIdea) {
            memory.lastIntent = "repetition"

            return rememberResponse(
                key,
                memory,
                chooseResponse(character.id, "repetition", listOf(
                    "Acho que você já comentou algo parecido. Pode me explicar esse ponto de outra maneira?",
                    "Entendi melhor agora. Existe mais algum detalhe importante sobre isso?",
                    "Você está voltando a esse assunto. Acho que ele merece mesmo atenção.",
                    "Estou tentando compreender melhor essa ideia. Pode dar um exemplo?"
                ))
            )
        }

        // Escolhe a regra mais específica, em vez de depender
        // apenas da ordem das listas.
        val allRules = (
            empathyRules +
            doubtRules +
            bibleRules +
            hopeRules +
            questionRules
        )

        val matchingRule = allRules
            .map { rule ->
                val score = rule.keywords.count {
                    message.contains(normalize(it))
                }

                rule to score
            }
            .filter { it.second > 0 }
            .maxByOrNull { it.second }
            ?.first

        if (matchingRule != null) {
            memory.lastIntent = matchingRule.id

            return rememberResponse(
                key,
                memory,
                chooseResponse(
                    character.id,
                    matchingRule.id,
                    matchingRule.responses
                )
            )
        }

        val response = generateContextualResponse(
            character,
            situation,
            memory
        )

        memory.lastIntent = "context"

        return rememberResponse(key, memory, response)
    }

    private fun generateContextualResponse(
        character: Character,
        situation: Situation,
        memory: ConversationMemory
    ): String {

        val responses = when (situation.category) {

            "Sentimentos e dificuldades" -> listOf(
                "Entendo... Mas como esse conselho poderia me ajudar no dia a dia?",
                "Gostaria de encontrar uma maneira de lidar melhor com tudo isso.",
                "Você acha que a Bíblia pode realmente ajudar alguém que está passando por isso?",
                "É bom conversar sobre esse assunto. O que mais você poderia me dizer?",
                "Nunca tinha pensado em procurar orientação para lidar com essa situação."
            )

            "Bíblia e fé" -> listOf(
                "Interessante. Você poderia dar um exemplo para eu entender melhor?",
                "Nunca tinha pensado nisso dessa forma. Onde posso aprender mais?",
                "E como você explicaria isso para alguém que pensa diferente?",
                "Gostaria de entender melhor de onde vem essa explicação.",
                "Você poderia me mostrar como chegou a essa conclusão?"
            )

            "Esperança e futuro" -> listOf(
                "Seria muito bom se isso realmente acontecesse.",
                "Essa ideia me dá esperança. Como podemos ter certeza disso?",
                "É difícil imaginar um futuro assim, mas seria maravilhoso.",
                "O que a Bíblia diz sobre quando essas coisas vão acontecer?",
                "Gostaria de entender melhor como esse futuro seria."
            )

            else -> listOf(
                "Entendi. Pode me contar um pouco mais?",
                "Nunca tinha pensado nisso dessa maneira.",
                "E como você explicaria isso de um jeito simples?",
                "Interessante. Gostaria de saber mais sobre esse assunto.",
                "Você poderia dar um exemplo para facilitar meu entendimento?"
            )
        }

        val personalized = personalizeResponses(
            character,
            responses
        )

        return chooseResponse(
            character.id,
            "context-${situation.id}",
            personalized
        )
    }

    private fun personalizeResponses(
        character: Character,
        responses: List<String>
    ): List<String> {

        val personality = normalize(character.personality)

        return when {
            personality.contains("sensivel") ||
            personality.contains("emocional") -> responses + listOf(
                "É um assunto que mexe comigo. Gostaria de conversar mais sobre isso.",
                "Obrigado por falar comigo com tanta consideração."
            )

            personality.contains("curioso") ||
            personality.contains("questionador") -> responses + listOf(
                "Tenho outra pergunta sobre isso. Como você explicaria esse detalhe?",
                "E existe alguma evidência que ajude a entender melhor esse assunto?"
            )

            personality.contains("ansioso") -> responses + listOf(
                "Confesso que ainda fico preocupado com isso. O que poderia me tranquilizar?",
                "Gostaria muito de encontrar uma resposta que me desse segurança."
            )

            personality.contains("pratico") ||
            personality.contains("direto") -> responses + listOf(
                "Entendi. Mas como isso funcionaria na prática?",
                "Pode me dar um exemplo de como aplicar isso?"
            )

            else -> responses
        }
    }

    private fun chooseResponse(
        characterId: String,
        ruleId: String,
        responses: List<String>
    ): String {

        val key = "$characterId-$ruleId"

        val recent = recentResponses.getOrPut(key) {
            mutableListOf()
        }

        val available = responses.filter {
            it !in recent
        }

        val selected = (available.ifEmpty {
            responses
        }).random()

        recent.add(selected)

        while (recent.size > 3) {
            recent.removeAt(0)
        }

        return selected
    }

    private fun rememberResponse(
        key: String,
        memory: ConversationMemory,
        response: String
    ): String {

        memory.recentCharacterResponses.add(response)

        while (memory.recentCharacterResponses.size > 6) {
            memory.recentCharacterResponses.removeAt(0)
        }

        return response
    }

    private fun similarity(
        first: String,
        second: String
    ): Double {

        val wordsA = first.split(Regex("\\s+"))
            .filter { it.length > 3 }
            .toSet()

        val wordsB = second.split(Regex("\\s+"))
            .filter { it.length > 3 }
            .toSet()

        if (wordsA.isEmpty() || wordsB.isEmpty()) {
            return 0.0
        }

        val intersection = wordsA.intersect(wordsB).size
        val union = wordsA.union(wordsB).size

        return intersection.toDouble() / union.toDouble()
    }

    private fun normalize(text: String): String {
        return Normalizer.normalize(
            text.lowercase(Locale.ROOT),
            Normalizer.Form.NFD
        ).replace(Regex("\\p{Mn}+"), "")
    }
}
