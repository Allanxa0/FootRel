package com.footrel.app.data

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.delay

/**
 * Stand-in until the real data source exists. Teams are real, but fixtures and scores are
 * made up and shift with today's date; they must never be presented as real results.
 */
class SampleMatchRepository : MatchRepository {

    override suspend fun matches(league: League): List<Match> {
        // Simulated latency so the loading state is visible during design work.
        delay(350)
        val t = teams.getValue(league)
        val today = LocalDate.now()

        fun at(days: Long, hour: Int, minute: Int): LocalDateTime =
            LocalDateTime.of(today.plusDays(days), LocalTime.of(hour, minute))

        fun match(n: Int, home: Int, away: Int, status: MatchStatus, kickoff: LocalDateTime) =
            Match("${league.name}-$n", league, t[home], t[away], status, kickoff)

        return listOf(
            match(1, 0, 1, MatchStatus.Live(67, Score(2, 1)), at(0, 19, 0)),
            match(2, 2, 3, MatchStatus.Live(23, Score(0, 0)), at(0, 20, 0)),
            match(3, 4, 5, MatchStatus.Upcoming, at(0, 21, 0)),
            match(4, 6, 7, MatchStatus.Upcoming, at(1, 18, 30)),
            match(5, 1, 2, MatchStatus.Upcoming, at(2, 20, 0)),
            match(6, 3, 0, MatchStatus.Upcoming, at(3, 16, 0)),
            match(7, 5, 7, MatchStatus.Finished(Score(3, 1)), at(-1, 20, 0)),
        )
    }

    private val teams: Map<League, List<Team>> = mapOf(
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
}
