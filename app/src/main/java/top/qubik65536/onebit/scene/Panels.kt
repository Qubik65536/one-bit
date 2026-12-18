package top.qubik65536.onebit.scene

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text
import top.qubik65536.onebit.logic.Bench
import top.qubik65536.onebit.logic.Inputs

/** Gives a control a fixed name that `pico-cli interact` can find. */
fun Modifier.named(name: String) = semantics { testTagsAsResourceId = true }.testTag(name)

@Composable
private fun Words(text: String, size: Int = 18, color: Color = Look.ink, strong: Boolean = false, modifier: Modifier = Modifier) =
    Text(
        text,
        modifier = modifier,
        color = color,
        fontSize = size.sp,
        lineHeight = (size * 1.35f).sp,
        fontWeight = if (strong) FontWeight.Bold else FontWeight.Normal,
    )

private fun onOff(on: Boolean) = if (on) "on" else "off"

/** A rounded navy card, the background of every panel. */
private fun Modifier.card(width: Int) = width(width.dp).clip(RoundedCornerShape(28.dp)).background(Look.navy)

/**
 * A lever in a slot: up and marked I when on, down and marked O when off. Its place and mark say the position without
 * colour; the fill repeats it.
 */
@Composable
private fun Lever(on: Boolean) =
    Box(Modifier.size(width = 96.dp, height = 160.dp).clip(RoundedCornerShape(48.dp)).background(if (on) Look.soft else Color(0x33000000))) {
        Box(
            Modifier.align(if (on) Alignment.TopCenter else Alignment.BottomCenter).padding(10.dp).size(76.dp).clip(CircleShape)
                .background(if (on) Look.cyan else Look.quiet),
            contentAlignment = Alignment.Center,
        ) {
            Words(if (on) "I" else "O", size = 30, color = Look.dark, strong = true)
        }
    }

/** One switch, flipped by a pinch anywhere on its panel. */
@Composable
fun SwitchPanel(name: String, label: String, on: Boolean, onFlip: () -> Unit) =
    Column(
        Modifier.card(220).named(name).toggleable(value = on, role = Role.Switch, onValueChange = { onFlip() }).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Words(label, size = 20, strong = true)
        Lever(on)
        Words(if (on) "ON" else "OFF", size = 28, color = if (on) Look.cyan else Look.quiet, strong = true)
    }

/** The words under the bulb: what the light is doing, without relying on its colour. */
@Composable
fun LightTag(on: Boolean) =
    Box(Modifier.clip(RoundedCornerShape(20.dp)).background(Look.navy).padding(horizontal = 18.dp, vertical = 6.dp)) {
        Words(if (on) "● Light on" else "○ Light off", size = 20, color = if (on) Look.warm else Look.quiet, strong = true)
    }

@Composable
private fun Cell(text: String, color: Color = Look.ink, strong: Boolean = false) =
    Words(text, size = 18, color = color, strong = strong, modifier = Modifier.width(88.dp))

/** One position of the switches: what the light did, or ? until the user has tried it. */
@Composable
private fun PositionRow(inputs: Inputs, seen: Boolean, now: Boolean) =
    Row(
        Modifier.clip(RoundedCornerShape(12.dp)).background(if (now) Look.soft else Color.Transparent).padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Cell(onOff(inputs.left))
        Cell(onOff(inputs.right))
        when {
            !seen -> Cell("?", Look.quiet)
            inputs.light -> Cell("● on", Look.warm, strong = true)
            else -> Cell("○ off", Look.quiet)
        }
        Words(if (now) "◀ now" else "", size = 16, color = Look.cyan)
    }

@Composable
private fun CardButton(name: String, text: String, onClick: () -> Unit) =
    Box(
        Modifier.named(name).clip(RoundedCornerShape(22.dp)).background(Look.cyan).clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 10.dp),
    ) {
        Words(text, size = 20, color = Look.dark, strong = true)
    }

/** The card between the switches: every position, what each did once tried, and the rule once all four are known. */
@Composable
fun RuleCard(bench: Bench, onShowRule: () -> Unit, onStartOver: () -> Unit) =
    Column(Modifier.card(420).padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Words("What turns the light on?", size = 24, color = Look.cyan, strong = true)
        Row(Modifier.padding(horizontal = 12.dp)) {
            Cell("Left", Look.quiet)
            Cell("Right", Look.quiet)
            Cell("Light", Look.quiet)
        }
        for (inputs in Inputs.ALL) PositionRow(inputs, inputs in bench.seen, inputs == bench.inputs)
        when {
            bench.ruleShown -> {
                Words("The light is on when exactly one switch is on.", size = 20, strong = true)
                Words("This rule is called exclusive OR, or XOR.", size = 18, color = Look.quiet)
                CardButton("bench.start_over", "Start over", onStartOver)
            }
            bench.allSeen -> {
                Words("You have tried all four. Can you say the rule?", size = 18)
                CardButton("bench.show_rule", "Show the rule", onShowRule)
            }
            else -> Words("Tried ${bench.seen.size} of 4. Flip a switch to try another.", size = 18, color = Look.quiet)
        }
    }
