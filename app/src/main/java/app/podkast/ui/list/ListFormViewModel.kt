package app.podkast.ui.list

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class ListFormViewModel : ViewModel() {

    val error = mutableStateOf<String?>(null)

    val done = mutableStateOf(false)

    val name = mutableStateOf("")
    val description = mutableStateOf("")

    fun save(write: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                write()
                done.value = true
            } catch(e: Exception) {
                e.printStackTrace()
                error.value = e.toString()
            }
        }
    }

}
