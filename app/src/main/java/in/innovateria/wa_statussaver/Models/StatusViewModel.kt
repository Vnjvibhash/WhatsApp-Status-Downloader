package `in`.innovateria.wa_statussaver.Models

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import `in`.innovateria.wa_statussaver.Data.StatusRepo
import `in`.innovateria.wa_statussaver.Utils.Constants
import `in`.innovateria.wa_statussaver.Utils.SharedPrefKeys
import `in`.innovateria.wa_statussaver.Utils.SharedPrefUtils
import `in`.innovateria.wa_statussaver.Utils.isStatusExist
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class StatusViewModel(val repo: StatusRepo) : ViewModel() {

    // wp main
    val whatsAppImagesLiveData: LiveData<ArrayList<MediaModel>> =
        repo.whatsAppStatusesLiveData.map { list -> filterByType(list, MEDIA_TYPE_IMAGE) }
    val whatsAppVideosLiveData: LiveData<ArrayList<MediaModel>> =
        repo.whatsAppStatusesLiveData.map { list -> filterByType(list, MEDIA_TYPE_VIDEO) }

    // wp business
    val whatsAppBusinessImagesLiveData: LiveData<ArrayList<MediaModel>> =
        repo.whatsAppBusinessStatusesLiveData.map { list -> filterByType(list, MEDIA_TYPE_IMAGE) }
    val whatsAppBusinessVideosLiveData: LiveData<ArrayList<MediaModel>> =
        repo.whatsAppBusinessStatusesLiveData.map { list -> filterByType(list, MEDIA_TYPE_VIDEO) }

    init {
        if (SharedPrefUtils.getPrefBoolean(SharedPrefKeys.PREF_KEY_WP_PERMISSION_GRANTED, false)) {
            getWhatsAppStatuses()
        }
        if (SharedPrefUtils.getPrefBoolean(
                SharedPrefKeys.PREF_KEY_WP_BUSINESS_PERMISSION_GRANTED,
                false
            )
        ) {
            getWhatsAppBusinessStatuses()
        }
    }

    fun getWhatsAppStatuses() {
        viewModelScope.launch(Dispatchers.IO) {
            repo.getAllStatuses(Constants.TYPE_WHATSAPP_MAIN)
        }
    }

    fun getWhatsAppBusinessStatuses() {
        viewModelScope.launch(Dispatchers.IO) {
            repo.getAllStatuses(Constants.TYPE_WHATSAPP_BUSINESS)
        }
    }

    fun refreshSavedStates(context: android.content.Context) {
        updateSavedFlags(context, repo.whatsAppStatusesLiveData)
        updateSavedFlags(context, repo.whatsAppBusinessStatusesLiveData)
    }

    private fun updateSavedFlags(
        context: android.content.Context,
        liveData: androidx.lifecycle.MutableLiveData<ArrayList<MediaModel>>
    ) {
        val current = liveData.value ?: return
        var changed = false
        val updated = ArrayList<MediaModel>(current.size)
        for (item in current) {
            val exists = context.isStatusExist(item.fileName)
            if (exists != item.isDownloaded) {
                changed = true
            }
            updated.add(item.copy(isDownloaded = exists))
        }
        if (changed) {
            liveData.value = updated
        }
    }

    private fun filterByType(source: ArrayList<MediaModel>, type: String): ArrayList<MediaModel> {
        val filtered = ArrayList<MediaModel>()
        for (item in source) {
            if (item.type == type) {
                filtered.add(item)
            }
        }
        return filtered
    }
}
