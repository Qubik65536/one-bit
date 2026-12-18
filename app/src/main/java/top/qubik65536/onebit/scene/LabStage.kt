package top.qubik65536.onebit.scene

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.gesture.TargetEntity
import com.pico.spatial.ui.foundation.gesture.detectSpatialTapGesture
import kotlinx.coroutines.delay
import top.qubik65536.onebit.logic.Lab
import top.qubik65536.onebit.logic.Net

private const val SWITCH_D = "switch_d"
private const val SWITCH_E = "switch_e"
private const val TIMING = "timing"
private const val GUIDE = "guide"
private const val TITLE = "title"
private val TAGGED = listOf(Net.NOT_D, Net.S, Net.R, Net.Q, Net.NOT_Q)

/** One gate delay, in milliseconds, at normal speed and in slow motion. */
private const val DELAY_MS = 250L
private const val SLOW_DELAY_MS = 900L

/** A short click for a flipped switch. */
private class Click {
    private val tone = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 60) }.getOrNull()

    fun play() {
        tone?.startTone(ToneGenerator.TONE_PROP_BEEP, 30)
    }

    fun close() {
        tone?.release()
    }
}

/** The one Stage: the switches at the left, the circuit board in the middle, the timing diagram and the guide below. */
@Composable
fun LabStage() {
    val context = LocalContext.current
    var lab by remember { mutableStateOf(Lab()) }
    var slow by remember { mutableStateOf(false) }
    val circuit = remember { Circuit() }
    val click = remember { Click() }
    val flipD = {
        click.play()
        lab = lab.flipD()
    }
    val flipE = {
        click.play()
        lab = lab.flipE()
    }
    LaunchedEffect(circuit) {
        snapshotFlow { lab.latch to slow }.collect { (latch, isSlow) ->
            circuit.show(latch, System.nanoTime(), (if (isSlow) SLOW_DELAY_MS else DELAY_MS) / 1000f)
        }
    }
    LaunchedEffect(circuit) {
        var last = withFrameNanos { it }
        while (true) {
            withFrameNanos { frame ->
                circuit.frame(System.nanoTime(), ((frame - last) / 1e9f).coerceIn(0f, 0.1f))
                last = frame
            }
        }
    }
    LaunchedEffect(slow) {
        while (true) {
            delay(if (slow) SLOW_DELAY_MS else DELAY_MS)
            lab = lab.tick()
        }
    }
    SpatialView(
        modifier =
            Modifier.fillMaxSize().pointerInput(context) {
                detectSpatialTapGesture(context, targetedToEntity = TargetEntity.any()) {
                    when (it.targetEntity) {
                        circuit.toggleD.root -> flipD()
                        circuit.toggleE.root -> flipE()
                        else -> Unit
                    }
                }
            },
        attachments = {
            AttachmentPanel(SWITCH_D) { SwitchPanel("switch.d", "D", "data", lab.wantD, flipD) }
            AttachmentPanel(SWITCH_E) { SwitchPanel("switch.e", "E", "enable", lab.wantE, flipE) }
            for (net in TAGGED) AttachmentPanel(net.name) { NetTag(net, lab.latch[net]) }
            AttachmentPanel(TITLE) { Silkscreen() }
            AttachmentPanel(TIMING) { TimingPanel(lab) }
            AttachmentPanel(GUIDE) {
                GuidePanel(lab, slow, { slow = !slow }, { lab = lab.showRule() }, { lab = lab.startOver() })
            }
        },
        initial = { content, panels ->
            content.addEntity(circuit.root)
            panels.entity(SWITCH_D)?.let { content.addEntity(it.at(Layout.PANEL_ACROSS, Layout.D_UP, Layout.DEPTH)) }
            panels.entity(SWITCH_E)?.let { content.addEntity(it.at(Layout.PANEL_ACROSS, Layout.E_UP, Layout.DEPTH)) }
            for (net in TAGGED) {
                val p = Circuit.tagSpot(net)
                panels.entity(net.name)?.let { content.addEntity(it.at(p.x, p.y, p.z + 0.01f)) }
            }
            panels.entity(TITLE)?.let { val p = Circuit.TITLE; content.addEntity(it.at(p.x, p.y, p.z)) }
            panels.entity(TIMING)?.let { content.addEntity(it.at(Layout.TIMING_ACROSS, Layout.BELOW, Layout.DEPTH)) }
            panels.entity(GUIDE)?.let { content.addEntity(it.at(Layout.GUIDE_ACROSS, Layout.BELOW, Layout.DEPTH)) }
        },
    )
    DisposableEffect(circuit) {
        onDispose {
            click.close()
            circuit.root.destroy()
        }
    }
}
