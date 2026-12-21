package com.footrel.app.data


/** Temporary catalog of followable sides until the backend provides it. */
object FollowSamples {
    val clubs = listOf(
        "ARS:Arsenal", "CHE:Chelsea", "LIV:Liverpool", "MCI:Man City", "MUN:Man United",
        "TOT:Tottenham", "RMA:Real Madrid", "BAR:Barcelona", "ATM:Atlético", "JUV:Juventus",
        "INT:Inter", "MIL:Milan", "BAY:Bayern", "BVB:Dortmund", "PSG:PSG",
    ).map(::team)

    val nations = listOf(
        "ARG:Argentina", "BRA:Brasil", "COL:Colombia", "MEX:México", "URU:Uruguay",
        "USA:Estados Unidos", "ESP:España", "FRA:Francia", "ENG:Inglaterra", "GER:Alemania",
        "ITA:Italia", "POR:Portugal", "NED:Países Bajos", "MAR:Marruecos", "JPN:Japón",
    ).map(::team)

    private fun team(entry: String) = Team(entry.substringAfter(':'), entry.substringBefore(':'))
}
