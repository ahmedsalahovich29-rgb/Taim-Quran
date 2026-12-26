package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AllahNameEntity
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionCard
import com.example.ui.components.ShareHelper
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CalmGold
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldCyan
import com.example.ui.theme.SoftEmeraldTint
import com.example.ui.viewmodel.MainViewModel

@Composable
fun HadithScreen(
    vm: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val hadiths by vm.hadiths.collectAsStateWithLifecycle()
    val isAr = prefs.language == "ar"

    var selectedBook by remember { mutableStateOf("الكل") }
    var search by remember { mutableStateOf("") }
    val books = listOf("الكل", "صحيح البخاري", "صحيح مسلم", "الأربعون النووية")

    val filtered = remember(hadiths, selectedBook, search) {
        hadiths.filter { h ->
            (selectedBook == "الكل" || h.bookAr == selectedBook) &&
                (search.isBlank() || h.textAr.contains(search) || h.explanationAr.contains(search) || h.narratorAr.contains(search))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = if (isAr) "الأحاديث النبوية" else "Hadith Library",
            subtitle = if (isAr) "أحاديث موثقة بالكتاب والرقم والراوي ودرجة الصحة" else "Verified sourced Hadiths",
            onBack = onBack
        )

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("ابحث في متن الحديث أو الشرح...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )

        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            books.forEach { b ->
                FilterChip(
                    selected = selectedBook == b,
                    onClick = { selectedBook = b },
                    label = { Text(b.removePrefix("صحيح "), maxLines = 1) }
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { h ->
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${h.bookAr} • حديث (${h.hadithNumber})", style = MaterialTheme.typography.labelLarge, color = CalmGold)
                        Surface(
                            color = if (h.gradeAr == "صحيح") SoftEmeraldTint else MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = h.gradeAr,
                                color = if (h.gradeAr == "صحيح") DeepEmerald else CalmGold,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(h.textAr, fontFamily = AmiriFontFamily, fontSize = 21.sp, lineHeight = 35.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("الراوي: ${h.narratorAr}", style = MaterialTheme.typography.labelSmall, color = EmeraldCyan)
                    Spacer(Modifier.height(4.dp))
                    Text("الشرح المختصر: ${h.explanationAr}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        IconButton(onClick = { vm.toggleHadithFav(h) }) {
                            Icon(
                                if (h.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                "مفضلة",
                                tint = if (h.isFavorite) CalmGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            ShareHelper.shareText(context, "${h.textAr}\n[${h.bookAr} - ${h.hadithNumber} - ${h.gradeAr}]")
                        }) {
                            Icon(Icons.Default.Share, "مشاركة")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AllahNamesScreen(
    vm: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val names by vm.allahNames.collectAsStateWithLifecycle()
    var selectedName by remember { mutableStateOf<AllahNameEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = "أسماء الله الحسنى",
            subtitle = "٩٩ اسمًا مع المعنى والشرح المبسط والنطق",
            onBack = onBack
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 155.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(names, key = { it.number }) { item ->
                SectionCard(onClick = { selectedName = item }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${item.number}", style = MaterialTheme.typography.labelSmall, color = CalmGold)
                        IconButton(onClick = { vm.toggleNameFav(item) }) {
                            Icon(
                                if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                "مفضلة",
                                tint = if (item.isFavorite) CalmGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = item.nameAr,
                        fontFamily = AmiriFontFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldCyan,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = item.transliteration,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.meaningAr,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (selectedName != null) {
        val n = selectedName!!
        AlertDialog(
            onDismissRequest = { selectedName = null },
            title = {
                Text(
                    text = "${n.nameAr} (${n.transliteration})",
                    fontFamily = AmiriFontFamily,
                    fontSize = 26.sp,
                    color = EmeraldCyan
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("المعنى: ${n.meaningAr}", style = MaterialTheme.typography.titleMedium)
                    Text(n.explanationAr, style = MaterialTheme.typography.bodyLarge)
                }
            },
            confirmButton = {
                Button(onClick = {
                    ShareHelper.shareText(context, "${n.nameAr} (${n.transliteration})\n${n.meaningAr}: ${n.explanationAr}")
                }) { Text("مشاركة") }
            },
            dismissButton = {
                TextButton(onClick = { selectedName = null }) { Text("إغلاق") }
            }
        )
    }
}
