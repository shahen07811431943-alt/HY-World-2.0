package ai.hyworld.gpt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

private val Ink = Color(0xFF101827)
private val Panel = Color(0xFF182337)
private val Accent = Color(0xFF5BD6C0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { HYWorldApp() } }
    }
}

@Composable
fun HYWorldApp() {
    var prompt by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf("العوالم") }
    val stages = listOf("فهم وصف العالم", "تخطيط المسار", "توسيع المشهد", "إعادة البناء ثلاثي الأبعاد")
    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Ink, surface = Panel, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(containerColor = Ink, bottomBar = {
            NavigationBar(containerColor = Panel) {
                NavigationBarItem(selected == "العوالم", { selected = "العوالم" }, icon = { Icon(Icons.Default.Public, null) }, label = { Text("العوالم") })
                NavigationBarItem(selected == "مشاريعي", { selected = "مشاريعي" }, icon = { Icon(Icons.Default.Folder, null) }, label = { Text("مشاريعي") })
                NavigationBarItem(selected == "الإعدادات", { selected = "الإعدادات" }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("الإعدادات") })
            }
        }) { padding ->
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp), contentPadding = PaddingValues(top = 28.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("HY WORLD GPT", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("استوديو إنشاء العوالم", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        }
                        Surface(shape = RoundedCornerShape(14.dp), color = Panel) { Icon(Icons.Default.Language, null, tint = Accent, modifier = Modifier.padding(12.dp)) }
                    }
                }
                item {
                    Surface(color = Panel, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("أنشئ عالماً من وصفك", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("اكتب وصف العالم. سيحوّله المنسّق إلى مراحل عمل ويرسله إلى خادم المعالجة.", color = Color(0xFFB8C4D6), fontSize = 14.sp)
                            OutlinedTextField(value = prompt, onValueChange = { prompt = it }, modifier = Modifier.fillMaxWidth(), minLines = 3, placeholder = { Text("مثال: أنشئ جزيرة خيالية فيها جبال ومدينة وساحل...") }, shape = RoundedCornerShape(14.dp))
                            Button(onClick = { /* API submission is wired in the next integration step. */ }, enabled = prompt.isNotBlank(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                                Icon(Icons.Default.AutoAwesome, null)
                                Spacer(Modifier.width(8.dp))
                                Text("ابدأ إنشاء العالم")
                            }
                        }
                    }
                }
                item { Text("خط سير المعالجة", fontSize = 19.sp, fontWeight = FontWeight.Bold) }
                items(stages) { stage ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(15.dp)) {
                        Surface(color = Accent.copy(alpha = .15f), shape = RoundedCornerShape(10.dp)) { Text(stages.indexOf(stage).plus(1).toString(), color = Accent, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), fontWeight = FontWeight.Bold) }
                        Spacer(Modifier.width(12.dp))
                        Column { Text(stage, fontWeight = FontWeight.SemiBold); Text("بانتظار إرسال المهمة", color = Color(0xFF9EACC0), fontSize = 12.sp) }
                    }
                }
                item {
                    Text("معاينة العالم", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Box(Modifier.fillMaxWidth().height(180.dp).background(Panel, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.ViewInAr, null, tint = Accent, modifier = Modifier.size(42.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("ستظهر المعاينة ثلاثية الأبعاد هنا", color = Color(0xFFB8C4D6))
                            Text("بعد ربط عارض الأصول وخادم التوليد", color = Color(0xFF8291A8), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
