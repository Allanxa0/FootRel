package com.footrel.app.data

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/** Contract for match data. Implementations throw [java.io.IOException] when the data cannot be loaded. */
interface MatchRepository {
    suspend fun matches(league: League): List<Match>
    suspend fun nationalMatches(): List<Match>
    suspend fun detail(id: String): MatchDetail
    suspend fun standings(league: League): List<StandingRow>

    /** Latest results of a team, newest first. */
    suspend fun form(team: Team): List<FormMatch>

    /** Every competition at once. Backend: replace with a single request filtered by date. */
    suspend fun allMatches(): List<Match> = coroutineScope {
        val leagues = League.entries.map { async { matches(it) } }
        leagues.awaitAll().flatten() + nationalMatches()
    }
}
