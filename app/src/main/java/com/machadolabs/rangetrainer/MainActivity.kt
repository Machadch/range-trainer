package com.machadolabs.rangetrainer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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

private enum class Mode { PREFLOP, POSTFLOP }
private data class Scenario(
    val title: String, val position: String, val stack: String, val hand: String,
    val action: String, val board: String, val choices: List<String>, val answer: String,
    val acceptable: Set<String>, val explanation: String, val rangeNote: String, val frequency: String
)

private val preflop = listOf(
    Scenario("Button vs Cutoff open","BTN","100 BB","As 9s","CO opens to 2.5 BB · blinds fold","",
        listOf("Fold","Call","3-bet to 7.5–8 BB"),"3-bet to 7.5–8 BB",setOf("Call","3-bet to 7.5–8 BB"),
        "A suited ace can be a useful 3-bet candidate: the ace blocks some strong continues, and the hand retains postflop playability. Calling is also viable in many configurations.",
        "Think in ranges, not isolated hands. The Button can apply pressure to a Cutoff opening range while retaining position postflop.",
        "Illustrative mix: call and 3-bet can both appear. Exact frequencies depend on rake, opening size, stack depth, and solver configuration."),
    Scenario("Cutoff first in","CO","100 BB","Kc Qc","Action folds to you","",
        listOf("Fold","Open to 2–2.5 BB","Limp"),"Open to 2–2.5 BB",setOf("Open to 2–2.5 BB"),
        "KQs is a strong, playable hand that comfortably belongs in a normal Cutoff opening range.",
        "Opening ranges widen as you move closer to the Button because fewer players remain behind you.",
        "Training baseline: open. Exact opening frequency and sizing vary by table format and rake."),
    Scenario("Big blind vs Button","BB","100 BB","7h 6h","BTN opens to 2.5 BB · SB folds","",
        listOf("Fold","Call","3-bet to 11 BB"),"Call",setOf("Call"),
        "A suited connected hand realizes equity reasonably well at a favorable price and can defend against a wide Button opening range.",
        "The Big Blind defends wider than other positions because the blind is already invested and closes the action.",
        "Training baseline: defend by calling. Some configurations mix suited connectors into 3-bets.")
)

private val postflop = listOf(
    Scenario("Single-raised pot · Button","BTN","100 BB","Ah Qh","CO opened · you called · CO checks","Qd 8c 3s",
        listOf("Check back","Bet ⅓ pot","Bet ¾ pot"),"Bet ⅓ pot",setOf("Check back","Bet ⅓ pot"),
        "You have top pair with a strong kicker on a relatively dry board. A small bet can get value from weaker pairs and deny equity to overcards. Checking back can also protect your checking range.",
        "Ask which hands the opponent reaches the flop with, which hands continue versus a bet, and which hands benefit from seeing a free turn.",
        "Illustrative strategy: small bet and check can both be reasonable. Exact mix depends on ranges and board-specific solver output."),
    Scenario("Turn decision · Flush draw","CO","100 BB","Ks Qs","You raised preflop · BB called · BB checks","Jc 8s 3s 2d",
        listOf("Check","Bet ½ pot","Bet pot"),"Bet ½ pot",setOf("Check","Bet ½ pot"),
        "You have a strong flush draw plus overcards. Betting can generate fold equity while retaining substantial equity when called. Checking is viable in some strategies to realize equity.",
        "Semi-bluffs combine current equity with fold equity. Prefer draws with useful blockers and strong improvement potential.",
        "Illustrative strategy: check and a medium bet may both occur. This is not solver-derived frequency."),
    Scenario("River · Bluff catcher","BB","100 BB","Ad Jc","You called preflop · checked flop and turn · BTN bets ¾ pot","Kd 8s 4c 2h 2d",
        listOf("Fold","Call","Raise"),"Fold",setOf("Fold"),
        "On this runout, ace-high has little showdown value and does not beat the opponent's likely value region. A call needs the opponent to be bluffing often enough; this hand is a poor bluff catcher.",
        "Estimate the opponent's value combinations and missed draws. Compare the required bluff frequency to the bluffs plausibly available.",
        "Training baseline: fold. A real decision requires a complete action history and opponent range.")
)

@Composable
private fun RangeTrainerApp() {
    var mode by remember { mutableStateOf(Mode.PREFLOP) }
    var scenario by remember { mutableStateOf(preflop.first()) }
    var selected by remember { mutableStateOf<String?>(null) }
    var revealed by remember { mutableStateOf(false) }
    var correct by remember { mutableIntStateOf(0) }
    var attempts by remember { mutableIntStateOf(0) }
    fun next() {
        scenario = (if (mode == Mode.PREFLOP) preflop else postflop).random()
        selected = null
        revealed = false
    }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFF80CBC4), secondary = Color(0xFFFFD180),
        background = Color(0xFF101714), surface = Color(0xFF1A2520),
        onBackground = Color(0xFFE8F0EC), onSurface = Color(0xFFE8F0EC)
    )) {
        Scaffold(containerColor = MaterialTheme.colorScheme.background) { inset ->
            Column(Modifier.fillMaxSize().padding(inset).verticalScroll(rememberScrollState()).padding(18.dp)) {
                Text("RANGE TRAINER", color=MaterialTheme.colorScheme.primary, fontSize=13.sp, fontWeight=FontWeight.Bold, letterSpacing=2.sp)
                Text("Train decisions. Understand ranges.", fontSize=24.sp, fontWeight=FontWeight.Bold, modifier=Modifier.padding(top=6.dp))
                Row(Modifier.fillMaxWidth().padding(top=18.dp), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    Button(onClick={mode=Mode.PREFLOP;next()}, modifier=Modifier.weight(1f)) { Text("Preflop") }
                    Button(onClick={mode=Mode.POSTFLOP;next()}, modifier=Modifier.weight(1f)) { Text("Postflop") }
                }
                Text("Session: $correct / $attempts correct     ·     Offline practice", color=Color.LightGray, fontSize=13.sp, modifier=Modifier.padding(vertical=14.dp))
                Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface), shape=RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
                        Text(scenario.title.uppercase(), color=MaterialTheme.colorScheme.primary, fontSize=12.sp, fontWeight=FontWeight.Bold)
                        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { Pill("POSITION",scenario.position); Pill("STACK",scenario.stack) }
                        Box(Modifier.fillMaxWidth().background(Color(0xFF174C3B),RoundedCornerShape(14.dp)).padding(20.dp),contentAlignment=Alignment.Center) {
                            Column(horizontalAlignment=Alignment.CenterHorizontally) {
                                Text(scenario.hand,color=Color.White,fontSize=34.sp,fontWeight=FontWeight.Bold)
                                if(scenario.board.isNotBlank()) Text("BOARD  ${scenario.board}",color=Color.White,modifier=Modifier.padding(top=8.dp))
                            }
                        }
                        Text("ACTION",color=Color.LightGray,fontSize=11.sp,fontWeight=FontWeight.Bold)
                        Text(scenario.action,fontSize=16.sp)
                        Text("Choose your action",fontWeight=FontWeight.Bold)
                        scenario.choices.forEach { choice ->
                            OutlinedButton(onClick={if(!revealed) selected=choice},modifier=Modifier.fillMaxWidth(),
                                colors=ButtonDefaults.outlinedButtonColors(containerColor=if(selected==choice) Color(0xFF24483C) else Color.Transparent,contentColor=Color.White)) {
                                Text(choice,modifier=Modifier.fillMaxWidth())
                            }
                        }
                        Button(onClick={if(!revealed && selected!=null){attempts++;if(selected in scenario.acceptable) correct++;revealed=true}},
                            enabled=selected!=null && !revealed,modifier=Modifier.fillMaxWidth()) { Text("Evaluate decision") }
                        if(revealed) {
                            val good = selected in scenario.acceptable
                            HorizontalDivider()
                            Text(if(good) "Good decision" else "Review this decision",color=if(good) Color(0xFF80CBC4) else Color(0xFFFFB4AB),fontWeight=FontWeight.Bold,fontSize=18.sp)
                            Text("Training baseline: ${scenario.answer}",fontWeight=FontWeight.SemiBold)
                            Text(scenario.explanation)
                            Text("RANGE REASONING",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold,fontSize=12.sp)
                            Text(scenario.rangeNote)
                            Text("FREQUENCY NOTE",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold,fontSize=12.sp)
                            Text(scenario.frequency,color=Color.LightGray,fontSize=13.sp)
                            Text("Educational heuristic, not solver output.",color=Color(0xFFFFD180),fontSize=12.sp)
                            Button(onClick={next()},modifier=Modifier.fillMaxWidth()){Text("Next hand")}
                        }
                    }
                }
                Text("Training notes",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=18.dp))
                Text("• Mixed strategies are acknowledged where appropriate.\n• No internet connection or account is required.\n• Initial scenarios are curated examples, not a complete solver database.",
                    color=Color.LightGray,fontSize=13.sp,lineHeight=20.sp,modifier=Modifier.padding(top=6.dp))
            }
        }
    }
}

@Composable
private fun Pill(label:String,value:String) {
    Column(Modifier.background(Color(0xFF26332D),RoundedCornerShape(10.dp)).padding(horizontal=12.dp,vertical=8.dp)) {
        Text(label,color=Color.LightGray,fontSize=9.sp,fontWeight=FontWeight.Bold)
        Text(value,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
    }
}
