package com.footrel.app.data


enum class EventType { Goal, Yellow, Red, Substitution }

/** [detail] is the assisting player for a goal, or the player leaving the pitch for a substitution. */
data class MatchEvent(
    val minute: Int,
    val home: Boolean,
    val type: EventType,
    val player: String,
    val detail: String? = null,
)

data class Player(val number: Int, val name: String)

enum class AbsenceReason { Injured, Suspended }

data class Absence(val player: Player, val reason: AbsenceReason)

/**
 * [starters] go from goalkeeper to forwards. [formation] counts the outfield players of each
 * line from defence to attack, for example 4-2-3-1.
 */
data class Lineup(
    val starters: List<Player>,
    val formation: List<Int>,
    val bench: List<Player>,
    val unavailable: List<Absence>,
    val coach: String,
) {
    init {
        require(starters.size == 11 && formation.sum() == 10) { "A lineup needs 11 players matching its formation" }
    }
}

enum class StatGroup { General, Attack, Defense, Passing, Discipline }

enum class StatKind { Count, Percent, Decimal }

/** A match statistic. When [lowerIsBetter] is set, the smaller value is the one that leads. */
enum class Stat(
    val group: StatGroup,
    val kind: StatKind = StatKind.Count,
    val lowerIsBetter: Boolean = false,
) {
    Possession(StatGroup.General, StatKind.Percent),
    ExpectedGoals(StatGroup.General, StatKind.Decimal),
    DuelsWon(StatGroup.General, StatKind.Percent),
    Shots(StatGroup.Attack),
    ShotsOnTarget(StatGroup.Attack),
    ShotsBlocked(StatGroup.Attack),
    ShotsInsideBox(StatGroup.Attack),
    Corners(StatGroup.Attack),
    Offsides(StatGroup.Attack, lowerIsBetter = true),
    Tackles(StatGroup.Defense),
    Clearances(StatGroup.Defense),
    Interceptions(StatGroup.Defense),
    AerialDuelsWon(StatGroup.Defense, StatKind.Percent),
    Passes(StatGroup.Passing),
    PassAccuracy(StatGroup.Passing, StatKind.Percent),
    Crosses(StatGroup.Passing),
    Fouls(StatGroup.Discipline, lowerIsBetter = true),
    YellowCards(StatGroup.Discipline, lowerIsBetter = true),
    RedCards(StatGroup.Discipline, lowerIsBetter = true),
}

data class StatPair(val stat: Stat, val home: Double, val away: Double) {
    /** True when the home side leads, false when the away side does, null on a tie. */
    val homeLeads: Boolean?
        get() = if (home == away) null else (home > away) != stat.lowerIsBetter
}

enum class StandingZone { Champions, Europa, Relegation }

data class StandingRow(
    val position: Int,
    val team: Team,
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val zone: StandingZone? = null,
) {
    val points: Int get() = won * 3 + drawn
    val goalDifference: Int get() = goalsFor - goalsAgainst
}

/** One recent result, seen from the side of the team it belongs to. */
data class FormMatch(val opponent: Team, val goalsFor: Int, val goalsAgainst: Int)

/** [standings] is empty when the match has no league table, as with national team matches. */
data class MatchDetail(
    val match: Match,
    val events: List<MatchEvent>,
    val home: Lineup,
    val away: Lineup,
    val stats: List<StatPair>,
    val standings: List<StandingRow>,
    /** Latest results of each side, newest first. */
    val homeForm: List<FormMatch>,
    val awayForm: List<FormMatch>,
    /** Performance rating out of ten of everyone who played; empty before kickoff. */
    val ratings: Map<PlayerKey, Double> = emptyMap(),
)

/** One player's part in one match. [on] and [off] are the minutes of their substitutions. */
data class Participant(
    val key: PlayerKey,
    val player: Player,
    val goals: Int,
    val assists: Int,
    val yellows: Int,
    val reds: Int,
    val on: Int?,
    val off: Int?,
)

/** Null when the lineup of that side has nobody with that number. */
fun MatchDetail.participant(key: PlayerKey): Participant? {
    val lineup = if (key.home) home else away
    val player = (lineup.starters + lineup.bench).find { it.number == key.number } ?: return null
    val side = events.filter { it.home == key.home }
    val own = side.filter { it.player == player.name }
    val substitutions = side.filter { it.type == EventType.Substitution }
    return Participant(
        key = key,
        player = player,
        goals = own.count { it.type == EventType.Goal },
        assists = side.count { it.type == EventType.Goal && it.detail == player.name },
        yellows = own.count { it.type == EventType.Yellow },
        reds = own.count { it.type == EventType.Red },
        on = substitutions.find { it.player == player.name }?.minute,
        off = substitutions.find { it.detail == player.name }?.minute,
    )
}

/** Starters and the substitutes who came on, home side first. */
fun MatchDetail.playersWhoPlayed(): List<Participant> = listOf(true, false).flatMap { isHome ->
    val lineup = if (isHome) home else away
    val starters = lineup.starters.map { PlayerKey(isHome, it.number) }
    val substitutes = lineup.bench.map { PlayerKey(isHome, it.number) }
    starters.mapNotNull(::participant) + substitutes.mapNotNull(::participant).filter { it.on != null }
}

/** Score at the break, counting goals up to minute 45. */
fun MatchDetail.halfTimeScore(): Score = Score(
    events.count { it.type == EventType.Goal && it.home && it.minute <= 45 },
    events.count { it.type == EventType.Goal && !it.home && it.minute <= 45 },
)

/** The player who scored more than anyone else in the match. */
data class TopScorer(val player: String, val home: Boolean, val goals: Int)

/** Null when nobody scored or several players share the lead. */
fun MatchDetail.topScorer(): TopScorer? {
    val scorers = events.filter { it.type == EventType.Goal }
        .groupingBy { it.home to it.player }
        .eachCount()
    val most = scorers.values.maxOrNull() ?: return null
    val (side, player) = scorers.filterValues { it == most }.keys.singleOrNull() ?: return null
    return TopScorer(player, side, most)
}
