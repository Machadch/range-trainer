package com.machadolabs.rangetrainer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RangeTrainerApp() }
    }
}

private data class Street(
    val name: String, val board: String, val action: String, val question: String,
    val choices: List<String>, val preferred: Set<String>, val explanation: String, val hint: String
)

private val streets = listOf(
    Street("PREFLOP", "—", "BTN opens to 2.5 BB · BB calls",
        "What hands reach the flop in the Big Blind's calling range?",
        emptyList(), emptySet(),
        "The Big Blind defends wider against a Button open than against an early-position open. The range includes pairs, suited hands, broadways, suited connectors and some offsuit hands.",
        "Start with a reasonably wide defend range. Remove hands that would usually 3-bet or fold."),
    Street("FLOP", "8s 6d 2c", "BB checks · BTN bets ⅓ pot · BB calls",
        "After calling this small continuation bet, which hands remain in BB's range?",
        emptyList(), emptySet(),
        "A small bet is met by a range containing pairs, some ace-high floats, backdoor draws and stronger made hands. Exact composition depends on the preflop defend range.",
        "Remove most unpaired hands with no backdoors. Retain pairs, draws, floats and strong hands."),
    Street("TURN", "8s 6d 2c Qc", "BB checks",
        "Given the line so far, what should you do with As Qd?",
        listOf("Check back", "Bet ½ pot", "Bet ¾ pot"), setOf("Check back", "Bet ½ pot"),
        "You now have top pair with a strong kicker. Checking protects your checking range and controls the pot. A smaller value bet can also be reasonable against enough worse pairs and draws.",
        "Which worse hands call? Which better hands continue? What equity do you deny by betting?"),
    Street("RIVER", "8s 6d 2c Qc 4h", "BTN checks turn · BB bets ¾ pot",
        "What does BB's river betting range look like, and how should you respond?",
        listOf("Fold", "Call", "Raise"), setOf("Fold", "Call"),
        "This is a bluff-catching decision. Compare plausible value combinations with missed draws and natural bluffs. Top pair is not automatically a call or fold; the answer depends on how the range arrived here.",
        "Estimate combinations rather than labeling the bet as strong or weak. Consider value, missed draws and blockers.")
)

private val ranks = listOf("A", "K", "Q", "J", "T", "9", "8", "7", "6", "5", "4", "3", "2")
private val allHandClasses = (0..12).flatMap { row -> (0..12).map { col -> handAt(row, col) } }.toSet()

private data class HandCategory(val name: String, val description: String, val hands: Set<String>)
private val handCategories = listOf(
    HandCategory("Premium", "Top pairs and strongest ace-high hands", setOf("AA", "KK", "QQ", "JJ", "AKs", "AKo")),
    HandCategory("Broadways", "Two-card hands made from A through T", allHandClasses.filter { hand ->
        val high = hand.take(1)
        val low = hand.drop(1).take(1)
        high in listOf("A", "K", "Q", "J", "T") && low in listOf("A", "K", "Q", "J", "T")
    }.toSet()),
    HandCategory("Value", "Strong pairs and strong high-card hands", setOf("AA", "KK", "QQ", "JJ", "TT", "99", "AKs", "AKo", "AQs", "AQo", "AJs", "KQs")),
    HandCategory("Pocket pairs", "Every pair from deuces through aces", ranks.map { it + it }.toSet()),
    HandCategory("Suited aces", "All ace-x suited combinations", ranks.drop(1).map { "A" + it + "s" }.toSet()),
    HandCategory("Suited connectors", "Adjacent suited ranks", setOf("KQs", "QJs", "JTs", "T9s", "98s", "87s", "76s", "65s", "54s")),
    HandCategory("Speculative", "Suited one-gappers and smaller pairs", setOf("J9s", "T8s", "97s", "86s", "75s", "64s", "53s", "22", "33", "44", "55", "66", "77", "88")),
    HandCategory("Garbage", "Weak offsuit hands with poor playability", setOf("72o", "82o", "92o", "T2o", "J2o", "Q2o", "32o", "42o", "52o", "62o", "73o", "83o", "93o", "T3o", "J3o", "Q3o", "84o", "94o", "T4o", "J4o", "95o", "T5o"))
)
private fun handAt(row: Int, col: Int): String = when {
    row == col -> ranks[row] + ranks[col]
    row < col -> ranks[row] + ranks[col] + "s"
    else -> ranks[col] + ranks[row] + "o"
}


private enum class AppMode { HAND_WALKTHROUGH, POSITION_DRILL }
@Composable
private fun RangeTrainerApp() {
    var appMode by remember { mutableStateOf(AppMode.HAND_WALKTHROUGH) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF80CBC4), secondary = Color(0xFFFFD180), background = Color(0xFF101714), surface = Color(0xFF1A2520), onBackground = Color(0xFFE8F0EC), onSurface = Color(0xFFE8F0EC))) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { appMode = AppMode.HAND_WALKTHROUGH }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (appMode == AppMode.HAND_WALKTHROUGH) MaterialTheme.colorScheme.primary else Color(0xFF34423B), contentColor = if (appMode == AppMode.HAND_WALKTHROUGH) Color(0xFF102019) else Color.White)) { Text("Hand walkthrough", fontSize = 12.sp) }
                Button(onClick = { appMode = AppMode.POSITION_DRILL }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (appMode == AppMode.POSITION_DRILL) MaterialTheme.colorScheme.primary else Color(0xFF34423B), contentColor = if (appMode == AppMode.POSITION_DRILL) Color(0xFF102019) else Color.White)) { Text("Position drills", fontSize = 12.sp) }
            }
            if (appMode == AppMode.HAND_WALKTHROUGH) HandWalkthroughScreen() else PositionDrillScreen()
        }
    }
}
private data class DrillScenario(val title:String,val position:String,val hand:String,val action:String,val board:String,val choices:List<String>,val acceptable:Set<String>,val answer:String,val explanation:String,val rangeNote:String)
private val drillScenarios = listOf(
    DrillScenario("Button vs Cutoff open","BTN","As 9s","CO opens to 2.5 BB · blinds fold","",listOf("Fold","Call","3-bet to 7.5–8 BB"),setOf("Call","3-bet to 7.5–8 BB"),"Call or 3-bet","A suited ace blocks some strong continues and retains postflop playability. Both calling and 3-betting can be viable depending on configuration.","The Button can apply pressure to a Cutoff opening range while retaining position postflop."),
    DrillScenario("Cutoff first in","CO","Kc Qc","Action folds to you","",listOf("Fold","Open to 2–2.5 BB","Limp"),setOf("Open to 2–2.5 BB"),"Open to 2–2.5 BB","KQs is a strong, playable hand that belongs in a normal Cutoff opening range.","Opening ranges widen as you move closer to the Button because fewer players remain behind you."),
    DrillScenario("Big blind vs Button","BB","7h 6h","BTN opens to 2.5 BB · SB folds","",listOf("Fold","Call","3-bet to 11 BB"),setOf("Call"),"Call","A suited connected hand realizes equity reasonably well at a favorable price against a wide Button opening range.","The Big Blind defends wider because the blind is already invested and it closes the action."),
    DrillScenario("Single-raised pot · Button","BTN","Ah Qh","CO opened · you called · CO checks","Qd 8c 3s",listOf("Check back","Bet ⅓ pot","Bet ¾ pot"),setOf("Check back","Bet ⅓ pot"),"Check back or bet ⅓ pot","Top pair with a strong kicker can value bet small or check to protect the checking range.","Ask which worse hands call, which better hands continue, and which draws benefit from a free card."),
    DrillScenario("Turn · Flush draw","CO","Ks Qs","You raised preflop · BB called · BB checks","Jc 8s 3s 2d",listOf("Check","Bet ½ pot","Bet pot"),setOf("Check","Bet ½ pot"),"Check or bet ½ pot","A strong flush draw plus overcards has equity and can generate fold equity as a semi-bluff.","Prefer draws with useful blockers and strong improvement potential."),
    DrillScenario("River · Bluff catcher","BB","Ad Jc","You called preflop · checked flop and turn · BTN bets ¾ pot","Kd 8s 4c 2h 2d",listOf("Fold","Call","Raise"),setOf("Fold"),"Fold","Ace-high has little showdown value and is a poor bluff catcher on this runout.","Estimate value combinations and missed draws; compare the required bluff frequency with plausible bluffs.")
)
@Composable
private fun PositionDrillScreen() {
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<String?>(null) }
    var evaluated by remember { mutableStateOf(false) }
    var correct by remember { mutableIntStateOf(0) }
    var attempts by remember { mutableIntStateOf(0) }
    var filter by remember { mutableStateOf("All") }
    val pool = drillScenarios.filter { filter == "All" || (filter == "Preflop" && it.board.isBlank()) || (filter == "Postflop" && it.board.isNotBlank()) }
    val scenario = pool[index % pool.size]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("POSITION DRILLS", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text("Practice decisions by position", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("All","Preflop","Postflop").forEach { f -> FilterChip(selected = filter == f, onClick = { filter=f; index=0; selected=null; evaluated=false }, label = { Text(f) }) } }
        Text("Score: $correct / $attempts correct · Offline practice", color = Color.LightGray, fontSize = 12.sp)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(scenario.title.uppercase(), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("POSITION  ${scenario.position}   ·   STACK  100 BB", color = Color.LightGray, fontSize = 11.sp)
                Box(Modifier.fillMaxWidth().background(Color(0xFF174C3B), RoundedCornerShape(12.dp)).padding(20.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(scenario.hand, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold); if (scenario.board.isNotBlank()) Text("BOARD  ${scenario.board}", color = Color.White, fontSize = 13.sp) }
                }
                Text("ACTION", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text(scenario.action, fontSize = 15.sp)
                Text("Choose your action", fontWeight = FontWeight.Bold)
                scenario.choices.forEach { choice -> OutlinedButton(onClick = { if (!evaluated) selected=choice }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = if (selected==choice) Color(0xFF24483C) else Color.Transparent, contentColor = Color.White)) { Text(choice, modifier = Modifier.fillMaxWidth()) } }
                Button(onClick = { if (!evaluated && selected!=null) { attempts++; if (selected in scenario.acceptable) correct++; evaluated=true } }, enabled = selected!=null && !evaluated, modifier = Modifier.fillMaxWidth()) { Text("Evaluate decision") }
                if (evaluated) {
                    val good = selected in scenario.acceptable
                    Text(if (good) "Good decision" else "Review this decision", color = if (good) Color(0xFF80CBC4) else Color(0xFFFFB4AB), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("Training baseline: ${scenario.answer}", fontWeight = FontWeight.SemiBold)
                    Text(scenario.explanation, fontSize = 13.sp)
                    Text("RANGE REASONING", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text(scenario.rangeNote, fontSize = 13.sp)
                    Button(onClick = { index++; selected=null; evaluated=false }, modifier = Modifier.fillMaxWidth()) { Text("Next drill") }
                }
            }
        }
        Text("Curated practice examples. These are heuristics, not solver-derived frequencies.", color = Color.LightGray, fontSize = 11.sp)
    }
}

@Composable
private fun HandWalkthroughScreen() {
    var streetIndex by remember { mutableIntStateOf(0) }
    var villainRange by remember { mutableStateOf(setOf<String>()) }
    var selectedCategories by remember { mutableStateOf(setOf<String>()) }
    var lastRangeChange by remember { mutableStateOf("Select a group or individual hand to begin.") }
    var rangeInputMode by remember { mutableIntStateOf(0) }
    var rangeChecked by remember { mutableStateOf(false) }
    var selectedAction by remember { mutableStateOf<String?>(null) }
    var actionEvaluated by remember { mutableStateOf(false) }
    var handsCompleted by remember { mutableIntStateOf(0) }

    fun nextStreet() {
        if (streetIndex == streets.lastIndex) {
            streetIndex = 0
            handsCompleted++
        } else streetIndex++
        villainRange = emptySet()
        selectedCategories = emptySet()
        lastRangeChange = "Select a group or individual hand to begin."
        rangeChecked = false
        selectedAction = null
        actionEvaluated = false
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFF80CBC4), secondary = Color(0xFFFFD180),
        background = Color(0xFF101714), surface = Color(0xFF1A2520),
        onBackground = Color(0xFFE8F0EC), onSurface = Color(0xFFE8F0EC)
    )) {
        Scaffold(containerColor = MaterialTheme.colorScheme.background) { inset ->
            Column(
                Modifier.fillMaxSize().padding(inset).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("RANGE TRAINER", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Walk through a hand", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Hand " + (streetIndex + 1) + " of " + streets.size + " · " + handsCompleted + " completed · Offline", color = Color.LightGray, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    streets.forEachIndexed { index, _ ->
                        Box(Modifier.weight(1f).height(5.dp).background(if (index <= streetIndex) MaterialTheme.colorScheme.primary else Color(0xFF34423B), RoundedCornerShape(4.dp)))
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val street = streets[streetIndex]
                        Text(street.name, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("6-max · 100 BB effective · BTN vs BB", color = Color.LightGray, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            listOf("As", "Qd").forEach { card ->
                                Box(Modifier.background(Color(0xFF174C3B), RoundedCornerShape(9.dp)).padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Text(card, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text("HERO · BUTTON", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("BOARD", color = Color.LightGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(street.board, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        HorizontalDivider(color = Color(0xFF34423B))
                        Text("ACTION HISTORY", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(street.action, fontSize = 15.sp)
                        Text(street.question, fontWeight = FontWeight.Bold, fontSize = 17.sp)

                        if (streetIndex < 2) {
                            Text("Choose how you want to describe Villain's range.", color = Color.LightGray, fontSize = 12.sp)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { rangeInputMode = 0 },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = if (rangeInputMode == 0) MaterialTheme.colorScheme.primary else Color(0xFF34423B), contentColor = if (rangeInputMode == 0) Color(0xFF102019) else Color.White)
                                ) { Text("Hand matrix", fontSize = 12.sp) }
                                Button(
                                    onClick = { rangeInputMode = 1 },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = if (rangeInputMode == 1) MaterialTheme.colorScheme.primary else Color(0xFF34423B), contentColor = if (rangeInputMode == 1) Color(0xFF102019) else Color.White)
                                ) { Text("Categories", fontSize = 12.sp) }
                            }
                            if (rangeInputMode == 0) {
                                Text("Tap individual hand classes to include or remove them.", color = Color.LightGray, fontSize = 12.sp)
                                RangeMatrix(villainRange) { hand ->
                                    val removing = hand in villainRange
                                    villainRange = if (removing) villainRange - hand else villainRange + hand
                                    selectedCategories = emptySet()
                                    lastRangeChange = "$hand ${if (removing) "removed" else "added"} · ${villainRange.size} hand classes in range"
                                }
                            } else {
                                Text("Select broad hand groups. You can combine categories to build a rough range, then switch to the matrix to refine it.", color = Color.LightGray, fontSize = 12.sp)
                                handCategories.chunked(2).forEach { pair ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        pair.forEach { category ->
                                            val active = category.name in selectedCategories
                                            OutlinedButton(
                                                onClick = {
                                                    selectedCategories = if (active) selectedCategories - category.name else selectedCategories + category.name
                                                    villainRange = handCategories
                                                        .filter { it.name in selectedCategories }
                                                        .flatMap { it.hands }
                                                        .toSet()
                                                    lastRangeChange = "${category.name} ${if (active) "deselected" else "selected"} · ${villainRange.size} unique hand classes across ${selectedCategories.size} groups"
                                                },
                                                modifier = Modifier.weight(1f),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    containerColor = if (active) Color(0xFF28745F) else Color.Transparent,
                                                    contentColor = Color.White
                                                ),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(category.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                    Text(category.description, fontSize = 9.sp, lineHeight = 11.sp, color = Color.LightGray)
                                                }
                                            }
                                        }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF22332B)), shape = RoundedCornerShape(12.dp)) {
                                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text("LIVE RANGE FEEDBACK", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text(lastRangeChange, fontSize = 12.sp)
                                    val pairs = villainRange.count { it.length == 2 }
                                    val suited = villainRange.count { it.endsWith("s") }
                                    val offsuit = villainRange.count { it.endsWith("o") }
                                    Text("@@{villainRange.size} / 169 unique classes · $pairs pairs · $suited suited · $offsuit offsuit", color = Color.LightGray, fontSize = 11.sp)
                                    if (rangeInputMode == 1) {
                                        Text(if (selectedCategories.isEmpty()) "No groups active." else "Active groups: @@{selectedCategories.sorted().joinToString(", ")}", color = Color(0xFFFFD180), fontSize = 11.sp)
                                    } else {
                                        Text("Matrix edits clear the group tags; the hand selection remains intact.", color = Color.LightGray, fontSize = 10.sp)
                                    }
                                }
                            }
                            if (rangeChecked) {
                                Text("RANGE REASONING", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text(street.explanation, fontSize = 13.sp)
                                Text(street.hint, color = Color(0xFFFFD180), fontSize = 13.sp)
                                Button(onClick = { nextStreet() }, modifier = Modifier.fillMaxWidth()) { Text("Continue to next street") }
                            } else {
                                Button(onClick = { rangeChecked = true }, enabled = villainRange.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text("Check my range") }
                            }
                        } else {
                            street.choices.forEach { option ->
                                OutlinedButton(
                                    onClick = { if (!actionEvaluated) selectedAction = option },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (selectedAction == option) Color(0xFF24483C) else Color.Transparent,
                                        contentColor = Color.White
                                    )
                                ) { Text(option, modifier = Modifier.fillMaxWidth()) }
                            }
                            Button(onClick = { actionEvaluated = true }, enabled = selectedAction != null && !actionEvaluated, modifier = Modifier.fillMaxWidth()) { Text("Evaluate decision") }
                            if (actionEvaluated) {
                                val reasonable = selectedAction in street.preferred
                                Text(if (reasonable) "Reasonable decision" else "Review this decision", color = if (reasonable) Color(0xFF80CBC4) else Color(0xFFFFB4AB), fontWeight = FontWeight.Bold)
                                Text(street.explanation, fontSize = 13.sp)
                                Text("RANGE REASONING", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text(street.hint, fontSize = 13.sp)
                                Button(onClick = { nextStreet() }, modifier = Modifier.fillMaxWidth()) {
                                    Text(if (streetIndex == streets.lastIndex) "Restart hand" else "Continue")
                                }
                            }
                        }
                    }
                }
                Text("Training notes", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text(
                    "You estimate Villain's range from position and action history before making later-street decisions. The matrix uses 169 starting-hand classes, not individual suit combinations. Your selections are practice estimates, not solver-validated answers. This is a curated illustrative hand, not solver output.",
                    color = Color.LightGray, fontSize = 12.sp, lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun RangeMatrix(selected: Set<String>, onToggle: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        ranks.forEachIndexed { row, _ ->
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                ranks.forEachIndexed { col, _ ->
                    val hand = handAt(row, col)
                    val active = hand in selected
                    Box(
                        Modifier.weight(1f).aspectRatio(1f)
                            .background(if (active) Color(0xFF28745F) else Color(0xFF26332D), RoundedCornerShape(3.dp))
                            .border(0.5.dp, Color(0xFF45564D), RoundedCornerShape(3.dp))
                            .clickable { onToggle(hand) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(hand, fontSize = 8.sp, color = if (active) Color.White else Color(0xFFD4DED8), fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
    }
}
