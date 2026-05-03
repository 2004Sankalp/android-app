package com.civicaction.app.ui.screens

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.civicaction.app.data.ReportDao
import com.civicaction.app.data.ReportEntity
import com.civicaction.app.hardware.LocationTracker
import com.civicaction.app.ml.ImageAnalyzer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.NetworkType
import androidx.work.Constraints
import com.civicaction.app.data.SyncWorker
import java.util.UUID

sealed class AppState {
    object Camera : AppState()
    data class Submission(
        val imageUri: Uri,
        val latitude: Double?,
        val longitude: Double?,
        val suggestedCategories: List<String>
    ) : AppState()
    object Success : AppState()
}

class MainViewModel(
    private val locationTracker: LocationTracker,
    private val imageAnalyzer: ImageAnalyzer,
    private val reportDao: ReportDao,
    private val workManager: WorkManager
) : ViewModel() {

    private val _appState = MutableStateFlow<AppState>(AppState.Camera)
    val appState: StateFlow<AppState> = _appState

    fun onImageCaptured(uri: Uri) {
        viewModelScope.launch {
            // Instantly transition to submission state while loading metadata
            _appState.value = AppState.Submission(uri, null, null, listOf("Loading..."))
            
            // Fetch GPS and ML Categories in parallel
            val location = locationTracker.getCurrentLocation()
            val categories = imageAnalyzer.analyzeImage(uri)
            
            _appState.value = AppState.Submission(
                imageUri = uri,
                latitude = location?.latitude,
                longitude = location?.longitude,
                suggestedCategories = categories
            )
        }
    }

    fun submitReport(imageUri: Uri, category: String, lat: Double?, lng: Double?) {
        viewModelScope.launch {
            val report = ReportEntity(
                id = UUID.randomUUID().toString(),
                imagePath = imageUri.toString(),
                latitude = lat ?: 0.0,
                longitude = lng ?: 0.0,
                category = category,
                timestamp = System.currentTimeMillis(),
                isSynced = false
            )
            reportDao.insertReport(report)
            
            // Enqueue Sync Worker
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
                
            val syncWorkRequest = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .build()
                
            workManager.enqueue(syncWorkRequest)
            
            _appState.value = AppState.Success
        }
    }

    fun resetToCamera() {
        _appState.value = AppState.Camera
    }
}
