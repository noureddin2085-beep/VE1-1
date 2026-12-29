package com.example.videoenhancer

import android.app.Application
import android.net.Uri
import android.os.Environment
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class EnhancerViewModel(app: Application) : AndroidViewModel(app) {

    var settings by mutableStateOf(EnhanceSettings())
        private set
    var status by mutableStateOf("")
        private set
    var busy by mutableStateOf(false)
        private set
    var videoName by mutableStateOf<String?>(null)
        private set
    var previewFile by mutableStateOf<File?>(null)
        private set

    private var inputFile: File? = null

    fun updateSettings(transform: (EnhanceSettings) -> EnhanceSettings) {
        settings = transform(settings)
    }

    fun pickVideo(uri: Uri) {
        viewModelScope.launch {
            busy = true
            status = "جارٍ تحضير الملف..."
            inputFile = withContext(Dispatchers.IO) { copyToCache(uri) }
            videoName = uri.lastPathSegment
            previewFile = null
            status = ""
            busy = false
        }
    }

    fun process(preview: Boolean) {
        val input = inputFile ?: return
        viewModelScope.launch {
            busy = true
            val dir = getApplication<Application>()
                .getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: return@launch
            val out = if (preview) File(dir, "preview.mp4")
            else File(dir, "enhanced_${System.currentTimeMillis()}.mp4")

            status = if (preview) "جارٍ إنشاء معاينة (5 ثوانٍ)..." else "جارٍ التصدير..."
            val cmd = ExportEngine.buildCommand(
                input.absolutePath, out.absolutePath, settings,
                if (preview) 5 else null
            )
            val ok = withContext(Dispatchers.IO) { ExportEngine.run(cmd) }

            busy = false
            status = if (ok) "تم الحفظ: ${out.absolutePath}" else "فشلت العملية"
            if (ok && preview) previewFile = out
        }
    }

    private fun copyToCache(uri: Uri): File {
        val app = getApplication<Application>()
        val target = File(app.cacheDir, "input.mp4")
        app.contentResolver.openInputStream(uri)!!.use { input ->
            target.outputStream().use { input.copyTo(it) }
        }
        return target
    }
}
