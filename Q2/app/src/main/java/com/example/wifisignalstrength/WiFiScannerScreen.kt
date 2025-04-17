package com.example.wifisignalstrength

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WiFiScannerScreen(
    state: UiState,
    snackbarHost: SnackbarHostState,
    onLocationSelected: (String) -> Unit,
    onStartClick: () -> Unit,
    onStopClick: () -> Unit,
    showMatrixEnabled: Boolean,
    onShowMatrix: () -> Unit
) {
    Scaffold(snackbarHost = { SnackbarHost(snackbarHost) }) { inner ->
        Column(
            Modifier
                .padding(inner)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Text("WiFi Signal Strength Logger", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(12.dp))

            /* ---------- location dropdown ---------- */
            var expanded by remember { mutableStateOf(false) }
            OutlinedTextField(
                value = state.selectedLocation,
                onValueChange = {},
                readOnly = true,
                label = { Text("Location") },
                trailingIcon = {
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.ArrowDropDown, null)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                state.locations.forEach { loc ->
                    DropdownMenuItem(
                        text = { Text(loc) },
                        onClick = {
                            expanded = false
                            onLocationSelected(loc)
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
                Button(
                    onClick = onStartClick,
                    enabled = !state.isScanning,
                    modifier = Modifier.weight(1f)
                ) { Text("Start Scanning") }

                Spacer(Modifier.width(8.dp))

                Button(
                    onClick = onStopClick,
                    enabled = state.isScanning,
                    modifier = Modifier.weight(1f)
                ) { Text("Stop Scanning") }
            }

            Spacer(Modifier.height(16.dp))
            Text(state.status)

            Spacer(Modifier.height(16.dp))
            Text(
                state.resultsText.ifBlank { "Results will appear here" },
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .weight(1f)
            )

            Spacer(Modifier.height(8.dp))

            /* ---------- show matrix button ---------- */
            Button(
                onClick = onShowMatrix,
                enabled = showMatrixEnabled,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Display Matrix") }
        }
    }
}
