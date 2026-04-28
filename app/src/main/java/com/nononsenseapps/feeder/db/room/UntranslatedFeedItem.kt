package com.nononsenseapps.feeder.db.room

import androidx.room.ColumnInfo
import com.nononsenseapps.feeder.db.COL_ID
import com.nononsenseapps.feeder.db.COL_PLAINSNIPPET
import com.nononsenseapps.feeder.db.COL_PLAINTITLE

/** Lightweight projection used only by the translation background job. */
data class UntranslatedFeedItem(
    @ColumnInfo(name = COL_ID) val id: Long,
    @ColumnInfo(name = COL_PLAINTITLE) val plainTitle: String,
    @ColumnInfo(name = COL_PLAINSNIPPET) val plainSnippet: String,
)
