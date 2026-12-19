package com.niteshkumarjha.apps.miniai.presentation.screens.history

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.niteshkumarjha.apps.miniai.domain.models.ExperimentRecord
import com.niteshkumarjha.apps.miniai.presentation.components.ExperimentCard

@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var selectedRecordForDetail by remember { mutableStateOf<ExperimentRecord?>(null) }
    var showClearDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.exportedCsvContent) {
        state.exportedCsvContent?.let { csv ->
            val sendIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, csv)
                type = "text/csv"
            }
            val shareIntent = Intent.createChooser(sendIntent, "Export Experiment Results CSV")
            context.startActivity(shareIntent)
            viewModel.clearCsvExport()
        }
    }

    if (selectedRecordForDetail != null) {
        ExperimentDetailDialog(
            record = selectedRecordForDetail!!,
            onDismiss = { selectedRecordForDetail = null }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear Experiment History") },
            text = { Text("Are you sure you want to delete all experiment history records? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearHistory()
                        showClearDialog = false
                    }
                ) {
                    Text("Clear All", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Experiment History",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${state.experiments.size} record(s) logged",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row {
                        IconButton(onClick = { viewModel.exportCsv() }) {
                            Icon(imageVector = Icons.Default.Download, contentDescription = "Export CSV")
                        }
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear History",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            if (state.availableModelIds.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = state.selectedFilterModelId == null,
                                onClick = { viewModel.selectModelFilter(null) },
                                label = { Text("All Models") },
                                leadingIcon = { Icon(imageVector = Icons.Default.FilterList, contentDescription = null) }
                            )
                        }
                        items(state.availableModelIds) { modelId ->
                            FilterChip(
                                selected = state.selectedFilterModelId == modelId,
                                onClick = { viewModel.selectModelFilter(modelId) },
                                label = { Text(modelId) }
                            )
                        }
                    }
                }
            }

            if (state.isLoading) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (state.experiments.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("No experiment records found.")
                        }
                    }
                }
            } else {
                items(state.experiments) { record ->
                    ExperimentCard(
                        record = record,
                        onClick = { selectedRecordForDetail = record },
                        onDelete = { viewModel.deleteExperiment(record.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun ExperimentDetailDialog(
    record: ExperimentRecord,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Experiment #${record.id}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Model Name: ${record.modelName}")
                Text("Model ID: ${record.modelId}")
                Text("Model Version: ${record.modelVersion}")
                Text("Inputs: ${record.inputValues.joinToString(", ")}")
                Text("Prediction: %.6f".format(record.prediction), fontWeight = FontWeight.Bold)
                record.expectedOutput?.let {
                    Text("Expected Output: %.6f".format(it))
                }
                record.absoluteError?.let {
                    Text("Absolute Error: %.6f".format(it))
                }
                Text("Execution Time: %.2f ms".format(record.executionDurationMs))
                Text("Timestamp: ${record.timestamp}")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
