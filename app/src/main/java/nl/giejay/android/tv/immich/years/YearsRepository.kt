package nl.giejay.android.tv.immich.years

import arrow.core.Either
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import nl.giejay.android.tv.immich.api.ApiClient
import nl.giejay.android.tv.immich.api.model.TimeBucketSummary
import nl.giejay.android.tv.immich.api.util.ApiUtil
import nl.giejay.android.tv.immich.shared.prefs.ContentType
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

private const val THUMBNAIL_FORMAT = "thumbnail"

data class YearSummary(
    val year: Int,
    val photoCount: Int,
    val thumbnailUrl: String?,
)

@Singleton
class YearsRepository @Inject constructor(
    private val apiClientProvider: Provider<ApiClient>,
) {

    /** One summary per year that has photos, newest first. */
    suspend fun loadYears(): Either<String, List<YearSummary>> {
        val client = apiClientProvider.get()
        val buckets = when (val result = client.getTimeBuckets()) {
            is Either.Left -> return Either.Left(result.value)
            is Either.Right -> result.value
        }
        val counts = countPhotosByYear(buckets)
        val years = counts.keys.sortedDescending()
        return coroutineScope {
            val thumbnails = years.associateWith { year ->
                async { firstImageId(year) }
            }
            Either.Right(
                years.map { year ->
                    YearSummary(
                        year = year,
                        photoCount = counts.getValue(year),
                        thumbnailUrl = thumbnails.getValue(year).await()
                            ?.let { ApiUtil.getThumbnailUrl(it, THUMBNAIL_FORMAT) },
                    )
                },
            )
        }
    }

    private suspend fun firstImageId(year: Int): String? =
        apiClientProvider.get().listAssets(
            page = 1,
            pageCount = 1,
            fromDate = startOf(year),
            endDate = endOf(year),
            contentType = ContentType.IMAGE,
        ).getOrNull()?.assets?.firstOrNull()?.id

    private fun countPhotosByYear(buckets: List<TimeBucketSummary>): Map<Int, Int> =
        buckets
            .mapNotNull { bucket -> bucket.timeBucket.take(YEAR_DIGITS).toIntOrNull()?.let { it to bucket.count } }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, counts) -> counts.sum() }

    private fun startOf(year: Int): LocalDateTime = LocalDateTime.of(year, 1, 1, 0, 0, 0)

    private fun endOf(year: Int): LocalDateTime = LocalDateTime.of(year, 12, 31, 23, 59, 59)
}

private const val YEAR_DIGITS = 4
