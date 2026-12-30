package app.podkast.ui.list

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.podkast.api.db.AppDatabase
import app.podkast.api.db.model.list.ListModel
import kotlinx.coroutines.launch

interface ListCreateBottomSheetState {
    object Idle : ListCreateBottomSheetState
    data class Error(val reason: String) : ListCreateBottomSheetState
}

class ListCreateBottomSheetViewModel : ViewModel() {

    val state = mutableStateOf<ListCreateBottomSheetState>(ListCreateBottomSheetState.Idle)

    val done = mutableStateOf(false)

    val name = mutableStateOf("")
    val description = mutableStateOf("")

    fun create(db: AppDatabase) {
        viewModelScope.launch {
            state.value = try {
                db.lists().create(
                    ListModel(
                        name = name.value,
                        description = description.value
                    )
                )

                done.value = true
                ListCreateBottomSheetState.Idle
            } catch(e: Exception) {
                e.printStackTrace()
                ListCreateBottomSheetState.Error(e.toString())
            }
        }
    }

}
