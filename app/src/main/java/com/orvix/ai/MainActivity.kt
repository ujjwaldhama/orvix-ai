
package com.orvix.ai

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale

private val Lime = Color(0xFFA3E635)
private val Dark = Color(0xFF080C08)
private val Card = Color(0xFF151D13)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            OrvixHome()
        }
    }
}

@Composable
fun OrvixHome() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var recognizedText by remember { mutableStateOf("Hello! I am ORVIX AI.") }
    var listening by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) listening = true
        else recognizedText = "Microphone permission required."
    }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        listening = false
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )
            recognizedText = matches?.firstOrNull() ?: "Try again."
        }
    }

    fun startListening() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }

        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to ORVIX AI")
            }
            speechLauncher.launch(intent)
        } catch (e: Exception) {
            recognizedText = "Speech recognition unavailable."
        }
    }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Dark)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(25.dp))

            Text("ORVIX AI", color = Lime, fontSize = 32.sp)

            Text(
                "YOUR PHONE. YOUR VOICE. YOUR AI.",
                color = Color.LightGray,
                fontSize = 10.sp
            )

            Spacer(Modifier.height(65.dp))

            Box(
                modifier = Modifier
                    .size(190.dp)
                    .background(Card, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = { startListening() },
                    modifier = Modifier.size(125.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Lime
                    )
                ) {
                    Text("MIC", color = Dark, fontSize = 24.sp)
                }
            }

            Spacer(Modifier.height(30.dp))

            Text(
                if (listening) "Listening..." else "Tap to speak",
                color = Lime,
                fontSize = 18.sp
            )

            Spacer(Modifier.height(25.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Card
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    recognizedText,
                    modifier = Modifier.padding(20.dp),
                    color = Color.White,
                    fontSize = 16.sp
                )
            }

            Spacer(Modifier.height(25.dp))

            Text(
                "Hey ORVIX, your AI assistant is ready.",
                color = Color.Gray,
                fontSize = 12.sp
            )

            Spacer(Modifier.weight(1f))

            Text(
                "POWERED BY ORVIX",
                color = Lime,
                fontSize = 11.sp
            )
        }
    }
}
