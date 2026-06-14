package com.example

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.LiveTranslationViewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainTranslationScreen()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainTranslationScreen(
    viewModel: LiveTranslationViewModel = viewModel()
) {
    val context = LocalContext.current
    
    // ViewModel states
    val isOffline by viewModel.isOfflineMode.collectAsStateWithLifecycle()
    val isDualSplit by viewModel.isDualSplitPerspective.collectAsStateWithLifecycle()
    val langA by viewModel.langA.collectAsStateWithLifecycle()
    val langB by viewModel.langB.collectAsStateWithLifecycle()
    val currentSession by viewModel.currentSession.collectAsStateWithLifecycle()
    val subtitles by viewModel.subtitles.collectAsStateWithLifecycle()
    val history by viewModel.conversationHistory.collectAsStateWithLifecycle()
    val isListeningA by viewModel.isListeningA.collectAsStateWithLifecycle()
    val isListeningB by viewModel.isListeningB.collectAsStateWithLifecycle()
    val micError by viewModel.transcriptionError.collectAsStateWithLifecycle()
    val selectedScenario by viewModel.selectedScenario.collectAsStateWithLifecycle()
    val simulationStepCode by viewModel.simulationStepIndex.collectAsStateWithLifecycle()
    val currentContextMode by viewModel.selectedContext.collectAsStateWithLifecycle()

    // Local UI control states
    var showScenarioDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showContextDialog by remember { mutableStateOf(false) }
    var showLanguagePickerA by remember { mutableStateOf(false) }
    var showLanguagePickerB by remember { mutableStateOf(false) }
    var keyboardInputSpeaker by remember { mutableStateOf<String?>(null) } // "A" or "B" for custom text
    var subtitleFontSizeMultiplier by remember { mutableStateOf(1f) } // Adjust subtitle size

    // Permission launcher
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasAudioPermission = isGranted
        if (!isGranted) {
            Toast.makeText(
                context,
                "Microphone permission is required for live voice transcribing.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Elegant deep background color palettes (Luxury Graphite Theme)
    val appBackground = Color(0xFF0F172A) // Deep ocean slate
    val cardBackground = Color(0xFF1E293B) // Dark grey card
    val dividerColor = Color(0xFF334155)
    val accentAColor = Color(0xFF3B82F6) // Electric blue
    val accentBColor = Color(0xFF10B981) // Vibrant emerald

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_scaffold"),
        containerColor = appBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // ------------------ TOP NAVIGATION AND CONTROLS ------------------
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Online/Offline status badge with glowing pulse dot
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isOffline) Color(0x20F59E0B) else Color(0x2010B981))
                        .border(1.dp, if (isOffline) Color(0xFFF59E0B) else Color(0xFF10B981), RoundedCornerShape(20.dp))
                        .clickable { viewModel.toggleOfflineMode() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isOffline) Color(0xFFF59E0B) else Color(0xFF10B981))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isOffline) "Offline Pack" else "Online API",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Title Banner in central header
                Text(
                    text = "Live Subtitles",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 1.sp,
                    fontFamily = FontFamily.SansSerif
                )

                // Layout display mode toggler & history drawer opener
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.togglePerspectiveLayout() },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("toggle_layout_button")
                    ) {
                        Icon(
                            imageVector = if (isDualSplit) Icons.Filled.SwapHoriz else Icons.Filled.Settings,
                            contentDescription = "Switch layout mode",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = { showHistoryDialog = true },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = "Open session history",
                            tint = Color.White
                        )
                    }
                }
            }

            // Quick Tutorial helper bar (collapsible or slim)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x15FFFFFF))
                    .clickable { showScenarioDialog = true }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = "Scenario Info",
                    tint = Color(0xFFA5B4FC),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Scenario: ${selectedScenario.title}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Tap to change topics, contexts, or languages.",
                        fontSize = 10.sp,
                        color = Color.LightGray
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF4F46E5))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Change",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Quick-adjust font size controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Context: $currentContextMode",
                    fontSize = 11.sp,
                    color = Color.LightGray,
                    modifier = Modifier.clickable { showContextDialog = true }
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Subtitle Size: ", fontSize = 11.sp, color = Color.LightGray)
                    Text(
                        text = "A-",
                        fontSize = 11.sp,
                        color = Color.White,
                        modifier = Modifier
                            .clickable { if (subtitleFontSizeMultiplier > 0.8f) subtitleFontSizeMultiplier -= 0.15f }
                            .padding(4.dp)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(10.dp)
                            .background(Color.Gray)
                    )
                    Text(
                        text = "A+",
                        fontSize = 11.sp,
                        color = Color.White,
                        modifier = Modifier
                            .clickable { if (subtitleFontSizeMultiplier < 1.8f) subtitleFontSizeMultiplier += 0.15f }
                            .padding(4.dp)
                    )
                }
            }

            // Main display area partitioned depending on split mode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                if (isDualSplit) {
                    // ------------------ DUAL SPLIT FACE-TO-FACE PERSPECTIVE ------------------
                    Column(modifier = Modifier.fillMaxSize()) {
                        // USER B ZONE (Top half - Rotated 180 degrees so User B sitting opposite is right side up!)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .graphicsLayer(rotationZ = 180f) // The magic flip!
                                .padding(bottom = 6.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(cardBackground)
                                .border(1.dp, Color(0x30FFFFFF), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            UserZoneContent(
                                id = "B",
                                flag = langB.flag,
                                label = "User B (Opposite)",
                                nativeName = langB.name,
                                subtitleText = getLatestTranslationForSpeaker(subtitles, "A"), // Sees User A's words translated to B
                                originalSpeech = getLatestTranscriptForSpeaker(subtitles, "B"),
                                isListening = isListeningB,
                                micColor = accentBColor,
                                accentColor = accentBColor,
                                fontSizeMultiplier = subtitleFontSizeMultiplier,
                                onMicClick = {
                                    if (!hasAudioPermission) {
                                        recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    } else {
                                        if (isListeningB) viewModel.stopListeningNative()
                                        else viewModel.startListeningNative(context, "B")
                                    }
                                },
                                onKeyboardClick = { keyboardInputSpeaker = "B" },
                                onSuggestClick = { showScenarioDialog = true }
                            )
                        }

                        // MIDDLE INTERACTIVE BRIDGE / TRANSLATION DESK CONTROLS
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // User A Language Selector Button
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF2563EB))
                                    .clickable { showLanguagePickerA = true }
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
                            ) {
                                Text(langA.flag, fontSize = 16.sp)
                                Text(langA.code.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Icon(Icons.Filled.ArrowDropDown, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }

                            // Central "Play Script Step" buttons for easy mock translation simulation!
                            Column(
                                modifier = Modifier
                                    .width(135.dp)
                                    .fillMaxHeight()
                                    .padding(horizontal = 6.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF4F46E5))
                                    .clickable { viewModel.triggerSimulatedConversationTurn() },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Simulate conversation turn",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Simulate Turn",
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "Step ${simulationStepCode}/${selectedScenario.dialogueSteps.size}",
                                    fontSize = 9.sp,
                                    color = Color.LightGray
                                )
                            }

                            // User B Language Selector Button
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF059669))
                                    .clickable { showLanguagePickerB = true }
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
                            ) {
                                Text(langB.flag, fontSize = 16.sp)
                                Text(langB.code.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Icon(Icons.Filled.ArrowDropDown, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }

                        // USER A ZONE (Bottom half - normal orientation facing User A)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(cardBackground)
                                .border(1.dp, Color(0x30FFFFFF), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            UserZoneContent(
                                id = "A",
                                flag = langA.flag,
                                label = "User A (You)",
                                nativeName = langA.name,
                                subtitleText = getLatestTranslationForSpeaker(subtitles, "B"), // Sees User B's words translated to A
                                originalSpeech = getLatestTranscriptForSpeaker(subtitles, "A"),
                                isListening = isListeningA,
                                micColor = accentAColor,
                                accentColor = accentAColor,
                                fontSizeMultiplier = subtitleFontSizeMultiplier,
                                onMicClick = {
                                    if (!hasAudioPermission) {
                                        recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    } else {
                                        if (isListeningA) viewModel.stopListeningNative()
                                        else viewModel.startListeningNative(context, "A")
                                    }
                                },
                                onKeyboardClick = { keyboardInputSpeaker = "A" },
                                onSuggestClick = { showScenarioDialog = true }
                            )
                        }
                    }
                } else {
                    // ------------------ UNIFIED FILM SUBTITLES CHAT MODE ------------------
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Header bar specifically for Unified screen
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBackground)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${langA.flag} ${langA.name.uppercase()}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentAColor
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.SwapHoriz,
                                        contentDescription = "Swapper Link",
                                        tint = Color.LightGray,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                    Text(
                                        text = "${langB.flag} ${langB.name.uppercase()}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentBColor
                                    )
                                }
                                Button(
                                    onClick = { viewModel.startNewConversationSession() },
                                    colors = ButtonDefaults.buttonColors(containerColor = dividerColor),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text("Clear Session", fontSize = 10.sp, color = Color.White)
                                }
                            }
                        }

                        // SUBTITLE TIMELINE FEED
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(cardBackground)
                                .padding(12.dp)
                        ) {
                            if (subtitles.isEmpty()) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Info,
                                        contentDescription = "Empty Conversation",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "No Subtitles Rendered",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Please record speech, write text, or press 'Simulate Turn' to start tracking conversation.",
                                        fontSize = 12.sp,
                                        color = Color.Gray,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 24.dp)
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    reverseLayout = false,
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    items(subtitles) { subtitle ->
                                        val isA = subtitle.sender == "A"
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = if (isA) Arrangement.Start else Arrangement.End
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth(0.9f)
                                                    .border(
                                                        1.dp,
                                                        if (isA) accentAColor else accentBColor,
                                                        RoundedCornerShape(16.dp)
                                                    )
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(if (isA) Color(0x103B82F6) else Color(0x1010B981))
                                                    .padding(14.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Text(
                                                    text = if (isA) langA.flag else langB.flag,
                                                    fontSize = 24.sp,
                                                    modifier = Modifier.padding(top = 2.dp)
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = if (isA) "SPEAKER A (${langA.name})" else "SPEAKER B (${langB.name})",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (isA) Color(0xFF93C5FD) else Color(0xFF6EE7B7)
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    // Large display translation subtitles
                                                    Text(
                                                        text = subtitle.translatedText,
                                                        fontSize = (20.sp.value * subtitleFontSizeMultiplier).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        lineHeight = (26.sp.value * subtitleFontSizeMultiplier).sp
                                                    )
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    // Subtle original language transcript
                                                    Text(
                                                        text = "Original: \"${subtitle.originalText}\"",
                                                        fontSize = 12.sp,
                                                        fontStyle = FontStyle.Italic,
                                                        color = Color.LightGray
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // DUAL TRANSMITTING CONTEXT SLATES FOR UNIFIED VIEW
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .headerInsets()
                                .height(84.dp)
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // User A trigger
                            Button(
                                onClick = { keyboardInputSpeaker = "A" },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accentAColor)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Filled.Keyboard, "A input")
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Talk as A", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Middle simulation step trigger
                            Button(
                                onClick = { viewModel.triggerSimulatedConversationTurn() },
                                modifier = Modifier
                                    .width(110.dp)
                                    .fillMaxHeight(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5))
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Filled.PlayArrow, "Simulate")
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("Simulate", fontSize = 10.sp)
                                    Text(
                                        "${simulationStepCode}/${selectedScenario.dialogueSteps.size}",
                                        fontSize = 8.sp,
                                        color = Color.LightGray
                                    )
                                }
                            }

                            // User B trigger
                            Button(
                                onClick = { keyboardInputSpeaker = "B" },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accentBColor)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Filled.Keyboard, "B input")
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Talk as B", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ------------------ DIALOGS AND OVERLAYS ------------------

    // 1. Dialogue Scenarios & Topic Change Dialog
    if (showScenarioDialog) {
        Dialog(onDismissRequest = { showScenarioDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBackground)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .heightIn(max = 450.dp)
                ) {
                    Text(
                        text = "Change Dialogue Scenario",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Selecting pre-loaded travel or business workflows automatically maps correct languages and scripts.",
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(SimulationScenarios.scenarios) { scenario ->
                            val isSelected = scenario.id == selectedScenario.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color(0x304F46E5) else Color(0x10FFFFFF))
                                    .border(
                                        1.dp,
                                        if (isSelected) Color(0xFF4F46E5) else Color.Transparent,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        viewModel.selectScenario(scenario)
                                        showScenarioDialog = false
                                        Toast
                                            .makeText(
                                                context,
                                                "Scenario updated to ${scenario.title}",
                                                Toast.LENGTH_SHORT
                                            )
                                            .show()
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when (scenario.icon) {
                                        "business" -> "💼"
                                        "directions_car" -> "🚕"
                                        "local_cafe" -> "☕"
                                        else -> "🏥"
                                    },
                                    fontSize = 24.sp,
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = scenario.title,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = scenario.description,
                                        fontSize = 11.sp,
                                        color = Color.LightGray
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        val lA = LanguageSupport.getLanguageByCode(scenario.langA)
                                        val lB = LanguageSupport.getLanguageByCode(scenario.langB)
                                        LanguageChip(flag = lA.flag, code = lA.code)
                                        LanguageChip(flag = lB.flag, code = lB.code)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showScenarioDialog = false },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5))
                    ) {
                        Text("Close", color = Color.White)
                    }
                }
            }
        }
    }

    // 2. Custom Translation Context Selection (Travel vs Business vs Medical)
    if (showContextDialog) {
        Dialog(onDismissRequest = { showContextDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBackground),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Select Conversation Setting",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val modes = listOf("Travel & Hotels", "Business Negotiation", "Medical Care", "Shopping & Directions", "Café Ordering")
                    modes.forEach { mode ->
                        val isSel = currentContextMode == mode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) Color(0x3010B981) else Color.Transparent)
                                .clickable {
                                    viewModel.setContext(mode)
                                    showContextDialog = false
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSel) Icons.Filled.Check else Icons.Filled.Info,
                                contentDescription = null,
                                tint = if (isSel) Color(0xFF10B981) else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = mode, color = Color.White, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }

    // 3. Language Picker Dialog for User A
    if (showLanguagePickerA) {
        Dialog(onDismissRequest = { showLanguagePickerA = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBackground),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .heightIn(max = 400.dp)
                ) {
                    Text(
                        text = "Select Language (User A)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(LanguageSupport.languages) { lang ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (lang.code == langA.code) Color(0x203B82F6) else Color.Transparent)
                                    .clickable {
                                        viewModel.setLanguages(lang, langB)
                                        showLanguagePickerA = false
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(lang.flag, fontSize = 24.sp)
                                Column {
                                    Text(lang.name, fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(lang.nativeName, fontSize = 11.sp, color = Color.LightGray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 4. Language Picker Dialog for User B
    if (showLanguagePickerB) {
        Dialog(onDismissRequest = { showLanguagePickerB = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBackground),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .heightIn(max = 400.dp)
                ) {
                    Text(
                        text = "Select Language (User B)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(LanguageSupport.languages) { lang ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (lang.code == langB.code) Color(0x2010B981) else Color.Transparent)
                                    .clickable {
                                        viewModel.setLanguages(langA, lang)
                                        showLanguagePickerB = false
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(lang.flag, fontSize = 24.sp)
                                Column {
                                    Text(lang.name, fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(lang.nativeName, fontSize = 11.sp, color = Color.LightGray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 5. Session Logs & Database History Dialog
    if (showHistoryDialog) {
        Dialog(onDismissRequest = { showHistoryDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBackground)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .heightIn(max = 450.dp)
                ) {
                    Text(
                        text = "Local Saved Sessions",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "View, resume, or replay past meetings downloaded into Room database.",
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    if (history.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No saved sessions yet.", color = Color.Gray, fontSize = 13.sp)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(history) { session ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (session.id == currentSession?.id) Color(0x204F46E5)
                                            else Color(0x05FFFFFF)
                                        )
                                        .clickable {
                                            viewModel.selectPreviousSession(session)
                                            showHistoryDialog = false
                                        }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = session.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            val lA = LanguageSupport.getLanguageByCode(session.langA)
                                            val lB = LanguageSupport.getLanguageByCode(session.langB)
                                            Text(
                                                "${lA.flag} ${lA.code.uppercase()} / ${lB.flag} ${lB.code.uppercase()}",
                                                fontSize = 11.sp,
                                                color = Color.LightGray
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteSession(session.id) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete session",
                                            tint = Color(0xFFEF4444)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.startNewConversationSession()
                                showHistoryDialog = false
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                        ) {
                            Text("New Session", color = Color.White)
                        }
                        Button(
                            onClick = { showHistoryDialog = false },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = dividerColor)
                        ) {
                            Text("Close", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // 6. Direct Keyboard Sentence Composer for Speaker A / B
    if (keyboardInputSpeaker != null) {
        val speaker = keyboardInputSpeaker!!
        var textValue by remember { mutableStateOf(TextFieldValue("")) }
        val phraseSuggestions = if (speaker == "A") {
            listOf("hello", "where is the train station?", "can i get a coffee?", "i agree with this negotiation")
        } else {
            listOf("hola", "¿cómo estás?", "¿cuánto cuesta esto?", "estoy de acuerdo con esta negociación")
        }

        Dialog(onDismissRequest = { keyboardInputSpeaker = null }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBackground),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Speak as User $speaker (${if (speaker == "A") langA.name else langB.name})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    TextField(
                        value = textValue,
                        onValueChange = { textValue = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("keyboard_text_field"),
                        placeholder = { Text("Type spoken words to translate...", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Instant Suggestions:", fontSize = 11.sp, color = Color.LightGray)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        phraseSuggestions.forEach { phrase ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x20FFFFFF))
                                    .clickable { textValue = TextFieldValue(phrase) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(text = phrase, fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { keyboardInputSpeaker = null }) {
                            Text("Cancel", color = Color.LightGray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                viewModel.processSpeechInput(speaker, textValue.text)
                                keyboardInputSpeaker = null
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (speaker == "A") accentAColor else accentBColor
                            )
                        ) {
                            Text("Simulate Voice", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// ------------------ SUBMODULE COMPOSABLES ------------------

@Composable
fun UserZoneContent(
    id: String,
    flag: String,
    label: String,
    nativeName: String,
    subtitleText: String,
    originalSpeech: String,
    isListening: Boolean,
    micColor: Color,
    accentColor: Color,
    fontSizeMultiplier: Float,
    onMicClick: () -> Unit,
    onKeyboardClick: () -> Unit,
    onSuggestClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Upper zone label and speaker indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0x20FFFFFF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = flag, fontSize = 18.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(text = nativeName, fontSize = 10.sp, color = Color.LightGray)
                }
            }

            AnimatedVisibility(
                visible = isListening,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Listening Context...",
                        color = Color.Red,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Subtitle output box - Large text focus
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (subtitleText.isNotEmpty()) {
                    // Subtitle caption text - Auto scales depending on selected accessibility size !
                    Text(
                        text = subtitleText,
                        fontSize = (23.sp.value * fontSizeMultiplier).sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        lineHeight = (29.sp.value * fontSizeMultiplier).sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    if (originalSpeech.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Speech: \"$originalSpeech\"",
                            fontSize = 11.sp,
                            fontStyle = FontStyle.Italic,
                            color = Color.LightGray,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                } else {
                    Text(
                        text = "Pending translation subtitles",
                        fontSize = 13.sp,
                        fontStyle = FontStyle.Italic,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Action controls for Speech / Keyboard simulation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Suggest prompts block
            IconButton(
                onClick = onSuggestClick,
                modifier = Modifier
                    .size(36.dp)
                    .background(Color(0x10FFFFFF), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = "Show helper prompts",
                    tint = Color.LightGray
                )
            }

            // Big pulsing Core voice MIC button
            IconButton(
                onClick = onMicClick,
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        if (isListening) Color.Red else Color(0x20FFFFFF),
                        CircleShape
                    )
                    .border(2.dp, if (isListening) Color.Red else accentColor, CircleShape)
                    .testTag("mic_button_$id")
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                    contentDescription = "Speak into mic",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Keyboard direct input button
            IconButton(
                onClick = onKeyboardClick,
                modifier = Modifier
                    .size(36.dp)
                    .background(Color(0x10FFFFFF), CircleShape)
                    .testTag("keyboard_button_$id")
            ) {
                Icon(
                    imageVector = Icons.Filled.Keyboard,
                    contentDescription = "Type text to translate",
                    tint = Color.LightGray
                )
            }
        }
    }
}

@Composable
fun LanguageChip(flag: String, code: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0x20FFFFFF))
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = flag, fontSize = 10.sp)
        Spacer(modifier = Modifier.width(2.dp))
        Text(text = code.uppercase(), fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

// Helper methods to pull active elements safely fromsubtitle list
private fun getLatestTranslationForSpeaker(subtitles: List<SubtitleItem>, speaker: String): String {
    // A subtitle meant for Speaker A is translated from Speaker B's speech.
    val match = subtitles.lastOrNull { it.sender != speaker }
    return match?.translatedText ?: ""
}

private fun getLatestTranscriptForSpeaker(subtitles: List<SubtitleItem>, speaker: String): String {
    val match = subtitles.lastOrNull { it.sender == speaker }
    return match?.originalText ?: ""
}

// Window insets helper for Compose
@Composable
fun Modifier.headerInsets(): Modifier {
    return this.padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
}
