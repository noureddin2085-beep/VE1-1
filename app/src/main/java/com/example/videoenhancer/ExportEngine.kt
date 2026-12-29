package com.example.videoenhancer

import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.ReturnCode

object ExportEngine {

    fun buildCommand(
        input: String,
        output: String,
        settings: EnhanceSettings,
        previewSeconds: Int?
    ): String {
        val sb = StringBuilder("-y -i \"$input\"")
        previewSeconds?.let { sb.append(" -t $it") }
        sb.append(" -vf \"${settings.videoFilter()}\"")
        settings.audioFilter()?.let { sb.append(" -af \"$it\"") }
        sb.append(" -c:v libx264 -preset veryfast -crf 20")
        sb.append(" -c:a aac -b:a 192k -movflags +faststart")
        sb.append(" \"$output\"")
        return sb.toString()
    }

    fun run(command: String): Boolean {
        val session = FFmpegKit.execute(command)
        return ReturnCode.isSuccess(session.returnCode)
    }
}
