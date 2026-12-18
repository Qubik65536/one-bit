package top.qubik65536.onebit.scene

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.math.Vector3
import kotlin.math.atan2
import kotlin.math.hypot
import top.qubik65536.onebit.logic.Bench

/** Where the bench stands, in metres from the Stage's origin at the user's feet; forward is -z. */
object Layout {
    /**
     * Far enough that the bulb, both switches and the card fit in one view at the emulator's eye height of about
     * 1.65 m; near enough to read 18 sp text.
     */
    const val DEPTH = -1.15f
    const val SWITCH_ACROSS = 0.37f
    const val SWITCH_UP = 1.49f
    const val SWITCH_YAW = 10f
    const val CARD_UP = 1.44f
    const val TAG_UP = 1.64f
    const val BULB_UP = 1.82f
    const val BULB_RADIUS = 0.08f
    const val HALO_RADIUS = 0.14f
    const val SOCKET_HEIGHT = 0.05f
    const val SOCKET_RADIUS = 0.035f

    /** Where a wire leaves a switch panel's top edge, and where it meets the socket. */
    const val WIRE_FROM_UP = SWITCH_UP + 0.12f
    const val WIRE_TO_ACROSS = 0.02f
    const val WIRE_THICKNESS = 0.006f

    /** The wires and the bulb stand just behind the panels, so the panels' edges cover the wires' ends. */
    const val BEHIND = 0.01f

    val SOCKET_BOTTOM = BULB_UP - BULB_RADIUS - SOCKET_HEIGHT
}

/** A straight wire from (x0, y0) to (x1, y1), at depth [z]. */
private fun wire(x0: Float, y0: Float, x1: Float, y1: Float, z: Float, look: com.pico.spatial.core.ecs.resource.UnlitMaterial): Entity {
    val length = hypot(x1 - x0, y1 - y0)
    val roll = Math.toDegrees(atan2((y1 - y0).toDouble(), (x1 - x0).toDouble())).toFloat()
    val mesh = MeshResource.createBox(Vector3(length, Layout.WIRE_THICKNESS, Layout.WIRE_THICKNESS))
    return thing(mesh, look).at((x0 + x1) / 2, (y0 + y1) / 2, z).turned(roll = roll)
}

/** The 3D part of the bench: the bulb on its socket, and one wire from each switch. */
class Lamp {
    val root = Entity()

    private val bulbLook = flat(Look.bulbOff)
    private val leftWireLook = flat(Look.wireOff)
    private val rightWireLook = flat(Look.wireOff)
    private val halo = thing(MeshResource.createSphere(Layout.HALO_RADIUS), flat(Look.halo))

    init {
        val z = Layout.DEPTH - Layout.BEHIND
        root.addChild(thing(MeshResource.createSphere(Layout.BULB_RADIUS), bulbLook).at(0f, Layout.BULB_UP, z))
        root.addChild(halo.at(0f, Layout.BULB_UP, z))
        val socketMiddle = Layout.SOCKET_BOTTOM + Layout.SOCKET_HEIGHT / 2
        root.addChild(thing(MeshResource.createCylinder(Layout.SOCKET_HEIGHT, Layout.SOCKET_RADIUS), flat(Look.socket)).at(0f, socketMiddle, z))
        root.addChild(wire(-Layout.SWITCH_ACROSS, Layout.WIRE_FROM_UP, -Layout.WIRE_TO_ACROSS, Layout.SOCKET_BOTTOM, z, leftWireLook))
        root.addChild(wire(Layout.SWITCH_ACROSS, Layout.WIRE_FROM_UP, Layout.WIRE_TO_ACROSS, Layout.SOCKET_BOTTOM, z, rightWireLook))
        halo.enabled = false
    }

    /** Lights the bulb and the wires as [bench] says. */
    fun show(bench: Bench) {
        bulbLook.setBaseColor(if (bench.light) Look.bulbOn else Look.bulbOff)
        halo.enabled = bench.light
        leftWireLook.setBaseColor(if (bench.left) Look.wireOn else Look.wireOff)
        rightWireLook.setBaseColor(if (bench.right) Look.wireOn else Look.wireOff)
    }
}
