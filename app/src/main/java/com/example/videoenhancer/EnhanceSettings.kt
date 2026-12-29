package com.example.videoenhancer

data class EnhanceSettings(
    val brightness: Float = 0f,      // -1 .. 1
    val contrast: Float = 1f,        // 0 .. 2
    val saturation: Float = 1f,      // 0 .. 3
    val sharpen: Float = 0f,         // 0 .. 1.5
    val denoiseVideo: Float = 0f,    // 0 .. 4
    val denoiseAudio: Boolean = false,
    val normalizeAudio: Boolean = false,
    val bassGain: Float = 0f,        // dB, -10 .. 10
    val trebleGain: Float = 0f       // dB, -10 .. 10
) {
    fun videoFilter(): String {
        val parts = mutableListOf(
            "eq=brightness=$brightness:contrast=$contrast:saturation=$saturation"
        )
        if (sharpen > 0f) parts += "unsharp=5:5:$sharpen:5:5:0"
        if (denoiseVideo > 0f) parts += "hqdn3d=$denoiseVideo"
        return parts.joinToString(",")
    }

    fun audioFilter(): String? {
        val parts = mutableListOf<String>()
        if (denoiseAudio) parts += "afftdn=nf=-25"
        if (bassGain != 0f) parts += "bass=g=$bassGain"
        if (trebleGain != 0f) parts += "treble=g=$trebleGain"
        if (normalizeAudio) parts += "loudnorm=I=-16:TP=-1.5:LRA=11"
        return if (parts.isEmpty()) null else parts.joinToString(",")
    }
}
