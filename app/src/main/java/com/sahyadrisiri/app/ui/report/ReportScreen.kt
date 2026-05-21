package com.sahyadrisiri.app.ui.report

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.sahyadrisiri.app.domain.model.FlowLevel
import com.sahyadrisiri.app.domain.model.SmellLevel
import com.sahyadrisiri.app.ui.theme.SahyadriBlue
import com.sahyadrisiri.app.ui.theme.StreamClean
import com.sahyadrisiri.app.ui.theme.StreamPolluted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    viewModel: ReportViewModel = hiltViewModel(),
    onSubmitSuccess: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    var showDropdown by remember { mutableStateOf(false) }
    val filteredRivers = remember(state.streamName) {
        if (state.streamName.isEmpty()) {
            com.sahyadrisiri.app.domain.model.DefaultRivers.list
        } else {
            com.sahyadrisiri.app.domain.model.DefaultRivers.list.filter {
                it.name.contains(state.streamName, ignoreCase = true) ||
                it.district.contains(state.streamName, ignoreCase = true)
            }
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fine = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fine || coarse) {
            viewModel.fetchLocation()
        }
    }

    LaunchedEffect(state.submitSuccess) {
        if (state.submitSuccess) { 
            onSubmitSuccess()
            viewModel.resetForm() 
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report my stream") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SahyadriBlue,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = state.streamName,
                    onValueChange = {
                        viewModel.onStreamNameChange(it)
                        showDropdown = true
                    },
                    label = { Text("Stream or spring name") },
                    placeholder = { Text("Search or type e.g. Kali Nadi") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { showDropdown = !showDropdown }) {
                            Icon(
                                imageVector = if (showDropdown) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                                contentDescription = "Toggle default rivers list"
                            )
                        }
                    }
                )

                if (showDropdown) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                        ) {
                            if (filteredRivers.isEmpty()) {
                                Text(
                                    "No matching preloaded river found. You can type any name!",
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            } else {
                                filteredRivers.forEach { river ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(river.name, style = MaterialTheme.typography.bodyMedium)
                                                Text(
                                                    "${river.district} · Lat: ${river.lat}, Lng: ${river.lng}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.Gray
                                                )
                                            }
                                        },
                                        onClick = {
                                            viewModel.onDefaultRiverSelected(river)
                                            showDropdown = false
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Clarity (1 = murky, 5 = crystal clear)", style = MaterialTheme.typography.labelMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Slider(
                            value = state.clarity.toFloat(),
                            onValueChange = { viewModel.onClarityChange(it.toInt()) },
                            valueRange = 1f..5f, steps = 3,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(thumbColor = StreamClean, activeTrackColor = StreamClean)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text("${state.clarity}/5", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Flow level", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FlowLevel.entries.forEach { level ->
                            FilterChip(
                                selected = state.flow == level,
                                onClick = { viewModel.onFlowChange(level) },
                                label = { Text(level.name.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Smell", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmellLevel.entries.forEach { level ->
                            FilterChip(
                                selected = state.smell == level,
                                onClick = { viewModel.onSmellChange(level) },
                                label = { Text(level.name.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Checkbox(checked = state.visiblePollution, onCheckedChange = { viewModel.onPollutionToggle() })
                Text("I can see visible pollution (foam, discolouration, garbage)")
            }

            if (state.visiblePollution) {
                OutlinedTextField(
                    value = state.pollutionNote,
                    onValueChange = viewModel::onPollutionNoteChange,
                    label = { Text("Describe what you see") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = SahyadriBlue.copy(alpha = 0.05f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Report Location", style = MaterialTheme.typography.titleMedium, color = SahyadriBlue)
                    
                    if (state.lat != 0.0 && state.lng != 0.0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                Icons.Outlined.Place,
                                contentDescription = "Location Pin",
                                tint = SahyadriBlue,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text("Lat: ${"%.6f".format(state.lat)}", style = MaterialTheme.typography.bodyMedium)
                                Text("Lng: ${"%.6f".format(state.lng)}", style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(Modifier.weight(1f))
                            val isPrefilled = state.locationLabel.contains("Pre-filled")
                            SuggestionChip(
                                onClick = {},
                                label = { Text(if (isPrefilled) "Stream Target" else "GPS Detected") }
                            )
                        }
                    } else {
                        Text(
                            "No location selected yet. Tap below to detect your current location.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    OutlinedButton(
                        onClick = {
                            val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            if (hasFine || hasCoarse) {
                                viewModel.fetchLocation()
                            } else {
                                launcher.launch(arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.isLocating
                    ) {
                        if (state.isLocating) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(if (state.lat != 0.0 && state.lng != 0.0) "Override using GPS Location" else "Detect GPS Location")
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Switch(checked = state.isAnonymous, onCheckedChange = { viewModel.onAnonymousToggle() })
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Submit anonymously")
                    Text("Your identity will not be stored", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            state.errorMessage?.let { msg ->
                Card(colors = CardDefaults.cardColors(containerColor = StreamPolluted.copy(alpha = 0.1f))) {
                    Text(msg, modifier = Modifier.padding(12.dp), color = StreamPolluted)
                }
            }

            Button(
                onClick = { viewModel.submitReport() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SahyadriBlue),
                enabled = !state.isSubmitting
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(if (state.isSubmitting) "Submitting..." else "Submit report", color = Color.White)
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}
