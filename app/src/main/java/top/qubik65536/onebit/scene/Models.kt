package top.qubik65536.onebit.scene

import com.pico.spatial.core.ecs.BoundingBox
import com.pico.spatial.core.ecs.resource.MaterialCullingMode
import com.pico.spatial.core.ecs.resource.MeshModel
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicallyBasedMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.Vector2
import com.pico.spatial.core.math.Vector3
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** A solid lit by the room: [metal] from 0 (ceramic, plastic) to 1 (polished steel). */
fun solid(color: Color4, roughness: Float, metal: Float = 0f): PhysicallyBasedMaterial =
    PhysicallyBasedMaterial.create().apply {
        setBaseColor(color)
        setRoughness(roughness)
        setMetallic(metal)
        setCullingMode(MaterialCullingMode.NONE)
    }

/** Builds a mesh from flat-shaded triangles, each wound to face along its normal. */
private class MeshBuilder {
    private val points = mutableListOf<Vector3>()
    private val normals = mutableListOf<Vector3>()
    private val indices = mutableListOf<Int>()

    fun triangle(a: Vector3, b: Vector3, c: Vector3, normal: Vector3) {
        val ab = Vector3(b.x - a.x, b.y - a.y, b.z - a.z)
        val ac = Vector3(c.x - a.x, c.y - a.y, c.z - a.z)
        val cross = Vector3(ab.y * ac.z - ab.z * ac.y, ab.z * ac.x - ab.x * ac.z, ab.x * ac.y - ab.y * ac.x)
        val facing = cross.x * normal.x + cross.y * normal.y + cross.z * normal.z >= 0
        val start = points.size
        points += if (facing) listOf(a, b, c) else listOf(a, c, b)
        repeat(3) { normals += normal }
        indices += listOf(start, start + 1, start + 2)
    }

    fun build(name: String): MeshResource {
        val low = Vector3(points.minOf { it.x }, points.minOf { it.y }, points.minOf { it.z })
        val high = Vector3(points.maxOf { it.x }, points.maxOf { it.y }, points.maxOf { it.z })
        val uv = points.map { Vector2((it.x - low.x) / (high.x - low.x), (it.y - low.y) / (high.y - low.y)) }
        return MeshResource.createWithMeshModel(MeshModel(points, indices, normals, emptyList(), uv), BoundingBox(low, high), name)
    }
}

/**
 * A convex outline in the xy plane, extruded [deep] along z and centred on z = 0: front and back faces and a wall
 * for every edge. The outline must run anticlockwise.
 */
private fun extruded(outline: List<Vector2>, deep: Float, name: String): MeshResource {
    val m = MeshBuilder()
    val front = deep / 2
    val cx = outline.map { it.x }.average().toFloat()
    val cy = outline.map { it.y }.average().toFloat()
    for (i in outline.indices) {
        val a = outline[i]
        val b = outline[(i + 1) % outline.size]
        m.triangle(Vector3(cx, cy, front), Vector3(a.x, a.y, front), Vector3(b.x, b.y, front), Vector3(0f, 0f, 1f))
        m.triangle(Vector3(cx, cy, -front), Vector3(b.x, b.y, -front), Vector3(a.x, a.y, -front), Vector3(0f, 0f, -1f))
        val dx = b.x - a.x
        val dy = b.y - a.y
        val length = sqrt(dx * dx + dy * dy)
        val out = Vector3(dy / length, -dx / length, 0f)
        m.triangle(Vector3(a.x, a.y, front), Vector3(a.x, a.y, -front), Vector3(b.x, b.y, -front), out)
        m.triangle(Vector3(a.x, a.y, front), Vector3(b.x, b.y, -front), Vector3(b.x, b.y, front), out)
    }
    return m.build(name)
}

/**
 * The body of an AND-shaped gate, as in the schematic symbol: a block whose right end is a half disc. Its left edge is
 * at -[left], the half disc's centre at [wide] - [left], and it is [high] tall and [deep] thick.
 */
fun gateMesh(left: Float, wide: Float, high: Float, deep: Float): MeshResource {
    val r = high / 2
    val round = wide - left
    val arc = 20
    val outline = buildList {
        add(Vector2(-left, -r))
        for (k in 0..arc) {
            val a = (-PI / 2 + PI * k / arc).toFloat()
            add(Vector2(round + r * cos(a), r * sin(a)))
        }
        add(Vector2(-left, r))
    }
    return extruded(outline, deep, "gate")
}

/** A box with its corners cut at 45°, seen from the front: the base of a toggle switch. */
fun plateMesh(wide: Float, high: Float, deep: Float, cut: Float): MeshResource {
    val x = wide / 2
    val y = high / 2
    val outline =
        listOf(
            Vector2(-x + cut, -y), Vector2(x - cut, -y), Vector2(x, -y + cut), Vector2(x, y - cut),
            Vector2(x - cut, y), Vector2(-x + cut, y), Vector2(-x, y - cut), Vector2(-x, -y + cut),
        )
    return extruded(outline, deep, "plate")
}
