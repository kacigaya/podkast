package app.podkast.ui.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import app.podkast.R
import app.podkast.api.db.model.list.ListModel
import app.podkast.ui.helper.LocalDatabase

@Composable
fun ListCreateBottomSheet(
    onDismiss: () -> Unit
) {
    val db = LocalDatabase.current
    val form = remember { ListFormViewModel() }

    ListFormBottomSheet(
        form = form,
        title = R.string.dialog_create_new_list_title,
        confirmLabel = R.string.common_action_create,
        onConfirm = {
            form.save {
                db.lists().create(
                    ListModel(
                        name = form.name.value,
                        description = form.description.value
                    )
                )
            }
        },
        onDismiss = onDismiss
    )
}
