package nl.giejay.android.tv.immich.years

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import nl.giejay.android.tv.immich.R
import nl.giejay.android.tv.immich.ui.components.ImmichAsyncImage
import nl.giejay.android.tv.immich.ui.components.tvSelectable
import nl.giejay.android.tv.immich.ui.theme.ImmichTheme

private const val YEAR_COLUMNS = 4

/** Wires [YearsScreen] to its ViewModel; [onOpenYear] opens the photos taken in that year. */
@Composable
fun YearsRoute(
    viewModel: YearsViewModel,
    onOpenYear: (Int) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    YearsScreen(state = state, onOpenYear = onOpenYear)
}

@Composable
fun YearsScreen(
    state: YearsUiState,
    onOpenYear: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ImmichTheme.colors
    val spacing = ImmichTheme.spacing
    Box(modifier = modifier.fillMaxSize().testTag("years_grid")) {
        when {
            state.isLoading -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = colors.accent,
            )
            state.errorMessage != null -> Text(
                text = state.errorMessage,
                color = colors.onSurface,
                modifier = Modifier.align(Alignment.Center),
            )
            state.years.isEmpty() -> Text(
                text = stringResource(R.string.years_empty),
                color = colors.onSurface,
                modifier = Modifier.align(Alignment.Center),
            )
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(YEAR_COLUMNS),
                contentPadding = PaddingValues(
                    start = spacing.contentStart,
                    end = spacing.contentEnd,
                    top = spacing.screenVertical,
                    bottom = spacing.screenVertical,
                ),
                horizontalArrangement = Arrangement.spacedBy(spacing.gridGap),
                verticalArrangement = Arrangement.spacedBy(spacing.gridGap),
            ) {
                items(state.years, key = { it.year }) { year ->
                    YearTile(year = year, onClick = { onOpenYear(year.year) })
                }
            }
        }
    }
}

@Composable
private fun YearTile(
    year: YearSummary,
    onClick: () -> Unit,
) {
    val colors = ImmichTheme.colors
    val spacing = ImmichTheme.spacing
    Box(
        modifier = Modifier
            .aspectRatio(16f / 9f)
            .tvSelectable(shape = ImmichTheme.shapes.card, onClick = onClick)
            .background(colors.surface)
            .testTag("year_tile_${year.year}"),
    ) {
        ImmichAsyncImage(
            url = year.thumbnailUrl,
            contentDescription = year.year.toString(),
            fallbackLabel = year.year.toString(),
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .clip(ImmichTheme.shapes.pill)
                .background(colors.scrim)
                .padding(horizontal = spacing.xs, vertical = spacing.xxs),
        ) {
            Text(
                text = year.year.toString(),
                style = ImmichTheme.typography.title,
                color = colors.onSurface,
            )
        }
    }
}
