package com.example.leveragecalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.floor

private val Bg = Color(0xFF0B1017)
private val Panel = Color(0xFF151E29)
private val Green = Color(0xFF36D399)
private val Muted = Color(0xFF94A3B8)
private val White = Color(0xFFF1F5F9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CalculatorScreen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen() {
    var risk by remember { mutableIntStateOf(300) }
    var capitalText by remember { mutableStateOf("2000") }
    var instrument by remember { mutableStateOf("BTC") }
    var slText by remember { mutableStateOf("0.20") }
    var instrumentExpanded by remember { mutableStateOf(false) }

    val capital = capitalText.toDoubleOrNull() ?: 0.0
    val sl = slText.toDoubleOrNull() ?: 0.0
    val valid = capital in 2000.0..100000.0 && sl in 0.10..3.00
    val rawLev = if (valid) risk / (capital * ((sl + 0.10) / 100.0)) else 0.0
    val leverage = if (valid) floor(rawLev).toInt() else 0
    val position = if (leverage >= 1) capital * leverage else 0.0
    val stopLossCost = position * (sl / 100.0)
    val fees = position * 0.001
    val estimatedLoss = stopLossCost + fees
    val fmt = NumberFormat.getNumberInstance(Locale("en", "IN"))
    fun money(value: Double) = "₹" + fmt.format(kotlin.math.round(value).toLong())

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Green, onPrimary = Bg,
        onBackground = White, onSurface = White, secondary = Muted
    )) {
        Column(
            Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("LEVERAGE CALCULATOR", color = White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text("Risk-first position sizing", color = Muted, fontSize = 13.sp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionLabel("SELECT RISK")
                val risks = listOf(100, 200, 300, 400, 500, 600, 700, 800, 900, 1000)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    risks.chunked(5).forEach { group ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            group.forEach { amount ->
                                val selected = risk == amount
                                Box(
                                    Modifier.weight(1f).height(44.dp)
                                        .background(if (selected) Green else Panel, RoundedCornerShape(11.dp))
                                        .border(1.dp, if (selected) Green else Color(0xFF293545), RoundedCornerShape(11.dp))
                                        .clickable { risk = amount },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("₹$amount", color = if (selected) Bg else White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("TRADING CAPITAL")
                OutlinedTextField(
                    value = capitalText, onValueChange = { capitalText = it.filter { c -> c.isDigit() }.take(6) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    leadingIcon = { Text("₹", color = Green, fontWeight = FontWeight.Bold) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = { Text("Enter an amount from ₹2,000 to ₹1,00,000", color = Muted) },
                    colors = fieldColors()
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("INSTRUMENT")
                ExposedDropdownMenuBox(expanded = instrumentExpanded, onExpandedChange = { instrumentExpanded = !instrumentExpanded }) {
                    OutlinedTextField(
                        value = instrument, onValueChange = {}, readOnly = true, modifier = Modifier.menuAnchor().fillMaxWidth(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = instrumentExpanded) },
                        colors = fieldColors()
                    )
                    ExposedDropdownMenu(expanded = instrumentExpanded, onDismissRequest = { instrumentExpanded = false }) {
                        listOf("BTC", "ETH", "DOGE", "SOL", "XRP", "BNB", "ADA", "AVAX", "LINK", "XAU", "Other").forEach {
                            DropdownMenuItem(text = { Text(it) }, onClick = { instrument = it; instrumentExpanded = false })
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("STOP-LOSS DISTANCE")
                OutlinedTextField(
                    value = slText, onValueChange = { value -> if (value.matches(Regex("^\\d{0,1}(\\.\\d{0,2})?$"))) slText = value },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, suffix = { Text("%", color = Muted) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    supportingText = { Text("Use your entry-to-stop distance (0.10%–3.00%)", color = Muted) },
                    colors = fieldColors()
                )
            }

            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("CALCULATED POSITION", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                if (valid && leverage >= 1) {
                    Text("${leverage}×", color = Green, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Recommended leverage", color = Muted, fontSize = 13.sp)
                    HorizontalDivider(color = Color(0xFF293545))
                    ResultRow("Position size", money(position))
                    ResultRow("Stop-loss amount", money(stopLossCost))
                    ResultRow("Round-trip brokerage", money(fees))
                    HorizontalDivider(color = Color(0xFF293545))
                    ResultRow("Estimated total loss", money(estimatedLoss), Green)
                    Text("Risk limit: ${money(risk.toDouble())}", color = Muted, fontSize = 12.sp)
                } else {
                    Text("—", color = Green, fontSize = 44.sp, fontWeight = FontWeight.Bold)
                    Text(if (!valid) "Enter valid capital and SL values." else "No valid 1× position fits this risk limit. Reduce the SL or increase risk/capital settings.", color = Muted, fontSize = 13.sp)
                }
            }

            Text("Assumptions: 0.05% fee on entry + 0.05% on exit. Leverage is rounded down. Funding, slippage, taxes and exchange-specific charges are excluded. This is a risk-sizing estimate, not a liquidation calculator.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun SectionLabel(label: String) {
    Text(label, color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
}

@Composable
private fun ResultRow(label: String, value: String, valueColor: Color = White) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Muted, fontSize = 13.sp)
        Text(value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Green, unfocusedBorderColor = Color(0xFF354255),
    focusedTextColor = White, unfocusedTextColor = White,
    cursorColor = Green, focusedContainerColor = Panel, unfocusedContainerColor = Panel
)
