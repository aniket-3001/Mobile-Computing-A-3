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
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.wifisignalstrength.ui.theme.WiFiSignalStrengthTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            WiFiSignalStrengthTheme {
                val ctx = LocalContext.current
                val snackbarHost = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                val viewModel = remember { WiFiScannerViewModel(ctx) }

                val nav = rememberNavController()

                /* ---------- permission launcher ---------- */
                val launcher =
                    rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestMultiplePermissions()
                    ) { perms ->
                        if (perms.values.any { !it }) {
                            scope.launch {
                                snackbarHost.showSnackbar("Location permission is required.")
                            }
                        } else viewModel.startScanning()
                    }

                NavHost(nav, startDestination = "scanner") {

                    composable("scanner") {
                        WiFiScannerScreen(
                            state = viewModel.state.collectAsState().value,
                            snackbarHost = snackbarHost,
                            onLocationSelected = viewModel::selectLocation,
                            onStartClick = {
                                if (viewModel.hasLocationPermission()) {
                                    viewModel.startScanning()
                                } else {
                                    launcher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            onStopClick = viewModel::stopScanning,
                            showMatrixEnabled = viewModel.hasAnyData(),
                            onShowMatrix = { nav.navigate("matrix") }
                        )
                    }

                    composable("matrix") {
                        MatrixScreen(
                            locations = viewModel.state.value.locations,
                            matrix = viewModel.getMatrix(),
                            onBack = { nav.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
