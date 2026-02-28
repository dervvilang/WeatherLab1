package com.example.weatherlab1

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri

sealed class OpenBrowserResult {
    data object Opened : OpenBrowserResult()
    data class CopiedToClipboard(val url: String) : OpenBrowserResult()
    data class Failed(val message: String) : OpenBrowserResult()
}

fun openInBrowser(context: Context, url: String): OpenBrowserResult {
    val uri = runCatching { Uri.parse(url) }.getOrNull()
        ?: return OpenBrowserResult.Failed("Некорректная ссылка")

    val scheme = uri.scheme?.lowercase()
    if (scheme != "http" && scheme != "https") {
        return OpenBrowserResult.Failed("Некорректная ссылка (нужен формат http/https)")
    }

    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        addCategory(Intent.CATEGORY_BROWSABLE)
    }

    if (context !is Activity) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    val chooser = Intent.createChooser(intent, "Открыть в браузере")

    val maybeHasHandler = intent.resolveActivity(context.packageManager) != null

    return try {
        context.startActivity(chooser)
        OpenBrowserResult.Opened
    } catch (e: ActivityNotFoundException) {
        copyToClipboard(context, url)
        OpenBrowserResult.CopiedToClipboard(url)
    } catch (e: SecurityException) {
        copyToClipboard(context, url)
        val msg = if (!maybeHasHandler) {
            "Невозможно открыть ссылку (возможно visibility-ограничение). Ссылка скопирована."
        } else {
            "Система не разрешила открыть ссылку. Ссылка скопирована."
        }
        OpenBrowserResult.Failed(msg)
    } catch (e: Exception) {
        copyToClipboard(context, url)
        OpenBrowserResult.Failed("Не удалось открыть ссылку (${e.javaClass.simpleName}). Ссылка скопирована.")
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Weather link", text))
}