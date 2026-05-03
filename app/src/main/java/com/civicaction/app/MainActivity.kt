package com.civicaction.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.work.WorkManager
import com.civicaction.app.data.AppDatabase
import com.civicaction.app.hardware.LocationTracker
import com.civicaction.app.ml.ImageAnalyzer
import com.civicaction.app.ui.screens.AppState
import com.civicaction.app.ui.screens.CameraScreen
import com.civicaction.app.ui.screens.MainViewModel
import com.civicaction.app.ui.screens.SubmissionScreen
import com.civicaction.app.ui.theme.CivicActionAppTheme

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val database = AppDatabase.getDatabase(this)
        val locationTracker = LocationTracker(this)
        val imageAnalyzer = ImageAnalyzer(this)
        val workManager = WorkManager.getInstance(applicationContext)

        viewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(locationTracker, imageAnalyzer, database.reportDao(), workManager) as T
            }
        })[MainViewModel::class.java]

        setContent {
            CivicActionAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val state = viewModel.appState.collectAsState().value

                    when (state) {
                        is AppState.Camera -> {
                            CameraScreen(onImageCaptured = { uri ->
                                viewModel.onImageCaptured(uri)
                            })
                        }
                        is AppState.Submission -> {
                            SubmissionScreen(
                                state = state,
                                onSubmit = { category ->
                                    viewModel.submitReport(
                                        imageUri = state.imageUri,
                                        category = category,
                                        lat = state.latitude,
                                        lng = state.longitude
                                    )
                                }
                            )
                        }
                        is AppState.Success -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(text = "Report Submitted Successfully!", style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}
