package com.example.wifisignalstrength

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.wifisignalstrength.ui.theme.WiFiSignalStrengthTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            WiFiSignalStrengthTheme {
                val context = LocalContext.current
                val snackbarHost = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                val viewModel = remember { WiFiScannerViewModel(context) }

                /* ---------- permission launcher ---------- */
                val permissionLauncher =
                    rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestMultiplePermissions()
                    ) { permissions: Map<String, Boolean> ->
                        if (permissions.values.any { !it }) {
                            scope.launch {
                                snackbarHost.showSnackbar("Location permission is required.")
                            }
                        } else {
                            viewModel.startScanning()
                        }
                    }

                WiFiScannerScreen(
                    state = viewModel.state.collectAsState().value,
                    snackbarHost = snackbarHost,
                    onLocationSelected = viewModel::selectLocation,
                    onStartClick = {
                        if (viewModel.hasLocationPermission()) {
                            viewModel.startScanning()
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    onStopClick = viewModel::stopScanning
                )
            }
        }
    }
}
