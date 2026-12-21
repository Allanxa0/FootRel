package com.footrel.app.data


enum class EventType { Goal, Yellow, Red, Substitution }

data class MatchEvent(val minute: Int, val home: Boolean, val type: EventType, val player: String)

data class Player(val number: Int, val name: String)

/** [starters] go from goalkeeper to forwards in a 4-3-3. */
data class Lineup(val starters: List<Player>, val bench: List<Player>)

/** [stats] are home to away pairs, in the order of the stat_names resource. */
data class MatchDetail(
    val match: Match,
    val events: List<MatchEvent>,
    val home: Lineup,
    val away: Lineup,
    val stats: List<Pair<Int, Int>>,
)
