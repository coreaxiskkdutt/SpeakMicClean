package com.example.speakmicclean.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.speakmicclean.R
import com.example.speakmicclean.cleaning.CleaningMode
import com.example.speakmicclean.cleaning.CleaningProfile
import com.example.speakmicclean.cleaning.CleaningState
import com.example.speakmicclean.cleaning.CustomCleaning
import com.example.speakmicclean.cleaning.formatDuration
import kotlin.math.roundToInt

@Composable
fun HomeRoute(
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        onOpenSettings = onOpenSettings,
        onSelectMode = viewModel::selectMode,
        onStart = viewModel::startCleaning,
        onStop = viewModel::stopCleaning,
        onFrequencyChange = viewModel::updateFrequency,
        onDurationChange = viewModel::updateDuration,
        onIntensityChange = viewModel::updateIntensity,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onOpenSettings: () -> Unit,
    onSelectMode: (CleaningMode) -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onFrequencyChange: (Float) -> Unit,
    onDurationChange: (Int) -> Unit,
    onIntensityChange: (Int) -> Unit,
) {
    val running = state.cleaning as? CleaningState.Running
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.settings_title),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            StatusPanel(
                selectedProfile = state.selectedProfile,
                running = running,
                onStart = onStart,
                onStop = onStop,
            )
            Text(
                text = stringResource(R.string.choose_mode),
                style = MaterialTheme.typography.titleMedium,
            )
            ModeGrid(
                selected = state.selectedMode,
                enabled = running == null,
                onSelect = onSelectMode,
            )
            AnimatedVisibility(visible = state.selectedMode == CleaningMode.CUSTOM) {
                CustomPanel(
                    custom = state.custom,
                    enabled = running == null,
                    onFrequencyChange = onFrequencyChange,
                    onDurationChange = onDurationChange,
                    onIntensityChange = onIntensityChange,
                )
            }
            Text(
                text = stringResource(R.string.safety_reminder),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun StatusPanel(
    selectedProfile: CleaningProfile,
    running: CleaningState.Running?,
    onStart: () -> Unit,
    onStop: () -> Unit,
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (running != null) {
                CleaningTimer(running)
                Text(
                    text = stringResource(running.profile.mode.titleRes),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Button(
                    onClick = onStop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_stop),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(text = stringResource(R.string.action_stop))
                }
            } else {
                Text(
                    text = stringResource(R.string.status_ready),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(selectedProfile.mode.titleRes),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(selectedProfile.mode.descriptionRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_play),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            R.string.action_start_with_duration,
                            formatDuration(selectedProfile.durationMs),
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun CleaningTimer(running: CleaningState.Running) {
    Box(
        modifier = Modifier.size(200.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            progress = { running.progress },
            modifier = Modifier.fillMaxSize(),
            strokeWidth = 10.dp,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatDuration(running.remainingMs),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.time_remaining),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ModeGrid(
    selected: CleaningMode,
    enabled: Boolean,
    onSelect: (CleaningMode) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CleaningMode.entries.chunked(2).forEach { rowModes ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowModes.forEach { mode ->
                    ModeCard(
                        mode = mode,
                        selected = mode == selected,
                        enabled = enabled,
                        onClick = { onSelect(mode) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeCard(
    mode: CleaningMode,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val containerColor = if (selected) scheme.primaryContainer else scheme.surfaceVariant
    val contentColor = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant
    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 132.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor,
            disabledContentColor = contentColor,
        ),
        border = if (selected) BorderStroke(2.dp, scheme.primary) else null,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(mode.iconRes),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
            Text(
                text = stringResource(mode.titleRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(mode.descriptionRes),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun CustomPanel(
    custom: CustomCleaning,
    enabled: Boolean,
    onFrequencyChange: (Float) -> Unit,
    onDurationChange: (Int) -> Unit,
    onIntensityChange: (Int) -> Unit,
) {
    val frequencyFormat = stringResource(R.string.frequency_value)
    val durationFormat = stringResource(R.string.duration_value)
    val percentFormat = stringResource(R.string.percent_value)
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.custom_settings),
                style = MaterialTheme.typography.titleMedium,
            )
            SettingSlider(
                label = stringResource(R.string.custom_frequency),
                value = custom.frequencyHz,
                range = CustomCleaning.MIN_FREQUENCY_HZ..CustomCleaning.MAX_FREQUENCY_HZ,
                enabled = enabled,
                format = { frequencyFormat.format(it.roundToInt()) },
                onCommit = { onFrequencyChange(it.roundToInt().toFloat()) },
            )
            SettingSlider(
                label = stringResource(R.string.custom_duration),
                value = custom.durationSeconds.toFloat(),
                range = CustomCleaning.MIN_DURATION_SECONDS.toFloat()..CustomCleaning.MAX_DURATION_SECONDS.toFloat(),
                enabled = enabled,
                format = { durationFormat.format(it.roundToInt()) },
                onCommit = { onDurationChange(it.roundToInt()) },
            )
            SettingSlider(
                label = stringResource(R.string.custom_intensity),
                value = custom.intensityPercent.toFloat(),
                range = CustomCleaning.MIN_INTENSITY_PERCENT.toFloat()..CustomCleaning.MAX_INTENSITY_PERCENT.toFloat(),
                enabled = enabled,
                format = { percentFormat.format(it.roundToInt()) },
                onCommit = { onIntensityChange(it.roundToInt()) },
            )
        }
    }
}

@Composable
private fun SettingSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    enabled: Boolean,
    format: (Float) -> String,
    onCommit: (Float) -> Unit,
) {
    var draft by remember(value) { mutableStateOf(value) }
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = format(draft),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = draft,
            onValueChange = { draft = it },
            valueRange = range,
            enabled = enabled,
            onValueChangeFinished = { onCommit(draft) },
        )
    }
}
