package app.podkast.ui.discover

import android.content.Context
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import app.podkast.api.apple.ApplePodcastClient
import app.podkast.api.db.AppDatabase
import app.podkast.api.db.model.podcast.PodcastModel
import app.podkast.api.model.PodcastPreviewModel
import app.podkast.manager.AddPodcastResult
import app.podkast.manager.PodcastManager
import app.podkast.manager.SubscriptionManager
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.materialkolor.ktx.themeColorOrNull
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val LOOKUP_PREFIX = "itunes-lookup:"

/** A chart gives no feed address, so a subscribed podcast is found by its name and author. */
internal fun PodcastPreviewModel.isSameAs(podcast: PodcastModel) =
    title.equals(podcast.title, ignoreCase = true) && author.equals(podcast.author, ignoreCase = true)

/**
 * Subscribes to a search result or a chart entry without opening it first. [scope] must outlive the page, because a
 * stopped import would leave a podcast without its episodes.
 */
class PreviewSubscriber(
    private val db: AppDatabase,
    private val client: ApplePodcastClient,
    private val scope: CoroutineScope
) {
    val subscribed = db.podcastSubscriptions().allPodcasts()
    val pending = mutableStateSetOf<PodcastPreviewModel>()

    /** Returns the preview with the address of its feed. */
    suspend fun resolve(preview: PodcastPreviewModel): PodcastPreviewModel = when {
        preview.fetchUrl.startsWith(LOOKUP_PREFIX) ->
            preview.copy(fetchUrl = client.lookup.getRssFeedUrl(preview.fetchUrl.removePrefix(LOOKUP_PREFIX)))
        else -> preview
    }

    fun subscribe(context: Context, preview: PodcastPreviewModel, onFailure: () -> Unit) {
        if(!pending.add(preview)) return

        scope.launch {
            try {
                add(context, preview)
            } catch(e: CancellationException) {
                throw e
            } catch(e: Exception) {
                e.printStackTrace()
                onFailure()
            } finally {
                pending.remove(preview)
            }
        }
    }

    private suspend fun add(context: Context, preview: PodcastPreviewModel) {
        val result = PodcastManager(db).addPodcast(
            origin = resolve(preview).fetchUrl,
            seedColor = seedColor(context, preview.imageUrl)
        )
        val origin = when(result) {
            is AddPodcastResult.Duplicate -> result.duplicate.origin
            is AddPodcastResult.Created -> result.podcast.origin
        }

        if(db.podcastSubscriptions().getSync(origin) == null)
            SubscriptionManager(db).subscribe(origin)
    }

    private suspend fun seedColor(context: Context, imageUrl: String): Color? {
        val request = ImageRequest.Builder(context).data(imageUrl).size(128).allowHardware(false).build()
        val image = (SingletonImageLoader.get(context).execute(request) as? SuccessResult)?.image ?: return null

        return withContext(Dispatchers.Default) { image.toBitmap().asImageBitmap().themeColorOrNull() }
    }
}
