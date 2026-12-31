package app.podkast.ui.component.media

import android.content.Context
import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import app.podkast.api.db.AppDatabase
import app.podkast.api.db.model.episode.PodcastEpisodeBundle
import app.podkast.background.COMMAND_SET_SEEK_BACK_INCREMENT
import app.podkast.background.COMMAND_SET_SEEK_FORWARD_INCREMENT
import app.podkast.background.COMMAND_SLEEP_TIMER_GET
import app.podkast.background.COMMAND_SLEEP_TIMER_SET
import app.podkast.utils.getEpisodeId
import app.podkast.utils.getImageSeedColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MediaPlayerViewModel : ViewModel() {

    lateinit var db: AppDatabase

    private var mediaController: MediaController? = null

    var isPlayerVisible by mutableStateOf(false)

    var isPlaying by mutableStateOf(false)
    var isBuffering by mutableStateOf(false)

    var seekBackIncrement by mutableLongStateOf(10000)
    var seekForwardIncrement by mutableLongStateOf(10000)

    var speed by mutableFloatStateOf(1f)

    var lastProgressUpdate by mutableLongStateOf(0L)
    var currentDuration by mutableLongStateOf(1L)
    var currentPosition by mutableLongStateOf(0L)

    // unix millis when the sleep timer triggers, or SLEEP_AT_END_OF_EPISODE
    var sleepTimerTrigger by mutableStateOf<Long?>(null)

    var currentItem by mutableStateOf<MediaItem?>(null)
    var previousItem by mutableStateOf<MediaItem?>(null)
    var upNext by mutableStateOf(emptyList<MediaItem>())

    val metadataEpisodeId: String?
        get() = currentItem?.getEpisodeId()

    val metadataImageSeedColor: Int?
        get() = currentItem?.getImageSeedColor()

    fun isPlaying(episodeId: String) = isPlaying && metadataEpisodeId == episodeId

    fun isQueued(episodeId: String) = upNext.any { it.getEpisodeId() == episodeId }

    fun toggle(
        context: Context,
        bundle: PodcastEpisodeBundle
    ) {
        when {
            metadataEpisodeId != bundle.episode.id -> play(context, bundle)
            isPlaying -> pause()
            mediaController?.currentMediaItem?.localConfiguration?.uri != null -> play()
            else -> play(context, bundle)
        }
    }

    fun play(
        context: Context,
        bundle: PodcastEpisodeBundle
    ) {
        viewModelScope.launch { markAsSeen(bundle) }

        mediaController?.setMediaItem(
            bundle.episode.createMediaItem(context),
            (bundle.playState?.state ?: 0) * 1000L
        )
        mediaController?.play()
    }

    /**
     * Plays the queue item that is [step] places after the current one. A fresh item makes the service resume where
     * the listener stopped, because the queued item holds the position from when it was added.
     */
    fun skipBy(context: Context, step: Int) {
        val target = mediaController?.let { it.currentMediaItemIndex + step } ?: return
        val id = itemAt(target)?.getEpisodeId() ?: return

        viewModelScope.launch {
            val bundle = db.podcastEpisodes().getSync(id)
            markAsSeen(bundle)

            if(itemAt(target)?.getEpisodeId() != id) return@launch

            mediaController?.run {
                pause()
                replaceMediaItem(
                    target,
                    bundle.copy(playState = bundle.playState?.takeUnless { it.played }).createMediaItem(context)
                )
                seekToDefaultPosition(target)
                play()
            }
        }
    }

    private fun itemAt(index: Int): MediaItem? =
        mediaController?.takeIf { index in 0 until it.mediaItemCount }?.getMediaItemAt(index)

    private suspend fun markAsSeen(bundle: PodcastEpisodeBundle) {
        if(bundle.episode.new) db.podcastEpisodes().unnewAndUpdateNewEpisodesCount(
            origin = bundle.episode.origin,
            episodeId = bundle.episode.id
        )
    }

    fun enqueue(
        context: Context,
        bundle: PodcastEpisodeBundle
    ) {
        mediaController?.addMediaItem(bundle.createMediaItem(context))
    }

    fun dequeue(
        episodeId: String
    ) {
        val index = upNext.indexOfFirst { it.getEpisodeId() == episodeId }
        if(index >= 0) mediaController?.run { removeMediaItem(currentMediaItemIndex + 1 + index) }
    }

    fun moveInQueue(from: Int, to: Int) {
        if(from !in upNext.indices || to !in upNext.indices) return

        upNext = upNext.toMutableList().apply { add(to, removeAt(from)) }
        mediaController?.run {
            val first = currentMediaItemIndex + 1
            moveMediaItem(first + from, first + to)
        }
    }

    fun clearQueue() {
        mediaController?.run { removeMediaItems(currentMediaItemIndex + 1, mediaItemCount) }
    }

    fun play() {
        mediaController?.play()
    }

    fun pause() {
        mediaController?.pause()
    }

    fun seek(position: Long) {
        mediaController?.seekTo(position)
    }

    fun seekBack() {
        mediaController?.seekBack()
    }

    fun seekForward() {
        mediaController?.seekForward()
    }

    fun setPlaybackSpeed(speed: Float) {
        mediaController?.setPlaybackSpeed(speed)
    }

    fun setSleepTimer(sleepTimer: Long?) {
        send(COMMAND_SLEEP_TIMER_SET, "trigger", sleepTimer ?: 0L)?.get()
        updateSleepTimer()
    }

    fun updateSleepTimer() {
        val result = mediaController?.sendCustomCommand(
            SessionCommand(COMMAND_SLEEP_TIMER_GET, Bundle()),
            Bundle()
        )?.get()

        sleepTimerTrigger = result?.extras?.getLong("trigger", 0L).takeIf { it != 0L }
    }

    fun updateSeekBackIncrement(increment: Long) {
        send(COMMAND_SET_SEEK_BACK_INCREMENT, "increment", increment)
    }

    fun updateSeekForwardIncrement(increment: Long) {
        send(COMMAND_SET_SEEK_FORWARD_INCREMENT, "increment", increment)
    }

    private fun send(command: String, key: String, value: Long) = mediaController?.sendCustomCommand(
        SessionCommand(command, Bundle().apply { putLong(key, value) }),
        Bundle()
    )

    @Composable
    fun rememberPosition(): State<Long> =
        produceState(currentPosition, lastProgressUpdate, isPlaying, speed, currentDuration) {
            while(true) {
                val elapsed = if(isPlaying) (System.currentTimeMillis() - lastProgressUpdate) * speed else 0f
                value = (currentPosition + elapsed.toLong()).coerceIn(0L, currentDuration)

                if(!isPlaying) break
                delay(100)
            }
        }

    private fun sync(player: Player) {
        isPlayerVisible = player.playbackState != Player.STATE_IDLE
        isPlaying = player.isPlaying
        isBuffering = player.playbackState == Player.STATE_BUFFERING && player.playWhenReady

        seekBackIncrement = player.seekBackIncrement
        seekForwardIncrement = player.seekForwardIncrement
        speed = player.playbackParameters.speed

        currentDuration = player.duration.coerceAtLeast(1L)
        currentPosition = player.currentPosition
        lastProgressUpdate = System.currentTimeMillis()

        val index = player.currentMediaItemIndex
        currentItem = player.currentMediaItem
        previousItem = if(index > 0) player.getMediaItemAt(index - 1) else null
        upNext = (index + 1 until player.mediaItemCount).map(player::getMediaItemAt)
    }

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            sync(player)
            updateSleepTimer()
        }
    }

    fun registerMediaController(mediaController: MediaController) {
        this.mediaController = mediaController

        sync(mediaController)
        mediaController.addListener(listener)
    }

    fun unregisterMediaController() {
        mediaController?.removeListener(listener)
    }

    fun passDB(db: AppDatabase) {
        this.db = db
    }

}
