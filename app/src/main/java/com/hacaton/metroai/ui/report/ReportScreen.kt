package com.hacaton.metroai.ui.report

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.hacaton.metroai.data.model.DefectCategory
import com.hacaton.metroai.ui.report.ReportStep.CAMERA
import com.hacaton.metroai.ui.report.ReportStep.FORM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    viewModel: ReportViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.sendSuccess, state.savedAsDraft) {
        if (state.sendSuccess == true) {
            val msg = if (state.savedAsDraft) "Сохранено как черновик, отправится при появлении сети" else "Отправлено"
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSuccessAndDraft()
        }
    }
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (state.step) {
                            CAMERA -> "Фото дефекта"
                            FORM -> "Описание"
                            else -> "Место"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

        AnimatedContent(
            targetState = state.step,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "report_step"
        ) { step ->
            when (step) {
                CAMERA -> CameraStep(
                    modifier = Modifier.padding(padding),
                    onImageCaptured = viewModel::onPhotoCaptured,
                    onError = { viewModel.clearError() }
                )
                FORM -> FormStep(
                    modifier = Modifier.padding(padding),
                    state = state,
                    viewModel = viewModel
                )
                else -> FormStep(Modifier.padding(padding), state, viewModel)
            }
        }
    }
}

@Composable
private fun CameraStep(
    modifier: Modifier,
    onImageCaptured: (java.io.File) -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
    Box(modifier = modifier.fillMaxSize()) {
        if (hasCameraPermission) {
            com.hacaton.metroai.ui.camera.CameraCapture(
                modifier = Modifier.fillMaxSize(),
                onImageCaptured = onImageCaptured,
                onError = onError
            )
        } else {
            Text(
                "Разрешите доступ к камере в настройках",
                Modifier.padding(24.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormStep(
    modifier: Modifier,
    state: ReportUiState,
    viewModel: ReportViewModel
) {
    val scrollState = rememberScrollState()
    var categoryExpanded by remember { mutableStateOf(false) }
    var stationExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        state.photoFile?.let { file ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AsyncImage(
                    model = file,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            TextButton(onClick = viewModel::retakePhoto) {
                Text("Сделать фото заново")
            }
            Spacer(Modifier.height(8.dp))
        }

        Text("Категория", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(4.dp))
        ExposedDropdownMenuBox(
            expanded = categoryExpanded,
            onExpandedChange = { categoryExpanded = it }
        ) {
            OutlinedTextField(
                value = state.category.displayName,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = categoryExpanded,
                onDismissRequest = { categoryExpanded = false }
            ) {
                DefectCategory.entries.forEach { cat ->
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(cat.icon, null, Modifier.size(24.dp))
                                Spacer(Modifier.size(8.dp))
                                Text(cat.displayName)
                            }
                        },
                        onClick = {
                            viewModel.onCategorySelected(cat)
                            categoryExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = state.description,
            onValueChange = viewModel::onDescriptionChange,
            label = { Text("Опишите проблему кратко") },
            placeholder = { Text("например: рваное сиденье у окна") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3,
            supportingText = { Text("${state.description.length}/200") }
        )

        Spacer(Modifier.height(16.dp))
        Text("Линия / станция", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(4.dp))

        LaunchedEffect(Unit) {
            if (state.stations.isEmpty()) viewModel.loadLocationAndStations()
        }

        ExposedDropdownMenuBox(
            expanded = stationExpanded,
            onExpandedChange = { stationExpanded = it }
        ) {
            OutlinedTextField(
                value = state.metroStation ?: state.metroLine ?: "Выберите станцию или подождите...",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stationExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = stationExpanded,
                onDismissRequest = { stationExpanded = false }
            ) {
                state.stations.forEach { station ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                "${station.lineName}: ${station.name}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        onClick = {
                            viewModel.onStationSelected(station)
                            stationExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = viewModel::submitReport,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isSending && state.photoBase64 != null
        ) {
            Icon(Icons.Default.Send, null, Modifier.size(20.dp))
            Spacer(Modifier.size(8.dp))
            Text(if (state.isSending) "Отправка…" else "Отправить")
        }
    }
}
