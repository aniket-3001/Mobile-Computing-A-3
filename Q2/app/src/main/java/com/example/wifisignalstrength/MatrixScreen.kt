package com.example.wifisignalstrength

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatrixScreen(
    locations: List<String>,
    matrix: List<List<Int>>,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("RSSI Matrix (rows = samples)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { inner ->
        val listState = rememberLazyListState()
        LazyColumn(
            state = listState,
            modifier = Modifier.padding(inner)
        ) {
            /* header row */
            item {
                DataRow(
                    cells = listOf("Idx") + locations,
                    isHeader = true
                )
            }
            /* 0..99 rows */
            itemsIndexed(matrix) { idx, row ->
                DataRow(
                    cells = listOf(idx.toString()) + row.map { it.toString() }
                )
            }
        }
    }
}

/* ---------- single row renderer ---------- */
@Composable
private fun DataRow(cells: List<String>, isHeader: Boolean = false) {
    val bg = if (isHeader) MaterialTheme.colorScheme.secondaryContainer
    else MaterialTheme.colorScheme.surfaceVariant
    val txt = if (isHeader) MaterialTheme.colorScheme.onSecondaryContainer
    else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(color = bg) {
        Row(Modifier.fillMaxWidth()) {
            cells.forEach { cell ->
                Text(
                    text = cell,
                    color = txt,
                    modifier = Modifier
                        .weight(1f)
                        .padding(6.dp)
                )
            }
        }
    }
}
