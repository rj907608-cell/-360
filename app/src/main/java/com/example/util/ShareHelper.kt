package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import com.example.R
import com.example.data.AreaWithDetails

object ShareHelper {
    fun formatAreaDetails(item: AreaWithDetails): String = buildString {
        append("الدليل — محافظة حماة\n")
        append("القرية / الحي / المنطقة: ")
        append(item.areaName)
        append('\n')
        append("المخفر / القسم / الناحية: ")
        append(item.stationName)
        append('\n')
        append("مديرية الأمن: ")
        append(item.directorateName)
    }

    fun copyToClipboard(context: Context, item: AreaWithDetails) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(
            context.getString(R.string.app_name),
            formatAreaDetails(item)
        )
        clipboard.setPrimaryClip(clip)
    }

    fun shareText(context: Context, item: AreaWithDetails) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, formatAreaDetails(item))
        }
        val chooser = Intent.createChooser(
            intent,
            context.getString(R.string.share_chooser_title)
        )
        context.startActivity(chooser)
    }
}
