package com.footrel.app.ui.components

import android.content.Context
import android.content.Intent

/** Opens the system share sheet with plain text. */
fun Context.shareText(text: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    startActivity(Intent.createChooser(send, null))
}
