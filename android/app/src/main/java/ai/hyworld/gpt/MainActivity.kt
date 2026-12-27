package ai.hyworld.gpt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.hyworld.gpt.ui.WorldViewModel

private val Ink = Color(0xFF101827)
private val Panel = Color(0xFF182337)
private val Accent = Color(0xFF5BD6C0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                HYWorldApp()
            }
        }
    }
}

@Composable
fun HYWorldApp(vm: WorldViewModel = viewModel()) {
    var prompt by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf("العوالم") }
    val state by vm.state.collectAsStateWithLifecycle()
    val task = state.task
    val stageNames = listOf(
        "panorama" to "توليد المشهد البانورامي",
        "trajectory" to "تخطيط حركة الكاميرا",
        "expansion" to "توسيع العالم",
        "reconstruction" to "إعادة البناء ثلاثي الأبعاد"
    )
    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Ink, surface = Panel, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(containerColor = Ink, bottomBar = {
            NavigationBar(containerColor = Panel) {
                NavigationBarItem(selected == "العوالم", { selected = "العوالم" }, icon = { Icon(Icons.Default.Public, null) }, label = { Text("العوالم") })
                NavigationBarItem(selected == "مشاريعي", { selected = "مشاريعي" }, icon = { Icon(Icons.Default.Folder, null) }, label = { Text("مشاريعي") })
                NavigationBarItem(selected == "الإعدادات", { selected = "الإعدادات" }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("الإعدادات") })
            }
        }) { padding ->
            LazyColumn(
                Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp),
                contentPadding = PaddingValues(top = 28.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("HY WORLD GPT", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("استوديو إنشاء العوالم", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        }
                        Surface(shape = RoundedCornerShape(14.dp), color = Panel) {
                            Icon(Icons.Default.Language, null, tint = Accent, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
                item {
                    Surface(color = Panel, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("أنشئ عالماً من وصفك", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("اكتب وصف العالم لإرساله إلى خادم المعالجة.", color = Color(0xFFB8C4D6), fontSize = 14.sp)
                            OutlinedTextField(
                                value = prompt,
                                onValueChange = { prompt = it },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3,
                                placeholder = { Text("مثال: أنشئ جزيرة خيالية فيها جبال ومدينة وساحل...") },
                                shape = RoundedCornerShape(14.dp),
                                enabled = !state.isSubmitting
                            )
                            Button(
                                onClick = { vm.createWorld(prompt) },
                                enabled = prompt.isNotBlank() && !state.isSubmitting,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                if (state.isSubmitting) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                else Icon(Icons.Default.AutoAwesome, null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (state.isSubmitting) "جارٍ إرسال الطلب..." else "ابدأ إنشاء العالم")
                            }
                        }
                    }
                }
                if (state.error != null) {
                    item {
                        Surface(color = Color(0xFF492B35), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(state.error ?: "", modifier = Modifier.weight(1f), color = Color.White)
                                IconButton(onClick = vm::clearError) { Icon(Icons.Default.Close, "إغلاق", tint = Color.White) }
                            }
                        }
                    }
                }
                if (task != null) {
                    item {
                        Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("حالة المهمة", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text("المعرّف: ${task.task_id}", color = Color(0xFFB8C4D6), fontSize = 11.sp)
                                Text("الحالة: ${statusLabel(task.status)}", color = Accent, fontWeight = FontWeight.Bold)
                                Text(task.message, color = Color(0xFFB8C4D6), fontSize = 13.sp)
                                if (task.result_url != null) Text("رابط النتيجة: ${task.result_url}", color = Accent)
                            }
                        }
                    }
                }
                item { Text("خط سير المعالجة", fontSize = 19.sp, fontWeight = FontWeight.Bold) }
                items(stageNames.size) { index ->
                    val (key, title) = stageNames[index]
                    val stage = task?.stages?.firstOrNull { it.key == key }
                    val status = stage?.status ?: "pending"
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(15.dp)
                    ) {
                        Surface(color = Accent.copy(alpha = .15f), shape = RoundedCornerShape(10.dp)) {
                            Text((index + 1).toString(), color = Accent, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(title, fontWeight = FontWeight.SemiBold)
                            Text(statusLabel(status), color = Color(0xFF9EACC0), fontSize = 12.sp)
                        }
                    }
                }
                item {
                    Text("معاينة العالم", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Box(Modifier.fillMaxWidth().height(180.dp).background(Panel, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.ViewInAr, null, tint = Accent, modifier = Modifier.size(42.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("عارض العالم ثلاثي الأبعاد لم يُربط بعد", color = Color(0xFFB8C4D6))
                            Text("سيُضاف بعد تحديد صيغة ملفات الإخراج", color = Color(0xFF8291A8), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

private fun statusLabel(status: String): String = when (status) {
    "queued" -> "في قائمة الانتظار"
    "planning" -> "جارٍ التخطيط"
    "running" -> "قيد التنفيذ"
    "completed" -> "اكتملت"
    "failed" -> "فشلت"
    "pending" -> "بانتظار التنفيذ"
    "processing" -> "قيد المعالجة"
    else -> status
}
