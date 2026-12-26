package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AdhkarCategoryEntity
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionCard
import com.example.ui.components.ShareHelper
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CalmGold
import com.example.ui.theme.EmeraldCyan
import com.example.ui.viewmodel.MainViewModel

@Composable
fun AdhkarScreen(
    vm: MainViewModel,
    onBack: (() -> Unit)? = null
) {
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val categories by vm.adhkarCategories.collectAsStateWithLifecycle()
    val isAr = prefs.language == "ar"

    var selectedCategory by remember { mutableStateOf<AdhkarCategoryEntity?>(null) }
    var filterMode by remember { mutableIntStateOf(0) } // 0 All, 1 Adhkar, 2 Duas

    if (selectedCategory != null) {
        AdhkarCategoryDetail(
            category = selectedCategory!!,
            vm = vm,
            onBack = { selectedCategory = null }
        )
        return
    }

    if (onBack != null) BackHandler(onBack = onBack)

    val shown = remember(categories, filterMode) {
        when (filterMode) {
            1 -> categories.filter { !it.isDua }
            2 -> categories.filter { it.isDua }
            else -> categories
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = if (isAr) "الأذكار والأدعية" else "Adhkar & Duas",
            subtitle = if (isAr) "أذكار موثقة بالمصادر مع عداد تفاعلي يعمل دون إنترنت" else "Sourced offline Adhkar library",
            onBack = onBack
        )

        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = filterMode == 0, onClick = { filterMode = 0 }, label = { Text(if (isAr) "الكل" else "All") })
            FilterChip(selected = filterMode == 1, onClick = { filterMode = 1 }, label = { Text(if (isAr) "الأذكار" else "Adhkar") })
            FilterChip(selected = filterMode == 2, onClick = { filterMode = 2 }, label = { Text(if (isAr) "الأدعية" else "Duas") })
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(shown, key = { it.id }) { cat ->
                SectionCard(onClick = { selectedCategory = cat }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = (if (cat.isDua) CalmGold else EmeraldCyan).copy(alpha = 0.16f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (cat.isDua) Icons.Default.VolunteerActivism else Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (cat.isDua) CalmGold else EmeraldCyan
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isAr) cat.titleAr else cat.titleEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(cat.descriptionAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdhkarCategoryDetail(
    category: AdhkarCategoryEntity,
    vm: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val itemsList by remember(category.id) { vm.repo.observeAdhkarByCategory(category.id) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val progressMap by vm.adhkarProgressToday.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = category.titleAr,
            subtitle = category.descriptionAr,
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(itemsList, key = { it.id }) { dhikr ->
                val prog = progressMap[dhikr.id]
                val count = prog?.currentCount ?: 0
                val remaining = (dhikr.repetition - count).coerceAtLeast(0)
                val completed = remaining == 0

                SectionCard(
                    onClick = {
                        if (!completed) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            vm.incrementDhikr(dhikr, count)
                        }
                    }
                ) {
                    Text(
                        text = dhikr.textAr,
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        lineHeight = 34.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (dhikr.explanationAr.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = dhikr.explanationAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "المصدر: ${dhikr.sourceAr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CalmGold
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(
                            onClick = {
                                if (!completed) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.incrementDhikr(dhikr, count)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (completed) EmeraldCyan else MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (completed) "اكتمل ✓ ($count/${dhikr.repetition})" else "المتبقي: $remaining  ($count/${dhikr.repetition})")
                        }
                        Row {
                            IconButton(onClick = { vm.resetDhikr(dhikr.id) }) {
                                Icon(Icons.Default.RestartAlt, contentDescription = "إعادة العداد")
                            }
                            IconButton(onClick = { vm.toggleDhikrFav(dhikr) }) {
                                Icon(
                                    imageVector = if (dhikr.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "مفضلة",
                                    tint = if (dhikr.isFavorite) CalmGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { ShareHelper.shareText(context, "${dhikr.textAr}\n[${dhikr.sourceAr}]") }) {
                                Icon(Icons.Default.Share, contentDescription = "مشاركة")
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}
