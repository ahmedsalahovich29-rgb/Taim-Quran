package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.ZakatCalculationEntity
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionCard
import com.example.ui.theme.CalmGold
import com.example.ui.theme.EmeraldCyan
import com.example.ui.viewmodel.MainViewModel
import java.util.Locale

@Composable
fun ZakatWorshipScreen(
    vm: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val todayWorship by vm.todayWorship.collectAsStateWithLifecycle()
    val recentWorship by vm.recentWorship.collectAsStateWithLifecycle()
    val zakatHistory by vm.zakatHistory.collectAsStateWithLifecycle()
    val isAr = prefs.language == "ar"

    var selectedTab by remember { mutableIntStateOf(0) } // 0 Worship, 1 Zakat

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = if (isAr) "العبادات والزكاة" else "Worship & Zakat",
            subtitle = if (isAr) "متابعة العبادات اليومية وحاسبة الزكاة الشرعية" else "Daily tracker & Zakat calculator",
            onBack = onBack
        )

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(if (isAr) "متابعة العبادات" else "Worship") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(if (isAr) "حاسبة الزكاة" else "Zakat") })
        }

        if (selectedTab == 0) {
            val pct = todayWorship.completionPercent()
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    SectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("إنجاز اليوم (${todayWorship.dateKey})", style = MaterialTheme.typography.titleMedium)
                            Text("$pct%", style = MaterialTheme.typography.headlineMedium, color = EmeraldCyan, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { pct / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = EmeraldCyan
                        )
                    }
                }
                item {
                    SectionCard {
                        Text("الصلوات الخمس المفروضة", style = MaterialTheme.typography.titleMedium, color = CalmGold)
                        WorshipToggle("صلاة الفجر", todayWorship.fajr) { vm.updateWorship(todayWorship.copy(fajr = it)) }
                        WorshipToggle("صلاة الظهر", todayWorship.dhuhr) { vm.updateWorship(todayWorship.copy(dhuhr = it)) }
                        WorshipToggle("صلاة العصر", todayWorship.asr) { vm.updateWorship(todayWorship.copy(asr = it)) }
                        WorshipToggle("صلاة المغرب", todayWorship.maghrib) { vm.updateWorship(todayWorship.copy(maghrib = it)) }
                        WorshipToggle("صلاة العشاء", todayWorship.isha) { vm.updateWorship(todayWorship.copy(isha = it)) }
                    }
                }
                item {
                    SectionCard {
                        Text("السنن والأعمال الصالحة", style = MaterialTheme.typography.titleMedium, color = EmeraldCyan)
                        WorshipToggle("السنن الرواتب", todayWorship.sunanRawatib) { vm.updateWorship(todayWorship.copy(sunanRawatib = it)) }
                        WorshipToggle("صلاة الضحى", todayWorship.duha) { vm.updateWorship(todayWorship.copy(duha = it)) }
                        WorshipToggle("قيام الليل", todayWorship.qiyam) { vm.updateWorship(todayWorship.copy(qiyam = it)) }
                        WorshipToggle("ورد القرآن الكريم", todayWorship.quranRead) { vm.updateWorship(todayWorship.copy(quranRead = it)) }
                        WorshipToggle("الأذكار اليومية", todayWorship.adhkarDone) { vm.updateWorship(todayWorship.copy(adhkarDone = it)) }
                        WorshipToggle("الصيام", todayWorship.fasting) { vm.updateWorship(todayWorship.copy(fasting = it)) }
                        WorshipToggle("الصدقة", todayWorship.sadaqah) { vm.updateWorship(todayWorship.copy(sadaqah = it)) }
                    }
                }
                if (recentWorship.isNotEmpty()) {
                    item { Text("السجل اليومي والأسبوعي والشهري", style = MaterialTheme.typography.titleMedium) }
                    items(recentWorship, key = { it.dateKey }) { row ->
                        SectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${row.dateKey} • ${row.completionPercent()}%", style = MaterialTheme.typography.titleMedium)
                                IconButton(onClick = { vm.deleteWorship(row.dateKey) }) {
                                    Icon(Icons.Default.DeleteOutline, "حذف")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            ZakatCalculatorContent(vm, zakatHistory)
        }
    }
}

@Composable
private fun WorshipToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Checkbox(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ZakatCalculatorContent(
    vm: MainViewModel,
    history: List<ZakatCalculationEntity>
) {
    var cash by remember { mutableStateOf("") }
    var goldGrams by remember { mutableStateOf("") }
    var silverGrams by remember { mutableStateOf("") }
    var tradeGoods by remember { mutableStateOf("") }
    var liabilities by remember { mutableStateOf("") }
    var goldPrice by remember { mutableStateOf("4000") }
    var silverPrice by remember { mutableStateOf("50") }
    var nisabBasis by remember { mutableStateOf("gold") } // gold (85g) or silver (595g)
    var hawlPassed by remember { mutableStateOf(true) }

    val cashV = cash.toDoubleOrNull() ?: 0.0
    val goldV = (goldGrams.toDoubleOrNull() ?: 0.0) * (goldPrice.toDoubleOrNull() ?: 0.0)
    val silverV = (silverGrams.toDoubleOrNull() ?: 0.0) * (silverPrice.toDoubleOrNull() ?: 0.0)
    val tradeV = tradeGoods.toDoubleOrNull() ?: 0.0
    val debtV = liabilities.toDoubleOrNull() ?: 0.0
    val net = (cashV + goldV + silverV + tradeV - debtV).coerceAtLeast(0.0)
    val nisabValue = if (nisabBasis == "gold") 85.0 * (goldPrice.toDoubleOrNull() ?: 0.0) else 595.0 * (silverPrice.toDoubleOrNull() ?: 0.0)
    val zakatDue = if (hawlPassed && nisabValue > 0 && net >= nisabValue) net * 0.025 else 0.0

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard {
                Text("تنويه شرعي ومالي", style = MaterialTheme.typography.titleMedium, color = CalmGold)
                Text(
                    "هذه الحاسبة تقديرية لمساعدتك على حساب ٢.٥٪ وفق نصاب الذهب (٨٥ جرام عيار ٢٤) أو الفضة (٥٩٥ جرام) بعد مرور حول هجري كامل. يُرجى إدخال السعر الفعلي للجرام اليوم، ولا تُعد الحاسبة فتوى للحالات الخاصة.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            SectionCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = nisabBasis == "gold", onClick = { nisabBasis = "gold" }, label = { Text("نصاب الذهب (٨٥ جم)") })
                    FilterChip(selected = nisabBasis == "silver", onClick = { nisabBasis = "silver" }, label = { Text("نصاب الفضة (٥٩٥ جم)") })
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = goldPrice, onValueChange = { goldPrice = it }, label = { Text("سعر جرام الذهب عيار ٢٤") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = silverPrice, onValueChange = { silverPrice = it }, label = { Text("سعر جرام الفضة") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = cash, onValueChange = { cash = it }, label = { Text("السيولة النقدية والمدخرات") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = goldGrams, onValueChange = { goldGrams = it }, label = { Text("وزن الذهب بالجرام") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = silverGrams, onValueChange = { silverGrams = it }, label = { Text("وزن الفضة بالجرام") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = tradeGoods, onValueChange = { tradeGoods = it }, label = { Text("قيمة عروض التجارة") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = liabilities, onValueChange = { liabilities = it }, label = { Text("الديون المستحقة الحالية (تُخصم)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("هل حال عليه الحول الهجري الكامل؟")
                    Switch(checked = hawlPassed, onCheckedChange = { hawlPassed = it })
                }
            }
        }
        item {
            SectionCard {
                Text("قيمة النصاب: ${String.format(Locale.US, "%,.2f", nisabValue)}", style = MaterialTheme.typography.bodyMedium)
                Text("صافي الوعاء الزكوي: ${String.format(Locale.US, "%,.2f", net)}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (zakatDue > 0) "الزكاة المستحقة: ${String.format(Locale.US, "%,.2f", zakatDue)}" else "لا تجب الزكاة حاليًا (أقل من النصاب أو لم يحل الحول)",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (zakatDue > 0) EmeraldCyan else CalmGold,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        vm.saveZakat(
                            ZakatCalculationEntity(
                                cashAmount = cashV,
                                goldGrams = goldGrams.toDoubleOrNull() ?: 0.0,
                                silverGrams = silverGrams.toDoubleOrNull() ?: 0.0,
                                tradeGoodsAmount = tradeV,
                                liabilities = debtV,
                                goldPricePerGram = goldPrice.toDoubleOrNull() ?: 0.0,
                                silverPricePerGram = silverPrice.toDoubleOrNull() ?: 0.0,
                                nisabBasis = nisabBasis,
                                nisabValue = nisabValue,
                                netZakatable = net,
                                zakatDue = zakatDue
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("حفظ النتيجة في السجل") }
            }
        }
        if (history.isNotEmpty()) {
            item { Text("سجل الحسابات السابقة", style = MaterialTheme.typography.titleMedium) }
            items(history, key = { it.id }) { h ->
                SectionCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("الزكاة: ${String.format(Locale.US, "%,.2f", h.zakatDue)}", style = MaterialTheme.typography.titleMedium, color = EmeraldCyan)
                            Text("صافي: ${String.format(Locale.US, "%,.2f", h.netZakatable)} • أساس: ${if (h.nisabBasis == "gold") "ذهب" else "فضة"}", style = MaterialTheme.typography.labelSmall)
                        }
                        IconButton(onClick = { vm.deleteZakat(h.id) }) { Icon(Icons.Default.DeleteOutline, "حذف") }
                    }
                }
            }
        }
    }
}
