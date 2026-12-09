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

    private fun s(
        id: Int,
        character: String,
        title: String,
        category: String,
        difficulty: String,
        context: String,
        objective: String,
        vararg references: String
    ) = Situation(
        id = "situacao_%02d".format(id),
        characterId = character,
        title = title,
        category = category,
        difficulty = difficulty,
        context = context,
        objective = objective,
        bibleReferences = references.toList()
    )

    val situations = listOf(

        // SITUAÇÕES ORIGINAIS

        Situation(
            "situacao_01", "mariana",
            "Será que Deus se importa?",
            "Sentimentos e dificuldades", "Fácil",
            "Uma amiga está enfrentando problemas pessoais e sente que Deus talvez não se importe com ela.",
            "Demonstrar empatia, ouvir com atenção e apresentar um pensamento bíblico consolador.",
            listOf("1 Pedro 5:7", "Salmo 34:18")
        ),

        Situation(
            "situacao_02", "roberto",
            "A Bíblia ainda é útil?",
            "Bíblia e fé", "Médio",
            "Um colega questiona se um livro tão antigo pode realmente ajudar as pessoas atualmente.",
            "Explicar como os conselhos bíblicos podem ajudar na vida diária.",
            listOf("2 Timóteo 3:16, 17", "Salmo 119:105")
        ),

        Situation(
            "situacao_03", "ana",
            "Existe esperança para quem morreu?",
            "Esperança e futuro", "Médio",
            "Uma vizinha perdeu alguém querido e começa a conversar sobre a morte e a possibilidade de rever essa pessoa.",
            "Demonstrar tato e consolar apresentando a esperança da ressurreição.",
            listOf("João 5:28, 29", "Atos 24:15")
        ),

        Situation(
            "situacao_04", "paulo",
            "Por que existem tantas religiões?",
            "Bíblia e fé", "Difícil",
            "Um amigo questiona por que existem tantas religiões diferentes, se todas afirmam adorar a Deus.",
            "Responder com respeito e mostrar o que a Bíblia ensina sobre a adoração verdadeira.",
            listOf("João 4:23, 24", "Mateus 7:21")
        ),

        Situation(
            "situacao_05", "lucas",
            "O futuro será melhor?",
            "Esperança e futuro", "Fácil",
            "Um jovem demonstra preocupação com a violência, os problemas mundiais e a falta de esperança.",
            "Transmitir esperança e apresentar uma promessa bíblica sobre o futuro.",
            listOf("Apocalipse 21:3, 4", "Isaías 65:21-23")
        ),

        // MARIANA

        s(6, "mariana", "Como lidar com a ansiedade?",
            "Sentimentos e dificuldades", "Médio",
            "Mariana conta que está preocupada com vários problemas e não consegue relaxar.",
            "Ouvir com empatia e apresentar conselhos bíblicos que tragam tranquilidade.",
            "Filipenses 4:6, 7", "Salmo 55:22"),

        s(7, "mariana", "Será que sou importante?",
            "Sentimentos e dificuldades", "Fácil",
            "Mariana sente que ninguém percebe seus esforços e que não tem muito valor.",
            "Mostrar que cada pessoa tem valor aos olhos de Deus.",
            "Isaías 43:4", "Lucas 12:6, 7"),

        s(8, "mariana", "Por que pessoas boas sofrem?",
            "Deus e criação", "Difícil",
            "Mariana pergunta por que pessoas boas passam por situações tão dolorosas.",
            "Explicar com respeito por que existe o sofrimento e apresentar esperança.",
            "Eclesiastes 9:11", "Tiago 1:13"),

        s(9, "mariana", "Como encontrar paz interior?",
            "Sentimentos e dificuldades", "Médio",
            "Mariana diz que sua mente está cheia de preocupações e pensamentos negativos.",
            "Apresentar princípios bíblicos que ajudam a cultivar a paz.",
            "Filipenses 4:8, 9", "Isaías 26:3"),

        s(10, "mariana", "Deus escuta minhas orações?",
            "Deus e criação", "Fácil",
            "Mariana gostaria de orar, mas não sabe se Deus realmente escuta.",
            "Explicar o valor da oração e mostrar como a Bíblia apresenta essa possibilidade.",
            "Salmo 65:2", "1 João 5:14"),

        // ROBERTO

        s(11, "roberto", "Como tomar boas decisões?",
            "Vida cristã e valores", "Médio",
            "Roberto precisa tomar uma decisão importante e está ouvindo opiniões diferentes.",
            "Mostrar como princípios bíblicos podem orientar decisões.",
            "Provérbios 3:5, 6", "Salmo 119:105"),

        s(12, "roberto", "O que é uma vida bem-sucedida?",
            "Vida cristã e valores", "Difícil",
            "Roberto acredita que sucesso significa principalmente dinheiro e reconhecimento.",
            "Conversar sobre valores duradouros e a importância da espiritualidade.",
            "Lucas 12:15", "1 Timóteo 6:9, 10"),

        s(13, "roberto", "Como controlar a raiva?",
            "Vida cristã e valores", "Médio",
            "Roberto conta que perde a paciência facilmente no trabalho.",
            "Apresentar conselhos bíblicos sobre paciência e autocontrole.",
            "Provérbios 14:29", "Tiago 1:19, 20"),

        s(14, "roberto", "É possível confiar na Bíblia?",
            "Bíblia e fé", "Difícil",
            "Roberto questiona se a Bíblia é realmente confiável.",
            "Conversar sobre motivos para examinar a confiabilidade bíblica.",
            "2 Pedro 1:21", "Salmo 119:160"),

        s(15, "roberto", "Como ter uma família feliz?",
            "Família e relacionamentos", "Fácil",
            "Roberto percebe que as famílias enfrentam muitos conflitos.",
            "Apresentar princípios bíblicos que ajudam na convivência familiar.",
            "Efésios 4:31, 32", "Colossenses 3:13, 14"),

        // ANA

        s(16, "ana", "Como superar a saudade?",
            "Sentimentos e dificuldades", "Médio",
            "Ana sente muita falta de uma pessoa querida que faleceu.",
            "Demonstrar empatia e apresentar consolo bíblico sem minimizar a dor.",
            "Salmo 34:18", "João 11:25"),

        s(17, "ana", "O que acontece quando morremos?",
            "Esperança e futuro", "Médio",
            "Ana quer entender o que a Bíblia ensina sobre a condição dos mortos.",
            "Explicar de maneira respeitosa e simples o ensino bíblico sobre a morte.",
            "Eclesiastes 9:5, 10", "João 11:11-14"),

        s(18, "ana", "Será que vou rever minha família?",
            "Esperança e futuro", "Difícil",
            "Ana pergunta se existe esperança de reencontrar pessoas queridas que morreram.",
            "Apresentar a esperança bíblica da ressurreição com sensibilidade.",
            "João 5:28, 29", "Atos 24:15"),

        s(19, "ana", "Por que Deus permite a dor?",
            "Deus e criação", "Difícil",
            "Depois de experiências dolorosas, Ana tem dificuldade para entender por que Deus permite o sofrimento.",
            "Escutar primeiro e explicar com tato a questão do sofrimento.",
            "Tiago 1:13", "2 Pedro 3:9"),

        s(20, "ana", "Como encontrar consolo na Bíblia?",
            "Sentimentos e dificuldades", "Fácil",
            "Ana gostaria de encontrar palavras que a ajudem nos momentos de tristeza.",
            "Mostrar como a Bíblia pode oferecer consolo e esperança.",
            "Romanos 15:4", "Salmo 94:19"),

        // PAULO

        s(21, "paulo", "A Bíblia se contradiz?",
            "Bíblia e fé", "Difícil",
            "Paulo afirma que encontrou passagens bíblicas que parecem apresentar ideias diferentes.",
            "Ouvir as dúvidas e analisar o assunto com cuidado e respeito.",
            "2 Timóteo 3:16, 17", "Provérbios 2:1-5"),

        s(22, "paulo", "Deus é uma pessoa real?",
            "Deus e criação", "Médio",
            "Paulo questiona se existe evidência de que Deus realmente existe.",
            "Conversar sobre a criação e as qualidades de Deus.",
            "Romanos 1:20", "Salmo 19:1"),

        s(23, "paulo", "Por que Deus não acaba com a injustiça?",
            "Deus e criação", "Difícil",
            "Paulo observa injustiças no mundo e questiona por que Deus ainda não agiu.",
            "Mostrar que Deus percebe a injustiça e promete eliminá-la.",
            "Salmo 37:9-11", "Isaías 9:6, 7"),

        s(24, "paulo", "A ciência e a Bíblia são inimigas?",
            "Bíblia e fé", "Difícil",
            "Paulo acredita que ciência e fé necessariamente entram em conflito.",
            "Conversar equilibradamente sobre a Bíblia e o conhecimento científico.",
            "Salmo 111:2", "Provérbios 2:6"),

        s(25, "paulo", "Como identificar a verdade?",
            "Bíblia e fé", "Médio",
            "Paulo quer saber como distinguir ensinamentos verdadeiros de opiniões religiosas.",
            "Mostrar a importância de examinar as Escrituras e verificar os ensinamentos.",
            "Atos 17:11", "1 João 4:1"),

        // LUCAS

        s(26, "lucas", "Como lidar com a pressão dos amigos?",
            "Vida cristã e valores", "Médio",
            "Lucas sente dificuldade para manter suas convicções diante da pressão dos colegas.",
            "Mostrar como princípios bíblicos ajudam a ter coragem e boas companhias.",
            "Provérbios 13:20", "1 Coríntios 15:33"),

        s(27, "lucas", "Por que existe tanta violência?",
            "Esperança e futuro", "Fácil",
            "Lucas está assustado com notícias de violência e insegurança.",
            "Apresentar a promessa bíblica de um futuro sem violência.",
            "Salmo 72:7, 14", "Isaías 2:4"),

        s(28, "lucas", "Como escolher boas amizades?",
            "Vida cristã e valores", "Fácil",
            "Lucas quer saber como identificar amizades que realmente fazem bem.",
            "Conversar sobre as qualidades de bons amigos segundo a Bíblia.",
            "Provérbios 17:17", "Provérbios 18:24"),

        s(29, "lucas", "A vida tem um propósito?",
            "Deus e criação", "Médio",
            "Lucas sente que está apenas estudando, trabalhando e repetindo a rotina.",
            "Apresentar o propósito de Deus para a humanidade.",
            "Eclesiastes 12:13", "Apocalipse 4:11"),

        s(30, "lucas", "Como vencer o medo do futuro?",
            "Sentimentos e dificuldades", "Médio",
            "Lucas fica ansioso quando pensa no que pode acontecer nos próximos anos.",
            "Apresentar promessas bíblicas que ajudam a desenvolver confiança.",
            "Mateus 6:34", "Salmo 56:3"),

        // FERNANDA

        s(31, "fernanda", "Como equilibrar família e trabalho?",
            "Família e relacionamentos", "Médio",
            "Fernanda sente que as responsabilidades profissionais estão prejudicando o tempo com a família.",
            "Conversar sobre prioridades e equilíbrio com base em princípios bíblicos.",
            "Eclesiastes 3:1", "Mateus 6:33"),

        s(32, "fernanda", "Como educar os filhos?",
            "Família e relacionamentos", "Difícil",
            "Fernanda tem dúvidas sobre como ensinar bons valores aos filhos.",
            "Mostrar princípios bíblicos sobre educação e exemplo dos pais.",
            "Provérbios 22:6", "Deuteronômio 6:6, 7"),

        s(33, "fernanda", "Como lidar com o cansaço emocional?",
            "Sentimentos e dificuldades", "Médio",
            "Fernanda está sobrecarregada e sente que precisa cuidar de todos.",
            "Demonstrar empatia e mostrar o valor de buscar descanso e apoio.",
            "Mateus 11:28-30", "Salmo 55:22"),

        s(34, "fernanda", "Como melhorar o casamento?",
            "Família e relacionamentos", "Difícil",
            "Fernanda gostaria de melhorar a comunicação e o respeito no casamento.",
            "Apresentar princípios bíblicos sobre amor, respeito e consideração.",
            "Efésios 5:33", "1 Coríntios 13:4-7"),

        s(35, "fernanda", "Como ensinar valores às crianças?",
            "Vida cristã e valores", "Fácil",
            "Fernanda quer ensinar honestidade, bondade e respeito aos filhos.",
            "Mostrar como os princípios bíblicos podem orientar a educação.",
            "Provérbios 1:8, 9", "Efésios 6:4"),

        s(36, "fernanda", "Deus entende minhas dificuldades?",
            "Sentimentos e dificuldades", "Fácil",
            "Fernanda sente que ninguém compreende completamente suas responsabilidades.",
            "Mostrar que Deus conhece as necessidades e sentimentos das pessoas.",
            "Salmo 139:1-4", "1 Pedro 5:7"),

        // CARLOS

        s(37, "carlos", "A vida acaba com a velhice?",
            "Esperança e futuro", "Médio",
            "Carlos pensa sobre o envelhecimento e gostaria de saber o que o futuro reserva.",
            "Apresentar a esperança bíblica de uma vida sem envelhecimento e sofrimento.",
            "Jó 33:25", "Apocalipse 21:4"),

        s(38, "carlos", "Ainda posso aprender sobre Deus?",
            "Bíblia e fé", "Fácil",
            "Carlos acredita que já passou da idade de começar a estudar a Bíblia.",
            "Mostrar que aprender sobre Deus pode ser valioso em qualquer idade.",
            "Salmo 92:14", "Provérbios 2:1-5"),

        s(39, "carlos", "O que realmente importa na vida?",
            "Vida cristã e valores", "Médio",
            "Carlos reflete sobre suas experiências e quer saber o que tem verdadeiro valor.",
            "Conversar sobre prioridades espirituais e valores duradouros.",
            "Mateus 6:19-21", "Eclesiastes 12:13"),

        s(40, "carlos", "Deus se lembra dos idosos?",
            "Deus e criação", "Fácil",
            "Carlos sente que pessoas idosas são frequentemente esquecidas pela sociedade.",
            "Mostrar o valor que Deus dá a cada pessoa.",
            "Isaías 46:4", "Salmo 71:9"),

        s(41, "carlos", "Existe esperança para o mundo?",
            "Esperança e futuro", "Difícil",
            "Carlos acompanhou muitas mudanças e acontecimentos difíceis ao longo da vida.",
            "Apresentar a esperança bíblica de um mundo melhor.",
            "Salmo 37:29", "Apocalipse 21:3, 4"),

        s(42, "carlos", "Como manter a alegria?",
            "Sentimentos e dificuldades", "Médio",
            "Carlos sente falta de algumas atividades e amizades de outros tempos.",
            "Conversar sobre fontes de alegria e esperança.",
            "Provérbios 17:22", "Filipenses 4:4"),

        // GABRIEL

        s(43, "gabriel", "Como enfrentar o bullying?",
            "Sentimentos e dificuldades", "Médio",
            "Gabriel conta que alguns colegas fazem comentários ofensivos sobre ele.",
            "Demonstrar empatia e apresentar princípios sobre respeito e coragem.",
            "Mateus 7:12", "Salmo 34:18"),

        s(44, "gabriel", "Preciso fazer tudo que meus amigos fazem?",
            "Vida cristã e valores", "Fácil",
            "Gabriel sente pressão para participar de atividades com as quais não concorda.",
            "Conversar sobre coragem, consciência e boas companhias.",
            "Romanos 12:2", "Provérbios 1:10"),

        s(45, "gabriel", "Como controlar as emoções?",
            "Sentimentos e dificuldades", "Médio",
            "Gabriel fica irritado e depois se arrepende de algumas atitudes.",
            "Apresentar princípios sobre autocontrole e paciência.",
            "Gálatas 5:22, 23", "Provérbios 16:32"),

        s(46, "gabriel", "A Bíblia é interessante para jovens?",
            "Bíblia e fé", "Fácil",
            "Gabriel acredita que a Bíblia é um livro voltado apenas para pessoas mais velhas.",
            "Mostrar como os conselhos bíblicos são úteis para jovens.",
            "Eclesiastes 11:9", "Salmo 119:9"),

        s(47, "gabriel", "Como escolher meu futuro?",
            "Esperança e futuro", "Médio",
            "Gabriel está preocupado com estudos, profissão e decisões futuras.",
            "Conversar sobre orientação e sabedoria para tomar decisões.",
            "Provérbios 3:5, 6", "Salmo 32:8"),

        s(48, "gabriel", "Por que devo ser honesto?",
            "Vida cristã e valores", "Médio",
            "Gabriel observa que alguns colegas mentem para conseguir vantagens.",
            "Mostrar o valor da honestidade e seus benefícios.",
            "Provérbios 12:22", "Efésios 4:25"),

        // PATRÍCIA

        s(49, "patricia", "Como encontrar tempo para Deus?",
            "Vida cristã e valores", "Médio",
            "Patrícia tem uma rotina profissional intensa e quase não reserva tempo para assuntos espirituais.",
            "Conversar sobre prioridades e hábitos espirituais realistas.",
            "Efésios 5:15, 16", "Mateus 6:33"),

        s(50, "patricia", "A oração realmente funciona?",
            "Deus e criação", "Médio",
            "Patrícia questiona se orar pode realmente fazer diferença.",
            "Explicar o propósito da oração segundo a Bíblia.",
            "Filipenses 4:6, 7", "1 João 5:14"),

        s(51, "patricia", "Como lidar com conflitos no trabalho?",
            "Vida cristã e valores", "Médio",
            "Patrícia enfrenta conflitos com colegas e gostaria de evitar discussões.",
            "Apresentar princípios sobre respeito, paciência e paz.",
            "Romanos 12:18", "Provérbios 15:1"),

        s(52, "patricia", "Dinheiro traz felicidade?",
            "Vida cristã e valores", "Difícil",
            "Patrícia acredita que ter estabilidade financeira resolveria a maioria dos problemas.",
            "Conversar sobre o valor do dinheiro e a importância de outras prioridades.",
            "1 Timóteo 6:6-8", "Lucas 12:15"),

        s(53, "patricia", "Como encontrar respostas confiáveis?",
            "Bíblia e fé", "Difícil",
            "Patrícia está cansada de informações contraditórias e quer fontes confiáveis.",
            "Mostrar a importância de verificar informações e examinar a Bíblia.",
            "João 17:17", "Atos 17:11"),

        s(54, "patricia", "Existe vida depois da morte?",
            "Esperança e futuro", "Médio",
            "Patrícia quer saber o que a Bíblia realmente ensina sobre a morte.",
            "Explicar a esperança bíblica da ressurreição.",
            "João 5:28, 29", "Eclesiastes 9:5"),

        // EDUARDO

        s(55, "eduardo", "Todas as religiões agradam a Deus?",
            "Bíblia e fé", "Difícil",
            "Eduardo acredita que todas as religiões são caminhos igualmente válidos.",
            "Examinar com respeito o que Jesus ensinou sobre a adoração verdadeira.",
            "João 4:23, 24", "Mateus 7:13, 14"),

        s(56, "eduardo", "Por que estudar a Bíblia?",
            "Bíblia e fé", "Fácil",
            "Eduardo acredita que frequentar uma igreja já é suficiente para conhecer a vontade de Deus.",
            "Mostrar o valor de examinar pessoalmente as Escrituras.",
            "João 17:3", "2 Timóteo 3:16, 17"),

        s(57, "eduardo", "Deus é responsável pelo sofrimento?",
            "Deus e criação", "Difícil",
            "Eduardo pergunta se Deus causa as tragédias para ensinar alguma lição.",
            "Explicar com respeito que Deus não é responsável pelo sofrimento.",
            "Tiago 1:13", "1 João 4:8"),

        s(58, "eduardo", "Por que Jesus veio à Terra?",
            "Bíblia e fé", "Médio",
            "Eduardo gostaria de entender melhor a missão de Jesus.",
            "Apresentar o papel de Jesus no propósito de Deus.",
            "João 3:16", "Lucas 19:10"),

        s(59, "eduardo", "O que acontece na morte?",
            "Esperança e futuro", "Médio",
            "Eduardo ouviu diferentes explicações religiosas sobre o que acontece depois da morte.",
            "Examinar o que a Bíblia ensina sobre a condição dos mortos.",
            "Eclesiastes 9:5, 10", "João 11:11-14"),

        s(60, "eduardo", "Como reconhecer os verdadeiros cristãos?",
            "Bíblia e fé", "Difícil",
            "Eduardo pergunta como identificar pessoas que realmente seguem os ensinamentos de Jesus.",
            "Conversar sobre as características que identificam os discípulos de Jesus.",
            "João 13:34, 35", "Mateus 7:16-20"),

        // HELENA

        s(61, "helena", "Onde encontrar amizades verdadeiras?",
            "Família e relacionamentos", "Fácil",
            "Helena sente falta de amizades sinceras e de pessoas em quem possa confiar.",
            "Mostrar princípios bíblicos sobre amizade leal.",
            "Provérbios 17:17", "Provérbios 18:24"),

        s(62, "helena", "Como perdoar alguém?",
            "Família e relacionamentos", "Médio",
            "Helena está magoada com uma amiga e não sabe se consegue perdoá-la.",
            "Conversar sobre perdão sem minimizar os sentimentos envolvidos.",
            "Efésios 4:32", "Colossenses 3:13"),

        s(63, "helena", "Por que as famílias brigam tanto?",
            "Família e relacionamentos", "Médio",
            "Helena percebe que pequenas discussões acabam prejudicando relacionamentos familiares.",
            "Apresentar princípios bíblicos para melhorar a convivência.",
            "Provérbios 15:1", "Colossenses 3:13, 14"),

        s(64, "helena", "Como demonstrar bondade?",
            "Vida cristã e valores", "Fácil",
            "Helena gostaria de tornar o ambiente ao seu redor mais agradável.",
            "Conversar sobre bondade e consideração pelos outros.",
            "Efésios 4:32", "Gálatas 6:10"),

        s(65, "helena", "Será que o mundo terá paz?",
            "Esperança e futuro", "Médio",
            "Helena está preocupada com guerras e conflitos entre as pessoas.",
            "Apresentar a promessa bíblica de paz duradoura.",
            "Salmo 46:9", "Isaías 2:4"),

        s(66, "helena", "Deus percebe o que fazemos?",
            "Deus e criação", "Fácil",
            "Helena pergunta se Deus realmente observa a vida das pessoas.",
            "Mostrar que Deus conhece e valoriza cada pessoa.",
            "Hebreus 4:13", "Salmo 139:1-3"),

        // ANDRÉ

        s(67, "andre", "Como proteger os filhos de más influências?",
            "Família e relacionamentos", "Difícil",
            "André está preocupado com as influências que os filhos encontram na escola e na internet.",
            "Conversar sobre orientação, diálogo e boas companhias.",
            "Provérbios 13:20", "Deuteronômio 6:6, 7"),

        s(68, "andre", "Como ser um bom exemplo para os filhos?",
            "Família e relacionamentos", "Médio",
            "André percebe que os filhos observam suas atitudes e deseja melhorar como pai.",
            "Mostrar a importância do exemplo e da coerência.",
            "Provérbios 20:7", "Efésios 6:4"),

        s(69, "andre", "Como lidar com preocupações financeiras?",
            "Sentimentos e dificuldades", "Médio",
            "André está preocupado com as despesas da família e o futuro financeiro.",
            "Apresentar conselhos bíblicos sobre equilíbrio e confiança em Deus.",
            "Mateus 6:31-34", "Hebreus 13:5"),

        s(70, "andre", "O que ensinar aos filhos sobre Deus?",
            "Bíblia e fé", "Médio",
            "André quer ajudar os filhos a desenvolver respeito e amor por Deus.",
            "Conversar sobre como ensinar princípios bíblicos no dia a dia.",
            "Deuteronômio 6:6, 7", "Salmo 78:4"),

        s(71, "andre", "Como fortalecer o casamento?",
            "Família e relacionamentos", "Difícil",
            "André sente que as responsabilidades estão afastando o casal.",
            "Apresentar princípios de amor, comunicação e respeito.",
            "1 Coríntios 13:4-7", "Efésios 5:33"),

        s(72, "andre", "Que futuro meus filhos terão?",
            "Esperança e futuro", "Médio",
            "André se preocupa com o mundo que seus filhos encontrarão quando crescerem.",
            "Apresentar a esperança bíblica de um futuro seguro.",
            "Salmo 37:10, 11", "Apocalipse 21:3, 4"),

        // CAMILA

        s(73, "camila", "Por onde começar a ler a Bíblia?",
            "Bíblia e fé", "Fácil",
            "Camila quer conhecer a Bíblia, mas não sabe como começar.",
            "Sugerir uma maneira simples de iniciar o estudo bíblico.",
            "Salmo 119:105", "João 17:3"),

        s(74, "camila", "Quem escreveu a Bíblia?",
            "Bíblia e fé", "Médio",
            "Camila pergunta como a Bíblia foi escrita e por que é considerada inspirada por Deus.",
            "Explicar de forma simples a inspiração das Escrituras.",
            "2 Pedro 1:20, 21", "2 Timóteo 3:16"),

        s(75, "camila", "Como saber se Deus me ama?",
            "Deus e criação", "Fácil",
            "Camila gostaria de saber se Deus realmente se importa com pessoas comuns.",
            "Apresentar exemplos do amor e do interesse de Deus pelas pessoas.",
            "1 João 4:8, 9", "Romanos 5:8"),

        s(76, "camila", "Por que Jesus é importante?",
            "Bíblia e fé", "Médio",
            "Camila conhece algumas histórias sobre Jesus, mas não entende sua importância.",
            "Explicar o papel de Jesus no propósito de Deus.",
            "João 3:16", "João 14:6"),

        s(77, "camila", "Como desenvolver fé?",
            "Vida cristã e valores", "Médio",
            "Camila quer ter mais confiança nas promessas de Deus.",
            "Mostrar como a fé pode crescer por meio do conhecimento bíblico.",
            "Romanos 10:17", "Hebreus 11:1"),

        s(78, "camila", "Por que ler a Bíblia todos os dias?",
            "Bíblia e fé", "Fácil",
            "Camila pergunta se precisa estudar a Bíblia regularmente.",
            "Mostrar os benefícios de criar uma rotina de leitura bíblica.",
            "Josué 1:8", "Salmo 1:2, 3"),

        // RAFAEL

        s(79, "rafael", "A violência vai acabar?",
            "Esperança e futuro", "Fácil",
            "Rafael acredita que a violência está tão presente que nunca vai desaparecer.",
            "Apresentar promessas bíblicas sobre o fim da violência.",
            "Salmo 37:10, 11", "Isaías 2:4"),

        s(80, "rafael", "Por que existem tantas guerras?",
            "Deus e criação", "Difícil",
            "Rafael questiona por que a humanidade não consegue viver em paz.",
            "Conversar sobre as causas dos conflitos e a esperança bíblica.",
            "Tiago 4:1, 2", "Salmo 46:9"),

        s(81, "rafael", "É possível confiar nas pessoas?",
            "Família e relacionamentos", "Médio",
            "Rafael já foi decepcionado e tem dificuldade para confiar nos outros.",
            "Conversar sobre prudência, confiança e amizade.",
            "Provérbios 3:5", "Provérbios 17:17"),

        s(82, "rafael", "A Bíblia fala sobre os últimos dias?",
            "Esperança e futuro", "Difícil",
            "Rafael pergunta se os acontecimentos atuais têm relação com profecias bíblicas.",
            "Examinar com equilíbrio os sinais mencionados por Jesus.",
            "Mateus 24:3-8", "2 Timóteo 3:1-5"),

        s(83, "rafael", "Como encontrar segurança?",
            "Sentimentos e dificuldades", "Médio",
            "Rafael está preocupado com a segurança de sua família.",
            "Apresentar pensamentos bíblicos que oferecem consolo e esperança.",
            "Salmo 4:8", "Provérbios 18:10"),

        s(84, "rafael", "Quem pode resolver os problemas do mundo?",
            "Esperança e futuro", "Difícil",
            "Rafael não acredita que os governos humanos consigam resolver os problemas mundiais.",
            "Conversar sobre o Reino de Deus e o que ele realizará.",
            "Daniel 2:44", "Mateus 6:9, 10"),

        // SÔNIA

        s(85, "sonia", "Qual é o propósito da vida?",
            "Deus e criação", "Médio",
            "Sônia gostaria de entender por que estamos vivos e se nossa existência tem significado.",
            "Apresentar o propósito de Deus para a humanidade.",
            "Apocalipse 4:11", "Eclesiastes 12:13"),

        s(86, "sonia", "Como conhecer melhor a Deus?",
            "Deus e criação", "Fácil",
            "Sônia acredita em Deus, mas gostaria de conhecê-lo melhor.",
            "Mostrar como a Bíblia revela as qualidades de Deus.",
            "João 17:3", "Êxodo 34:6, 7"),

        s(87, "sonia", "Deus tem um nome?",
            "Bíblia e fé", "Médio",
            "Sônia sempre chamou Deus de Senhor, mas quer saber se ele tem um nome pessoal.",
            "Examinar o que a Bíblia ensina sobre o nome de Deus.",
            "Salmo 83:18", "Êxodo 3:15"),

        s(88, "sonia", "O que é o Reino de Deus?",
            "Esperança e futuro", "Médio",
            "Sônia já ouviu falar do Reino de Deus, mas não sabe exatamente o que ele representa.",
            "Explicar o Reino de Deus como governo celestial.",
            "Daniel 2:44", "Mateus 6:9, 10"),

        s(89, "sonia", "Por que Deus criou a Terra?",
            "Deus e criação", "Médio",
            "Sônia pergunta se a Terra foi criada apenas para a humanidade viver por um tempo.",
            "Apresentar o propósito de Deus para a Terra e a humanidade.",
            "Isaías 45:18", "Salmo 37:29"),

        s(90, "sonia", "O que é a verdadeira felicidade?",
            "Vida cristã e valores", "Fácil",
            "Sônia acredita que muitas pessoas procuram felicidade nas coisas materiais.",
            "Conversar sobre a felicidade relacionada à amizade com Deus.",
            "Mateus 5:3", "Atos 20:35"),

        // SITUAÇÕES EXTRAS — DESAFIOS VARIADOS

        s(91, "mariana", "Como lidar com a solidão?",
            "Sentimentos e dificuldades", "Difícil",
            "Mariana sente que está sozinha mesmo quando está rodeada de pessoas.",
            "Demonstrar empatia e apresentar consolo e esperança bíblica.",
            "Salmo 25:16", "Hebreus 13:5"),

        s(92, "roberto", "Por que devemos perdoar?",
            "Vida cristã e valores", "Médio",
            "Roberto acredita que perdoar alguém que errou é demonstrar fraqueza.",
            "Mostrar o valor do perdão segundo os ensinamentos de Jesus.",
            "Mateus 6:14, 15", "Colossenses 3:13"),

        s(93, "ana", "Deus pode me dar forças?",
            "Sentimentos e dificuldades", "Fácil",
            "Ana sente que não tem forças emocionais para enfrentar uma fase difícil.",
            "Apresentar promessas bíblicas de apoio e consolo.",
            "Isaías 41:10", "Salmo 46:1"),

        s(94, "paulo", "A Bíblia é contra o pensamento crítico?",
            "Bíblia e fé", "Difícil",
            "Paulo acredita que ter fé significa aceitar tudo sem questionar.",
            "Mostrar que a Bíblia incentiva a examinar e avaliar os ensinamentos.",
            "Atos 17:11", "1 Tessalonicenses 5:21"),

        s(95, "lucas", "Como ter esperança em tempos difíceis?",
            "Esperança e futuro", "Médio",
            "Lucas está desanimado com notícias ruins e acontecimentos preocupantes.",
            "Apresentar promessas bíblicas que dão esperança.",
            "Romanos 15:4", "Apocalipse 21:4"),

        s(96, "fernanda", "Como ensinar os filhos a respeitar os outros?",
            "Família e relacionamentos", "Médio",
            "Fernanda percebe que os filhos estão tendo dificuldades para demonstrar respeito.",
            "Apresentar princípios bíblicos sobre consideração e amor ao próximo.",
            "Mateus 7:12", "Filipenses 2:3, 4"),

        s(97, "carlos", "Existe alguma esperança para a Terra?",
            "Esperança e futuro", "Fácil",
            "Carlos está preocupado com a destruição ambiental e o futuro do planeta.",
            "Mostrar o propósito bíblico de Deus para a Terra.",
            "Eclesiastes 1:4", "Salmo 37:29"),

        s(98, "gabriel", "Como resistir às tentações?",
            "Vida cristã e valores", "Difícil",
            "Gabriel enfrenta situações em que sente pressão para fazer coisas que considera erradas.",
            "Conversar sobre autocontrole e força para fazer o que é correto.",
            "1 Coríntios 10:13", "Tiago 4:7"),

        s(99, "patricia", "Como lidar com o estresse?",
            "Sentimentos e dificuldades", "Médio",
            "Patrícia sente que a pressão profissional está afetando sua tranquilidade.",
            "Apresentar conselhos bíblicos sobre equilíbrio e paz interior.",
            "Mateus 11:28-30", "Filipenses 4:6, 7"),

        s(100, "sonia", "Será que Deus vai cumprir suas promessas?",
            "Esperança e futuro", "Difícil",
            "Sônia acredita nas promessas bíblicas, mas gostaria de entender por que pode confiar nelas.",
            "Mostrar motivos bíblicos para confiar no cumprimento das promessas de Deus.",
            "Números 23:19", "Josué 23:14")
    )
}
