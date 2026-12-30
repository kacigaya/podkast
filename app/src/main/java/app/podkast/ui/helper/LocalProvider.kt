package app.podkast.ui.helper

import androidx.compose.runtime.compositionLocalOf
import app.podkast.SettingsRepository
import app.podkast.api.db.AppDatabase

val LocalDatabase = compositionLocalOf<AppDatabase> { null!! }
val LocalSettingsRepository = compositionLocalOf<SettingsRepository> { null!! }