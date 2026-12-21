package com.footrel.app.data

import java.io.IOException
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

    override suspend fun nationalMatches(): List<Match> {
        val nations = FollowSamples.nations.associateBy { it.code }
        val kickoff = LocalDate.now().atTime(20, 0)
        return listOf("ARG-BRA", "COL-URU", "ESP-FRA", "MEX-USA", "ENG-GER").mapIndexed { day, pair ->
            val (home, away) = pair.split('-').map(nations::getValue)
            Match("nations-$pair", null, home, away, MatchStatus.Upcoming, kickoff.plusDays(day + 1L))
        }
    }

    // Every player and figure here is invented test data.
    override suspend fun detail(id: String): MatchDetail {
        val all = if (id.startsWith("nations")) nationalMatches()
        else matches(League.valueOf(id.substringBeforeLast('-')))
        val match = all.firstOrNull { it.id == id } ?: throw IOException("Unknown match")
        val home = lineup("Silva Rojas Vega Mora Ruiz Cruz Soto Lara Paz Ríos Gil Luna Sanz Vidal")
        val away = lineup("Costa Weber Rossi Dubois Smith Jansen Novak Kovac Berg Moreau Kane Hart Lind Roux")
        val score = when (val status = match.status) {
            is MatchStatus.Live -> status.score
            is MatchStatus.Finished -> status.score
            MatchStatus.Upcoming -> null
        }
        if (score == null) return MatchDetail(match, emptyList(), home, away, emptyList())

        val last = (match.status as? MatchStatus.Live)?.minute ?: 90
        fun goals(count: Int, isHome: Boolean, team: Lineup) = List(count) {
            val minute = last * (it + 1) / (count + 1)
            MatchEvent(minute, isHome, EventType.Goal, team.starters[10 - it % 3].name)
        }
        val events = goals(score.home, true, home) + goals(score.away, false, away) +
            MatchEvent(last / 2, false, EventType.Yellow, away.starters[5].name) +
            MatchEvent(last * 3 / 4, true, EventType.Substitution, home.bench[0].name)
        val stats = listOf(56 to 44, 12 to 8, 5 to 3, 6 to 4, 9 to 13, 87 to 81)
        return MatchDetail(match, events.sortedBy { it.minute }, home, away, stats)
    }

    private fun lineup(names: String): Lineup {
        val players = names.split(' ').mapIndexed { i, name -> Player(i + 1, name) }
        return Lineup(players.take(11), players.drop(11))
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
