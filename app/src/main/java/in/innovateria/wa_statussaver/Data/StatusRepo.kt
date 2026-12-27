package `in`.innovateria.wa_statussaver.Data

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.MutableLiveData
import `in`.innovateria.wa_statussaver.Models.MEDIA_TYPE_IMAGE
import `in`.innovateria.wa_statussaver.Models.MEDIA_TYPE_VIDEO
import `in`.innovateria.wa_statussaver.Models.MediaModel
import `in`.innovateria.wa_statussaver.Utils.Constants
import `in`.innovateria.wa_statussaver.Utils.SharedPrefKeys
import `in`.innovateria.wa_statussaver.Utils.SharedPrefUtils
import `in`.innovateria.wa_statussaver.Utils.getFileExtension
import `in`.innovateria.wa_statussaver.Utils.isStatusExist

class StatusRepo(context: Context) {

    private val appContext = context.applicationContext

    init {
        SharedPrefUtils.init(appContext)
    }

    val whatsAppStatusesLiveData = MutableLiveData<ArrayList<MediaModel>>()
    val whatsAppBusinessStatusesLiveData = MutableLiveData<ArrayList<MediaModel>>()

    private val TAG = "StatusRepo"

    fun getAllStatuses(whatsAppType: String = Constants.TYPE_WHATSAPP_MAIN) {
        val uriString = when (whatsAppType) {
            Constants.TYPE_WHATSAPP_MAIN -> {
                SharedPrefUtils.getPrefString(SharedPrefKeys.PREF_KEY_WP_TREE_URI, "")
            }

            else -> {
                SharedPrefUtils.getPrefString(SharedPrefKeys.PREF_KEY_WP_BUSINESS_TREE_URI, "")
            }
        }
        if (uriString.isNullOrBlank()) {
            postStatuses(whatsAppType, arrayListOf())
            return
        }

        val treeUri = uriString.toUri()
        Log.d(TAG, "getAllStatuses: $treeUri")

        try {
            appContext.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (e: SecurityException) {
            Log.w(TAG, "Unable to persist URI permission for $treeUri", e)
        }

        val fileDocument = DocumentFile.fromTreeUri(appContext, treeUri)
        val loadedList = ArrayList<MediaModel>()

        fileDocument?.listFiles()?.forEach { file ->
            val fileName = file.name ?: return@forEach
            if (fileName != ".nomedia" && file.isFile) {
                val extension = getFileExtension(fileName).lowercase()
                val type = if (extension in VIDEO_EXTENSIONS) {
                    MEDIA_TYPE_VIDEO
                } else {
                    MEDIA_TYPE_IMAGE
                }

                loadedList.add(
                    MediaModel(
                        pathUri = file.uri.toString(),
                        fileName = fileName,
                        type = type,
                        isDownloaded = appContext.isStatusExist(fileName)
                    )
                )
            }
        }

        postStatuses(whatsAppType, loadedList)
    }

    private fun postStatuses(whatsAppType: String, list: ArrayList<MediaModel>) {
        when (whatsAppType) {
            Constants.TYPE_WHATSAPP_MAIN -> whatsAppStatusesLiveData.postValue(list)
            else -> whatsAppBusinessStatusesLiveData.postValue(list)
        }
    }

    companion object {
        private val VIDEO_EXTENSIONS = setOf("mp4", "3gp", "mkv", "webm")
    }
}
