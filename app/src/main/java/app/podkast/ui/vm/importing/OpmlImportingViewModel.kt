package app.podkast.ui.vm.importing

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.podkast.api.db.AppDatabase
import app.podkast.api.opml.model.OpmlFile
import app.podkast.manager.PodcastManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

interface State {
    object SelectFile : State
    data class InvalidFile(val reason: String) : State
    data class SelectOutlines(val file: OpmlFile) : State
    object Unpacking : State
    object Done : State
}

class OpmlImportingViewModel : ViewModel() {

    val state = mutableStateOf<State>(State.SelectFile)

    val progress = mutableFloatStateOf(0f)
    val selectedOrigins = mutableStateSetOf<String>()
    val existingOrigins = mutableStateSetOf<String>()

    fun init() {
        state.value = State.SelectFile
    }

    fun selectFile(context: Context, db: AppDatabase, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val podcastOrigins = db.podcasts().allOrigins()

            try {
                val xml = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    inputStream.bufferedReader().use { it.readText() }
                }

                val file = OpmlFile.parse(xml!!)

                existingOrigins.clear()
                file.body.outlines.forEach { outline ->
                    if(podcastOrigins.contains(outline.xmlUrl))
                        existingOrigins.add(outline.xmlUrl!!)
                }

                withContext(Dispatchers.Main) {
                    selectedOrigins.clear()
                    state.value = State.SelectOutlines(file)
                }
            } catch(e: Exception) {
                e.printStackTrace()

                withContext(Dispatchers.Main) {
                    state.value = State.InvalidFile(e.toString())
                }
            }
        }
    }

    fun add(
        context: Context,
        podcastManager: PodcastManager
    ) {
        val origins = selectedOrigins.toList()
        progress.floatValue = 0f
        state.value = State.Unpacking

        viewModelScope.launch(Dispatchers.IO) {
            origins.forEachIndexed { index, origin ->
                podcastManager.addPodcast(
                    origin = origin,
                    seedColor = null
                )
                progress.floatValue = (index + 1f) / origins.size
            }

            withContext(Dispatchers.Main) {
                state.value = State.Done
            }
        }
    }

}
