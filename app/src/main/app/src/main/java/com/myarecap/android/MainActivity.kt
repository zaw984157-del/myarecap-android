package com.myarecap.android

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MyaRecapStarterScreen()
                }
            }
        }
    }
}

@Composable
private fun MyaRecapStarterScreen() {
    val context = LocalContext.current
    var scriptText by remember {
        mutableStateOf("[Hook] ဒီဇာတ်လမ်းရဲ့ လျှို့ဝှက်ချက်က အခုစပြီ။")
    }
    var ttsStatus by remember { mutableStateOf("TTS စစ်ဆေးနေသည်...") }
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = engine?.setLanguage(Locale("my", "MM"))
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    ttsReady = false
                    ttsStatus = "Burmese TTS မရှိပါ — Audio Import/Record နဲ့ ဆက်သုံးနိုင်သည်"
                } else {
                    ttsReady = true
                    ttsStatus = "Burmese TTS အဆင်သင့်ဖြစ်ပါပြီ"
                }
            } else {
                ttsReady = false
                ttsStatus = "TTS Engine မရပါ — Video Editor ဘက်သို့ ကျော်သွားနိုင်သည်"
            }
        }
        engine
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "MyaRecap Starter", style = MaterialTheme.typography.headlineSmall)
        Text(text = ttsStatus, style = MaterialTheme.typography.bodyMedium)

        OutlinedTextField(
            value = scriptText,
            onValueChange = { scriptText = it },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            label = { Text("Recap Script") }
        )

        Button(
            onClick = {
                if (ttsReady) {
                    tts.speak(scriptText, TextToSpeech.QUEUE_FLUSH, null, "preview_id")
                }
            },
            enabled = ttsReady,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (ttsReady) "Preview Voice" else "WAV/TTS Disabled (No Burmese Pack)")
        }

        Button(
            onClick = {
                val intent = Intent("android.intent.action.TTS_SETTINGS")
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Open TTS Settings")
        }
    }
}
