package top.qubik65536.onebit.scene

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text
import top.qubik65536.onebit.logic.Lab
import top.qubik65536.onebit.logic.Net
import top.qubik65536.onebit.logic.Sample

/** Gives a control a fixed name that `pico-cli interact` can find. */
fun Modifier.named(name: String) = semantics { testTagsAsResourceId = true }.testTag(name)

@Composable
private fun Words(
    text: String,
    size: Int = 18,
    color: Color = Look.ink,
    strong: Boolean = false,
    mono: Boolean = false,
    modifier: Modifier = Modifier,
) =
    Text(
        text,
        modifier = modifier,
        color = color,
        fontSize = size.sp,
        lineHeight = (size * 1.35f).sp,
        fontFamily = if (mono) FontFamily.Monospace else null,
        fontWeight = if (strong) FontWeight.Bold else FontWeight.Normal,
    )

private fun bit(high: Boolean) = if (high) "1" else "0"

/** A rounded navy card, the background of every panel. */
private fun Modifier.card(width: Int) = width(width.dp).clip(RoundedCornerShape(24.dp)).background(Look.navy)

/**
 * The label beside a 3D toggle switch, which flips it too: the input's name, its role and its level in a large digit.
 * Pinching either the switch or this label flips it.
 */
@Composable
fun SwitchPanel(name: String, net: String, role: String, high: Boolean, onFlip: () -> Unit) =
    Column(
        Modifier.card(120).named(name).toggleable(value = high, role = Role.Switch, onValueChange = { onFlip() }).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Words(net, size = 26, color = Look.cyan, strong = true)
            Words(bit(high), size = 30, color = if (high) Look.ink else Look.quiet, strong = true, mono = true)
        }
        Words(role, size = 16, color = Look.quiet)
    }

/** The board's printed title, like silkscreen on a circuit board. */
@Composable
fun Silkscreen() = Words("ONE BIT  ·  GATED D LATCH  ·  5 × NAND", size = 16, color = Look.cyan, strong = true, mono = true)

/** The name and level of a net, beside its wire. */
@Composable
fun NetTag(net: Net, high: Boolean) =
    Box(Modifier.clip(RoundedCornerShape(14.dp)).background(Look.navy).padding(horizontal = 12.dp, vertical = 4.dp)) {
        Words("${net.label} = ${bit(high)}", size = if (net == Net.Q || net == Net.NOT_Q) 22 else 18, color = if (high) Look.cyan else Look.quiet, strong = true)
    }

/** One trace of the timing diagram: a square wave over the kept gate delays, newest on the right. */
@Composable
private fun Trace(label: String, samples: List<Sample>, level: (Sample) -> Boolean, color: Color) =
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Words(label, size = 18, strong = true, modifier = Modifier.width(24.dp))
        Canvas(Modifier.size(width = 340.dp, height = 34.dp)) {
            val step = size.width / Lab.HISTORY
            val top = 3.dp.toPx()
            val bottom = size.height - 3.dp.toPx()
            val stroke = 2.5.dp.toPx()
            drawLine(Color(0x33FFFFFF), Offset(0f, bottom), Offset(size.width, bottom), 1.dp.toPx())
            val offset = Lab.HISTORY - samples.size
            var last: Float? = null
            samples.forEachIndexed { i, s ->
                val x = (offset + i) * step
                val y = if (level(s)) top else bottom
                last?.let { if (it != y) drawLine(color, Offset(x, it), Offset(x, y), stroke) }
                drawLine(color, Offset(x, y), Offset(x + step, y), stroke)
                last = y
            }
        }
        Words(samples.lastOrNull()?.let { bit(level(it)) } ?: "0", size = 18, strong = true, mono = true)
    }

/** A logic analyser's view of D, E and Q, one column per gate delay. */
@Composable
fun TimingPanel(lab: Lab) =
    Column(Modifier.card(460).padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Words("Timing", size = 20, color = Look.cyan, strong = true)
        Trace("D", lab.history, { it.d }, Look.ink)
        Trace("E", lab.history, { it.e }, Look.ink)
        Trace("Q", lab.history, { it.q }, Look.warm)
        Words("One column is one gate delay.", size = 16, color = Look.quiet)
    }

@Composable
private fun CardButton(name: String, text: String, filled: Boolean = true, onClick: () -> Unit) =
    Box(
        Modifier.named(name).clip(RoundedCornerShape(20.dp)).background(if (filled) Look.cyan else Look.soft)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Words(text, size = 18, color = if (filled) Look.dark else Look.ink, strong = true)
    }

@Composable
private fun Task(done: Boolean, text: String) =
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Words(if (done) "✓" else "○", size = 18, color = if (done) Look.cyan else Look.quiet, strong = true)
        Words(text, size = 18, color = if (done) Look.ink else Look.quiet)
    }

/** What to try, and the rule once the user has seen the latch both follow and hold. */
@Composable
fun GuidePanel(lab: Lab, slow: Boolean, onSlow: () -> Unit, onShowRule: () -> Unit, onStartOver: () -> Unit) =
    Column(Modifier.card(380).padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Words("Can five gates remember?", size = 22, color = Look.cyan, strong = true)
        Task(lab.followed, "Set E to 1, then flip D. Does Q follow?")
        Task(lab.held, "Set E to 0, then flip D. Does Q change?")
        when {
            lab.ruleShown -> {
                Words("While E is 1, Q copies D. While E is 0, Q keeps its last value.", size = 18, strong = true)
                Words("The two gates on the right feed each other, so the loop holds one bit. This is a gated D latch.", size = 16, color = Look.quiet)
            }
            lab.bothFound -> CardButton("lab.show_rule", "Show the rule", onClick = onShowRule)
            else -> Unit
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CardButton("lab.slow", if (slow) "Slow motion: on" else "Slow motion: off", filled = false, onClick = onSlow)
            CardButton("lab.start_over", "Start over", filled = false, onClick = onStartOver)
        }
    }
