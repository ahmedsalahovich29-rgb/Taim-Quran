package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File

private const val LATEST =
    "https://api.github.com/repos/ahmedsalahovich29-rgb/Taim-Quran/releases/latest"

private val client = OkHttpClient()

/** Returns the APK of a newer release, or null if this version is the latest. */
private fun downloadUpdate(context: Context): File? {
    val json = client.newCall(Request.Builder().url(LATEST).build()).execute().use {
        check(it.isSuccessful)
        JSONObject(it.body!!.string())
    }
    val version = json.getString("tag_name").removePrefix("v").toInt()
    if (version <= BuildConfig.VERSION_CODE) return null
    val url = json.getJSONArray("assets").getJSONObject(0).getString("browser_download_url")
    val dir = File(context.cacheDir, "updates").apply { mkdirs() }
    val apk = File(dir, "TaimQuran.apk")
    client.newCall(Request.Builder().url(url).build()).execute().use {
        check(it.isSuccessful)
        it.body!!.byteStream().use { input -> apk.outputStream().use { out -> input.copyTo(out) } }
    }
    return apk
}

private fun install(context: Context, apk: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", apk)
    context.startActivity(
        Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}

@Composable
fun UpdateCard(isAr: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    Column(Modifier.fillMaxWidth()) {
        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = !busy,
            onClick = {
                if (Build.VERSION.SDK_INT >= 26 && !context.packageManager.canRequestPackageInstalls()) {
                    message = if (isAr) "اسمح بالتثبيت، ثم ارجع واضغط تحديث" else "Allow installs, then tap Update again"
                    context.startActivity(
                        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                    )
                    return@Button
                }
                busy = true
                message = if (isAr) "جاري البحث عن تحديث..." else "Checking..."
                scope.launch {
                    val result = withContext(Dispatchers.IO) { runCatching { downloadUpdate(context) } }
                    busy = false
                    result.onSuccess { apk ->
                        if (apk == null) {
                            message = if (isAr) "أنت على أحدث إصدار" else "You are up to date"
                        } else {
                            message = ""
                            install(context, apk)
                        }
                    }.onFailure {
                        message = if (isAr) "تعذر التحديث، تأكد من الإنترنت وحاول مرة أخرى" else "Update failed, try again"
                    }
                }
            }
        ) {
            Text((if (isAr) "تحديث التطبيق" else "Update app") + " (${BuildConfig.VERSION_NAME})")
        }
        if (message.isNotEmpty()) Text(message, Modifier.padding(top = 4.dp))
    }
}
