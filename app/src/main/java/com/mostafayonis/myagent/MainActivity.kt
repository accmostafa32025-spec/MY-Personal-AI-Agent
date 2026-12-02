package com.mostafayonis.myagent

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF07111F)
private val Panel = Color(0xFF101F31)
private val ElectricBlue = Color(0xFF39B9FF)
private val Silver = Color(0xFFD7E0EA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MYAgentApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MYAgentApp() {
    var input by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(listOf(
            ChatMessage("assistant", "مرحبًا! أنا MY، مساعدك الشخصي. اكتب طلبك أو استخدم زر الميكروفون.\n\nهذه نسخة تأسيسية؛ سنربط محرك الذكاء الاصطناعي في المرحلة التالية.")
        ))
    }
    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) input = spoken
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = ElectricBlue,
        background = Navy,
        surface = Panel,
        onBackground = Silver,
        onSurface = Silver
    )) {
        Scaffold(containerColor = Navy) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(46.dp).background(Panel, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Text("MY", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("MY PERSONAL AI", color = Silver, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("مساعدك الذكي الشخصي", color = ElectricBlue, fontSize = 12.sp)
                    }
                    Surface(color = Color(0xFF123B36), shape = RoundedCornerShape(50)) {
                        Text("تأسيسي", color = Color(0xFF79E2B5), modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontSize = 11.sp)
                    }
                }

                Surface(color = Panel, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("مركز القيادة", color = Silver, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(5.dp))
                        Text("جاهز لاستقبال مهامك", color = ElectricBlue, fontSize = 13.sp)
                        Text("الصوت • المحادثة • التحليل • الأتمتة", color = Silver.copy(alpha = .65f), fontSize = 11.sp)
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages) { message ->
                        val user = message.role == "user"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (user) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                color = if (user) Color(0xFF123B5A) else Panel,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.widthIn(max = 310.dp)
                            ) {
                                Text(message.text, color = Silver, modifier = Modifier.padding(13.dp), fontSize = 14.sp)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-EG")
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "تحدث إلى MY")
                        }
                        runCatching { speechLauncher.launch(intent) }
                    }) {
                        Icon(Icons.Default.Mic, contentDescription = "Voice input", tint = ElectricBlue)
                    }
                    TextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("اكتب رسالتك...", color = Silver.copy(alpha = .5f)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = {
                            if (input.isNotBlank()) {
                                messages = messages + ChatMessage("user", input.trim())
                                messages = messages + ChatMessage("assistant", "استلمت طلبك. سيتم تفعيل تنفيذ المهام وربط الذكاء الاصطناعي في المرحلة التالية.")
                                input = ""
                            }
                        }),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = Silver,
                            unfocusedTextColor = Silver
                        )
                    )
                    IconButton(onClick = {
                        if (input.isNotBlank()) {
                            messages = messages + ChatMessage("user", input.trim())
                            messages = messages + ChatMessage("assistant", "استلمت طلبك. سيتم تفعيل تنفيذ المهام وربط الذكاء الاصطناعي في المرحلة التالية.")
                            input = ""
                        }
                    }) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = ElectricBlue)
                    }
                }
                Text("MY Agent • إصدار 0.1.0 • لا توجد مفاتيح API مخزنة داخل التطبيق", color = Silver.copy(alpha = .45f), fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

data class ChatMessage(val role: String, val text: String)
