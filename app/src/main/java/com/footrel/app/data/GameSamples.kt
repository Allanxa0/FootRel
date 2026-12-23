package com.footrel.app.data

/** The first option of [options] is the right one; screens shuffle them. */
data class TriviaQuestion(val text: LocalizedText, val options: List<LocalizedText>)

/** Clues go from hardest to easiest. The first name of [options] is the player. */
data class PlayerRiddle(val clues: List<LocalizedText>, val options: List<String>)

/** Temporary question bank until the backend provides it. */
object GameSamples {
    val trivia = listOf(
        TriviaQuestion(
            LocalizedText("¿Qué selección ha ganado más Mundiales masculinos?", "Which nation has won the most men's World Cups?"),
            listOf(
                LocalizedText("Brasil", "Brazil"),
                LocalizedText("Alemania", "Germany"),
                LocalizedText("Italia", "Italy"),
                LocalizedText("Argentina", "Argentina"),
            ),
        ),
        TriviaQuestion(
            LocalizedText("¿Dónde se jugó el primer Mundial, en 1930?", "Where was the first World Cup played, in 1930?"),
            listOf(
                LocalizedText("Uruguay", "Uruguay"),
                LocalizedText("Italia", "Italy"),
                LocalizedText("Brasil", "Brazil"),
                LocalizedText("Francia", "France"),
            ),
        ),
        TriviaQuestion(
            LocalizedText("¿Quién ganó el Mundial de 2022?", "Who won the 2022 World Cup?"),
            listOf(
                LocalizedText("Argentina", "Argentina"),
                LocalizedText("Francia", "France"),
                LocalizedText("Croacia", "Croatia"),
                LocalizedText("Brasil", "Brazil"),
            ),
        ),
        TriviaQuestion(
            LocalizedText("¿Quién ganó el Mundial de 2014?", "Who won the 2014 World Cup?"),
            listOf(
                LocalizedText("Alemania", "Germany"),
                LocalizedText("Argentina", "Argentina"),
                LocalizedText("España", "Spain"),
                LocalizedText("Países Bajos", "Netherlands"),
            ),
        ),
        TriviaQuestion(
            LocalizedText("¿Qué selección fue campeona del mundo en 2010?", "Which nation became world champion in 2010?"),
            listOf(
                LocalizedText("España", "Spain"),
                LocalizedText("Países Bajos", "Netherlands"),
                LocalizedText("Alemania", "Germany"),
                LocalizedText("Uruguay", "Uruguay"),
            ),
        ),
        TriviaQuestion(
            LocalizedText("¿Qué club ha ganado más veces la Copa de Europa / Champions League?", "Which club has won the European Cup / Champions League the most?"),
            listOf(
                LocalizedText("Real Madrid", "Real Madrid"),
                LocalizedText("Milan", "Milan"),
                LocalizedText("Liverpool", "Liverpool"),
                LocalizedText("Bayern", "Bayern"),
            ),
        ),
        TriviaQuestion(
            LocalizedText("¿Cuántos jugadores de un equipo empiezan un partido?", "How many players of a team start a match?"),
            listOf(
                LocalizedText("11", "11"),
                LocalizedText("10", "10"),
                LocalizedText("12", "12"),
                LocalizedText("9", "9"),
            ),
        ),
        TriviaQuestion(
            LocalizedText("¿A qué distancia está el punto penal de la línea de gol?", "How far is the penalty spot from the goal line?"),
            listOf(
                LocalizedText("Unos 11 metros", "About 11 meters"),
                LocalizedText("Unos 9 metros", "About 9 meters"),
                LocalizedText("Unos 13 metros", "About 13 meters"),
                LocalizedText("Unos 16 metros", "About 16 meters"),
            ),
        ),
        TriviaQuestion(
            LocalizedText("¿Cómo se llama marcar tres goles en un partido?", "What is scoring three goals in one match called?"),
            listOf(
                LocalizedText("Hat-trick", "Hat-trick"),
                LocalizedText("Póker", "Haul of four"),
                LocalizedText("Doblete", "Brace"),
                LocalizedText("Triplete", "Treble"),
            ),
        ),
        TriviaQuestion(
            LocalizedText("¿En qué club es local el estadio Camp Nou?", "Which club calls the Camp Nou home?"),
            listOf(
                LocalizedText("Barcelona", "Barcelona"),
                LocalizedText("Real Madrid", "Real Madrid"),
                LocalizedText("Valencia", "Valencia"),
                LocalizedText("Sevilla", "Sevilla"),
            ),
        ),
    )

    val players = listOf(
        PlayerRiddle(
            listOf(
                LocalizedText("Nací en Brasil y fui delantero.", "I was born in Brazil and played up front."),
                LocalizedText("Brillé durante años en el Santos.", "I shone for Santos for years."),
                LocalizedText("Gané tres Mundiales.", "I won three World Cups."),
            ),
            listOf("Pelé", "Romário", "Ronaldo Nazário", "Garrincha"),
        ),
        PlayerRiddle(
            listOf(
                LocalizedText("Soy argentino y jugué con el número 10.", "I am Argentine and wore the number 10."),
                LocalizedText("Soy ídolo del Napoli.", "I am a Napoli idol."),
                LocalizedText("Fui capitán campeón del mundo en 1986.", "I captained my country to the 1986 World Cup."),
            ),
            listOf("Diego Maradona", "Juan Román Riquelme", "Mario Kempes", "Gabriel Batistuta"),
        ),
        PlayerRiddle(
            listOf(
                LocalizedText("Debuté como profesional en el Barcelona.", "I made my professional debut at Barcelona."),
                LocalizedText("Tengo ocho Balones de Oro.", "I have eight Ballon d'Or awards."),
                LocalizedText("Gané el Mundial de 2022.", "I won the 2022 World Cup."),
            ),
            listOf("Lionel Messi", "Neymar", "Andrés Iniesta", "Ángel Di María"),
        ),
        PlayerRiddle(
            listOf(
                LocalizedText("Jugué en el Manchester United.", "I played for Manchester United."),
                LocalizedText("Después fui figura del Real Madrid.", "I then starred for Real Madrid."),
                LocalizedText("Gané la Eurocopa 2016 con Portugal.", "I won Euro 2016 with Portugal."),
            ),
            listOf("Cristiano Ronaldo", "Luís Figo", "Nani", "Pepe"),
        ),
        PlayerRiddle(
            listOf(
                LocalizedText("Fui mediocampista francés.", "I was a French midfielder."),
                LocalizedText("Marqué dos goles de cabeza en la final de 1998.", "I scored two headers in the 1998 final."),
                LocalizedText("Como técnico gané tres Champions seguidas.", "As a coach I won three straight Champions Leagues."),
            ),
            listOf("Zinedine Zidane", "Thierry Henry", "Michel Platini", "Didier Deschamps"),
        ),
        PlayerRiddle(
            listOf(
                LocalizedText("Soy brasileño y conocido por mi sonrisa.", "I am Brazilian and famous for my smile."),
                LocalizedText("Maravillé en el Barcelona.", "I dazzled at Barcelona."),
                LocalizedText("Gané el Balón de Oro en 2005.", "I won the 2005 Ballon d'Or."),
            ),
            listOf("Ronaldinho", "Rivaldo", "Kaká", "Robinho"),
        ),
        PlayerRiddle(
            listOf(
                LocalizedText("Soy portero italiano.", "I am an Italian goalkeeper."),
                LocalizedText("Soy leyenda de la Juventus.", "I am a Juventus legend."),
                LocalizedText("Fui campeón del mundo en 2006.", "I was a world champion in 2006."),
            ),
            listOf("Gianluigi Buffon", "Dino Zoff", "Francesco Toldo", "Walter Zenga"),
        ),
        PlayerRiddle(
            listOf(
                LocalizedText("Soy mediocampista español.", "I am a Spanish midfielder."),
                LocalizedText("Me formé en La Masia.", "I came through La Masia."),
                LocalizedText("Marqué el gol de la final del Mundial 2010.", "I scored the winner in the 2010 World Cup final."),
            ),
            listOf("Andrés Iniesta", "Xavi Hernández", "Cesc Fàbregas", "David Silva"),
        ),
    )
}
