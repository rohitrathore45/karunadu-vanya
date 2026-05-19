package com.karunaduvanya.screens

import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import java.util.Locale

data class SoundInfo(val name: String, val icon: String, val description: String, val ttsText: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoundsScreen(navController: NavController) {
    val context = LocalContext.current
    
    // Initialize TTS
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        val textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.ENGLISH
            }
        }
        tts = textToSpeech
        onDispose {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
    }

    val sounds = listOf(
        SoundInfo("Elephant Trumpet", "🐘", "This trumpeting warns other elephants of danger!", "PaaaaaHooooo! Trumpet trumpet!"),
        SoundInfo("Tiger Roar", "🐅", "Tigers roar to establish territory or communicate.", "Rooooooooarrrrr! Growl!"),
        SoundInfo("Leopard Growl", "🐆", "A low, raspy growl indicating presence or agitation.", "Grrrrrr, grrrrr, raspy growl!"),
        SoundInfo("Wild Boar Grunt", "🐗", "Used for foraging and keeping the sounder together.", "Oink oink, grunt grunt!")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Forest Sounds") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(sounds) { sound ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = sound.icon, style = MaterialTheme.typography.displaySmall)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = sound.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text(text = sound.description, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(
                            onClick = {
                                tts?.speak(sound.ttsText, TextToSpeech.QUEUE_FLUSH, null, null)
                            },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Play Sound")
                        }
                    }
                }
            }
        }
    }
}
