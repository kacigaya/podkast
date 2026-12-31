package app.podkast.ui.library

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.paging.Pager
import androidx.paging.PagingConfig
import app.podkast.api.db.AppDatabase
import kotlinx.coroutines.flow.map

class LibraryViewModel(
    val db: AppDatabase
) : ViewModel() {

    val showListCreateBottomSheet = mutableStateOf(false)

    val lazyListState = LazyListState()

    val durations = db.lists().durations().map { durations ->
        durations.associate { it.listId to it.duration }
    }

    val systemLists = Pager(
        PagingConfig(
            pageSize = 15
        )
    ) {
        db.lists().allSystem()
    }.flow

    val nonSystemLists = Pager(
        PagingConfig(
            pageSize = 15
        )
    ) {
        db.lists().allNonSystem()
    }.flow

}
