package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.example.ui.theme.AppTemplate
import com.example.ui.theme.HeroMotif
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Menggerakkan GAMBAR ARTWORK asli di dalam kartu hero agar terasa benar-benar hidup:
 * - Level 1–6 (1D): kilau / geser sangat halus 1 sumbu
 * - Level 7–14 (2D): kupu-kupu mengepak/melayang, berlian berkilau, NAGA benar-benar bergerak meliuk,
 *   Libra berayun seimbang, Singa bernapas berwibawa
 * - Level 15–19 (3D): gerakan kamera sinematik 3D (zoom, geser, rotasi perspektif & kedalaman)
 */
@Composable
fun Modifier.livingArtworkMotion(
    template: AppTemplate,
    isMiniPreview: Boolean = false
): Modifier {
    val lvl = template.level
    if (lvl <= 1) return this

    val infinite = rememberInfiniteTransition(label = "art_alive_${template.id}")
    val durationMs = when {
        template.hasQueenCrown3DFx -> 4800
        template.hasKingCrown3DFx -> 5200
        template.hasThrone3DFx -> 5800
        template.hasEagleSupremeFx -> 4600
        template.hasGalaxyOrbitFx -> 9000
        template.hasLionSupremeFx -> 4800
        template.hasLibraScales -> 5800
        template.hasMovingDragon -> 4200 // Naga aktif meliuk & menerjang hidup!
        template.hasMovingButterfly -> 4600
        lvl >= 7 -> 6200
        else -> 8800
    }
    val p by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "art_phase"
    )
    val a = p * 2f * PI.toFloat()
    val ampMul = if (isMiniPreview) 0.65f else 1f

    val scale: Float
    val tx: Float
    val ty: Float
    val rotZ: Float
    val rotX: Float
    val rotY: Float

    when (template.motif) {
        HeroMotif.WAVE_FILIGREE,
        HeroMotif.MANDALA_ARCH,
        HeroMotif.BOTANICAL_FILIGREE -> {
            scale = 1.02f + 0.01f * sin(a)
            tx = sin(a) * 4f * ampMul
            ty = 0f
            rotZ = 0f
            rotX = 0f
            rotY = 0f
        }
        HeroMotif.WATCH_GUILLOCHE,
        HeroMotif.AURORA_RIBBON -> {
            scale = 1.03f + 0.018f * sin(a)
            tx = sin(a) * 8f * ampMul
            ty = 0f
            rotZ = 0f
            rotX = 0f
            rotY = 0f
        }
        HeroMotif.ROSE_BUTTERFLY,
        HeroMotif.ROYAL_EMERALD_BUTTERFLY -> {
            // Kupu-kupu melayang naik turun dengan kepakan halus
            scale = 1.06f + 0.045f * sin(a * 2f)
            tx = sin(a) * 12f * ampMul
            ty = cos(a * 2f) * 9f * ampMul
            rotZ = sin(a) * 2.4f * ampMul
            rotX = 0f
            rotY = 0f
        }
        HeroMotif.PRISM_DIAMOND,
        HeroMotif.PLATINUM_DIAMOND -> {
            // Berlian memantulkan cahaya dengan rotasi halus
            scale = 1.07f + 0.04f * sin(a)
            tx = cos(a) * 10f * ampMul
            ty = sin(a * 1.5f) * 6f * ampMul
            rotZ = sin(a) * 2.2f * ampMul
            rotX = 0f
            rotY = 0f
        }
        HeroMotif.CRYSTAL_DRAGON_DIAMOND,
        HeroMotif.IMPERIAL_GOLDEN_DRAGON -> {
            // NAGA benar-benar bergerak meliuk, maju-mundur & bernapas!
            scale = 1.13f + 0.06f * sin(a * 2f)
            tx = sin(a) * 20f * ampMul
            ty = sin(a * 2f) * 11f * ampMul
            rotZ = sin(a) * 4.0f * ampMul
            rotX = cos(a) * 3.5f * ampMul
            rotY = sin(a) * 5.0f * ampMul
        }
        HeroMotif.CELESTIAL_LIBRA_SCALES -> {
            // Timbangan Libra berayun seimbang dengan aura magis
            scale = 1.10f + 0.045f * sin(a * 2f)
            tx = sin(a) * 10f * ampMul
            ty = cos(a) * 7f * ampMul
            rotZ = sin(a) * 4.2f * ampMul
            rotX = sin(a * 2f) * 3.0f * ampMul
            rotY = cos(a) * 4.2f * ampMul
        }
        HeroMotif.SUPREME_SOLAR_LION -> {
            // Singa Raja bernapas berwibawa & mengaum dengan lonjakan zoom
            val breath = (sin(a) + 1f) / 2f
            scale = 1.10f + 0.085f * breath
            tx = sin(a * 2f) * 12f * ampMul
            ty = -breath * 9f * ampMul
            rotZ = sin(a) * 2.5f * ampMul
            rotX = sin(a) * 3.5f * ampMul
            rotY = cos(a) * 5.2f * ampMul
        }
        HeroMotif.GALAXY_SPIRAL_NEBULA -> {
            // Galaksi berputar lambat & melayang dalam ruang 3D
            scale = 1.16f + 0.06f * sin(a)
            tx = cos(a) * 16f * ampMul
            ty = sin(a) * 10f * ampMul
            rotZ = sin(a) * 5.5f * ampMul
            rotX = sin(a) * 5.0f * ampMul
            rotY = cos(a) * 6.5f * ampMul
        }
        HeroMotif.ROYAL_GOLDEN_EAGLE -> {
            // Elang Emas terbang menukik & membumbung di udara 3D
            scale = 1.15f + 0.075f * sin(a * 2f)
            tx = sin(a) * 18f * ampMul
            ty = cos(a * 2f) * 13f * ampMul
            rotZ = sin(a) * 4.8f * ampMul
            rotX = sin(a * 2f) * 5.5f * ampMul
            rotY = cos(a) * 7.5f * ampMul
        }
        HeroMotif.ROYAL_GOLDEN_THRONE -> {
            // Kamera naik megah menyorot Kursi Tahta 3D dengan kedalaman sinematik
            val rise = (sin(a) + 1f) / 2f
            scale = 1.14f + 0.08f * rise
            tx = sin(a) * 15f * ampMul
            ty = (0.5f - rise) * 16f * ampMul
            rotZ = sin(a) * 2.2f * ampMul
            rotX = sin(a) * 6.5f * ampMul
            rotY = cos(a) * 8.5f * ampMul
        }
        HeroMotif.IMPERIAL_KING_CROWN -> {
            // Mahkota Raja diputar seperti pameran perhiasan 3D mewah
            scale = 1.16f + 0.08f * sin(a * 2f)
            tx = cos(a) * 16f * ampMul
            ty = sin(a * 2f) * 10f * ampMul
            rotZ = sin(a) * 3.8f * ampMul
            rotX = sin(a) * 7.5f * ampMul
            rotY = cos(a) * 10.5f * ampMul
        }
        HeroMotif.SUPREME_QUEEN_CROWN -> {
            // Puncak tertinggi! Mahkota Ratu 3D holografik berputar elegan & memancarkan kilau berlian
            scale = 1.18f + 0.085f * ((sin(a * 2f) + 1f) / 2f)
            tx = sin(a) * 18f * ampMul
            ty = cos(a * 2f) * 11f * ampMul
            rotZ = sin(a) * 4.2f * ampMul
            rotX = sin(a * 1.5f) * 8.2f * ampMul
            rotY = cos(a) * 12.0f * ampMul
        }
        else -> {
            scale = 1f
            tx = 0f
            ty = 0f
            rotZ = 0f
            rotX = 0f
            rotY = 0f
        }
    }

    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
        translationX = tx
        translationY = ty
        rotationZ = rotZ
        rotationX = rotX
        rotationY = rotY
        cameraDistance = 10f * density
    }
}
