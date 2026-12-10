package com.auraos.tahir.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraos.tahir.swarm.SwarmTaskStatus
import com.auraos.tahir.ui.AuraViewModel
import com.auraos.tahir.ui.theme.AuraColors

@Composable
fun SwarmScreen(viewModel: AuraViewModel) {
    val settings by viewModel.settings.collectAsState()
    val swarmTasks by viewModel.swarmTasks.collectAsState()
    val macros by viewModel.macros.collectAsState()

    var goalInput by remember { mutableStateOf("") }
    var showAddMacro by remember { mutableStateOf(false) }
    var macroName by remember { mutableStateOf("") }
    var macroGoal by remember { mutableStateOf("") }

    val activeSwarm = swarmTasks.any {
        it.status == SwarmTaskStatus.EXECUTING || it.status == SwarmTaskStatus.PLANNING
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuraColors.CanvasPearl)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SWARM ENGINE",
                color = AuraColors.InkPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (settings.swarmProvider == "gemini") AuraColors.LavenderSoft else AuraColors.MintPill
            ) {
                Text(
                    text = if (settings.swarmProvider == "gemini") "GEMINI NATIVE" else "GOD MODE · ${settings.swarmProvider.uppercase()}",
                    color = if (settings.swarmProvider == "gemini") AuraColors.LavenderDeep else AuraColors.MintText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Manual Goal Launcher
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = AuraColors.CardWhite,
            border = BorderStroke(1.dp, AuraColors.BorderHairline),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(18.dp), ambientColor = AuraColors.LavenderCore.copy(alpha = 0.1f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("DISPATCH AUTONOMOUS GOAL", color = AuraColors.InkSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = goalInput,
                    onValueChange = { goalInput = it },
                    placeholder = { Text("e.g. Open WhatsApp and message Ali I am on the way", fontSize = 12.sp, color = AuraColors.InkMuted) },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AuraColors.SoftInputBg,
                        unfocusedContainerColor = AuraColors.SoftInputBg,
                        focusedBorderColor = AuraColors.LavenderCore,
                        unfocusedBorderColor = AuraColors.BorderHairline,
                        focusedTextColor = AuraColors.InkPrimary,
                        unfocusedTextColor = AuraColors.InkPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (goalInput.isNotBlank()) {
                                viewModel.dispatchManualSwarm(goalInput)
                                goalInput = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AuraColors.LavenderDeep),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Run Swarm", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (activeSwarm) {
                        Button(
                            onClick = { viewModel.cancelAllSwarmTasks() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AuraColors.RosePill)
                        ) {
                            Icon(Icons.Rounded.StopCircle, contentDescription = null, tint = AuraColors.RoseText, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Halt", color = AuraColors.RoseText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Macros Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("AUTOMATION MACROS", color = AuraColors.InkSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AuraColors.LavenderSoft,
                modifier = Modifier.clickable { showAddMacro = !showAddMacro }
            ) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = AuraColors.LavenderDeep, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (showAddMacro) "Close" else "New Macro", color = AuraColors.LavenderDeep, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (showAddMacro) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AuraColors.CardWhite,
                border = BorderStroke(1.dp, AuraColors.BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = macroName,
                        onValueChange = { macroName = it },
                        placeholder = { Text("Macro title (e.g. Night Mode)", fontSize = 12.sp, color = AuraColors.InkMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = macroGoal,
                        onValueChange = { macroGoal = it },
                        placeholder = { Text("Autonomous steps to execute...", fontSize = 12.sp, color = AuraColors.InkMuted) },
                        minLines = 2,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            viewModel.addMacro(macroName, macroGoal)
                            macroName = ""
                            macroGoal = ""
                            showAddMacro = false
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AuraColors.LavenderDeep),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Macro", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(macros, key = { "macro_" + it.id }) { macro ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AuraColors.CardWhite,
                    border = BorderStroke(1.dp, AuraColors.BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AuraColors.LavenderCore, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(macro.name, color = AuraColors.InkPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(macro.goalPrompt, color = AuraColors.InkSecondary, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AuraColors.LavenderSoft,
                            modifier = Modifier.clickable { viewModel.dispatchManualSwarm(macro.goalPrompt) }
                        ) {
                            Text("Run", color = AuraColors.LavenderDeep, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                        }
                        IconButton(onClick = { viewModel.deleteMacro(macro.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = AuraColors.InkMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            if (swarmTasks.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(6.dp))
                    Text("EXECUTION TIMELINE", color = AuraColors.InkSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            items(swarmTasks, key = { it.taskId }) { task ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AuraColors.CardWhite,
                    border = BorderStroke(1.dp, AuraColors.BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${task.taskId}  •  ${task.activeSubAgent}",
                                color = AuraColors.LavenderDeep,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            val dotColor = when (task.status) {
                                SwarmTaskStatus.EXECUTING, SwarmTaskStatus.PLANNING -> AuraColors.LavenderDeep
                                SwarmTaskStatus.COMPLETED -> AuraColors.MintDot
                                SwarmTaskStatus.FAILED -> AuraColors.RoseText
                                else -> AuraColors.InkMuted
                            }
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
                        }
                        Text(task.goal, color = AuraColors.InkPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        task.steps.takeLast(5).forEach { st ->
                            Text(
                                text = "${st.stepNumber}. ${st.action} -> ${st.detail}",
                                color = if (st.isSuccess) AuraColors.InkSecondary else AuraColors.RoseText,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (task.finalSummary.isNotBlank()) {
                            Text(task.finalSummary, color = AuraColors.MintText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}
