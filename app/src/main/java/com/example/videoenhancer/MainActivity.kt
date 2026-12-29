package com.example.videoenhancer

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme { EnhancerScreen() }
        }
    }
}

@Composable
fun EnhancerScreen(vm: EnhancerViewModel = viewModel()) {
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? -> uri?.let(vm::pickVideo) }

    val s = vm.settings

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Button(onClick = { picker.launch("video/*") }, enabled = !vm.busy) {
            Text("اختر فيديو")
        }
        vm.videoName?.let { Text("الملف: $it") }

        vm.previewFile?.let { VideoPreview(it) }

        Spacer(Modifier.height(12.dp))
        Text("الصورة", style = MaterialTheme.typography.titleMedium)
        SliderRow("السطوع", s.brightness, -1f..1f) { v ->
            vm.updateSettings { it.copy(brightness = v) }
        }
        SliderRow("التباين", s.contrast, 0f..2f) { v ->
            vm.updateSettings { it.copy(contrast = v) }
        }
        SliderRow("التشبع", s.saturation, 0f..3f) { v ->
            vm.updateSettings { it.copy(saturation = v) }
        }
        SliderRow("الحدة", s.sharpen, 0f..1.5f) { v ->
            vm.updateSettings { it.copy(sharpen = v) }
        }
        SliderRow("إزالة تشويش الصورة", s.denoiseVideo, 0f..4f) { v ->
            vm.updateSettings { it.copy(denoiseVideo = v) }
        }

        Spacer(Modifier.height(12.dp))
        Text("الصوت", style = MaterialTheme.typography.titleMedium)
        CheckRow("إزالة ضوضاء الصوت", s.denoiseAudio) { v ->
            vm.updateSettings { it.copy(denoiseAudio = v) }
        }
        CheckRow("توحيد مستوى الصوت", s.normalizeAudio) { v ->
            vm.updateSettings { it.copy(normalizeAudio = v) }
        }
        SliderRow("الجهير (dB)", s.bassGain, -10f..10f) { v ->
            vm.updateSettings { it.copy(bassGain = v) }
        }
        SliderRow("الحاد (dB)", s.trebleGain, -10f..10f) { v ->
            vm.updateSettings { it.copy(trebleGain = v) }
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { vm.process(preview = true) },
                enabled = vm.videoName != null && !vm.busy
            ) { Text("معاينة سريعة") }
            Button(
                onClick = { vm.process(preview = false) },
                enabled = vm.videoName != null && !vm.busy
            ) { Text("تصدير") }
        }

        if (vm.busy) {
            Spacer(Modifier.height(12.dp))
            CircularProgressIndicator()
        }
        if (vm.status.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(vm.status)
        }
    }
}

@Composable
fun SliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Text("$label: ${"%.2f".format(value)}")
    Slider(value = value, onValueChange = onChange, valueRange = range)
}

@Composable
fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onChange)
        Text(label)
    }
}

@Composable
fun VideoPreview(file: File) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val player = remember(file) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(android.net.Uri.fromFile(file)))
            prepare()
        }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    AndroidView(
        factory = { PlayerView(it).apply { this.player = player } },
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
    )
}
