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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionCard
import com.example.ui.components.ShareHelper
import com.example.ui.theme.CalmGold
import com.example.ui.theme.EmeraldCyan
import com.example.ui.viewmodel.MainViewModel

@Composable
fun MosquesScreen(
    vm: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val mosques by vm.mosques.collectAsStateWithLifecycle()
    val loading by vm.mosquesLoading.collectAsStateWithLifecycle()
    val error by vm.mosquesError.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }

    LaunchedEffect(prefs.latitude, prefs.longitude) {
        vm.loadNearbyMosques()
    }

    val filtered = remember(mosques, query) {
        if (query.isBlank()) mosques else mosques.filter { it.name.contains(query, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopBar(
            title = "المساجد القريبة",
            subtitle = "بيانات حقيقية من OpenStreetMap حول ${prefs.selectedCityNameAr}",
            onBack = onBack,
            actions = {
                IconButton(onClick = { vm.loadNearbyMosques() }) {
                    Icon(Icons.Default.Refresh, "تحديث")
                }
            }
        )

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث عن مسجد...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        ShareHelper.openMapsToCoordinates(context, prefs.latitude, prefs.longitude, "مسجد")
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Icon(Icons.Default.Map, null)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "لا يعرض التطبيق أي مساجد غير مؤكدة؛ تُجلب النتائج مباشرة من خريطة OpenStreetMap.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        when {
            loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = EmeraldCyan)
                        Spacer(Modifier.height(8.dp))
                        Text("جاري البحث عن المساجد القريبة ضمن ٥ كم...")
                    }
                }
            }
            error != null && filtered.isEmpty() -> {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Mosque, null, modifier = Modifier.size(48.dp), tint = CalmGold)
                        Text(error!!)
                        Button(onClick = {
                            ShareHelper.openMapsToCoordinates(context, prefs.latitude, prefs.longitude, "mosque")
                        }) {
                            Icon(Icons.Default.OpenInNew, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("فتح خرائط Google")
                        }
                    }
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { m ->
                        SectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Mosque, null, tint = EmeraldCyan, modifier = Modifier.size(32.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(m.address, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = "المسافة التقريبية: ${String.format(java.util.Locale.US, "%.2f", m.distanceKm)} كم",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CalmGold
                                    )
                                }
                                IconButton(onClick = { ShareHelper.openMapsToCoordinates(context, m.lat, m.lon, m.name) }) {
                                    Icon(Icons.Default.Directions, "الاتجاهات", tint = EmeraldCyan)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
