package top.qubik65536.onebit.scene

import androidx.compose.ui.graphics.Color
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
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

    val bulbOff = Color4(0.20f, 0.23f, 0.29f, 1f)
    val bulbOn = Color4(1f, 0.83f, 0.35f, 1f)
    val halo = Color4(1f, 0.85f, 0.40f, 0.22f)
    val socket = Color4(0.55f, 0.60f, 0.66f, 1f)
    val wireOff = Color4(0.30f, 0.35f, 0.42f, 1f)
    val wireOn = Color4(0.56f, 0.89f, 1f, 1f)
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

fun thing(mesh: MeshResource, material: UnlitMaterial): Entity =
    Entity().apply { components.set(ModelComponent(mesh, material)) }
