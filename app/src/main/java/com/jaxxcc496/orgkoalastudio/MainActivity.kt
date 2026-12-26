package com.jaxxcc496.orgkoalastudio

import android.content.Context
import android.media.midi.MidiManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StudioScreen(this) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudioScreen(context: Context) {
    var bpm by remember { mutableFloatStateOf(120f) }
    var running by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var imported by remember { mutableStateOf("Nog geen bestanden geïmporteerd") }
    var midiDevices by remember { mutableStateOf(emptyList<String>()) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let {
            imported = it.lastPathSegment?.substringAfterLast("/") ?: it.toString()
            try { context.contentResolver.takePersistableUriPermission(it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
        }
    }
    fun scanMidi() {
        val manager = context.getSystemService(Context.MIDI_SERVICE) as? MidiManager
        midiDevices = manager?.devices?.map { info ->
            "${info.properties.getString(MidiManager.PROPERTY_NAME) ?: "MIDI ${info.id}"} · ${info.inputPortCount} in / ${info.outputPortCount} out"
        } ?: emptyList()
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFFFB74D), secondary = Color(0xFF80CBC4), background = Color(0xFF101114), surface = Color(0xFF1B1D22))) {
        Scaffold(containerColor = Color(0xFF101114), topBar = {
            TopAppBar(title = { Text("ORG KOALA STUDIO", color = Color.White) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF17191E)))
        }, bottomBar = {
            NavigationBar(containerColor = Color(0xFF17191E)) {
                listOf("Keyboard", "Sampler", "Sets", "MIDI").forEachIndexed { index, label ->
                    NavigationBarItem(selected = selectedTab == index, onClick = { selectedTab = index; if (index == 3) scanMidi() }, icon = { Text(listOf("♫", "▦", "▣", "⌁")[index]) }, label = { Text(label) })
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF242832))) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("MASTER TEMPO", color = Color.LightGray, fontSize = 12.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                            TextButton(onClick = { bpm = (bpm - 1f).coerceAtLeast(40f) }) { Text("−", fontSize = 28.sp) }
                            Text("%.1f".format(bpm), color = Color.White, fontSize = 38.sp)
                            TextButton(onClick = { bpm = (bpm + 1f).coerceAtMost(240f) }) { Text("+", fontSize = 28.sp) }
                        }
                        Slider(value = bpm, onValueChange = { bpm = it }, valueRange = 40f..240f)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = { running = !running }) { Text(if (running) "STOP" else "START") }
                            OutlinedButton(onClick = { bpm = 120f }) { Text("RESET BPM") }
                        }
                    }
                }
                when (selectedTab) {
                    0 -> {
                        Text("KEYBOARD", color = Color.White, style = MaterialTheme.typography.titleMedium)
                        Text("Speelklavier en instrumentenbank — audio-engine volgt in een volgende bouwstap.", color = Color.LightGray)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { repeat(8) { Box(Modifier.weight(1f).height(130.dp).background(Color(0xFFF4F0E8), RoundedCornerShape(6.dp))) } }
                    }
                    1 -> {
                        Text("SAMPLER · 16 PADS", color = Color.White, style = MaterialTheme.typography.titleMedium)
                        LazyVerticalGrid(columns = GridCells.Fixed(4), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items((1..16).toList()) { pad -> Box(Modifier.aspectRatio(1f).background(if (pad % 4 == 0) Color(0xFF385B59) else Color(0xFF303541), RoundedCornerShape(12.dp)).clickable { }, contentAlignment = Alignment.Center) { Text("PAD $pad", color = Color.White) } }
                        }
                        Button(onClick = { picker.launch(arrayOf("audio/*")) }) { Text("Importeer audio sample") }
                    }
                    2 -> {
                        Text("SETS & PROJECTEN", color = Color.White, style = MaterialTheme.typography.titleMedium)
                        Text("Importeer ORG 27-setbestanden of Koala-projecten om ze te onderzoeken en laden.", color = Color.LightGray)
                        Button(onClick = { picker.launch(arrayOf("*/*")) }) { Text("Importeer set / project") }
                        OutlinedButton(onClick = { picker.launch(arrayOf("audio/*")) }) { Text("Importeer WAV / audio") }
                        Text(imported, color = Color(0xFF80CBC4))
                        Text("Volledige bestandsdecodering wordt per variant opgebouwd en getest.", color = Color.Gray, fontSize = 12.sp)
                    }
                    3 -> {
                        Text("MIDI APPARATEN", color = Color.White, style = MaterialTheme.typography.titleMedium)
                        Button(onClick = { scanMidi() }) { Text("Zoek MIDI-apparaten") }
                        if (midiDevices.isEmpty()) Text("Nog geen MIDI-apparaten gevonden. Sluit een USB-MIDI- of Bluetooth-MIDI-apparaat aan.", color = Color.LightGray)
                        midiDevices.forEach { Text(it, color = Color.White) }
                    }
                }
            }
        }
    }
}
