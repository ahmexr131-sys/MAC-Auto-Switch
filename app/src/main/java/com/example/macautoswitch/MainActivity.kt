package com.example.macautoswitch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MacAutoSwitchApp() }
    }
}

@Composable
private fun MacAutoSwitchApp() {
    var isArabic by remember { mutableStateOf(true) }
    var darkMode by remember { mutableStateOf(false) }
    var interval by remember { mutableIntStateOf(10) }
    var remaining by remember { mutableIntStateOf(600) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running && remaining > 0) {
            delay(1000)
            remaining -= 1
        }
        if (remaining == 0) running = false
    }

    val colors = if (darkMode) darkColorScheme() else lightColorScheme()
    val title = if (isArabic) "MAC Auto Switch" else "MAC Auto Switch"
    val subtitle = if (isArabic) "إدارة المؤقت وحالة الإضافة" else "Timer and module status"
    val minutesLabel = if (isArabic) "الفترة بالدقائق" else "Interval in minutes"
    val startLabel = if (isArabic) "بدء المؤقت" else "Start timer"
    val pauseLabel = if (isArabic) "إيقاف مؤقت" else "Pause"
    val resetLabel = if (isArabic) "إعادة ضبط" else "Reset"
    val moduleTitle = if (isArabic) "حالة التكامل" else "Integration status"
    val moduleInfo = if (isArabic)
        "لم يتم ربط MAC Editor بعد. يلزم توثيق واجهة رسمية مدعومة من الإضافة قبل تفعيل أي تحكم خارجي."
    else
        "MAC Editor is not connected yet. A documented, supported plugin API is required before enabling external control."
    val safeNote = if (isArabic)
        "هذا الإصدار يوفر واجهة المؤقت فقط؛ لا يغيّر عنوان MAC ولا يرسل أوامر إلى الشبكة."
    else
        "This build provides the timer UI only; it does not change the MAC address or send network commands."

    MaterialTheme(colorScheme = colors) {
        Scaffold(
            topBar = {
                TopAppBarCompat(
                    title = title,
                    isArabic = isArabic,
                    darkMode = darkMode,
                    onLanguage = { isArabic = !isArabic },
                    onTheme = { darkMode = !darkMode }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(subtitle, style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)

                Card(shape = RoundedCornerShape(24.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp))
                        Text(formatTime(remaining),
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold)
                        Text(if (running) {
                            if (isArabic) "المؤقت يعمل" else "Timer running"
                        } else {
                            if (isArabic) "المؤقت متوقف" else "Timer paused"
                        }, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("1")
                            Slider(
                                value = interval.toFloat(),
                                onValueChange = {
                                    interval = it.toInt().coerceIn(1, 60)
                                },
                                valueRange = 1f..60f,
                                modifier = Modifier.weight(1f),
                                enabled = !running
                            )
                            Text("60")
                        }
                        Text("$minutesLabel: $interval")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    if (!running) {
                                        if (remaining <= 0 || remaining == 600) {
                                            remaining = interval * 60
                                        }
                                        running = true
                                    } else running = false
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    if (running) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (running) pauseLabel else startLabel)
                            }
                            OutlinedButton(onClick = {
                                running = false
                                remaining = interval * 60
                            }) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(resetLabel)
                            }
                        }
                    }
                }

                Text(moduleTitle, style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold)
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Extension, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Text("MAC Editor / LSPosed", fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.weight(1f))
                            AssistChip(onClick = {}, label = {
                                Text(if (isArabic) "غير متصل" else "Not linked")
                            })
                        }
                        Text(moduleInfo, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.Info, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Text(safeNote, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Text("Version 0.1.0", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBarCompat(
    title: String,
    isArabic: Boolean,
    darkMode: Boolean,
    onLanguage: () -> Unit,
    onTheme: () -> Unit
) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.Bold) },
        actions = {
            TextButton(onClick = onLanguage) { Text(if (isArabic) "EN" else "ع") }
            IconButton(onClick = onTheme) {
                Icon(
                    if (darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = if (isArabic) "تغيير المظهر" else "Change theme"
                )
            }
        }
    )
}

private fun formatTime(seconds: Int): String {
    val mm = seconds / 60
    val ss = seconds % 60
    return "%02d:%02d".format(mm, ss)
}
