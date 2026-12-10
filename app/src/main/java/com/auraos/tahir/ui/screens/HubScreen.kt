package com.auraos.tahir.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraos.tahir.ui.AuraViewModel
import com.auraos.tahir.ui.theme.AuraColors

@Composable
fun HubScreen(
    viewModel: AuraViewModel,
    onBack: (() -> Unit)? = null
) {
    val clipboard = LocalClipboardManager.current
    val tasks by viewModel.tasks.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val memories by viewModel.memories.collectAsState()
    val skills by viewModel.skills.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Tasks", "Notes", "Memory", "Skills", "Backup")

    var inputPrimary by remember { mutableStateOf("") }
    var inputSecondary by remember { mutableStateOf("") }
    var backupJsonInput by remember { mutableStateOf("") }
    var backupStatusMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuraColors.CanvasPearl)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = AuraColors.InkPrimary)
                }
            }
            Text(
                text = "AURA BRAIN HUB",
                color = AuraColors.InkPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = AuraColors.CardWhite,
            contentColor = AuraColors.LavenderDeep
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = {
                        selectedTab = idx
                        inputPrimary = ""
                        inputSecondary = ""
                        backupStatusMsg = ""
                    },
                    text = {
                        Text(
                            text = title,
                            fontSize = 11.sp,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTab == idx) AuraColors.LavenderDeep else AuraColors.InkSecondary
                        )
                    }
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selectedTab == 4) {
                // Backup & Restore Tab
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AuraColors.CardWhite,
                    border = BorderStroke(1.dp, AuraColors.BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("MEMORY BACKUP & RESTORE", color = AuraColors.InkPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Export your entire AURA Brain (memories, tasks, notes, skills, macros) as JSON or paste a saved backup to restore.",
                            color = AuraColors.InkSecondary,
                            fontSize = 12.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val json = viewModel.exportBackupJson()
                                    clipboard.setText(AnnotatedString(json))
                                    backupJsonInput = json
                                    backupStatusMsg = "Backup JSON copied to clipboard."
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, AuraColors.LavenderCore),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = AuraColors.LavenderDeep, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export & Copy", color = AuraColors.LavenderDeep, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = {
                                    val (_, msg) = viewModel.importBackupJson(backupJsonInput)
                                    backupStatusMsg = msg
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AuraColors.LavenderDeep),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Restore, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Restore JSON", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        OutlinedTextField(
                            value = backupJsonInput,
                            onValueChange = { backupJsonInput = it },
                            placeholder = { Text("Paste backup JSON here to restore...", fontSize = 12.sp, color = AuraColors.InkMuted) },
                            minLines = 6,
                            maxLines = 10,
                            shape = RoundedCornerShape(12.dp),
                            colors = hubFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (backupStatusMsg.isNotBlank()) {
                            Text(backupStatusMsg, color = AuraColors.MintText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            } else {
                // Quick Add Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AuraColors.CardWhite,
                    border = BorderStroke(1.dp, AuraColors.BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = inputPrimary,
                            onValueChange = { inputPrimary = it },
                            placeholder = {
                                Text(
                                    when (selectedTab) {
                                        0 -> "Add a task (or tell AURA by voice)"
                                        1 -> "Note title"
                                        2 -> "Add a memory fact about yourself"
                                        else -> "Skill name (e.g. Daily AI News)"
                                    },
                                    color = AuraColors.InkMuted,
                                    fontSize = 13.sp
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = hubFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (selectedTab == 1 || selectedTab == 3) {
                            OutlinedTextField(
                                value = inputSecondary,
                                onValueChange = { inputSecondary = it },
                                placeholder = {
                                    Text(
                                        if (selectedTab == 1) "Note content..." else "Skill instruction for AURA...",
                                        color = AuraColors.InkMuted,
                                        fontSize = 13.sp
                                    )
                                },
                                minLines = 2,
                                shape = RoundedCornerShape(12.dp),
                                colors = hubFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Button(
                            onClick = {
                                when (selectedTab) {
                                    0 -> viewModel.addTask(inputPrimary)
                                    1 -> viewModel.addNote(inputPrimary, inputSecondary)
                                    2 -> viewModel.addMemory(inputPrimary)
                                    3 -> viewModel.addSkill(inputPrimary, inputSecondary)
                                }
                                inputPrimary = ""
                                inputSecondary = ""
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AuraColors.LavenderDeep),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save to AURA Brain", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // List Content
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (selectedTab) {
                        0 -> items(tasks, key = { it.id }) { task ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = AuraColors.CardWhite,
                                border = BorderStroke(1.dp, AuraColors.BorderHairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = task.isDone,
                                        onCheckedChange = { viewModel.toggleTask(task.id) },
                                        colors = CheckboxDefaults.colors(checkedColor = AuraColors.LavenderDeep)
                                    )
                                    Text(
                                        text = task.title,
                                        color = if (task.isDone) AuraColors.InkMuted else AuraColors.InkPrimary,
                                        textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                                        fontSize = 14.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { viewModel.deleteTask(task.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = AuraColors.InkMuted)
                                    }
                                }
                            }
                        }
                        1 -> items(notes, key = { it.id }) { note ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = AuraColors.CardWhite,
                                border = BorderStroke(1.dp, AuraColors.BorderHairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(note.title, color = AuraColors.InkPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(4.dp))
                                        Text(note.content, color = AuraColors.InkSecondary, fontSize = 12.sp)
                                    }
                                    IconButton(onClick = { viewModel.deleteNote(note.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = AuraColors.InkMuted)
                                    }
                                }
                            }
                        }
                        2 -> items(memories, key = { it.id }) { mem ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = AuraColors.CardWhite,
                                border = BorderStroke(1.dp, AuraColors.BorderHairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(mem.fact, color = AuraColors.InkPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { viewModel.deleteMemory(mem.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = AuraColors.InkMuted)
                                    }
                                }
                            }
                        }
                        3 -> items(skills, key = { it.id }) { skill ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = AuraColors.CardWhite,
                                border = BorderStroke(1.dp, AuraColors.BorderHairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(skill.name, color = AuraColors.InkPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(2.dp))
                                        Text(skill.instruction, color = AuraColors.InkSecondary, fontSize = 12.sp)
                                    }
                                    Switch(
                                        checked = skill.enabled,
                                        onCheckedChange = { viewModel.toggleSkill(skill.id) },
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AuraColors.LavenderCore)
                                    )
                                    IconButton(onClick = { viewModel.deleteSkill(skill.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = AuraColors.InkMuted)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun hubFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = AuraColors.SoftInputBg,
    unfocusedContainerColor = AuraColors.SoftInputBg,
    focusedBorderColor = AuraColors.LavenderCore,
    unfocusedBorderColor = AuraColors.BorderHairline,
    focusedTextColor = AuraColors.InkPrimary,
    unfocusedTextColor = AuraColors.InkPrimary
)
