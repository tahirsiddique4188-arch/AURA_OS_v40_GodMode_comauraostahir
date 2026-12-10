package com.auraos.tahir

import android.Manifest
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.auraos.tahir.ui.AuraViewModel
import com.auraos.tahir.ui.screens.HomeScreen
import com.auraos.tahir.ui.screens.HubScreen
import com.auraos.tahir.ui.screens.SettingsScreen
import com.auraos.tahir.ui.screens.SwarmScreen
import com.auraos.tahir.ui.theme.AuraColors
import com.auraos.tahir.ui.theme.AuraOSTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AuraViewModel by viewModels()

    private val permissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshPermissions()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            AuraOSTheme {
                var currentPanel by rememberSaveable { mutableStateOf("home") }

                Scaffold(
                    containerColor = AuraColors.CanvasPearl,
                    bottomBar = {
                        NavigationBar(
                            containerColor = AuraColors.CardWhite,
                            contentColor = AuraColors.InkPrimary
                        ) {
                            val navItems = listOf(
                                Triple("home", "Home", Icons.Rounded.Home),
                                Triple("swarm", "Swarm", Icons.Rounded.AutoAwesome),
                                Triple("hub", "Brain", Icons.Rounded.Dashboard),
                                Triple("settings", "Control", Icons.Rounded.Tune)
                            )
                            navItems.forEach { (id, label, icon) ->
                                val selected = currentPanel == id
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (id == "settings") viewModel.refreshPermissions()
                                        if (id == "hub") viewModel.refreshBrainData()
                                        currentPanel = id
                                    },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = AuraColors.LavenderDeep,
                                        selectedTextColor = AuraColors.LavenderDeep,
                                        indicatorColor = AuraColors.LavenderSoft,
                                        unselectedIconColor = AuraColors.InkSecondary,
                                        unselectedTextColor = AuraColors.InkSecondary
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                    ) {
                        when (currentPanel) {
                            "swarm" -> SwarmScreen(viewModel = viewModel)
                            "hub" -> HubScreen(viewModel = viewModel)
                            "settings" -> SettingsScreen(
                                viewModel = viewModel,
                                onRequestRuntimePermissions = { perms ->
                                    if (perms.isNotEmpty()) {
                                        permissionsLauncher.launch(perms)
                                    }
                                }
                            )
                            else -> HomeScreen(
                                viewModel = viewModel,
                                onOpenHub = {
                                    viewModel.refreshBrainData()
                                    currentPanel = "hub"
                                },
                                onOpenSettings = {
                                    viewModel.refreshPermissions()
                                    currentPanel = "settings"
                                },
                                onRequestMicPermission = {
                                    permissionsLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
                                },
                                onRequestCameraPermission = {
                                    permissionsLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissions()
        viewModel.refreshBrainData()
    }
}
