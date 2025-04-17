package com.example.wifisignalstrength

import android.Manifest
import android.content.*
import android.content.pm.PackageManager
import android.net.wifi.ScanResult
import android.net.wifi.WifiManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val SCAN_INTERVAL = 1_000L      // 1 s
private const val MAX_SCANS = 100

data class UiState(
    val locations: List<String> = listOf("Location 1", "Location 2", "Location 3"),
    val selectedLocation: String = "Location 1",
    val isScanning: Boolean = false,
    val status: String = "Status: Not Scanning",
    val resultsText: String = ""
)

class WiFiScannerViewModel(private val ctx: Context) : ViewModel() {

    private val wifi = ctx.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
    private val _state = MutableStateFlow(UiState())
    val state = _state.asStateFlow()

    /*  location → collected scan averages  */
    private val data: MutableMap<String, MutableList<Int>> = mutableMapOf()

    /* ------------------------------------------------------ */
    /*                      public API                        */
    /* ------------------------------------------------------ */

    fun hasLocationPermission(): Boolean =
        REQUIRED_PERMISSIONS.all { perm ->
            ContextCompat.checkSelfPermission(ctx, perm) == PackageManager.PERMISSION_GRANTED
        }

    fun selectLocation(loc: String) {
        _state.value = _state.value.copy(selectedLocation = loc)
    }

    fun startScanning() {
        if (_state.value.isScanning) return
        val loc = _state.value.selectedLocation
        data.putIfAbsent(loc, mutableListOf())

        _state.value = _state.value.copy(isScanning = true, status = "Status: Scanning at $loc")
        viewModelScope.launch {
            while (_state.value.isScanning) {
                wifi.startScan()      // trigger scan
                delay(SCAN_INTERVAL)
            }
        }
    }

    fun stopScanning() {
        if (!_state.value.isScanning) return
        _state.value = _state.value.copy(isScanning = false, status = "Status: Not Scanning")
        _state.value = _state.value.copy(resultsText = buildResultString())
    }

    /* ------------------------------------------------------ */
    /*                  receiver registration                 */
    /* ------------------------------------------------------ */

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context?, intent: Intent?) {
            if (intent?.action != WifiManager.SCAN_RESULTS_AVAILABLE_ACTION) return
            val loc = _state.value.selectedLocation
            val avg = wifi.scanResults.toAverage() ?: return
            data[loc]!!.add(avg)

            if (data[loc]!!.size >= MAX_SCANS) stopScanning()
        }
    }

    init {
        ctx.registerReceiver(receiver, IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION))
    }

    override fun onCleared() {
        ctx.unregisterReceiver(receiver)
        super.onCleared()
    }

    /* ------------------------------------------------------ */
    /*                     helpers                             */
    /* ------------------------------------------------------ */

    private fun List<ScanResult>.toAverage(): Int? =
        if (isEmpty()) null else sumOf { it.level } / size

    private fun buildResultString(): String = buildString {
        data.forEach { (loc, scans) ->
            appendLine("$loc:")
            if (scans.isNotEmpty()) {
                val min = scans.minOrNull()!!
                val max = scans.maxOrNull()!!
                val avg = scans.average()
                appendLine("  Samples: ${scans.size}")
                appendLine("  Min RSSI: $min dBm")
                appendLine("  Max RSSI: $max dBm")
                appendLine("  Avg RSSI: %.2f dBm".format(avg))
            } else appendLine("  — no data —")
            appendLine()
        }
    }

    companion object {
        private val REQUIRED_PERMISSIONS = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }
}
