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

private const val SCAN_INTERVAL = 1_000L
private const val MAX_SCANS = 100
private const val DUMMY_RSSI = -100     // shown for missing samples

data class UiState(
    val locations: List<String> = listOf("Location 1", "Location 2", "Location 3"),
    val selectedLocation: String = "Location 1",
    val isScanning: Boolean = false,
    val status: String = "Status: Not Scanning",
    val resultsText: String = ""
)

class WiFiScannerViewModel(private val ctx: Context) : ViewModel() {

    private val wifi =
        ctx.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

    private val _state = MutableStateFlow(UiState())
    val state = _state.asStateFlow()

    private val data: MutableMap<String, MutableList<Int>> = mutableMapOf()

    /* ---------- public helpers ---------- */

    fun hasLocationPermission(): Boolean =
        REQUIRED_PERMS.all {
            ContextCompat.checkSelfPermission(ctx, it) == PackageManager.PERMISSION_GRANTED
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
                wifi.startScan()
                delay(SCAN_INTERVAL)
            }
        }
    }

    fun stopScanning() {
        if (!_state.value.isScanning) return
        _state.value = _state.value.copy(isScanning = false, status = "Status: Not Scanning")
        _state.value = _state.value.copy(resultsText = buildResultString())
    }

    fun hasAnyData(): Boolean = data.values.any { it.isNotEmpty() }

    /* ---------- matrix builder ---------- */

    /** Returns a 100×3 matrix (rows = samples, cols = locations). */
    fun getMatrix(): List<List<Int>> {
        val locs = _state.value.locations
        return List(MAX_SCANS) { row ->
            List(locs.size) { col ->
                val list = data[locs[col]] ?: emptyList()
                if (row < list.size) list[row] else DUMMY_RSSI
            }
        }
    }

    /* ---------- broadcast receiver ---------- */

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

    /* ---------- helpers ---------- */

    private fun List<ScanResult>.toAverage(): Int? =
        if (isEmpty()) null else sumOf { it.level } / size

    private fun buildResultString(): String = buildString {
        data.forEach { (loc, arr) ->
            appendLine("$loc:")
            if (arr.isNotEmpty()) {
                appendLine("  Samples: ${arr.size}")
                appendLine("  Min RSSI: ${arr.minOrNull()} dBm")
                appendLine("  Max RSSI: ${arr.maxOrNull()} dBm")
                appendLine("  Avg RSSI: %.2f dBm".format(arr.average()))
            } else appendLine("  — no data —")
            appendLine()
        }
    }

    companion object {
        private val REQUIRED_PERMS = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }
}
