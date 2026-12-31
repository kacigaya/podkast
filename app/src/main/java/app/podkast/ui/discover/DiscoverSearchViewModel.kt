package app.podkast.ui.discover

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.podkast.api.apple.ApplePodcastClient
import app.podkast.api.db.AppDatabase
import app.podkast.api.model.PodcastPreviewModel
import kotlinx.coroutines.launch

interface DiscoverSearchState {
    class Idle() : DiscoverSearchState
    class Loading() : DiscoverSearchState
    class Empty() : DiscoverSearchState
    data class Done(
        val result: List<PodcastPreviewModel>
    ) : DiscoverSearchState

    data class Error(val error: String) : DiscoverSearchState
}

class DiscoverSearchViewModel(
    val countryCode: String,
    val db: AppDatabase
) : ViewModel() {

    private val applePodcastClient = ApplePodcastClient()

    val state = mutableStateOf<DiscoverSearchState>(DiscoverSearchState.Idle())
    val listState = LazyListState()
    val subscriber = PreviewSubscriber(db, applePodcastClient, viewModelScope)
    val podcastPreviewBottomSheetState = PodcastPreviewBottomSheetState()

    fun search(query: String) {
        if(query.isBlank()) {
            state.value = DiscoverSearchState.Idle()
            return
        }

        viewModelScope.launch {
            state.value = DiscoverSearchState.Loading()
            state.value = try {
                val result = applePodcastClient.search.search(
                    query = query,
                    countryCode = countryCode
                )

                if(result.isEmpty())
                    DiscoverSearchState.Empty()
                else
                    DiscoverSearchState.Done(result)
            } catch(e: Exception) {
                e.printStackTrace()
                DiscoverSearchState.Error(e.toString())
            }
        }
    }

}
