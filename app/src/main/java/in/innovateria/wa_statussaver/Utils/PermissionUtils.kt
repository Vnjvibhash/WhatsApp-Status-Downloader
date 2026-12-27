package `in`.innovateria.wa_statussaver.Utils

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract

fun createFolderPermissionIntent(initialUri: Uri): Intent {
    return Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            putExtra(DocumentsContract.EXTRA_INITIAL_URI, initialUri)
        }
        putExtra("android.content.extra.SHOW_ADVANCED", true)
    }
}
