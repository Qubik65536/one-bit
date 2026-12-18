package top.qubik65536.onebit.scene

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.math.Vector3
import kotlin.math.abs
import top.qubik65536.onebit.logic.GATES
import top.qubik65536.onebit.logic.Latch
import top.qubik65536.onebit.logic.Net

/**
 * Where everything stands, in metres from the Stage's origin at the user's feet; forward is -z. The gates and wires
 * stand on a plane [DEPTH] in front, mounted on posts over a circuit board. Only the two feedback wires leave that
 * plane: Q's loop comes towards the user and Q̄'s goes back towards the board, so the loop that stores the bit stands
 * out in depth.
 */
object Layout {
    const val DEPTH = -1.1f
    const val LOOP_DEPTH = 0.055f

    const val BOARD_BEHIND = 0.085f
    const val BOARD_DEEP = 0.014f
    const val BOARD_LEFT = -0.68f
    const val BOARD_RIGHT = 0.60f
    const val BOARD_LOW = 1.355f
    const val BOARD_HIGH = 1.905f
    const val TRIM = 0.003f

    const val PANEL_ACROSS = -0.575f
    const val TOGGLE_ACROSS = -0.43f
    const val D_UP = 1.778f
    const val E_UP = 1.63f

    const val BELOW = 1.225f
    const val TIMING_ACROSS = -0.21f
    const val GUIDE_ACROSS = 0.27f

    /** A gate's body: a block and a half disc make the D of the symbol, and a bead at its tip makes the NOT. */
    const val BODY_LEFT = 0.04f
    const val BODY_WIDE = 0.06f
    const val BODY_HIGH = 0.07f
    const val BODY_DEEP = 0.024f
    const val BEAD = 0.009f
    const val PIN = 0.018f
    const val POST = 0.005f

    /** Where gate [g] stands: the inverter, the two input gates, then the loop, in the order of GATES. */
    val gates = listOf(-0.25f to 1.45f, -0.05f to 1.76f, -0.05f to 1.50f, 0.17f to 1.76f, 0.17f to 1.50f)

    const val WIRE = 0.004f
    const val HIGH_WIRE = 1.8f
    const val DOT = 0.007f
    const val LED = 0.02f
    const val LED_GLOW = 0.045f
    const val OUT_ACROSS = 0.40f

    const val PULSE = 0.009f
    const val PULSE_HALO = 0.02f
    const val PULSES = 24
    const val PULSE_MIN = 0.03f
}

private fun at(x: Float, y: Float, forward: Float = 0f) = Vector3(x, y, Layout.DEPTH + forward)

private fun Entity.at(p: Vector3): Entity = at(p.x, p.y, p.z)

private fun distance(a: Vector3, b: Vector3) = abs(b.x - a.x) + abs(b.y - a.y) + abs(b.z - a.z)

/** The x of the output pin of a gate centred at [x]. */
private fun outPin(x: Float) = x - Layout.BODY_LEFT + Layout.BODY_WIDE + Layout.BODY_HIGH / 2 + 2 * Layout.BEAD

private fun inPin(x: Float) = x - Layout.BODY_LEFT

/** One straight piece of wire and the axis it runs along, so that it can be thickened across that axis. */
private class Piece(val entity: Entity, val axis: Int)

/** A spark running along a path of wire, from [start] for [seconds]. */
private class Pulse(val entity: Entity) {
    var path: List<Vector3> = emptyList()
    var start = 0L
    var seconds = 0f

    fun place(now: Long): Boolean {
        val t = (now - start) / 1e9f / seconds
        if (t >= 1f || path.size < 2) {
            entity.enabled = false
            return false
        }
        val total = path.zipWithNext().sumOf { (a, b) -> distance(a, b).toDouble() }.toFloat()
        var left = total * t.coerceAtLeast(0f)
        for ((a, b) in path.zipWithNext()) {
            val d = distance(a, b)
            if (left <= d || b == path.last()) {
                val f = if (d == 0f) 0f else (left / d).coerceIn(0f, 1f)
                entity.at(a.x + (b.x - a.x) * f, a.y + (b.y - a.y) * f, a.z + (b.z - a.z) * f)
                break
            }
            left -= d
        }
        entity.enabled = true
        return true
    }
}

/**
 * The 3D circuit: a board, two toggle switches, five NAND gates on posts, wires that brighten and thicken at 1, a
 * spark along every wire whose level changes, and a lamp on each output.
 */
class Circuit {
    val root = Entity()
    val toggleD = Toggle("D switch")
    val toggleE = Toggle("E switch")

    private val looks = Net.entries.associateWith { flat(Look.low) }
    private val pieces = Net.entries.associateWith { mutableListOf<Piece>() }
    private val paths = Net.entries.associateWith { mutableListOf<List<Vector3>>() }
    private val qLamp = flat(Look.bitOff)
    private val notQLamp = flat(Look.bitOff)
    private val qGlow = thing(MeshResource.createSphere(Layout.LED_GLOW), flat(Look.glow))
    private val notQGlow = thing(MeshResource.createSphere(Layout.LED_GLOW), flat(Look.glow))
    private val pulses = mutableListOf<Pulse>()
    private val running = mutableListOf<Pulse>()
    private var shown: Latch? = null

    private fun piece(net: Net, a: Vector3, b: Vector3) {
        val d = floatArrayOf(abs(b.x - a.x), abs(b.y - a.y), abs(b.z - a.z))
        val axis = d.indices.maxBy { d[it] }
        val t = Layout.WIRE
        // Each piece runs a little past its ends so that corners close.
        val size = Vector3(if (axis == 0) d[0] + t else t, if (axis == 1) d[1] + t else t, if (axis == 2) d[2] + t else t)
        val entity = thing(MeshResource.createBox(size), looks.getValue(net)).at((a.x + b.x) / 2, (a.y + b.y) / 2, (a.z + b.z) / 2)
        root.addChild(entity)
        pieces.getValue(net) += Piece(entity, axis)
    }

    /** A wire for [net] through [points], each step along one axis. */
    private fun wire(net: Net, vararg points: Vector3) {
        for (i in 0 until points.size - 1) piece(net, points[i], points[i + 1])
        val length = points.toList().zipWithNext().sumOf { (a, b) -> distance(a, b).toDouble() }
        if (length >= Layout.PULSE_MIN) paths.getValue(net) += points.toList()
    }

    private fun dot(net: Net, p: Vector3) {
        root.addChild(thing(MeshResource.createSphere(Layout.DOT), looks.getValue(net)).at(p))
    }

    private fun board() {
        val wide = Layout.BOARD_RIGHT - Layout.BOARD_LEFT
        val high = Layout.BOARD_HIGH - Layout.BOARD_LOW
        val x = (Layout.BOARD_LEFT + Layout.BOARD_RIGHT) / 2
        val y = (Layout.BOARD_LOW + Layout.BOARD_HIGH) / 2
        val z = -Layout.BOARD_BEHIND
        root.addChild(thing(plateMesh(wide, high, Layout.BOARD_DEEP, 0.03f), solid(Look.board, 0.55f, 0.2f)).at(at(x, y, z)))
        // A lit edge just in front of the board's face.
        val front = z + Layout.BOARD_DEEP / 2 + 0.001f
        val trim = flat(Look.trim)
        val t = Layout.TRIM
        root.addChild(thing(MeshResource.createBox(Vector3(wide - 0.06f, t, t)), trim).at(at(x, Layout.BOARD_HIGH - 0.012f, front)))
        root.addChild(thing(MeshResource.createBox(Vector3(wide - 0.06f, t, t)), trim).at(at(x, Layout.BOARD_LOW + 0.012f, front)))
        root.addChild(thing(MeshResource.createBox(Vector3(t, high - 0.06f, t)), trim).at(at(Layout.BOARD_LEFT + 0.012f, y, front)))
        root.addChild(thing(MeshResource.createBox(Vector3(t, high - 0.06f, t)), trim).at(at(Layout.BOARD_RIGHT - 0.012f, y, front)))
    }

    /** One NAND gate centred on ([x], [y]), on a post from the board, its bead showing the level of [out]. */
    private fun gate(x: Float, y: Float, out: Net) {
        val body = thing(gateMesh(Layout.BODY_LEFT, Layout.BODY_WIDE, Layout.BODY_HIGH, Layout.BODY_DEEP), solid(Look.ceramic, 0.35f, 0.05f))
        root.addChild(body.at(at(x, y)))
        val tip = x - Layout.BODY_LEFT + Layout.BODY_WIDE + Layout.BODY_HIGH / 2 + Layout.BEAD
        root.addChild(thing(MeshResource.createSphere(Layout.BEAD), looks.getValue(out)).at(at(tip, y)))
        val post = Layout.BOARD_BEHIND - Layout.BODY_DEEP / 2
        root.addChild(thing(MeshResource.createCylinder(post, Layout.POST), solid(Look.steel, 0.3f, 0.9f)).at(at(x, y, -Layout.BODY_DEEP / 2 - post / 2)).turned(pitch = 90f))
    }

    /** An output lamp: a steel socket from the board, a bead that lights, and a soft glow around it while lit. */
    private fun lamp(y: Float, look: com.pico.spatial.core.ecs.resource.Material, glow: Entity) {
        val x = Layout.OUT_ACROSS + Layout.LED
        val post = Layout.BOARD_BEHIND
        root.addChild(thing(MeshResource.createCylinder(post, Layout.LED * 0.7f), solid(Look.steel, 0.3f, 0.9f)).at(at(x, y, -post / 2)).turned(pitch = 90f))
        root.addChild(thing(MeshResource.createSphere(Layout.LED), look).at(at(x, y)))
        root.addChild(glow.at(at(x, y)))
        glow.enabled = false
    }

    init {
        board()
        val g = Layout.gates
        GATES.forEachIndexed { i, nand -> gate(g[i].first, g[i].second, nand.out) }
        root.addChild(toggleD.root.at(at(Layout.TOGGLE_ACROSS, Layout.D_UP)))
        root.addChild(toggleE.root.at(at(Layout.TOGGLE_ACROSS, Layout.E_UP)))
        val (invX, invY) = g[0]
        val (sX, sY) = g[1]
        val (rX, rY) = g[2]
        val (qX, qY) = g[3]
        val (nqX, nqY) = g[4]
        val pin = Layout.PIN
        val start = Layout.TOGGLE_ACROSS + 0.03f
        val lead = 0.01f

        // D: to the top input of S̄'s gate, and down to both inputs of the inverter.
        val dY = sY + pin
        wire(Net.D, at(start, dY), at(inPin(sX), dY))
        val branch = invX - 0.07f
        wire(Net.D, at(branch, dY), at(branch, invY), at(inPin(invX) - lead, invY))
        wire(Net.D, at(inPin(invX) - lead, invY - pin), at(inPin(invX) - lead, invY + pin))
        wire(Net.D, at(inPin(invX) - lead, invY + pin), at(inPin(invX), invY + pin))
        wire(Net.D, at(inPin(invX) - lead, invY - pin), at(inPin(invX), invY - pin))
        dot(Net.D, at(branch, dY))
        dot(Net.D, at(inPin(invX) - lead, invY))

        // E: to the lower input of S̄'s gate and the upper input of R̄'s.
        val eY = Layout.E_UP
        val eX = inPin(sX) - 0.04f
        wire(Net.E, at(start, eY), at(eX, eY))
        wire(Net.E, at(eX, eY), at(eX, sY - pin), at(inPin(sX), sY - pin))
        wire(Net.E, at(eX, eY), at(eX, rY + pin), at(inPin(rX), rY + pin))
        dot(Net.E, at(eX, eY))

        // D̄: from the inverter to the lower input of R̄'s gate.
        val ndX = inPin(rX) - 0.06f
        wire(Net.NOT_D, at(outPin(invX), invY), at(ndX, invY), at(ndX, rY - pin), at(inPin(rX), rY - pin))

        // S̄ and R̄: into the loop's outer inputs.
        val midX = (outPin(sX) + inPin(qX)) / 2
        wire(Net.S, at(outPin(sX), sY), at(midX, sY), at(midX, qY + pin), at(inPin(qX), qY + pin))
        wire(Net.R, at(outPin(rX), rY), at(midX, rY), at(midX, nqY - pin), at(inPin(nqX), nqY - pin))

        // Q and Q̄: out to their lamps, and each back to the other gate, Q's loop towards the user and Q̄'s away.
        val loop = Layout.LOOP_DEPTH
        val qBranch = outPin(qX) + 0.025f
        val nqBranch = outPin(nqX) + 0.045f
        val backX = inPin(qX) - 0.025f
        val crossQ = (qY + nqY) / 2 - 0.04f
        val crossNotQ = (qY + nqY) / 2 + 0.04f
        wire(Net.Q, at(outPin(qX), qY), at(Layout.OUT_ACROSS, qY))
        wire(
            Net.Q,
            at(qBranch, qY), at(qBranch, qY, loop), at(qBranch, crossQ, loop), at(backX, crossQ, loop),
            at(backX, crossQ), at(backX, nqY + pin), at(inPin(nqX), nqY + pin),
        )
        dot(Net.Q, at(qBranch, qY))
        wire(Net.NOT_Q, at(outPin(nqX), nqY), at(Layout.OUT_ACROSS, nqY))
        wire(
            Net.NOT_Q,
            at(nqBranch, nqY), at(nqBranch, nqY, -loop), at(nqBranch, crossNotQ, -loop), at(backX + 0.01f, crossNotQ, -loop),
            at(backX + 0.01f, crossNotQ), at(backX + 0.01f, qY - pin), at(inPin(qX), qY - pin),
        )
        dot(Net.NOT_Q, at(nqBranch, nqY))

        lamp(qY, qLamp, qGlow)
        lamp(nqY, notQLamp, notQGlow)

        val sparkLook = flat(Look.pulse)
        val haloLook = flat(Look.pulseHalo)
        repeat(Layout.PULSES) {
            val spark = thing(MeshResource.createSphere(Layout.PULSE), sparkLook)
            spark.addChild(thing(MeshResource.createSphere(Layout.PULSE_HALO), haloLook))
            spark.enabled = false
            root.addChild(spark)
            pulses += Pulse(spark)
        }
    }

    /** Shows the level of every net; a net that changed since the last call sends a spark along its wires for [seconds]. */
    fun show(latch: Latch, now: Long, seconds: Float) {
        val before = shown
        for (net in Net.entries) {
            val high = latch[net]
            looks.getValue(net).setBaseColor(if (high) Look.high else Look.low)
            val s = if (high) Layout.HIGH_WIRE else 1f
            for (p in pieces.getValue(net)) {
                p.entity.pose.setScaleVector(Vector3(if (p.axis == 0) 1f else s, if (p.axis == 1) 1f else s, if (p.axis == 2) 1f else s))
            }
            if (before != null && before[net] != high) {
                for (path in paths.getValue(net)) {
                    val free = pulses.firstOrNull { it !in running } ?: break
                    free.path = path
                    free.start = now
                    free.seconds = seconds
                    running += free
                }
            }
        }
        qLamp.setBaseColor(if (latch[Net.Q]) Look.bitOn else Look.bitOff)
        notQLamp.setBaseColor(if (latch[Net.NOT_Q]) Look.bitOn else Look.bitOff)
        qGlow.enabled = latch[Net.Q]
        notQGlow.enabled = latch[Net.NOT_Q]
        toggleD.show(latch[Net.D])
        toggleE.show(latch[Net.E])
        shown = latch
    }

    /** Moves the sparks and the levers, [seconds] after the last frame. */
    fun frame(now: Long, seconds: Float) {
        running.removeAll { !it.place(now) }
        toggleD.frame(seconds)
        toggleE.frame(seconds)
    }

    companion object {
        /** Where the tag naming [net] stands: beside its wire. */
        fun tagSpot(net: Net): Vector3 {
            val g = Layout.gates
            return when (net) {
                Net.NOT_D -> at(g[0].first + 0.03f, g[0].second - 0.05f)
                Net.S -> at((outPin(g[1].first) + inPin(g[3].first)) / 2, g[1].second + 0.055f)
                Net.R -> at((outPin(g[2].first) + inPin(g[4].first)) / 2, g[2].second - 0.055f)
                Net.Q -> at(Layout.OUT_ACROSS + 0.12f, g[3].second)
                Net.NOT_Q -> at(Layout.OUT_ACROSS + 0.12f, g[4].second)
                else -> at(0f, 0f)
            }
        }

        /** Where the board's printed title stands. */
        val TITLE: Vector3 = at(-0.30f, Layout.BOARD_HIGH - 0.035f, -Layout.BOARD_BEHIND + Layout.BOARD_DEEP / 2 + 0.002f)
    }
}
