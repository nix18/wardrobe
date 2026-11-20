package io.github.nix18.wardrobe.ui.tryon

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.domain.ModelPresets
import io.github.nix18.wardrobe.core.model.BackgroundTemplate
import io.github.nix18.wardrobe.core.model.PoseGuide

@Composable
internal fun PoseGuide.localizedName(): String {
    if (!isPreset) return name
    val label = when (id) {
        "pose-stand" -> R.string.pose_stand
        "pose-hand-hip" -> R.string.pose_hand_hip
        "pose-hands-hips" -> R.string.pose_hands_hips
        "pose-pockets" -> R.string.pose_pockets
        "pose-one-pocket" -> R.string.pose_one_pocket
        "pose-walk" -> R.string.pose_walk
        "pose-arms-crossed" -> R.string.pose_arms_crossed
        "pose-wave" -> R.string.pose_wave
        "pose-cross-legs" -> R.string.pose_cross_legs
        "pose-hand-head" -> R.string.pose_hand_head
        "pose-sit" -> R.string.pose_sit
        else -> return name
    }
    return stringResource(label)
}

@Composable
internal fun PoseGuide.localizedDescription(): String {
    if (!isPreset) return description
    val label = when (id) {
        "pose-stand" -> R.string.pose_stand_description
        "pose-hand-hip" -> R.string.pose_hand_hip_description
        "pose-hands-hips" -> R.string.pose_hands_hips_description
        "pose-pockets" -> R.string.pose_pockets_description
        "pose-one-pocket" -> R.string.pose_one_pocket_description
        "pose-walk" -> R.string.pose_walk_description
        "pose-arms-crossed" -> R.string.pose_arms_crossed_description
        "pose-wave" -> R.string.pose_wave_description
        "pose-cross-legs" -> R.string.pose_cross_legs_description
        "pose-hand-head" -> R.string.pose_hand_head_description
        "pose-sit" -> R.string.pose_sit_description
        else -> return description
    }
    return stringResource(label)
}

@Composable
internal fun BackgroundTemplate.localizedName(): String {
    if (!isPreset) return name
    val label = when (id) {
        "background-ivory" -> R.string.background_preset_ivory
        "background-stone" -> R.string.background_preset_stone
        "background-arch" -> R.string.background_preset_arch
        "background-window" -> R.string.background_preset_window
        else -> return name
    }
    return stringResource(label)
}

@Composable
internal fun ModelPresets.Preset.localized(): ModelPresets.Preset {
    val nameLabel = when (id) {
        "female-fresh" -> R.string.model_preset_female_fresh
        "female-tall" -> R.string.model_preset_female_tall
        "female-curvy" -> R.string.model_preset_female_curvy
        "male-standard" -> R.string.model_preset_male_standard
        "male-athletic" -> R.string.model_preset_male_athletic
        "male-relaxed" -> R.string.model_preset_male_relaxed
        else -> return this
    }
    val appearanceLabel = when (id) {
        "female-fresh" -> R.string.model_appearance_female_fresh
        "female-tall" -> R.string.model_appearance_female_tall
        "female-curvy" -> R.string.model_appearance_female_curvy
        "male-standard" -> R.string.model_appearance_male_standard
        "male-athletic" -> R.string.model_appearance_male_athletic
        "male-relaxed" -> R.string.model_appearance_male_relaxed
        else -> return this
    }
    return copy(name = stringResource(nameLabel), appearance = stringResource(appearanceLabel))
}
