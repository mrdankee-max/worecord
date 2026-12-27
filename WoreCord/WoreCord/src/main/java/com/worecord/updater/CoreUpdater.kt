package com.worecord.updater

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import com.worecord.*
import com.worecord.api.NotificationsAPI
import com.worecord.entities.NotificationData
import com.worecord.fragments.ConfirmDialog
import com.worecord.settings.*
import com.worecord.updater.CoreUpdater.UPDATER_DATA_URL
import com.worecord.updater.CoreUpdater.isCustomCoreLoaded
import com.worecord.utils.*
import dalvik.system.BaseDexClassLoader
import java.io.File

/**
 * Handles checking for core/base updates and updating the WoreCord core itself.
 */
internal object CoreUpdater {
    private val logger = Logger("Updater/Core")

    /**
     * Fetches the remote build info.
     */
    private fun fetchWoreCordData(): BuildData {
        return Http.simpleJsonGet(UPDATER_DATA_URL, BuildData::class.java)
    }

    /**
     * Checks for base & core updates, and updates the core if possible.
     */
    @JvmStatic
    fun checkForUpdates() {
        if (isUpdaterDisabled() || isCustomCoreLoaded()) return

        try {
            logger.debug("Checking for WoreCord updates...")
            val data = fetchWoreCordData()

            if (data.coreVersion > SemVer.parse(BuildConfig.VERSION)) {
                if (Constants.DISCORD_VERSION < data.discordVersion
                    || !ManagerBuild.hasKotlin(data.kotlinVersion.toString())
                    || !ManagerBuild.hasInjector(data.kotlinVersion.toString())
                    || !ManagerBuild.hasPatches(data.patchesVersion.toString())
                ) {
                    val notificationData = NotificationData()
                        .setTitle("Updater")
                        .setBody("This installation is outdated!\n" +
                            "Click to reinstall WoreCord using WoreCord Manager...")
                        .setAutoDismissPeriodSecs(10)
                        .setOnClick { reinstallWoreCord() }

                    NotificationsAPI.display(notificationData)
                } else if (!isAutoUpdateEnabled()) {
                    val notificationData = NotificationData()
                        .setTitle("Updater")
                        .setBody("WoreCord has an update available!\n" +
                            "Click to automatically update...")
                        .setAutoDismissPeriodSecs(10)
                        // TODO: open Updater screen instead once it support showing core updates
                        .setOnClick { updateWoreCord() }

                    NotificationsAPI.display(notificationData)
                } else {
                    updateWoreCord()
                }
            } else {
                logger.debug("No updates found!")
            }
        } catch (e: Exception) {
            logger.errorToast("Failed to check updates for WoreCord", e)
        }
    }

    /**
     * Launches manager to perform an update installation.
     * If manager is not installed, prompt to install it.
     */
    private fun reinstallWoreCord() {
        val intent = Intent("com.worecord.manager.REINSTALL")
            .setClassName("com.worecord.manager", "com.worecord.manager.MainActivity")
            .putExtra("worecord.packageName", Utils.appContext.packageName)

        try {
            Utils.appActivity.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            ConfirmDialog()
                .setTitle("Updater")
                .setDescription("WoreCord Manager is not installed on this device.\n" +
                    "Open latest Github releases to download Manager?")
                .setOnOkListener { Utils.launchUrl("https://github.com/WoreCord/Manager/releases/latest") }
                .show(Utils.appActivity.supportFragmentManager, "No Manager")
        }
    }

    /**
     * Forcefully replaces the local WoreCord version with the latest from Github.
     * This does not perform any checks as to whether it is safe to do so.
     */
    private fun updateWoreCord() = Utils.threadPool.execute {
        try {
            logger.debug("Downloading new core bundle from $CORE_ZIP_URL...")
            Http.simpleDownload(CORE_ZIP_URL, Utils.appContext.codeCacheDir.resolve("WoreCord.zip"))
            logger.debug("Finished downloading core")

            Utils.promptRestart("WoreCord update requires a restart. Restart now?")
        } catch (e: Exception) {
            logger.errorToast("Failed to update WoreCord!", e)
        }
    }

    /**
     * Determines whether the updater has been disabled by the user.
     * This includes ALL update checks, including plugins.
     */
    @JvmStatic
    fun isUpdaterDisabled(): Boolean = Main.settings.getBool(WORECORD_DISABLE_UPDATER, false)

    /**
     * Determines whether automatic core updates have been disabled by the user.
     */
    @JvmStatic
    fun isAutoUpdateEnabled(): Boolean = Main.settings.getBool(AUTO_UPDATE_WORECORD_KEY, false)

    /**
     * Determines whether custom core loading has been enabled by the user.
     * Note that this does not guarantee that a custom core is actually currently loaded,
     * refer to [isCustomCoreLoaded] for more information.
     */
    @JvmStatic
    fun isCustomCoreEnabled(): Boolean {
        return Main.settings.getBool(WORECORD_FROM_STORAGE_KEY, false)
    }

    /**
     * Determines whether the WoreCord core is currently loaded from external storage.
     * This does not take into account the user-configurable toggle [WORECORD_FROM_STORAGE_KEY] itself.
     * This only works if the currently installed injector version is v2.3.0+, otherwise, it will always return false.
     */
    @JvmStatic
    fun isCustomCoreLoaded(): Boolean = _customCoreLoaded

    // Check classloader paths to see if WoreCord.custom.zip is loaded
    private val _customCoreLoaded: Boolean by lazy {
        val pathList = ReflectUtils.getField(
            BaseDexClassLoader::class.java,
            this.javaClass.classLoader,
            "pathList",
        )!!

        @Suppress("UNCHECKED_CAST")
        val dexElements = ReflectUtils.getField(
            pathList,
            "dexElements",
        )!! as Array<Any>

        val fieldName = when {
            Build.VERSION.SDK_INT < 23 -> "file"
            Build.VERSION.SDK_INT < 26 -> "zip"
            else -> "path"
        }

        dexElements.any { element ->
            val file = ReflectUtils.getField(element, fieldName)!! as File
            file.name == "WoreCord.custom.zip"
        }
    }

    /**
     * The model of the data available at [UPDATER_DATA_URL].
     */
    private data class BuildData(
        @SerializedName("versionCode")
        var discordVersion: Int,
        var coreVersion: SemVer,
        var injectorVersion: SemVer,
        var patchesVersion: SemVer,
        var kotlinVersion: SemVer,
    )

    private const val UPDATER_DATA_URL = "https://builds.worecord.com/data.json"
    private const val CORE_ZIP_URL = "https://builds.worecord.com/WoreCord.zip"
}
