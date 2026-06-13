package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LauncherFile
import com.example.ui.theme.*
import com.example.viewmodel.LauncherViewModel
import com.example.viewmodel.ScannedApp
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HubScreen(
    viewModel: LauncherViewModel,
    app: ScannedApp,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Flows from ViewModel
    val mods by viewModel.mods.collectAsState()
    val dlls by viewModel.dlls.collectAsState()
    val consoleLogs by viewModel.consoleLogs.collectAsState()

    // State for warning dialogs
    var showWarningDialog by remember { mutableStateOf(false) }
    var warningMessage by remember { mutableStateOf("") }

    // LazyColumn scroll state for the terminal console
    val terminalListState = rememberLazyListState()

    // Scroll to the bottom of the terminal log list automatically when a new log arrives
    LaunchedEffect(consoleLogs.size) {
        if (consoleLogs.isNotEmpty()) {
            terminalListState.animateScrollToItem(consoleLogs.size - 1)
        }
    }

    // Contracts for File Pickers
    val modPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val fileName = getFileNameFromUri(context, it) ?: "mod_${System.currentTimeMillis()}.mcpack"
            if (fileName.endsWith(".mcpack", ignoreCase = true) || fileName.endsWith(".mcaddon", ignoreCase = true)) {
                viewModel.addMod(fileName, it)
            } else {
                warningMessage = "Selected file '$fileName' does not match Minecraft addon extensions. Please pick .mcpack or .mcaddon files!"
                showWarningDialog = true
            }
        }
    }

    val dllPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val fileName = getFileNameFromUri(context, it) ?: "inject_${System.currentTimeMillis()}.dll"
            if (fileName.endsWith(".dll", ignoreCase = true) || fileName.endsWith(".js", ignoreCase = true) || fileName.endsWith(".json", ignoreCase = true)) {
                viewModel.addDll(fileName, it)
            } else {
                warningMessage = "Selected file '$fileName' is not a supported hooking library. Please select '.dll' compiled binaries or script files!"
                showWarningDialog = true
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("hub_screen"),
        containerColor = GamingBackground,
        bottomBar = {
            // Section C: Bottom-anchored prominent LAUNCH MINECRAFT button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GamingSurface)
                    .border(BorderStroke(1.dp, GamingBorder))
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(16.dp)
            ) {
                Button(
                    onClick = { viewModel.launchMinecraftBedrock(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("launch_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Trigger Minecraft Execution",
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "LAUNCH MINECRAFT",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .background(GamingSurface, CircleShape)
                        .border(1.dp, GamingBorder, CircleShape)
                        .testTag("back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back Dashboard",
                        tint = NeonGreen
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MODDING LAB HUB",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        color = GamingTextLight
                    )
                    Text(
                        text = app.appName,
                        fontSize = 11.sp,
                        color = NeonBlue,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Pulsing Green Status Tag: Ready to hook
                Box(
                    modifier = Modifier
                        .background(NeonGreen.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                        .border(1.dp, NeonGreen.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("status_indicator")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(NeonGreen, CircleShape)
                        )
                        Text(
                            text = "Ready to Hook",
                            color = NeonGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Top Layout containing Section A & B scrollable contents
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // SECTION A: MODS MANAGER
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(GamingSurface, RoundedCornerShape(12.dp))
                            .border(1.dp, GamingBorder, RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(NeonBlue.copy(alpha = 0.15f), RoundedCornerShape(6.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Folder,
                                        contentDescription = "Resource Pack Mod Manager",
                                        tint = NeonBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Section A: Mod Manager",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GamingTextLight
                                    )
                                    Text(
                                        text = "Add resource (.mcpack, .mcaddon)",
                                        fontSize = 10.sp,
                                        color = GamingMuted
                                    )
                                }
                            }
                            Button(
                                onClick = { modPickerLauncher.launch(arrayOf("*/*")) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonBlue,
                                    contentColor = Color.Black
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .height(30.dp)
                                    .testTag("add_mod_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                               ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Text("Add Mod", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                               }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (mods.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp)
                                    .border(1.dp, GamingBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No custom Bedrock mods imported yet.",
                                    fontSize = 11.sp,
                                    color = GamingMuted
                                )
                            }
                        } else {
                            mods.forEach { mod ->
                                ModFileRow(
                                    modFile = mod,
                                    onDelete = { viewModel.deleteFile(mod) }
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }
                }

                // SECTION B: DLL INJECTOR CONTROL BLOCK
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(GamingSurface, RoundedCornerShape(12.dp))
                            .border(1.dp, GamingBorder, RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(NeonGreen.copy(alpha = 0.15f), RoundedCornerShape(6.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Memory,
                                        contentDescription = "Dynamic DLL Injector",
                                        tint = NeonGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Section B: DLL Injector",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GamingTextLight
                                    )
                                    Text(
                                        text = "Inject binaries (.dll, scripts) into RAM",
                                        fontSize = 10.sp,
                                        color = GamingMuted
                                    )
                                }
                            }
                            Button(
                                onClick = { dllPickerLauncher.launch(arrayOf("*/*")) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonGreen,
                                    contentColor = Color.Black
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .height(30.dp)
                                    .testTag("inject_dll_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Text("Inject DLL", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (dlls.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp)
                                    .border(1.dp, GamingBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No custom DLL libraries queued.",
                                    fontSize = 11.sp,
                                    color = GamingMuted
                                )
                            }
                        } else {
                            dlls.forEach { dll ->
                                DllFileRow(
                                    dllFile = dll,
                                    onToggle = { enabled -> viewModel.toggleDllState(dll, enabled) },
                                    onDelete = { viewModel.deleteFile(dll) }
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }
                }

                // DYNAMIC TERMINAL DIAGNOSTIC MONITOR
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black, RoundedCornerShape(12.dp))
                            .border(1.dp, GamingBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(NeonGreen, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "DIAGNOSTIC ENGINE TERMINAL",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = NeonGreen
                                )
                            }
                            IconButton(
                                onClick = { viewModel.clearLogs() },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteSweep,
                                    contentDescription = "Clear Console",
                                    tint = GamingMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Box enclosing auto-scrolling terminal logs
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .border(1.dp, GamingBorder.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                .padding(6.dp)
                        ) {
                            LazyColumn(
                                state = terminalListState,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(consoleLogs) { log ->
                                    Text(
                                        text = log,
                                        fontSize = 10.sp,
                                        color = if (log.contains("[SUCCESS]")) NeonGreen else if (log.contains("[WARN]")) NeonRed else Color.White.copy(alpha = 0.8f),
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modern file filter extension warning card
    if (showWarningDialog) {
        AlertDialog(
            onDismissRequest = { showWarningDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = NeonRed)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("File Filter Warning", color = GamingTextLight)
                }
            },
            text = { Text(warningMessage, color = GamingMuted) },
            confirmButton = {
                TextButton(
                    onClick = { showWarningDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = NeonGreen)
                ) {
                    Text("Acknowledge", fontWeight = FontWeight.Bold)
                }
            },
            containerColor = GamingSurface,
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
fun ModFileRow(
    modFile: LauncherFile,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(GamingSurfaceElevated, RoundedCornerShape(8.dp))
            .border(1.dp, GamingBorder, RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Source,
            contentDescription = null,
            tint = NeonBlue,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = modFile.fileName,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = GamingTextLight,
                maxLines = 1
            )
            Text(
                text = "Resource Cache Path",
                fontSize = 9.sp,
                color = GamingMuted
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete Mod",
                tint = NeonRed,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun DllFileRow(
    dllFile: LauncherFile,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    var isEnabled by remember(dllFile.isEnabled) { mutableStateOf(dllFile.isEnabled) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(GamingSurfaceElevated, RoundedCornerShape(8.dp))
            .border(1.dp, GamingBorder, RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.DeveloperMode,
            contentDescription = null,
            tint = NeonGreen,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = dllFile.fileName,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = GamingTextLight,
                maxLines = 1
            )
            Text(
                text = if (isEnabled) "Active Hook (Hooked On Launch)" else "Inactive (Bypassed)",
                fontSize = 9.sp,
                color = if (isEnabled) NeonGreen else GamingMuted
            )
        }
        
        // Toggle Switch for activating/deactivating DLLs
        Switch(
            checked = isEnabled,
            onCheckedChange = { checked ->
                isEnabled = checked
                onToggle(checked)
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = NeonGreen,
                uncheckedThumbColor = GamingMuted,
                uncheckedTrackColor = GamingBorder
            ),
            modifier = Modifier
                .scale(0.8f)
                .testTag("dll_toggle_${dllFile.id}")
        )

        Spacer(modifier = Modifier.width(4.dp))

        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Remove DLL Hook",
                tint = NeonRed,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

fun getFileNameFromUri(context: android.content.Context, uri: Uri): String? {
    var result: String? = null
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        try {
            if (cursor != null && cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    result = cursor.getString(index)
                }
            }
        } catch (e: Exception) {
            // Ignore cursor error
        } finally {
            cursor?.close()
        }
    }
    if (result == null) {
        result = uri.path
        val cut = result?.lastIndexOf('/')
        if (cut != null && cut != -1) {
            result = result.substring(cut + 1)
        }
    }
    return result
}
