package com.whatsappdotestemunho

data class Character(
    val id: String,
    val name: String,
    val description: String,
    val personality: String,
    val avatar: String,
    val openingMessage: String
)

object CharacterData {

    val characters = listOf(

        Character(
            id = "mariana",
            name = "Mariana",
            description = "Amiga que está passando por dificuldades.",
            personality = "Sensível, sincera e um pouco preocupada.",
            avatar = "👩🏻",
            openingMessage = "Oi! Posso te perguntar uma coisa? Tenho passado por alguns problemas e às vezes fico pensando se Deus realmente se importa com a gente."
        ),

        Character(
            id = "roberto",
            name = "Roberto",
            description = "Colega de trabalho que gosta de conversar.",
            personality = "Prático, curioso e direto.",
            avatar = "👨🏻",
            openingMessage = "Estava pensando numa coisa... Você realmente acredita que a Bíblia pode ajudar nos problemas de hoje?"
        ),

        Character(
            id = "ana",
            name = "Ana",
            description = "Vizinha que perdeu um familiar.",
            personality = "Emocional, reservada e sensível.",
            avatar = "👩🏽",
            openingMessage = "Sabe, depois que perdi uma pessoa muito querida, comecei a pensar bastante sobre a morte. Você acredita que existe alguma esperança?"
        ),

        Character(
            id = "paulo",
            name = "Paulo",
            description = "Amigo que gosta de questionar assuntos religiosos.",
            personality = "Questionador, inteligente e respeitoso.",
            avatar = "👨🏽",
            openingMessage = "Posso te perguntar uma coisa? Por que existem tantas religiões se todas dizem falar em nome de Deus?"
        ),

        Character(
            id = "lucas",
            name = "Lucas",
            description = "Jovem preocupado com o futuro.",
            personality = "Ansioso, curioso e descontraído.",
            avatar = "🧑🏻",
            openingMessage = "Às vezes fico preocupado com o futuro. Parece que o mundo está cada vez pior. Você acha que as coisas vão melhorar?"
        ),

        Character(
            id = "fernanda",
            name = "Fernanda",
            description = "Mãe que procura equilíbrio entre família e trabalho.",
            personality = "Carinhosa, responsável, sensível e um pouco cansada.",
            avatar = "👩🏻",
            openingMessage = "Oi! Minha rotina está tão corrida que quase não sobra tempo para mim. Às vezes sinto falta de ter mais tranquilidade. Você acha que a Bíblia pode ajudar nisso?"
        ),

        Character(
            id = "carlos",
            name = "Carlos",
            description = "Aposentado que gosta de conversar sobre a vida.",
            personality = "Experiente, tranquilo, reflexivo e cordial.",
            avatar = "👨🏽",
            openingMessage = "Sabe, depois de tantos anos vivendo, comecei a pensar bastante no sentido da vida. Você acredita que Deus tem um propósito para nós?"
        ),

        Character(
            id = "gabriel",
            name = "Gabriel",
            description = "Estudante que enfrenta desafios na escola.",
            personality = "Jovem, espontâneo, curioso e inseguro em algumas situações.",
            avatar = "🧑🏻",
            openingMessage = "Cara, às vezes é difícil fazer o que considero certo quando todo mundo ao meu redor pensa diferente. Como você consegue lidar com isso?"
        ),

        Character(
            id = "patricia",
            name = "Patrícia",
            description = "Profissional ocupada que gosta de respostas objetivas.",
            personality = "Prática, independente, apressada e observadora.",
            avatar = "👩🏽",
            openingMessage = "Oi! Tenho pouco tempo, mas gostaria de fazer uma pergunta: por que você acredita que a Bíblia é diferente de outros livros?"
        ),

        Character(
            id = "eduardo",
            name = "Eduardo",
            description = "Pessoa religiosa que gosta de conversar sobre crenças.",
            personality = "Educado, tradicional, convicto e questionador.",
            avatar = "👨🏻",
            openingMessage = "Eu tenho minha religião e respeito a fé dos outros. Mas gostaria de entender por que vocês acreditam que a Bíblia deve ser a principal autoridade em assuntos religiosos."
        ),

        Character(
            id = "helena",
            name = "Helena",
            description = "Vizinha amigável que gosta de boas conversas.",
            personality = "Amigável, comunicativa, otimista e acolhedora.",
            avatar = "👩🏼",
            openingMessage = "Olá! Estava pensando como as pessoas parecem cada vez mais distantes umas das outras. Você acha que ainda é possível encontrar verdadeira amizade?"
        ),

        Character(
            id = "andre",
            name = "André",
            description = "Pai preocupado com o futuro dos filhos.",
            personality = "Protetor, responsável, cuidadoso e preocupado.",
            avatar = "👨🏽",
            openingMessage = "Tenho filhos e fico pensando no mundo que eles vão encontrar quando crescerem. Você acredita que existe esperança para as próximas gerações?"
        ),

        Character(
            id = "camila",
            name = "Camila",
            description = "Jovem interessada em aprender sobre a Bíblia.",
            personality = "Curiosa, alegre, comunicativa e questionadora.",
            avatar = "👩🏻",
            openingMessage = "Oi! Sempre tive curiosidade sobre a Bíblia, mas nunca parei para estudá-la de verdade. Por onde você acha que eu deveria começar?"
        ),

        Character(
            id = "rafael",
            name = "Rafael",
            description = "Colega de trabalho preocupado com a violência.",
            personality = "Sério, observador, realista e desconfiado.",
            avatar = "👨🏻",
            openingMessage = "Você viu como a violência está aumentando? Às vezes parece que não existe mais segurança em lugar nenhum. Será que um dia isso vai mudar?"
        ),

        Character(
            id = "sonia",
            name = "Sônia",
            description = "Pessoa reflexiva que gosta de assuntos profundos.",
            personality = "Reflexiva, calma, inteligente e espiritualizada.",
            avatar = "👩🏽",
            openingMessage = "Às vezes olho para o mundo e me pergunto: será que existe um motivo para estarmos aqui? Você já pensou sobre qual é o propósito da vida?"
        )
    )
}
