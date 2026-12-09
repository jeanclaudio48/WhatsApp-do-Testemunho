package com.whatsappdotestemunho

data class Situation(
    val id: String,
    val characterId: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val context: String,
    val objective: String,
    val bibleReferences: List<String>
)

object SituationData {

    val situations = listOf(

        Situation(
            id = "situacao_01",
            characterId = "mariana",
            title = "Será que Deus se importa?",
            category = "Sentimentos e dificuldades",
            difficulty = "Fácil",
            context = "Uma amiga está enfrentando problemas pessoais e sente que Deus talvez não se importe com ela.",
            objective = "Demonstrar empatia, ouvir com atenção e apresentar um pensamento bíblico consolador.",
            bibleReferences = listOf("1 Pedro 5:7", "Salmo 34:18")
        ),

        Situation(
            id = "situacao_02",
            characterId = "roberto",
            title = "A Bíblia ainda é útil?",
            category = "Bíblia e fé",
            difficulty = "Médio",
            context = "Um colega de trabalho questiona se um livro tão antigo pode realmente ajudar as pessoas atualmente.",
            objective = "Explicar de maneira natural como os conselhos bíblicos podem ajudar na vida diária.",
            bibleReferences = listOf("2 Timóteo 3:16, 17", "Salmo 119:105")
        ),

        Situation(
            id = "situacao_03",
            characterId = "ana",
            title = "Existe esperança para quem morreu?",
            category = "Esperança e futuro",
            difficulty = "Médio",
            context = "Uma vizinha perdeu alguém querido e começa a conversar sobre a morte e a possibilidade de rever essa pessoa.",
            objective = "Demonstrar tato e consolar a pessoa apresentando a esperança da ressurreição.",
            bibleReferences = listOf("João 5:28, 29", "Atos 24:15")
        ),

        Situation(
            id = "situacao_04",
            characterId = "paulo",
            title = "Por que existem tantas religiões?",
            category = "Bíblia e fé",
            difficulty = "Difícil",
            context = "Um amigo questiona por que existem tantas religiões diferentes, se todas afirmam adorar a Deus.",
            objective = "Responder com respeito e mostrar o que a Bíblia ensina sobre a adoração verdadeira.",
            bibleReferences = listOf("João 4:23, 24", "Mateus 7:21")
        ),

        Situation(
            id = "situacao_05",
            characterId = "lucas",
            title = "O futuro será melhor?",
            category = "Esperança e futuro",
            difficulty = "Fácil",
            context = "Um jovem demonstra preocupação com a violência, os problemas mundiais e a falta de esperança.",
            objective = "Transmitir esperança e apresentar uma promessa bíblica sobre o futuro.",
            bibleReferences = listOf("Apocalipse 21:3, 4", "Isaías 65:21-23")
        )
    )
}
