package com.auraos.tahir.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraos.tahir.BuildConfig
import com.auraos.tahir.brain.AuraMemoryStore
import com.auraos.tahir.config.AuraConfigStore
import com.auraos.tahir.system.PermissionCategory
import com.auraos.tahir.system.PermissionItemStatus
import com.auraos.tahir.system.PermissionManager
import com.auraos.tahir.ui.AuraViewModel
import com.auraos.tahir.ui.theme.AuraColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: AuraViewModel,
    onBack: (() -> Unit)? = null,
    onRequestRuntimePermissions: (Array<String>) -> Unit
) {
    val context = LocalContext.current
    val savedSettings by viewModel.settings.collectAsState()
    val permissions by viewModel.permissions.collectAsState()
    val discovery by viewModel.discoveryState.collectAsState()
    val isTesting by viewModel.isTestingApi.collectAsState()
    val updateInfo by viewModel.updateInfo.collectAsState()
    val isCheckingUpdate by viewModel.isCheckingUpdate.collectAsState()
    val isDownloadingUpdate by viewModel.isDownloadingUpdate.collectAsState()
    val downloadProgress by viewModel.downloadProgress.collectAsState()
    val updateActionMsg by viewModel.updateActionMsg.collectAsState()

    var apiKey by remember(savedSettings) { mutableStateOf(savedSettings.apiKey) }
    var liveModel by remember(savedSettings) { mutableStateOf(savedSettings.liveModel) }
    var swarmModel by remember(savedSettings) { mutableStateOf(savedSettings.swarmModel) }
    var fastSwarmModel by remember(savedSettings) { mutableStateOf(savedSettings.fastSwarmModel) }
    var smartModelSplit by remember(savedSettings) { mutableStateOf(savedSettings.smartModelSplit) }
    var voiceName by remember(savedSettings) { mutableStateOf(savedSettings.voiceName) }
    var autoFallback by remember(savedSettings) { mutableStateOf(savedSettings.autoFallback) }
    var floatingOrb by remember(savedSettings) { mutableStateOf(savedSettings.floatingOrbEnabled) }
    var userName by remember(savedSettings) { mutableStateOf(savedSettings.userName) }
    var directive by remember(savedSettings) { mutableStateOf(savedSettings.customDirective) }
    var updateRepo by remember(savedSettings) { mutableStateOf(savedSettings.updateRepo) }
    var soulId by remember(savedSettings) { mutableStateOf(savedSettings.soulId) }
    var moodId by remember(savedSettings) { mutableStateOf(savedSettings.moodId) }
    var dynamicEmotion by remember(savedSettings) { mutableStateOf(savedSettings.dynamicEmotionEnabled) }
    var orbStyle by remember(savedSettings) { mutableStateOf(savedSettings.orbStyle) }
    var swarmProvider by remember(savedSettings) { mutableStateOf(savedSettings.swarmProvider) }
    var externalApiKey by remember(savedSettings) { mutableStateOf(savedSettings.externalApiKey) }
    var externalBaseUrl by remember(savedSettings) { mutableStateOf(savedSettings.externalBaseUrl) }
    var externalModel by remember(savedSettings) { mutableStateOf(savedSettings.externalModel) }
    var sosContactName by remember(savedSettings) { mutableStateOf(savedSettings.sosContactName) }
    var sosContactNumber by remember(savedSettings) { mutableStateOf(savedSettings.sosContactNumber) }

    var voiceGenderFilter by remember { mutableStateOf("All") }
    var showKey by remember { mutableStateOf(false) }
    var showExtKey by remember { mutableStateOf(false) }
    var savedBanner by remember { mutableStateOf(false) }

    val grantedCount = permissions.count { it.isGranted }
    val totalCount = permissions.size.coerceAtLeast(1)

    fun persistAll() {
        viewModel.saveSettings(
            savedSettings.copy(
                apiKey = apiKey,
                liveModel = liveModel,
                swarmModel = swarmModel,
                fastSwarmModel = fastSwarmModel,
                smartModelSplit = smartModelSplit,
                voiceName = voiceName,
                autoFallback = autoFallback,
                floatingOrbEnabled = floatingOrb,
                userName = userName,
                customDirective = directive,
                updateRepo = updateRepo,
                soulId = soulId,
                moodId = moodId,
                dynamicEmotionEnabled = dynamicEmotion,
                orbStyle = orbStyle,
                swarmProvider = swarmProvider,
                externalApiKey = externalApiKey,
                externalBaseUrl = externalBaseUrl,
                externalModel = externalModel,
                sosContactName = sosContactName,
                sosContactNumber = sosContactNumber
            )
        )
        savedBanner = true
    }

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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = AuraColors.InkPrimary)
                    }
                }
                Text(
                    text = "CONTROL CENTER",
                    color = AuraColors.InkPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            Button(
                onClick = { persistAll() },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AuraColors.LavenderDeep)
            ) {
                Text("Save", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (savedBanner) {
                Surface(shape = RoundedCornerShape(12.dp), color = AuraColors.MintPill, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Configuration saved securely. Reconnect Live to apply voice or character changes.",
                        color = AuraColors.MintText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // CARD 1: GEMINI LIVE API & NEURAL MODELS
            SoftSectionCard(title = "GEMINI LIVE & SWARM ENGINE", icon = Icons.Rounded.AutoAwesome) {
                Text("GEMINI API KEY", color = AuraColors.InkSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = {
                        apiKey = it
                        savedBanner = false
                    },
                    placeholder = { Text("Paste Gemini API Key", color = AuraColors.InkMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(
                                imageVector = if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Toggle visibility",
                                tint = AuraColors.InkSecondary
                            )
                        }
                    },
                    colors = softFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.testAndDiscoverModels(apiKey) },
                        enabled = !isTesting,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AuraColors.LavenderCore),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isTesting) {
                            CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp, color = AuraColors.LavenderDeep)
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = AuraColors.LavenderDeep, modifier = Modifier.size(15.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text("Test Models", color = AuraColors.LavenderDeep, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = { persistAll() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AuraColors.LavenderDeep),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save Settings", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                }

                discovery?.let { res ->
                    Spacer(Modifier.height(6.dp))
                    Text(res.message, color = if (res.ok) AuraColors.MintText else AuraColors.RoseText, fontSize = 12.sp)
                }

                Spacer(Modifier.height(14.dp))
                Text("ACTIVE LIVE MODEL", color = AuraColors.InkSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                val liveOptions = buildList {
                    AuraConfigStore.LIVE_MODEL_PRESETS.forEach { add(it.id) }
                    discovery?.liveModels?.forEach { if (!contains(it)) add(it) }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    liveOptions.take(6).forEach { id ->
                        FilterChip(
                            selected = liveModel == id,
                            onClick = { liveModel = id },
                            label = { Text(id, fontSize = 11.sp) },
                            trailingIcon = if (liveModel == id) {
                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                            } else null,
                            colors = softChipColors()
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text("SWARM BRAIN PROVIDER (DUAL-MODE)", color = AuraColors.InkSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AuraConfigStore.SWARM_PROVIDERS.forEach { p ->
                        FilterChip(
                            selected = swarmProvider == p.id,
                            onClick = {
                                swarmProvider = p.id
                                if (p.defaultBaseUrl.isNotBlank()) externalBaseUrl = p.defaultBaseUrl
                                if (p.defaultModel.isNotBlank()) externalModel = p.defaultModel
                            },
                            label = { Text(p.label, fontSize = 11.sp) },
                            colors = softChipColors()
                        )
                    }
                }

                if (swarmProvider != "gemini") {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = externalApiKey,
                        onValueChange = { externalApiKey = it },
                        label = { Text("${swarmProvider.uppercase()} API Key") },
                        singleLine = true,
                        visualTransformation = if (showExtKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showExtKey = !showExtKey }) {
                                Icon(if (showExtKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = null, tint = AuraColors.InkSecondary)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = softFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = externalBaseUrl,
                        onValueChange = { externalBaseUrl = it },
                        label = { Text("Base URL (OpenAI-Compatible)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = softFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = externalModel,
                        onValueChange = { externalModel = it },
                        label = { Text("Swarm Model ID (e.g. deepseek-chat)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = softFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Spacer(Modifier.height(10.dp))
                    SoftToggleRow(
                        title = "Smart Model Split (Speed & Quota Saver)",
                        subtitle = "Routes routine Swarm steps to Flash-Lite and escalates complex tasks",
                        checked = smartModelSplit,
                        onCheckedChange = { smartModelSplit = it }
                    )
                }

                Spacer(Modifier.height(8.dp))
                SoftToggleRow(
                    title = "Auto-Fallback Models",
                    subtitle = "Automatically tries backup models if primary fails",
                    checked = autoFallback,
                    onCheckedChange = { autoFallback = it }
                )
            }

            // CARD 2: CHARACTER, MOOD & EMOTION ENGINE
            SoftSectionCard(title = "CHARACTER, MOOD & EMOTION", icon = Icons.Rounded.Psychology) {
                Text("CHARACTER PERSONA", color = AuraColors.InkSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AuraMemoryStore.SOUL_PROFILES.forEach { soul ->
                        val selected = soulId == soul.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) AuraColors.LavenderSoft else AuraColors.SoftInputBg,
                            border = BorderStroke(1.dp, if (selected) AuraColors.LavenderCore else AuraColors.BorderHairline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    soulId = soul.id
                                    voiceName = soul.defaultVoice
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${soul.title} (${soul.genderTag})",
                                        color = if (selected) AuraColors.LavenderDeep else AuraColors.InkPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(soul.description, color = AuraColors.InkSecondary, fontSize = 11.sp)
                                }
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = AuraColors.LavenderDeep, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text("MOOD & RELATIONSHIP STYLE", color = AuraColors.InkSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AuraMemoryStore.MOOD_STYLES.forEach { m ->
                        FilterChip(
                            selected = moodId == m.id,
                            onClick = { moodId = m.id },
                            label = { Text(m.title, fontSize = 12.sp) },
                            trailingIcon = if (moodId == m.id) {
                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                            } else null,
                            colors = softChipColors()
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                SoftToggleRow(
                    title = "Dynamic Emotion & Smart Pause",
                    subtitle = "Detects vocal mood and waits patiently on mid-sentence pauses",
                    checked = dynamicEmotion,
                    onCheckedChange = { dynamicEmotion = it }
                )

                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = userName,
                    onValueChange = { userName = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = softFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = directive,
                    onValueChange = { directive = it },
                    label = { Text("Custom Directive (Optional)") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    colors = softFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // CARD 3: ALL GEMINI LIVE VOICES (MALE & FEMALE) + ORB STYLE
            SoftSectionCard(title = "VOICE CATALOG (29 VOICES) & ORB", icon = Icons.Rounded.RecordVoiceOver) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Female", "Male").forEach { g ->
                        FilterChip(
                            selected = voiceGenderFilter == g,
                            onClick = { voiceGenderFilter = g },
                            label = { Text(g, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            colors = softChipColors()
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                val filteredVoices = AuraConfigStore.ALL_VOICES.filter {
                    voiceGenderFilter == "All" || it.gender == voiceGenderFilter
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    filteredVoices.forEach { v ->
                        FilterChip(
                            selected = voiceName == v.id,
                            onClick = { voiceName = v.id },
                            label = { Text("${v.id} (${v.gender.first()})", fontSize = 11.sp) },
                            trailingIcon = if (voiceName == v.id) {
                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(13.dp)) }
                            } else null,
                            colors = softChipColors()
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text("LIVE ORB VISUAL STYLE", color = AuraColors.InkSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AuraConfigStore.ORB_STYLES.forEach { style ->
                        FilterChip(
                            selected = orbStyle == style.id,
                            onClick = { orbStyle = style.id },
                            label = { Text(style.label, fontSize = 11.sp) },
                            colors = softChipColors()
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                SoftToggleRow(
                    title = "Floating Autonomous Orb",
                    subtitle = "Shows floating mini-orb while controlling other apps",
                    checked = floatingOrb,
                    onCheckedChange = { floatingOrb = it }
                )

                Spacer(Modifier.height(10.dp))
                Text("SOS EMERGENCY CONTACT", color = AuraColors.InkSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sosContactName,
                        onValueChange = { sosContactName = it },
                        label = { Text("Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = softFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = sosContactNumber,
                        onValueChange = { sosContactNumber = it },
                        label = { Text("Phone Number") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = softFieldColors(),
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }

            // CARD 4: AUTONOMOUS PERMISSIONS
            SoftSectionCard(title = "AUTONOMOUS PERMISSIONS ($grantedCount/$totalCount)", icon = Icons.Rounded.Security) {
                LinearProgressIndicator(
                    progress = { grantedCount.toFloat() / totalCount.toFloat() },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                    color = AuraColors.LavenderCore,
                    trackColor = AuraColors.SoftInputBg
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onRequestRuntimePermissions(PermissionManager.getAllRuntimePermissions()) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AuraColors.LavenderSoft),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Grant All Runtime Permissions (1-Tap)", color = AuraColors.LavenderDeep, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AuraColors.AmberPill,
                    modifier = Modifier.fillMaxWidth().clickable { PermissionManager.openAppInfoForRestrictedSettings(context) }
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AuraColors.AmberText, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Android 13-15 Tip: If Accessibility is greyed out after sideloading, tap here -> 3-dot menu -> Allow restricted settings.",
                            color = AuraColors.AmberText,
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                SoftPermissionGroup(
                    heading = "CORE AUTONOMOUS",
                    items = permissions.filter { it.category == PermissionCategory.CORE_AUTONOMOUS },
                    onGrantClick = { item ->
                        if (item.isSpecialSetting) PermissionManager.openSpecialPermissionSettings(context, item.id)
                        else onRequestRuntimePermissions(item.runtimePermissions.toTypedArray())
                    }
                )
                SoftPermissionGroup(
                    heading = "SYSTEM PRIVILEGED",
                    items = permissions.filter { it.category == PermissionCategory.SYSTEM_PRIVILEGED },
                    onGrantClick = { item ->
                        if (item.isSpecialSetting) PermissionManager.openSpecialPermissionSettings(context, item.id)
                        else onRequestRuntimePermissions(item.runtimePermissions.toTypedArray())
                    }
                )
                SoftPermissionGroup(
                    heading = "COMMUNICATION & SENSORS",
                    items = permissions.filter { it.category == PermissionCategory.COMMUNICATION_SENSORS },
                    onGrantClick = { item ->
                        if (item.isSpecialSetting) PermissionManager.openSpecialPermissionSettings(context, item.id)
                        else onRequestRuntimePermissions(item.runtimePermissions.toTypedArray())
                    }
                )
            }

            // CARD 5: 1-TAP AUTOMATIC OTA APP UPDATE
            SoftSectionCard(title = "APP UPDATE (v${BuildConfig.VERSION_NAME})", icon = Icons.Rounded.SystemUpdate) {
                Text(
                    text = "Automatically checks AURA OS official releases and installs signed updates in 1 tap.",
                    color = AuraColors.InkSecondary,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { viewModel.checkForAppUpdate(BuildConfig.UPDATE_REPO) },
                    enabled = !isCheckingUpdate && !isDownloadingUpdate,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AuraColors.LavenderDeep),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isCheckingUpdate) {
                        CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Check for Update", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }

                updateInfo?.let { info ->
                    Spacer(Modifier.height(10.dp))
                    Text(info.message, color = if (info.available) AuraColors.LavenderDeep else AuraColors.MintText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    if (info.notes.isNotBlank() && info.available) {
                        Spacer(Modifier.height(4.dp))
                        Text(info.notes, color = AuraColors.InkSecondary, fontSize = 11.sp)
                    }
                    if (info.available) {
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.installAvailableUpdate() },
                            enabled = !isDownloadingUpdate,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AuraColors.MintDot),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isDownloadingUpdate) "Downloading ${(downloadProgress * 100).toInt()}%..." else "Download & Install Update",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        if (isDownloadingUpdate) {
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { downloadProgress },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                                color = AuraColors.MintDot,
                                trackColor = AuraColors.SoftInputBg
                            )
                        }
                    }
                }
                if (updateActionMsg.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(updateActionMsg, color = AuraColors.InkSecondary, fontSize = 11.sp)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SoftSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(22.dp), ambientColor = AuraColors.LavenderCore.copy(alpha = 0.12f)),
        shape = RoundedCornerShape(22.dp),
        color = AuraColors.CardWhite,
        border = BorderStroke(1.dp, AuraColors.BorderHairline)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = AuraColors.LavenderCore, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(title, color = AuraColors.InkPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
            }
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun SoftToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = AuraColors.InkPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = AuraColors.InkSecondary, fontSize = 11.sp)
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AuraColors.LavenderCore)
        )
    }
}

@Composable
private fun SoftPermissionGroup(
    heading: String,
    items: List<PermissionItemStatus>,
    onGrantClick: (PermissionItemStatus) -> Unit
) {
    if (items.isEmpty()) return
    Text(heading, color = AuraColors.InkSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, modifier = Modifier.padding(top = 10.dp, bottom = 4.dp))
    items.forEachIndexed { idx, item ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, color = AuraColors.InkPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(3.dp))
                if (item.isGranted) {
                    Surface(shape = RoundedCornerShape(8.dp), color = AuraColors.MintPill) {
                        Text("READY", color = AuraColors.MintText, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                } else {
                    Text(item.description, color = AuraColors.InkSecondary, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.width(12.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (item.isGranted) AuraColors.SoftInputBg else AuraColors.LavenderSoft,
                modifier = Modifier.clickable { onGrantClick(item) }
            ) {
                Text(
                    text = if (item.isGranted) "Manage" else "Enable",
                    color = if (item.isGranted) AuraColors.InkSecondary else AuraColors.LavenderDeep,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }
        if (idx < items.lastIndex) {
            HorizontalDivider(color = AuraColors.BorderHairline, thickness = 0.8.dp)
        }
    }
}

@Composable
private fun softFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = AuraColors.SoftInputBg,
    unfocusedContainerColor = AuraColors.SoftInputBg,
    focusedBorderColor = AuraColors.LavenderCore,
    unfocusedBorderColor = AuraColors.BorderHairline,
    focusedTextColor = AuraColors.InkPrimary,
    unfocusedTextColor = AuraColors.InkPrimary,
    focusedLabelColor = AuraColors.LavenderDeep,
    unfocusedLabelColor = AuraColors.InkSecondary,
    cursorColor = AuraColors.LavenderDeep
)

@Composable
private fun softChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = AuraColors.LavenderSoft,
    selectedLabelColor = AuraColors.LavenderDeep,
    selectedTrailingIconColor = AuraColors.LavenderDeep,
    containerColor = AuraColors.SoftInputBg,
    labelColor = AuraColors.InkSecondary
)
