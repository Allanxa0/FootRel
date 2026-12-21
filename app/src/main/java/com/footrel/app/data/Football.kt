package com.footrel.app.data

import java.time.LocalDateTime

/** The five major European leagues offered on the home screen. */
enum class League(val displayName: String, val abbreviation: String) {
    PremierLeague("Premier League", "PL"),
    LaLiga("LaLiga", "LL"),
    SerieA("Serie A", "SA"),
    Bundesliga("Bundesliga", "BL"),
    Ligue1("Ligue 1", "L1"),
}

data class Team(val name: String, val code: String)

data class Score(val home: Int, val away: Int)

sealed interface MatchStatus {
    data object Upcoming : MatchStatus
    data class Live(val minute: Int, val score: Score) : MatchStatus
    data class Finished(val score: Score) : MatchStatus
}

data class Match(
    val id: String,
    /** Null for national team matches. */
    val league: League?,
    val home: Team,
    val away: Team,
    val status: MatchStatus,
    val kickoff: LocalDateTime,
)
