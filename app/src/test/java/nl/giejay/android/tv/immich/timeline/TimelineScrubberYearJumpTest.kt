package nl.giejay.android.tv.immich.timeline

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TimelineScrubberYearJumpTest {

    // Newest first, as the timeline lists its month buckets.
    private val stops = listOf("2025-03", "2025-02", "2025-01", "2024-12", "2024-11", "2023-05").map { month ->
        TimelineScrubberStop(
            monthKey = month,
            year = month.take(4).toInt(),
            isYearLabel = false,
            hasDot = false,
            fraction = 0f,
            fractionBottom = 0f,
        )
    }

    @Test
    fun downJumpsToNewestMonthOfNextOlderYear() {
        assertThat(yearJumpIndex(stops, from = 1, direction = 1)).isEqualTo(3)
        assertThat(yearJumpIndex(stops, from = 2, direction = 1)).isEqualTo(3)
    }

    @Test
    fun upJumpsToNewestMonthOfNearestNewerYear() {
        assertThat(yearJumpIndex(stops, from = 4, direction = -1)).isEqualTo(0)
        assertThat(yearJumpIndex(stops, from = 3, direction = -1)).isEqualTo(0)
    }

    @Test
    fun returnsNullWhenNoOtherYearInThatDirection() {
        assertThat(yearJumpIndex(stops, from = 1, direction = -1)).isNull()
        assertThat(yearJumpIndex(stops, from = 5, direction = 1)).isNull()
    }

    @Test
    fun returnsNullForEmptyStops() {
        assertThat(yearJumpIndex(emptyList(), from = 0, direction = 1)).isNull()
    }
}
