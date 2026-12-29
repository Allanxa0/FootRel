package com.footrel.app.data


/** Temporary catalog of followable sides until the backend provides it. */
object FollowSamples {
    val leagues: Map<League, List<Team>> = mapOf(
        League.PremierLeague to roster(
            "Arsenal" to "ARS", "Chelsea" to "CHE", "Man City" to "MCI", "Liverpool" to "LIV",
            "Man United" to "MUN", "Tottenham" to "TOT", "Newcastle" to "NEW", "Aston Villa" to "AVL",
        ),
        League.LaLiga to roster(
            "Real Madrid" to "RMA", "Barcelona" to "BAR", "Atlético" to "ATM", "Sevilla" to "SEV",
            "Real Sociedad" to "RSO", "Athletic" to "ATH", "Villarreal" to "VIL", "Betis" to "BET",
        ),
        League.SerieA to roster(
            "Inter" to "INT", "Milan" to "MIL", "Juventus" to "JUV", "Napoli" to "NAP",
            "Roma" to "ROM", "Lazio" to "LAZ", "Atalanta" to "ATA", "Fiorentina" to "FIO",
        ),
        League.Bundesliga to roster(
            "Bayern" to "BAY", "Dortmund" to "BVB", "Leverkusen" to "B04", "Leipzig" to "RBL",
            "Frankfurt" to "SGE", "Stuttgart" to "VFB", "Wolfsburg" to "WOB", "Freiburg" to "SCF",
        ),
        League.Ligue1 to roster(
            "PSG" to "PSG", "Marseille" to "OM", "Monaco" to "ASM", "Lyon" to "OL",
            "Lille" to "LIL", "Nice" to "NIC", "Lens" to "RCL", "Rennes" to "REN",
        ),
    )

    private fun roster(vararg pairs: Pair<String, String>): List<Team> =
        pairs.map { (name, code) -> Team(name, code) }

    val clubs: List<Team> = leagues.values.flatten()

    val nations = listOf(
        "ARG:Argentina", "BRA:Brasil", "COL:Colombia", "MEX:México", "URU:Uruguay",
        "USA:Estados Unidos", "ESP:España", "FRA:Francia", "ENG:Inglaterra", "GER:Alemania",
        "ITA:Italia", "POR:Portugal", "NED:Países Bajos", "MAR:Marruecos", "JPN:Japón",
    ).map(::team)

    private fun team(entry: String) = Team(entry.substringAfter(':'), entry.substringBefore(':'))
}
