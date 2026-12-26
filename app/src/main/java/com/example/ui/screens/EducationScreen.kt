package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.SeedEducation
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionCard
import com.example.ui.theme.CalmGold
import com.example.ui.theme.EmeraldCyan
import com.example.ui.viewmodel.MainViewModel

@Composable
fun EducationScreen(
    vm: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val surahs by vm.surahs.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("الوضوء", "الصلاة", "الأركان", "الأنبياء", "الحفظ", "اختبار")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = "التعليم الإسلامي",
            subtitle = "الوضوء، الصلاة، الأركان، السيرة والاختبارات",
            onBack = onBack
        )

        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 8.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(selected = tab == idx, onClick = { tab = idx }, text = { Text(label) })
            }
        }

        when (tab) {
            0 -> StepsList(SeedEducation.wuduSteps)
            1 -> StepsList(SeedEducation.prayerSteps)
            2 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item { Text("أركان الإسلام الخمسة", style = MaterialTheme.typography.titleLarge, color = EmeraldCyan) }
                items(SeedEducation.pillarsOfIslam) { s -> StepCard(s.number, s.titleAr, s.detailAr) }
                item { Text("أركان الإيمان الستة", style = MaterialTheme.typography.titleLarge, color = CalmGold, modifier = Modifier.padding(top = 8.dp)) }
                items(SeedEducation.pillarsOfIman) { s -> StepCard(s.number, s.titleAr, s.detailAr) }
            }
            3 -> StepsList(SeedEducation.prophetStories)
            4 -> {
                val shortSurahs = surahs.filter { it.number >= 93 }
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text("متابعة حفظ قصار السور (جزء عمّ)", style = MaterialTheme.typography.titleMedium, color = EmeraldCyan)
                    }
                    items(shortSurahs, key = { it.number }) { s ->
                        SectionCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("سورة ${s.nameAr} (${s.ayahCount} آية)", style = MaterialTheme.typography.titleMedium)
                                Text("${s.memorizationProgress}%", color = CalmGold, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = s.memorizationProgress.toFloat(),
                                onValueChange = { vm.updateSurahMemorization(s.number, it.toInt()) },
                                valueRange = 0f..100f
                            )
                        }
                    }
                }
            }
            5 -> IslamicQuizSection()
        }
    }
}

@Composable
private fun StepsList(steps: List<com.example.data.local.EducationStep>) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(steps) { s -> StepCard(s.number, s.titleAr, s.detailAr) }
    }
}

@Composable
private fun StepCard(number: Int, title: String, detail: String) {
    SectionCard {
        Row(verticalAlignment = Alignment.Top) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmeraldCyan.copy(alpha = 0.16f),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("$number", color = EmeraldCyan, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun IslamicQuizSection() {
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }
    val questions = SeedEducation.quizQuestions
    val finished = index >= questions.size

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            if (finished) {
                SectionCard {
                    Text("انتهى الاختبار!", style = MaterialTheme.typography.headlineMedium, color = EmeraldCyan)
                    Spacer(Modifier.height(8.dp))
                    Text("نتيجتك: $score من ${questions.size}", style = MaterialTheme.typography.titleLarge, color = CalmGold)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { index = 0; score = 0; picked = null }, modifier = Modifier.fillMaxWidth()) {
                        Text("إعادة الاختبار")
                    }
                }
            } else {
                val q = questions[index]
                SectionCard {
                    Text("سؤال ${index + 1} من ${questions.size}", style = MaterialTheme.typography.labelSmall, color = CalmGold)
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (index + 1f) / questions.size },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(q.questionAr, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    q.optionsAr.forEachIndexed { idx, opt ->
                        val isCorrect = idx == q.correctIndex
                        val colors = when {
                            picked == null -> ButtonDefaults.outlinedButtonColors()
                            isCorrect -> ButtonDefaults.buttonColors(containerColor = EmeraldCyan)
                            picked == idx -> ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            else -> ButtonDefaults.outlinedButtonColors()
                        }
                        OutlinedButton(
                            onClick = {
                                if (picked == null) {
                                    picked = idx
                                    if (isCorrect) score++
                                }
                            },
                            colors = colors,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Text(opt)
                        }
                    }
                    if (picked != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(q.explanationAr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = { index++; picked = null }, modifier = Modifier.fillMaxWidth()) {
                            Text("السؤال التالي")
                        }
                    }
                }
            }
        }
    }
}
