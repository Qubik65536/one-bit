package top.qubik65536.onebit.scene

import com.pico.spatial.core.ecs.AccessibilityComponent
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.HoverEffectComponent
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.math.Vector3

/** How the toggle is built, in metres. */
private const val PLATE_WIDE = 0.06f
private const val PLATE_HIGH = 0.08f
private const val PLATE_DEEP = 0.022f
private const val BOSS_RADIUS = 0.014f
private const val BOSS_DEEP = 0.012f
private const val LEVER = 0.05f
private const val LEVER_RADIUS = 0.0055f
private const val TIP = 0.011f

/** How far the lever leans from straight out, in degrees, and how fast it moves, in degrees a second. */
private const val LEAN = 32f
private const val SPEED = 600f

/**
 * A panel-mount toggle switch: a cut-corner plate with a round boss and a steel lever. Up is 1 and down is 0; the tip
 * lights while the switch is 1. It answers to gaze and pinch.
 */
class Toggle(name: String) {
    val root = Entity()
    private val pivot = Entity()
    private val tipLook = flat(Look.low)
    private var angle = LEAN
    private var goal = LEAN

    init {
        root.addChild(thing(plateMesh(PLATE_WIDE, PLATE_HIGH, PLATE_DEEP, 0.012f), solid(Look.graphite, 0.45f, 0.3f)))
        val boss = thing(MeshResource.createCylinder(BOSS_DEEP, BOSS_RADIUS), solid(Look.steel, 0.3f, 0.9f))
        root.addChild(boss.at(0f, 0f, PLATE_DEEP / 2 + BOSS_DEEP / 2).turned(pitch = 90f))
        root.addChild(pivot.at(0f, 0f, PLATE_DEEP / 2 + BOSS_DEEP))
        val lever = thing(MeshResource.createCylinder(LEVER, LEVER_RADIUS), solid(Look.steel, 0.2f, 1f))
        pivot.addChild(lever.at(0f, 0f, LEVER / 2).turned(pitch = 90f))
        pivot.addChild(thing(MeshResource.createSphere(TIP), tipLook).at(0f, 0f, LEVER))
        root.components.set(CollisionComponent(listOf(ShapeResource.createBox(Vector3(PLATE_WIDE, PLATE_HIGH, PLATE_DEEP + 2 * LEVER))), PhysicsMaterialResource()))
        root.components.set(InteractableComponent())
        root.components.set(HoverEffectComponent())
        root.components.set(AccessibilityComponent(label = name, value = "0").apply { isAccessibilityElement = true })
        lean()
    }

    private fun lean() {
        pivot.turned(pitch = angle)
    }

    fun show(high: Boolean) {
        goal = if (high) -LEAN else LEAN
        tipLook.setBaseColor(if (high) Look.high else Look.low)
    }

    /** Moves the lever towards its position, [seconds] after the last frame. */
    fun frame(seconds: Float) {
        if (angle == goal) return
        val by = SPEED * seconds
        angle = if (goal > angle) (angle + by).coerceAtMost(goal) else (angle - by).coerceAtLeast(goal)
        lean()
    }
}
