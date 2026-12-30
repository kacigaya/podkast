package app.podkast.manager

import android.content.Context
import app.podkast.SettingsRepository
import app.podkast.api.sync.SyncClient
import app.podkast.api.sync.gpodder.GpodderClient
import app.podkast.api.sync.nextcloud_gpodder.NextcloudGpodderClient
import app.podkast.utils.getFriendlyDeviceName
import kotlinx.coroutines.flow.first
import java.util.UUID

class SyncManager {

    companion object {
        suspend fun createClient(
            settingsRepository: SettingsRepository
        ): SyncClient {
            val sync = settingsRepository.sync

            return when(sync.type.first()) {
                "gpodder" -> GpodderClient(
                    deviceCaption = sync.deviceCaption.first(),
                    deviceId = sync.deviceId.first(),

                    baseUrl = sync.baseUrl.first(),
                    username = sync.username.first(),
                    password = sync.password.first(),
                    cookie = sync.auth.first()
                )

                "nextcloud" -> NextcloudGpodderClient(
                    baseUrl = sync.baseUrl.first(),
                    username = sync.username.first(),
                    password = sync.password.first()
                )

                else -> throw Exception("invalid sync type")
            }
        }

        fun generateDeviceId(deviceCaption: String): String {
            val allowedRegex = Regex("[^\\w.-]")

            val caption = deviceCaption
                .replace(" ", "-")
                .replace(allowedRegex, "")
                .trim('-', '.')
                .lowercase()

            val randomSuffix = UUID.randomUUID().toString()
                .replace("-", "")
                .take(5)

            return "$caption-$randomSuffix"
        }

        fun generateDeviceCaption(context: Context): String {
            return "Podkast on ${getFriendlyDeviceName(context)}"
        }
    }

}