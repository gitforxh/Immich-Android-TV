package nl.giejay.android.tv.immich.timeline

import androidx.annotation.StringRes
import nl.giejay.android.tv.immich.R
import nl.giejay.android.tv.immich.api.model.TimelineAsset

/** Which kinds of media the timeline shows. */
enum class TimelineMediaFilter(@StringRes val labelRes: Int) {
    ALL(R.string.timeline_filter_all),
    PHOTOS(R.string.timeline_filter_photos),
    VIDEOS(R.string.timeline_filter_videos),
    ;

    fun matches(asset: TimelineAsset): Boolean = when (this) {
        ALL -> true
        PHOTOS -> asset.isImage
        VIDEOS -> !asset.isImage
    }
}
