package com.footrel.app.data

import java.time.LocalDateTime

enum class NewsCategory { Leagues, Transfers, NationalTeams }

data class NewsItem(
    val id: String,
    val category: NewsCategory,
    val title: String,
    val summary: String,
    val publishedAt: LocalDateTime,
)

/**
 * Football news. Implementations throw [java.io.IOException] when the feed cannot be loaded.
 *
 * Backend: serve a paged feed, newest first, with the source name, an image URL and a link to
 * the full article from a licensed news provider.
 */
interface NewsRepository {
    suspend fun latest(): List<NewsItem>
}

/** Placeholder stories. They are deliberately generic so they cannot pass as real news. */
class SampleNewsRepository : NewsRepository {
    override suspend fun latest(): List<NewsItem> {
        val now = LocalDateTime.now()
        fun item(n: Int, category: NewsCategory, title: String, summary: String) =
            NewsItem("news-$n", category, title, summary, now.minusHours(n * 3L))
        return listOf(
            item(1, NewsCategory.Leagues, "Ejemplo: así llega la nueva jornada", "Texto de muestra para el resumen de los partidos más esperados de la semana."),
            item(2, NewsCategory.Transfers, "Ejemplo: se mueve el mercado de fichajes", "Texto de muestra para una noticia sobre altas, bajas y cesiones."),
            item(3, NewsCategory.NationalTeams, "Ejemplo: convocatoria de la selección", "Texto de muestra para la lista de convocados y sus novedades."),
            item(4, NewsCategory.Leagues, "Ejemplo: la pelea por el liderato", "Texto de muestra sobre la clasificación y los próximos duelos directos."),
            item(5, NewsCategory.NationalTeams, "Ejemplo: calendario internacional", "Texto de muestra con las próximas fechas de selecciones."),
        )
    }
}
