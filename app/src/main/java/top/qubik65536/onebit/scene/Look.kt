package top.qubik65536.onebit.scene

import androidx.compose.ui.graphics.Color
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.Material
import com.pico.spatial.core.ecs.resource.MaterialCullingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3

/** Every colour of the bench, once: for panels ([Color]) and for 3D things ([Color4]). */
object Look {
    val navy = Color(0xF00E2A54)
    val ink = Color(0xFFE8F6FF)
    val quiet = Color(0xB3E8F6FF)
    val cyan = Color(0xFF8FE3FF)
    val soft = Color(0x298FE3FF)
    val dark = Color(0xFF0B2142)
    val warm = Color(0xFFFFD45A)

    /** A wire at 0 is dark and thin; at 1 it is bright cyan and thicker, so the level reads without colour too. */
    val low = Color4(0.24f, 0.28f, 0.35f, 1f)
    val high = Color4(0.56f, 0.89f, 1f, 1f)
    val gate = Color4(0.90f, 0.93f, 0.97f, 1f)
    val bitOff = Color4(0.20f, 0.23f, 0.29f, 1f)
    val bitOn = Color4(1f, 0.83f, 0.35f, 1f)
    val glow = Color4(1f, 0.85f, 0.40f, 0.22f)
    val pulse = Color4(0.92f, 0.98f, 1f, 1f)
    val pulseHalo = Color4(0.56f, 0.89f, 1f, 0.3f)
    val ceramic = Color4(0.86f, 0.89f, 0.93f, 1f)
    val board = Color4(0.04f, 0.09f, 0.17f, 1f)
    val trim = Color4(0.37f, 0.82f, 0.96f, 1f)
    val graphite = Color4(0.13f, 0.15f, 0.18f, 1f)
    val steel = Color4(0.78f, 0.80f, 0.84f, 1f)
}

/** Short words for placing 3D things. */
val Entity.pose: TransformComponent
    get() = components[TransformComponent::class.java] ?: TransformComponent().also { components.set(it) }

fun Entity.at(x: Float, y: Float, z: Float): Entity = apply { pose.setPosition(Vector3(x, y, z)) }

/** Angles in degrees. */
fun Entity.turned(pitch: Float = 0f, yaw: Float = 0f, roll: Float = 0f): Entity = apply {
    pose.setEulerAngles(EulerAngles(pitch, yaw, roll))
}

/** A flat colour that the room's light does not change, so that lit and dark stay easy to tell apart. */
fun flat(color: Color4): UnlitMaterial =
    UnlitMaterial.create(if (color.alpha < 1f) BlendingMode.TRANSPARENT else BlendingMode.OPAQUE).apply {
        setBaseColor(color)
        setCullingMode(MaterialCullingMode.NONE)
        setApplyToneMapping(false)
        if (color.alpha < 1f) setDepthWrite(false)
    }

fun thing(mesh: MeshResource, material: Material): Entity =
    Entity().apply { components.set(ModelComponent(mesh, material)) }
