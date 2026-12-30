package app.podkast.ui.settings

import android.content.Context
import android.text.format.Formatter
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.podkast.R
import app.podkast.SettingsRepository
import app.podkast.api.db.AppDatabase
import app.podkast.background.worker.PeriodicPodcastUpdateWorker
import app.podkast.manager.DatabaseManager
import app.podkast.manager.DownloadManager
import app.podkast.manager.ExportManager
import app.podkast.ui.helper.formatFileSize
import app.podkast.utils.shareFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val UPDATE_PODCASTS_INTERVAL_VALUES = listOf(
    15,
    30,
    45,
    60,
    120,
    180,
    240,
    300,
    360,
    420,
    480,
    540,
    600,
    660,
    720
)

enum class DeleteDownloadsAfterValues(
    val label: Int,
    val seconds: Int
) {
    DAY(R.string.route_settings_downloads_and_storage_delete_downloads_after_value_day, 86400),
    THREE_DAYS(
        R.string.route_settings_downloads_and_storage_delete_downloads_after_value_three_days,
        86400 * 3
    ),
    WEEK(
        R.string.route_settings_downloads_and_storage_delete_downloads_after_value_week,
        86400 * 7
    ),
    MONTH(
        R.string.route_settings_downloads_and_storage_delete_downloads_after_value_month,
        86400 * 30
    ),
    NEVER(R.string.route_settings_downloads_and_storage_delete_downloads_after_value_never, -1)
}

interface ExportDatabaseState {
    object Idle : ExportDatabaseState
    data class Writing(val fileName: String) : ExportDatabaseState
}

interface RoamingWarningDialogState {
    object Hide : RoamingWarningDialogState
    object ShowUpdate : RoamingWarningDialogState
    object ShowDownload : RoamingWarningDialogState
}

class SettingsViewModel(
    val db: AppDatabase,
    val repository: SettingsRepository
) : ViewModel() {

    val avgUpdateRunDataUsage = mutableStateOf<Long?>(null)

    val exportDatabaseState = mutableStateOf<ExportDatabaseState>(ExportDatabaseState.Idle)



    val roamingWarningDialogState =
        mutableStateOf<RoamingWarningDialogState>(RoamingWarningDialogState.Hide)

    init {
        viewModelScope.launch {
            avgUpdateRunDataUsage.value = db.statisticsUpdatePodcastRun()
                .getAvgDataUsage()
        }
    }

    fun calculateDatabaseSize(context: Context): String? {
        val file = DatabaseManager.getDatabaseFile(context)!!.parentFile
        val sizeInBytes = file.walk()
            .filter { it.isFile }
            .sumOf { it.length() }

        return Formatter.formatFileSize(context, sizeInBytes)
    }

    fun exportAndShareDatabase(
        context: Context,
        title: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val file = DatabaseManager.getBackupFile(context)
            exportDatabaseState.value = ExportDatabaseState.Writing(file.name)

            DatabaseManager.writeBackupFile(context, file)
            delay(500)
            DatabaseManager.shareBackupFile(context, file, title)

            exportDatabaseState.value = ExportDatabaseState.Idle
        }
    }

    fun exportAndShareOpml(
        context: Context,
        title: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val file = ExportManager(db).exportAsOpml(context)
            shareFile(
                context = context,
                file = file,
                mimeType = "application/xml",
                title = title
            )
        }
    }

    fun requeueUpdates(
        context: Context
    ) {
        viewModelScope.launch {
            PeriodicPodcastUpdateWorker.enqueueWorker(
                context = context,
                settingsRepository = repository,
                replace = true,
                delay = true
            )
        }
    }

    fun requeueDownloads(
        context: Context,
        db: AppDatabase
    ) {
        viewModelScope.launch {
            DownloadManager.requeueDownloads(
                context = context,
                db = db,
                settingsRepository = repository
            )
        }
    }

}
