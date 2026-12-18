package top.qubik65536.onebit.scene

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.pico.spatial.ui.foundation.content.SpatialView
import top.qubik65536.onebit.logic.Bench

private const val LEFT = "left"
private const val RIGHT = "right"
private const val CARD = "card"
private const val TAG = "tag"

/** The one Stage: two switches either side, the bulb above them and the card between. */
@Composable
fun BenchStage() {
    var bench by remember { mutableStateOf(Bench()) }
    val lamp = remember { Lamp() }
    LaunchedEffect(lamp) { snapshotFlow { bench }.collect(lamp::show) }
    SpatialView(
        modifier = Modifier.fillMaxSize(),
        attachments = {
            AttachmentPanel(LEFT) { SwitchPanel("switch.left", "Left switch", bench.left) { bench = bench.flipLeft() } }
            AttachmentPanel(RIGHT) { SwitchPanel("switch.right", "Right switch", bench.right) { bench = bench.flipRight() } }
            AttachmentPanel(TAG) { LightTag(bench.light) }
            AttachmentPanel(CARD) { RuleCard(bench, { bench = bench.showRule() }, { bench = bench.startOver() }) }
        },
        initial = { content, panels ->
            content.addEntity(lamp.root)
            panels.entity(LEFT)?.let { content.addEntity(it.at(-Layout.SWITCH_ACROSS, Layout.SWITCH_UP, Layout.DEPTH).turned(yaw = Layout.SWITCH_YAW)) }
            panels.entity(RIGHT)?.let { content.addEntity(it.at(Layout.SWITCH_ACROSS, Layout.SWITCH_UP, Layout.DEPTH).turned(yaw = -Layout.SWITCH_YAW)) }
            panels.entity(TAG)?.let { content.addEntity(it.at(0f, Layout.TAG_UP, Layout.DEPTH)) }
            panels.entity(CARD)?.let { content.addEntity(it.at(0f, Layout.CARD_UP, Layout.DEPTH)) }
        },
    )
    DisposableEffect(lamp) { onDispose { lamp.root.destroy() } }
}
