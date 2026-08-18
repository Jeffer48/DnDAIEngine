package com.dndaiengine.ui.screens.character_creation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dndaiengine.ui.components.LoadingIndicator
import com.dndaiengine.ui.components.ScreenHeader
import com.dndaiengine.ui.screens.character_creation.steps.*
import com.dndaiengine.ui.theme.DnDColors
import androidx.compose.foundation.background

@Composable
fun CharacterCreationScreen(onComplete: (String) -> Unit, onCancel: () -> Unit, viewModel: CharacterCreationViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(state.creationComplete) {
        val id = state.createdCharacterId
        if (state.creationComplete && id != null) onComplete(id)
    }
    Box(modifier = Modifier.fillMaxSize().background(DnDColors.BackgroundPrimary)) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = "Crear Personaje", icon = Icons.AutoMirrored.Filled.ArrowBack, onIconClick = onCancel)
            StepIndicator(currentStep = state.currentStep, totalSteps = 5)
            when (state.currentStep) {
                0 -> RaceStep(state.availableRaces, state.selectedRace, viewModel::selectRace, viewModel::nextStep, viewModel.canProceed())
                1 -> ClassStep(state.availableClasses, state.selectedClass, viewModel::selectClass, viewModel::nextStep, viewModel::previousStep, viewModel.canProceed())
                2 -> StatsStep(state.attributes, state.rolledStats, viewModel::rollStats, viewModel::assignAttribute, viewModel::clearAttribute, viewModel::nextStep, viewModel::previousStep, viewModel.canProceed())
                3 -> BackgroundStep(state.availableBackgrounds, state.selectedBackground, state.characterName, viewModel::selectBackground, viewModel::setCharacterName, viewModel::nextStep, viewModel::previousStep, viewModel.canProceed())
                4 -> ReviewStep(state, viewModel::createCharacter, viewModel::previousStep, state.isLoading)
            }
        }
        if (state.isLoading) Box(modifier = Modifier.fillMaxSize().background(DnDColors.BackgroundPrimary.copy(alpha = 0.8f)), contentAlignment = Alignment.Center) { LoadingIndicator(message = "Creando personaje...") }
    }
}
