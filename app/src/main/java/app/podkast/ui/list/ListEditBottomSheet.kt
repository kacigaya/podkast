package app.podkast.ui.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import app.podkast.R
import app.podkast.ui.helper.LocalDatabase

class ListEditBottomSheetState {

    val listId = mutableIntStateOf(0)
    val shown = mutableStateOf(false)

    fun show(id: Int) {
        listId.value = id
        shown.value = true
    }

    fun hide() {
        shown.value = false
    }

}

@Composable
fun ListEditBottomSheet(
    state: ListEditBottomSheetState
) {
    if(!state.shown.value) return

    val db = LocalDatabase.current
    val form = remember { ListFormViewModel() }

    val list = db.lists().get(state.listId.value)
        .collectAsState(null)

    LaunchedEffect(list.value) {
        form.name.value = list.value?.name ?: ""
        form.description.value = list.value?.description ?: ""
    }

    ListFormBottomSheet(
        form = form,
        title = R.string.dialog_edit_list_title,
        confirmLabel = R.string.common_action_edit,
        onConfirm = {
            form.save {
                db.lists().edit(
                    id = state.listId.value,
                    name = form.name.value,
                    description = form.description.value
                )
            }
        },
        onDismiss = { state.hide() }
    )
}
