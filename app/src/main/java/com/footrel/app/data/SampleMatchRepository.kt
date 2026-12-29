package com.footrel.app.data

import java.io.IOException
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/**
 * Stand-in until the real data source exists. Teams are real, but fixtures and scores are
 * made up and shift with today's date; they must never be presented as real results.
 */
class SampleMatchRepository(
    private val now: () -> LocalDateTime = LocalDateTime::now,
) : MatchRepository {
    private val started = now()

    override suspend fun matches(league: League): List<Match> {
        // Simulated latency so the loading state is visible during design work.
        delay(350)
        val t = FollowSamples.leagues.getValue(league)
        val today = now().toLocalDate()

        fun at(days: Long, hour: Int, minute: Int): LocalDateTime =
            LocalDateTime.of(today.plusDays(days), LocalTime.of(hour, minute))

        fun match(n: Int, home: Int, away: Int, status: MatchStatus, kickoff: LocalDateTime) =
            Match("${league.name}-$n", league, t[home], t[away], status, kickoff)

        return listOf(
            match(1, 0, 1, live(1, Score(2, 1)), at(0, 19, 0)),
            match(2, 2, 3, live(2, Score(0, 0)), at(0, 20, 0)),
            match(3, 4, 5, MatchStatus.Upcoming, at(0, 21, 0)),
            match(4, 6, 7, MatchStatus.Upcoming, at(1, 18, 30)),
            match(5, 1, 2, MatchStatus.Upcoming, at(2, 20, 0)),
            match(6, 3, 0, MatchStatus.Upcoming, at(3, 16, 0)),
            match(7, 5, 7, MatchStatus.Finished(Score(3, 1)), at(-1, 20, 0)),
        )
    }

    override suspend fun nationalMatches(): List<Match> {
        val nations = FollowSamples.nations.associateBy { it.code }
        val kickoff = now().toLocalDate().atTime(20, 0)
        return listOf("ARG-BRA", "COL-URU", "ESP-FRA", "MEX-USA", "ENG-GER").mapIndexed { day, pair ->
            val (home, away) = pair.split('-').map(nations::getValue)
            Match("nations-$pair", null, home, away, MatchStatus.Upcoming, kickoff.plusDays(day + 1L))
        }
    }

    /** Sample live matches follow the real clock, so they reach full time while the app is open. */
    private fun live(n: Int, score: Score): MatchStatus {
        val minute = LiveStart.getValue(n) + Duration.between(started, now()).toMinutes()
        return if (minute >= 90) MatchStatus.Finished(score) else MatchStatus.Live(minute.toInt(), score)
    }

    override suspend fun form(team: Team): List<FormMatch> = results(leagueOf(team), team)

    private fun leagueOf(team: Team): League? =
        FollowSamples.leagues.entries.find { team in it.value }?.key

    // Every player and figure here is invented test data.
    override suspend fun detail(id: String): MatchDetail {
        val all = if (id.startsWith("nations")) nationalMatches()
        else matches(League.valueOf(id.substringBeforeLast('-')))
        val match = all.firstOrNull { it.id == id } ?: throw IOException("Unknown match")
        val home = lineup(
            starters = "Silva Rojas Vega Mora Ruiz Cruz Soto Lara Paz Ríos Gil",
            bench = "Luna Sanz Vidal Pons Mena Cano Ortiz",
            formation = listOf(4, 2, 3, 1),
            coach = "Mario Duarte",
            unavailable = listOf(
                "Blanco" to AbsenceReason.Injured,
                "Campos" to AbsenceReason.Suspended,
                "Nieto" to AbsenceReason.Injured,
            ),
        )
        val away = lineup(
            starters = "Costa Weber Rossi Dubois Smith Jansen Novak Kovac Berg Moreau Kane",
            bench = "Hart Lind Roux Fabre Wolf Stein",
            formation = listOf(4, 3, 3),
            coach = "Klaus Reiter",
            unavailable = listOf("Keller" to AbsenceReason.Injured, "Brandt" to AbsenceReason.Injured),
        )
        val table = match.league?.let { standings(it) }.orEmpty()
        val homeForm = results(match.league, match.home)
        val awayForm = results(match.league, match.away)
        val score = when (val status = match.status) {
            is MatchStatus.Live -> status.score
            is MatchStatus.Finished -> status.score
            MatchStatus.Upcoming -> null
        }
        if (score == null) {
            return MatchDetail(match, emptyList(), home, away, emptyList(), table, homeForm, awayForm)
        }

        // Events are placed by the starting minute so they do not move as the clock advances.
        val last = LiveStart[id.substringAfterLast('-').toIntOrNull()] ?: 90
        fun goals(count: Int, isHome: Boolean, team: Lineup) = List(count) {
            val minute = last * (it + 1) / (count + 1)
            MatchEvent(minute, isHome, EventType.Goal, team.starters[10 - it % 2].name, team.starters[7].name)
        }
        val events = goals(score.home, true, home) + goals(score.away, false, away) +
            MatchEvent(last / 2, false, EventType.Yellow, away.starters[5].name) +
            MatchEvent(last * 3 / 4, true, EventType.Substitution, home.bench[0].name, home.starters[6].name) +
            MatchEvent(last * 4 / 5, false, EventType.Substitution, away.bench[0].name, away.starters[6].name) +
            MatchEvent(last * 9 / 10, true, EventType.Yellow, home.starters[2].name)
        val detail = MatchDetail(
            match, events.sortedBy { it.minute }, home, away, sampleStats(), table, homeForm, awayForm,
        )
        return detail.copy(ratings = detail.playersWhoPlayed().associate { it.key to rating(it) })
    }

    /** Invented results against other sides of the same competition. */
    private fun results(league: League?, team: Team): List<FormMatch> {
        val pool = league?.let { FollowSamples.leagues.getValue(it) } ?: FollowSamples.nations
        val scores = listOf(2 to 0, 1 to 1, 0 to 2, 3 to 1, 2 to 1)
        val seed = team.code.hashCode().mod(scores.size)
        return pool.filterNot { it.code == team.code }.take(scores.size).mapIndexed { i, opponent ->
            val (scored, conceded) = scores[(seed + i) % scores.size]
            FormMatch(opponent, scored, conceded)
        }
    }

    private fun rating(p: Participant): Double {
        val base = 6.0 + (p.key.number * 7 + if (p.key.home) 3 else 0).mod(10) / 10.0
        val total = base + p.goals * 1.3 + p.assists * 0.7 - p.yellows * 0.3 - p.reds * 1.5
        return (total.coerceIn(4.0, 9.9) * 10).roundToInt() / 10.0
    }

    private fun sampleStats(): List<StatPair> = listOf(
        Stat.Possession to (56 to 44), Stat.ExpectedGoals to (1.84 to 1.21), Stat.DuelsWon to (52 to 48),
        Stat.Shots to (12 to 8), Stat.ShotsOnTarget to (5 to 3), Stat.ShotsBlocked to (3 to 2),
        Stat.ShotsInsideBox to (9 to 5), Stat.Corners to (6 to 4), Stat.Offsides to (2 to 3),
        Stat.Tackles to (14 to 17), Stat.Clearances to (11 to 19), Stat.Interceptions to (7 to 9),
        Stat.AerialDuelsWon to (47 to 53), Stat.Passes to (472 to 391), Stat.PassAccuracy to (87 to 81),
        Stat.Crosses to (13 to 9), Stat.Fouls to (9 to 13), Stat.YellowCards to (1 to 3), Stat.RedCards to (0 to 0),
    ).map { (stat, pair) -> StatPair(stat, pair.first.toDouble(), pair.second.toDouble()) }

    /** Invented table that follows the roster order; the zones mimic a short league. */
    override suspend fun standings(league: League): List<StandingRow> {
        // Won, drawn, lost, goals for, goals against after 14 rounds.
        val results = listOf(
            listOf(10, 3, 1, 31, 11), listOf(9, 3, 2, 27, 13), listOf(8, 4, 2, 25, 14), listOf(7, 4, 3, 22, 15),
            listOf(6, 3, 5, 19, 18), listOf(4, 4, 6, 16, 20), listOf(3, 3, 8, 13, 24), listOf(1, 4, 9, 10, 30),
        )
        val sides = FollowSamples.leagues.getValue(league)
        return sides.mapIndexed { i, team ->
            val (won, drawn, lost, scored, conceded) = results[i]
            val zone = when {
                i < 4 -> StandingZone.Champions
                i == 4 -> StandingZone.Europa
                i >= sides.size - 2 -> StandingZone.Relegation
                else -> null
            }
            StandingRow(i + 1, team, won + drawn + lost, won, drawn, lost, scored, conceded, zone)
        }
    }

    private fun lineup(
        starters: String,
        bench: String,
        formation: List<Int>,
        coach: String,
        unavailable: List<Pair<String, AbsenceReason>>,
    ): Lineup {
        fun players(names: String, first: Int) = names.split(' ').mapIndexed { i, name -> Player(first + i, name) }
        val absences = unavailable.mapIndexed { i, (name, reason) -> Absence(Player(30 + i, name), reason) }
        return Lineup(players(starters, 1), formation, players(bench, 12), absences, coach)
    }

    private companion object {
        /** Minute of each sample live match when the app started. */
        val LiveStart = mapOf(1 to 67, 2 to 23)
    }
}
