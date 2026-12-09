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
        )
    )
}
