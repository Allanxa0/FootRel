package com.footrel.app.data

/** Contract for match data. Implementations throw [java.io.IOException] when the data cannot be loaded. */
interface MatchRepository {
    suspend fun matches(league: League): List<Match>
}
