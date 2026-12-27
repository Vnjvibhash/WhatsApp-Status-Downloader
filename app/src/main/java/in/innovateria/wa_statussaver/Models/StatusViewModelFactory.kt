package `in`.innovateria.wa_statussaver.Models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import `in`.innovateria.wa_statussaver.Data.StatusRepo

class StatusViewModelFactory(private val repo: StatusRepo) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StatusViewModel::class.java)) {
            return modelClass.cast(StatusViewModel(repo))
                ?: throw IllegalStateException("Failed to create StatusViewModel")
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
