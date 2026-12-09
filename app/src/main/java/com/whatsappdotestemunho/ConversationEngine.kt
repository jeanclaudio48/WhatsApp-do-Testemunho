package com.whatsappdotestemunho

import java.text.Normalizer
import java.util.Locale

object ConversationEngine {

    data class CharacterReaction(
        val emotion: String,
        val emoji: String,
        val expression: String
    )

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

    private val memories = mutableMapOf<String, ConversationMemory>()

    private val recentResponses =
        mutableMapOf<String, MutableList<String>>()

    private val currentReactions =
        mutableMapOf<String, CharacterReaction>()

    private fun sessionKey(
        character: Character,
        situation: Situation
    ) = "${character.id}-${situation.id}"

    fun startConversation(
        character: Character,
        situation: Situation
    ) {
        val key = sessionKey(character, situation)

        memories[key] = ConversationMemory()

        currentReactions[key] = CharacterReaction(
            emotion = "neutral",
            emoji = "😐",
            expression = "Está ouvindo você"
        )
    }

    fun getCurrentReaction(
        character: Character,
        situation: Situation
    ): CharacterReaction {
        return currentReactions[sessionKey(character, situation)]
            ?: CharacterReaction(
                emotion = "neutral",
                emoji = "😐",
                expression = "Está ouvindo você"
            )
    }

    private fun updateReaction(
        character: Character,
        situation: Situation,
        message: String
    ) {
        val text = normalize(message)

        val reaction = when {
            listOf(
                "obrigado", "obrigada", "agradeco",
                "fico feliz", "que bom", "com carinho",
                "me ajudou", "agradecer"
            ).any { text.contains(it) } ->
                CharacterReaction(
                    "gratidao",
                    "❤️",
                    "Está se sentindo acolhido"
                )

            listOf(
                "triste", "sofrimento", "dor", "morreu",
                "morte", "luto", "saudade", "perdi alguem"
            ).any { text.contains(it) } ->
                CharacterReaction(
                    "tristeza",
                    "😢",
                    "Está emocionado com o assunto"
                )

            listOf(
                "preocupado", "ansiedade", "medo",
                "violencia", "problema", "dificuldade",
                "inseguranca"
            ).any { text.contains(it) } ->
                CharacterReaction(
                    "preocupacao",
                    "😟",
                    "Está preocupado"
                )

            listOf(
                "nao acredito", "nao concordo",
                "tenho duvida", "nao entendo",
                "nao faz sentido", "discordo"
            ).any { text.contains(it) } ->
                CharacterReaction(
                    "duvida",
                    "🤔",
                    "Está refletindo sobre o assunto"
                )

            listOf(
                "interessante", "como assim", "por que",
                "como funciona", "gostaria de saber",
                "me explique", "quero entender"
            ).any { text.contains(it) } ->
                CharacterReaction(
                    "curiosidade",
                    "🧐",
                    "Está curioso"
                )

            listOf(
                "incrivel", "maravilhoso", "excelente",
                "muito bom", "que legal", "esperanca",
                "futuro melhor"
            ).any { text.contains(it) } ->
                CharacterReaction(
                    "alegria",
                    "😊",
                    "Está demonstrando alegria"
                )

            else ->
                CharacterReaction(
                    "atencao",
                    "🙂",
                    "Está prestando atenção"
                )
        }

        currentReactions[sessionKey(character, situation)] = reaction
    }

    private val empathyRules: List<ResponseRule> = listOf(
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

    private val bibleRules: List<ResponseRule> = listOf(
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

    private val hopeRules: List<ResponseRule> = listOf(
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

    private val doubtRules: List<ResponseRule> = listOf(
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

    private val questionRules: List<ResponseRule> = listOf(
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

        val message = normalize(playerMessage).trim()
        val key = sessionKey(character, situation)

        val memory = memories.getOrPut(key) {
            ConversationMemory()
        }

        if (message.isBlank()) {
            return rememberResponse(
                key,
                memory,
                "Não entendi muito bem. Pode me explicar de outra maneira?"
            )
        }

        updateReaction(character, situation, playerMessage)

        val previousMessages = memory.recentPlayerMessages.toList()
        val previousTopic = previousMessages.lastOrNull()
            ?.let { identifyTopic(it) }
            .orEmpty()

        memory.messageCount++

        memory.recentPlayerMessages.add(message)
        while (memory.recentPlayerMessages.size > 8) {
            memory.recentPlayerMessages.removeAt(0)
        }

        topicKeywords.forEach { (topic, keywords) ->
            if (keywords.any { message.contains(normalize(it)) }) {
                memory.discussedTopics.add(topic)
            }
        }

        val currentTopic = identifyTopic(message)

        // Primeiro identifica objeções para não confundi-las com respostas curtas.
        val isObjection = containsAny(
            message,
            listOf(
                "nao concordo",
                "nao acredito",
                "isso nao faz sentido",
                "tenho minhas duvidas",
                "nao vejo como",
                "nao consigo acreditar",
                "ja ouvi diferente",
                "minha religiao",
                "discordo"
            )
        )

        if (isObjection) {
            memory.lastIntent = "objection"
            return deliverResponse(
                key,
                memory,
                character,
                "objection",
                listOf(
                    "Entendo. Não quero que você concorde comigo só por concordar. Gostaria de entender melhor seu ponto de vista.",
                    "É justo ter suas próprias opiniões. O que mais me ajudaria seria compreender o motivo do que você pensa.",
                    "Interessante você pensar assim. Existe alguma experiência que fez você chegar a essa conclusão?",
                    "Não tinha pensado por esse lado. Podemos conversar um pouco mais sobre isso?",
                    "Gosto quando podemos conversar com respeito, mesmo tendo opiniões diferentes.",
                    "Você levantou uma questão importante. Como chegou a essa conclusão?"
                )
            )
        }

        // Respostas curtas são interpretadas considerando o que já foi conversado.
        val shortResponses = getShortResponse(message)
        if (shortResponses != null) {
            memory.lastIntent = "short_response"
            return deliverResponse(
                key,
                memory,
                character,
                "short_response-${memory.lastIntent}",
                shortResponses
            )
        }

        val hasBibleReference = Regex(
            """\b\d?\s*(genesis|exodo|levitico|numeros|deuteronomio|josue|juizes|rute|samuel|reis|cronicas|esdras|neemias|ester|jo|salmos?|proverbios|eclesiastes|cantico|isaias|jeremias|lamentacoes|ezequiel|daniel|oseias|joel|amos|obadias|jonas|miqueias|naum|habacuque|sofonias|ageu|zacarias|malaquias|mateus|marcos|lucas|joao|atos|romanos|corintios|galatas|efesios|filipenses|colossenses|tessalonicenses|timoteo|tito|filemom|hebreus|tiago|pedro|judas|apocalipse)\s+\d+\s*:\s*\d+""",
            RegexOption.IGNORE_CASE
        ).containsMatchIn(message)

        if (hasBibleReference) {
            memory.lastIntent = "bible_reference"
            return deliverResponse(
                key,
                memory,
                character,
                "bible_reference",
                listOf(
                    "Gostaria de entender melhor esse texto. Como você explicaria o significado dele?",
                    "Interessante! O que mais esse trecho ensina?",
                    "Nunca tinha observado esse detalhe. Como ele se relaciona com nossa conversa?",
                    "E o que esse trecho nos ensina sobre Deus?",
                    "Esse texto me deixou curioso. Você pode explicar o contexto?",
                    "Gostaria de entender como esse conselho pode ajudar na vida real.",
                    "Como podemos colocar esse ensinamento em prática?"
                )
            )
        }

        val repeatedIdea = previousMessages.any {
            similarity(it, message) >= 0.82
        }

        if (repeatedIdea && message.length > 20) {
            memory.lastIntent = "repetition"
            return deliverResponse(
                key,
                memory,
                character,
                "repetition",
                listOf(
                    "Acho que estamos falando de algo parecido. Você poderia me mostrar um exemplo diferente?",
                    "Entendi. Acho que agora consegui compreender melhor o que você quer dizer.",
                    "Esse ponto parece importante. Existe algum outro aspecto que deveríamos considerar?",
                    "Você poderia explicar isso de uma forma mais prática?",
                    "Estou acompanhando seu raciocínio. Como essa ideia se aplica ao meu caso?",
                    "Acho que entendi a ideia principal. O que mais você considera importante nesse assunto?"
                )
            )
        }

        val allRules: List<ResponseRule> =
            empathyRules + doubtRules + bibleRules + hopeRules + questionRules

        val matchingRule: ResponseRule? = allRules
            .map { rule: ResponseRule ->
                val score: Int = rule.keywords.fold(0) { total: Int, keyword: String ->
                    val normalizedKeyword = normalize(keyword)
                    total + if (message.contains(normalizedKeyword)) {
                        if (normalizedKeyword.contains(" ")) 3 else 2
                    } else {
                        0
                    }
                }
                Pair(rule, score)
            }
            .filter { pair: Pair<ResponseRule, Int> -> pair.second > 0 }
            .maxByOrNull { pair: Pair<ResponseRule, Int> -> pair.second }
            ?.first

        if (matchingRule != null) {
            memory.lastIntent = matchingRule.id

            return deliverResponse(
                key,
                memory,
                character,
                matchingRule.id,
                matchingRule.responses + getExpandedResponses(
                    matchingRule.id,
                    currentTopic,
                    memory.messageCount
                )
            )
        }

        val isQuestion = containsAny(
            message,
            listOf(
                "como",
                "porque",
                "por que",
                "qual",
                "quais",
                "quando",
                "onde",
                "quem",
                "sera que",
                "e verdade",
                "voce acha",
                "o que significa",
                "o que acontece"
            )
        ) || message.endsWith("?")

        if (isQuestion) {
            memory.lastIntent = "natural_question"
            return deliverResponse(
                key,
                memory,
                character,
                "natural_question",
                getQuestionResponses(currentTopic)
            )
        }

        val changedTopic =
            currentTopic.isNotEmpty() &&
            previousTopic.isNotEmpty() &&
            currentTopic != previousTopic

        if (changedTopic) {
            memory.lastIntent = "topic_change"
            return deliverResponse(
                key,
                memory,
                character,
                "topic_change",
                getTopicChangeResponses(currentTopic)
            )
        }

        memory.lastIntent = "context"

        return deliverResponse(
            key,
            memory,
            character,
            "context-${currentTopic.ifEmpty { situation.id }}",
            getConversationResponses(
                character,
                situation,
                memory,
                currentTopic
            )
        )
    }

    private fun containsAny(
        message: String,
        expressions: List<String>
    ): Boolean {
        return expressions.any { expression ->
            message.contains(normalize(expression))
        }
    }

    private fun identifyTopic(message: String): String {
        val normalizedMessage = normalize(message)

        val scores = topicKeywords.mapValues { (_, keywords) ->
            keywords.count { keyword ->
                normalizedMessage.contains(normalize(keyword))
            }
        }

        return scores.entries
            .filter { it.value > 0 }
            .maxByOrNull { it.value }
            ?.key
            .orEmpty()
    }

    private fun getShortResponse(message: String): List<String>? {
        val clean = message.trim().trimEnd('.', '!', '?', ',')

        return when {
            clean in listOf("sim", "isso", "isso mesmo", "exatamente", "concordo") ->
                listOf(
                    "Que bom! Pode continuar. Estou gostando de entender esse assunto.",
                    "Entendi. E como isso poderia me ajudar na prática?",
                    "Certo! Acho que estou começando a compreender melhor.",
                    "Interessante. O que mais você poderia me explicar?",
                    "Faz sentido. Nunca tinha pensado nisso dessa maneira."
                )

            clean in listOf("nao", "de jeito nenhum", "acho que nao") ->
                listOf(
                    "Tudo bem. Gostaria de entender melhor o que você pensa sobre isso.",
                    "Entendo. Você poderia me explicar o motivo?",
                    "Sem problemas. Podemos conversar sobre outro aspecto do assunto.",
                    "Certo. Talvez eu precise pensar melhor sobre essa questão."
                )

            clean in listOf("talvez", "quem sabe", "pode ser") ->
                listOf(
                    "É, talvez seja interessante pensar um pouco mais nisso.",
                    "Também acho que vale a pena analisar essa possibilidade.",
                    "O que poderia me ajudar a ter mais certeza?",
                    "Gostaria de entender melhor essa ideia."
                )

            clean in listOf("obrigado", "obrigada", "valeu") ->
                listOf(
                    "Por nada! É muito bom poder conversar assim.",
                    "Eu que agradeço por explicar com paciência.",
                    "Obrigado pela atenção. Gostei da conversa."
                )

            clean in listOf("entendi", "compreendi", "certo") ->
                listOf(
                    "Que bom! E como você chegou a entender esse assunto dessa maneira?",
                    "Certo. Acho que estou conseguindo acompanhar.",
                    "Interessante. Existe mais alguma coisa importante que eu deveria saber?"
                )

            else -> null
        }
    }

    private fun getExpandedResponses(
        intent: String,
        topic: String,
        messageCount: Int
    ): List<String> {
        val responses = mutableListOf<String>()

        when (intent) {
            "empathy" -> responses.addAll(
                listOf(
                    "É bom perceber que alguém tenta entender o que estou passando.",
                    "Às vezes é difícil encontrar alguém com quem conversar sobre essas coisas.",
                    "Obrigado por não minimizar o que estou sentindo.",
                    "Sua atenção me faz sentir mais à vontade para conversar.",
                    "Nem sempre consigo falar sobre isso, então agradeço por me ouvir."
                )
            )

            "comfort" -> responses.addAll(
                listOf(
                    "Gostaria de conseguir sentir essa segurança nos momentos difíceis.",
                    "É bom pensar que não estamos sozinhos.",
                    "Como posso desenvolver uma amizade mais próxima com Deus?",
                    "Isso me faz pensar de uma maneira mais positiva.",
                    "Seria bom aprender a confiar mais nessa promessa."
                )
            )

            "bible" -> responses.addAll(
                listOf(
                    "Gosto quando podemos analisar o que a Bíblia realmente ensina.",
                    "E como podemos saber se estamos entendendo corretamente esse texto?",
                    "Será que esse conselho ainda é útil nos dias de hoje?",
                    "É interessante como um ensinamento antigo pode ter aplicação atualmente.",
                    "Você costuma pesquisar outros textos relacionados a esse assunto?"
                )
            )

            "hope" -> responses.addAll(
                listOf(
                    "Pensar nessa possibilidade muda bastante a maneira de enxergar o futuro.",
                    "Eu gostaria de ter motivos concretos para acreditar nessa esperança.",
                    "Como essa promessa poderia influenciar minhas decisões hoje?",
                    "Seria muito bom ter algo assim para aguardar.",
                    "Essa esperança poderia ajudar muitas pessoas que estão desanimadas."
                )
            )

            "doubt" -> responses.addAll(
                listOf(
                    "Não quero tirar conclusões precipitadas. Preciso entender melhor.",
                    "Talvez exista algum detalhe que ainda não considerei.",
                    "Você poderia me ajudar a analisar isso com calma?",
                    "Gosto de poder fazer perguntas sem me sentir pressionado.",
                    "Acho importante examinar os motivos antes de formar uma opinião."
                )
            )
        }

        if (topic.isNotEmpty()) {
            responses.addAll(getTopicChangeResponses(topic))
        }

        if (messageCount > 4) {
            responses.addAll(
                listOf(
                    "Estou gostando da nossa conversa. Você tem mais alguma coisa para me mostrar?",
                    "Quanto mais conversamos, mais coisas interessantes aparecem.",
                    "Acho que essa conversa está me fazendo refletir bastante.",
                    "É bom poder conversar sem pressa sobre assuntos importantes."
                )
            )
        }

        return responses
    }

    private fun getQuestionResponses(topic: String): List<String> {
        return when (topic) {
            "sofrimento" -> listOf(
                "Essa é uma pergunta importante. Como você acha que podemos encontrar alívio nessas situações?",
                "Gostaria de saber se existe alguma orientação que possa realmente ajudar.",
                "É difícil lidar com isso. O que você acha que poderia fazer diferença?",
                "Como outras pessoas conseguem enfrentar situações parecidas?"
            )

            "deus" -> listOf(
                "Essa é uma questão que sempre tive curiosidade de entender.",
                "Como podemos conhecer melhor a personalidade de Deus?",
                "O que faz você ter essa confiança em Deus?",
                "Existe algum relato bíblico que ajude a entender isso?"
            )

            "biblia" -> listOf(
                "Gostaria de entender melhor. Você pode me mostrar como chegou a essa conclusão?",
                "E como posso ter certeza de que entendi corretamente?",
                "O que esse ensinamento muda na nossa vida?",
                "Como posso pesquisar mais sobre esse assunto?"
            )

            "esperanca" -> listOf(
                "Seria maravilhoso. O que faz você ter certeza dessa esperança?",
                "Como seria nossa vida se essa promessa se cumprisse?",
                "Existe algum motivo para acreditar que isso realmente vai acontecer?",
                "O que a Bíblia diz sobre quando isso vai acontecer?"
            )

            "familia" -> listOf(
                "Esse assunto é muito importante para mim. Como isso poderia ajudar minha família?",
                "Será que existe algum conselho prático para situações assim?",
                "Como podemos melhorar esse tipo de relacionamento?",
                "Você conhece algum princípio bíblico que possa ajudar?"
            )

            "morte" -> listOf(
                "É um assunto delicado. Existe alguma esperança para quem perdeu alguém?",
                "Gostaria muito de encontrar consolo sobre isso.",
                "O que a Bíblia diz que pode ajudar alguém que está sofrendo?",
                "Como posso explicar esse assunto para alguém que está de luto?"
            )

            else -> listOf(
                "Nunca tinha pensado nessa pergunta. Como você responderia?",
                "Gostaria de entender melhor esse assunto.",
                "Essa é uma boa pergunta. O que você acha?",
                "Pode me explicar um pouco mais sobre isso?",
                "O que te levou a pensar nessa questão?",
                "Existe algum exemplo que ajude a entender melhor?"
            )
        }
    }

    private fun getTopicChangeResponses(topic: String): List<String> {
        return when (topic) {
            "sofrimento" -> listOf(
                "Esse assunto é importante. Às vezes a vida apresenta desafios que parecem difíceis de enfrentar.",
                "Entendo. Você acha que existe alguma orientação que poderia ajudar em momentos assim?",
                "É algo que muitas pessoas enfrentam. Como podemos encontrar forças nessas horas?"
            )

            "deus" -> listOf(
                "Sempre tive curiosidade sobre Deus. Como podemos conhecer melhor quem ele é?",
                "Esse assunto me interessa. O que a Bíblia ensina sobre isso?",
                "Você acha possível desenvolver uma amizade com Deus?"
            )

            "biblia" -> listOf(
                "Gosto de conversar sobre a Bíblia. Existe algum ensinamento que você considera especialmente importante?",
                "E como podemos colocar esse conselho em prática?",
                "Como podemos ter certeza de que estamos entendendo o texto corretamente?"
            )

            "esperanca" -> listOf(
                "Pensar no futuro é interessante. Você acredita que as coisas realmente podem melhorar?",
                "Gostaria de conhecer melhor essa esperança.",
                "O que a Bíblia promete para o futuro?"
            )

            "familia" -> listOf(
                "Família é um assunto muito importante. Como podemos ter relacionamentos mais felizes?",
                "Acho que todos nós precisamos de bons conselhos para lidar com a família.",
                "Será que a Bíblia tem orientações práticas para a vida em família?"
            )

            "morte" -> listOf(
                "Esse é um assunto delicado. É importante encontrar consolo quando perdemos alguém.",
                "Gostaria de entender melhor o que a Bíblia ensina sobre a morte.",
                "Muitas pessoas têm dúvidas sobre esse assunto. Você também conversa sobre isso?"
            )

            "religiao" -> listOf(
                "É interessante conversar sobre crenças diferentes. Como podemos descobrir o que a Bíblia realmente ensina?",
                "Acho importante poder conversar sobre religião com respeito.",
                "Como podemos comparar nossas crenças com o que está escrito na Bíblia?"
            )

            else -> listOf(
                "Interessante mudar um pouco de assunto. Pode me contar mais?",
                "Esse é outro ponto que vale a pena conversar.",
                "Nunca tinha pensado nesse aspecto. Gostaria de entender melhor."
            )
        }
    }

    private fun getConversationResponses(
        character: Character,
        situation: Situation,
        memory: ConversationMemory,
        topic: String
    ): List<String> {
        val responses = mutableListOf<String>()

        responses.addAll(
            when (situation.category) {
                "Sentimentos e dificuldades" -> listOf(
                    "Tenho pensado bastante sobre isso ultimamente. O que você faria no meu lugar?",
                    "É difícil encontrar uma solução quando estamos passando por uma situação assim.",
                    "Gostaria de saber como outras pessoas conseguem lidar com isso.",
                    "Você acha que esse conselho poderia funcionar na minha situação?",
                    "É bom conversar sobre algo que realmente faz parte da vida.",
                    "Às vezes a gente precisa ouvir uma perspectiva diferente."
                )

                "Bíblia e fé" -> listOf(
                    "Gosto de entender os motivos por trás dos ensinamentos.",
                    "Será que existe outro texto bíblico que fale sobre isso?",
                    "Como posso pesquisar mais sobre esse assunto?",
                    "Gostaria de entender como isso se aplica aos nossos dias.",
                    "É interessante analisar essas ideias com calma.",
                    "O que você considera a parte mais importante desse ensinamento?"
                )

                "Esperança e futuro" -> listOf(
                    "Confesso que gostaria muito de ter mais motivos para olhar para o futuro com confiança.",
                    "Como essa esperança pode ajudar alguém que está desanimado?",
                    "É bom pensar que os problemas atuais não precisam definir nosso futuro.",
                    "Gostaria de saber mais sobre o que a Bíblia promete.",
                    "Essa conversa me fez refletir sobre o futuro.",
                    "Seria bom entender como essa esperança pode influenciar o presente."
                )

                else -> listOf(
                    "Entendi. Nunca tinha pensado nisso dessa maneira.",
                    "Pode me contar um pouco mais sobre sua experiência?",
                    "E como você colocaria isso em prática?",
                    "Acho interessante conversar sobre assuntos assim.",
                    "Gostaria de conhecer outro exemplo.",
                    "Como você explicaria essa ideia para alguém que nunca ouviu falar dela?"
                )
            }
        )

        if (memory.messageCount > 2) {
            responses.addAll(
                listOf(
                    "Acho que estou começando a entender melhor seu ponto de vista.",
                    "É interessante como uma conversa pode fazer a gente refletir.",
                    "Obrigado por ter paciência para conversar comigo.",
                    "Você consegue explicar esse assunto de um jeito fácil de acompanhar.",
                    "Aos poucos estou conseguindo organizar melhor minhas ideias sobre isso."
                )
            )
        }

        if (topic.isNotEmpty()) {
            responses.addAll(getTopicChangeResponses(topic))
        }

        return responses
    }

    private fun deliverResponse(
        key: String,
        memory: ConversationMemory,
        character: Character,
        intent: String,
        baseResponses: List<String>
    ): String {

        val personalized = personalizeResponses(
            character,
            intent,
            baseResponses
        )

        val response = chooseResponse(
            character.id,
            intent,
            personalized,
            memory.recentCharacterResponses
        )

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
            "context",
            responses
        )

        return chooseResponse(
            character.id,
            "context-${situation.id}",
            personalized,
            memory.recentCharacterResponses
        )
    }

    private fun personalizeResponses(
        character: Character,
        intent: String,
        baseResponses: List<String>
    ): List<String> {

        val personalResponses = when (character.id) {

            "mariana" -> when (intent) {
                "empathy", "comfort" -> listOf(
                    "Sabe, às vezes eu só queria sentir que não estou sozinha. É bom poder conversar assim.",
                    "Isso toca meu coração. Tenho passado por dias difíceis e precisava ouvir algo assim.",
                    "Você está me ajudando a olhar para essa situação com um pouco mais de calma."
                )

                "doubt" -> listOf(
                    "Eu queria acreditar nisso, mas algumas coisas que aconteceram comigo ainda me deixam insegura.",
                    "Tenho vontade de entender, mas confesso que meu coração ainda fica cheio de dúvidas."
                )

                else -> listOf(
                    "Eu fico pensando bastante nessas coisas. Será que isso também poderia me ajudar nos momentos difíceis?",
                    "É bom conversar com alguém que tenha paciência para explicar. Pode continuar?",
                    "Acho que preciso entender melhor isso para conseguir ter mais tranquilidade."
                )
            }

            "ana" -> when (intent) {
                "empathy", "comfort" -> listOf(
                    "Obrigada por me ouvir. Nem sempre consigo falar sobre o que sinto.",
                    "Esse assunto ainda mexe muito comigo. É bom poder conversar sem pressa.",
                    "Às vezes a saudade é muito grande. Gostaria de encontrar um pouco de consolo."
                )

                "hope", "bible_reference" -> listOf(
                    "Essa possibilidade me emociona. Gostaria muito de entender melhor essa esperança.",
                    "Seria maravilhoso poder rever alguém tão querido. Como posso ter certeza dessa promessa?"
                )

                else -> listOf(
                    "Nunca tinha pensado nisso dessa maneira. Preciso refletir um pouco.",
                    "É um assunto importante para mim. Você pode explicar com calma?",
                    "Gostaria de entender melhor, principalmente porque passei por algumas experiências difíceis."
                )
            }

            "roberto" -> when (intent) {
                "bible", "context" -> listOf(
                    "Certo, mas como esse ensinamento funciona na prática?",
                    "Pode dar um exemplo de uma situação do cotidiano?",
                    "Gosto de explicações diretas. Qual seria a principal lição?"
                )

                "doubt" -> listOf(
                    "Ainda não estou totalmente convencido. Que argumento poderia esclarecer essa questão?",
                    "Vamos por partes. Qual é a base dessa explicação?"
                )

                else -> listOf(
                    "Interessante. Como isso poderia ser útil no dia a dia?",
                    "Entendi. Qual seria o próximo passo para aprender mais?",
                    "Gosto de coisas que podemos colocar em prática."
                )
            }

            "paulo" -> when (intent) {
                "doubt", "bible_reference" -> listOf(
                    "Mas como podemos verificar se essa interpretação está correta?",
                    "Interessante. Existe algum outro texto que ajude a confirmar essa ideia?",
                    "Quero entender o raciocínio por trás dessa conclusão. Pode explicar?"
                )

                "bible", "question" -> listOf(
                    "E como você chegou a essa conclusão usando a Bíblia?",
                    "Como esse ensinamento se diferencia do que outras religiões acreditam?",
                    "Que evidências bíblicas sustentam essa explicação?"
                )

                else -> listOf(
                    "É uma questão interessante. Mas será que existe outro ponto de vista?",
                    "Gostaria de analisar melhor os argumentos antes de formar uma opinião.",
                    "Pode explicar a lógica dessa ideia? Gosto de entender os motivos."
                )
            }

            "lucas" -> when (intent) {
                "hope", "comfort" -> listOf(
                    "Nossa, seria muito bom mesmo! Às vezes fico preocupado com o que vai acontecer no futuro.",
                    "Isso me deixa mais tranquilo. É difícil não ficar preocupado com tanta coisa acontecendo.",
                    "Gostei dessa ideia! Dá até um pouco mais de ânimo para pensar no futuro."
                )

                "doubt" -> listOf(
                    "É que às vezes parece difícil acreditar que as coisas vão melhorar. Como você consegue ter essa confiança?",
                    "Tenho tantas dúvidas sobre o futuro. Queria encontrar uma resposta que realmente me tranquilizasse."
                )

                else -> listOf(
                    "Legal! Nunca tinha pensado nisso desse jeito. Tem mais alguma coisa interessante sobre esse assunto?",
                    "Caramba, isso é interessante! Como posso aprender mais?",
                    "Gostei de conversar sobre isso. Acho que pode me ajudar a pensar de outra maneira."
                )
            }

            else -> genericPersonalityResponses(
                character,
                intent
            )
        }

        return personalResponses + baseResponses
    }

    private fun genericPersonalityResponses(
        character: Character,
        intent: String
    ): List<String> {

        val personality = normalize(character.personality)

        return when {
            personality.contains("sensivel") ||
            personality.contains("emocional") -> listOf(
                "Esse assunto mexe comigo. Gostaria de conversar mais sobre isso.",
                "Obrigado por falar comigo com tanta consideração."
            )

            personality.contains("questionador") ||
            personality.contains("curioso") -> listOf(
                "Tenho outra pergunta sobre isso. Como você explicaria esse detalhe?",
                "Existe alguma evidência que ajude a entender melhor esse assunto?"
            )

            personality.contains("ansioso") -> listOf(
                "Confesso que ainda fico preocupado com isso. O que poderia me tranquilizar?",
                "Gostaria muito de encontrar uma resposta que me desse segurança."
            )

            personality.contains("pratico") ||
            personality.contains("direto") -> listOf(
                "Entendi. Mas como isso funcionaria na prática?",
                "Pode me dar um exemplo de como aplicar isso?"
            )

            else -> listOf(
                "Gostaria de entender melhor esse assunto. Pode continuar?"
            )
        }
    }

    private fun chooseResponse(
        characterId: String,
        ruleId: String,
        responses: List<String>,
        recentInConversation: List<String> = emptyList()
    ): String {

        val key = "$characterId-$ruleId"

        val recent = recentResponses.getOrPut(key) {
            mutableListOf()
        }

        val available = responses.filter {
            it !in recent && it !in recentInConversation
        }

        val fallback = responses.filter {
            it !in recent
        }

        val selected = when {
            available.isNotEmpty() -> available.random()
            fallback.isNotEmpty() -> fallback.random()
            else -> responses.random()
        }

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
