package `in`.innovateria.wa_statussaver.Utils

import android.app.Activity
import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toDrawable
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentTransaction
import `in`.innovateria.wa_statussaver.Models.MEDIA_TYPE_VIDEO
import `in`.innovateria.wa_statussaver.Models.MediaModel
import `in`.innovateria.wa_statussaver.R
import `in`.innovateria.wa_statussaver.databinding.DialogGuideBinding
import `in`.innovateria.wa_statussaver.databinding.LayoutToolsBinding

fun Activity.replaceFragment(
    fragment: Fragment,
    args: Bundle? = null,
    addToBackStack: Boolean = true
) {
    val fragmentActivity = this as FragmentActivity
    val transaction = fragmentActivity.supportFragmentManager.beginTransaction()

    transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE)
    args?.let {
        fragment.arguments = it
    }
    transaction.replace(R.id.frameLayout, fragment)
    if (addToBackStack) {
        transaction.addToBackStack(null)
    }
    transaction.commit()
}

fun View.applyTopSystemBarPadding() {
    val initialTop = paddingTop
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val topInset = insets.getInsets(
            WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.displayCutout()
        ).top
        view.setPadding(view.paddingLeft, initialTop + topInset, view.paddingRight, view.paddingBottom)
        insets
    }
    ViewCompat.requestApplyInsets(this)
}

fun View.applyBottomSystemBarPadding() {
    val initialBottom = paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bottomInset = insets.getInsets(
            WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.displayCutout()
        ).bottom
        view.setPadding(view.paddingLeft, view.paddingTop, view.paddingRight, initialBottom + bottomInset)
        insets
    }
    ViewCompat.requestApplyInsets(this)
}

fun View.applyBottomSystemBarMargin() {
    val lp = layoutParams as? ViewGroup.MarginLayoutParams ?: return
    val initialBottomMargin = lp.bottomMargin
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bottomInset = insets.getInsets(
            WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.displayCutout()
        ).bottom
        val updatedLp = view.layoutParams as ViewGroup.MarginLayoutParams
        updatedLp.bottomMargin = initialBottomMargin + bottomInset
        view.layoutParams = updatedLp
        insets
    }
    ViewCompat.requestApplyInsets(this)
}

fun showHowToUseDialog(context: Context) {
    val dialog = Dialog(context)
    val dialogBinding = DialogGuideBinding.inflate(LayoutInflater.from(context))
    dialogBinding.okayBtn.setOnClickListener {
        dialog.dismiss()
    }
    dialog.setContentView(dialogBinding.root)
    dialog.window?.apply {
        setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )
    }
    dialog.show()
}

fun LayoutToolsBinding.bindMediaModel(
    context: Context,
    mediaModel: MediaModel,
    onSavedStateChanged: (() -> Unit)? = null
) {
    updateDownloadButton(context, mediaModel.isDownloaded)

    download.setOnClickListener {
        val isDownloaded = context.saveStatus(mediaModel)
        if (isDownloaded) {
            Toast.makeText(context, "Saved to Documents", Toast.LENGTH_SHORT).show()
            mediaModel.isDownloaded = true
            updateDownloadButton(context, true)
            onSavedStateChanged?.invoke()
        } else {
            Toast.makeText(context, "Unable to Save", Toast.LENGTH_SHORT).show()
        }
    }

    share.setOnClickListener {
        context.shareStatusMedia(mediaModel)
    }

    repost.setOnClickListener {
        context.repostStatusMedia(mediaModel)
    }
}

private fun LayoutToolsBinding.updateDownloadButton(context: Context, isDownloaded: Boolean) {
    if (isDownloaded) {
        statusDownload.setImageResource(R.drawable.ic_downloaded)
        statusDownloadText.setText(R.string.saved)
        val savedTint = ContextCompat.getColor(context, R.color.colorPrimaryHighlight)
        statusDownload.setColorFilter(savedTint)
        statusDownloadText.setTextColor(savedTint)
    } else {
        statusDownload.setImageResource(R.drawable.ic_download)
        statusDownloadText.setText(R.string.save)
        val whiteTint = ContextCompat.getColor(context, R.color.white)
        statusDownload.setColorFilter(whiteTint)
        statusDownloadText.setTextColor(whiteTint)
    }
}

fun Context.shareStatusMedia(mediaModel: MediaModel) {
    val mimeType = if (mediaModel.type == MEDIA_TYPE_VIDEO) "video/*" else "image/*"
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, mediaModel.pathUri.toUri())
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share)))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, "No app available to share", Toast.LENGTH_SHORT).show()
    }
}

fun Context.repostStatusMedia(mediaModel: MediaModel) {
    val mimeType = if (mediaModel.type == MEDIA_TYPE_VIDEO) "video/*" else "image/*"
    val packages = listOf(Constants.TYPE_WHATSAPP_MAIN, Constants.TYPE_WHATSAPP_BUSINESS)
    for (pkg in packages) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, mediaModel.pathUri.toUri())
            setPackage(pkg)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            startActivity(intent)
            return
        } catch (_: ActivityNotFoundException) {
            // Try next WhatsApp package or fallback
        }
    }
    Toast.makeText(this, "WhatsApp not found, opening share sheet", Toast.LENGTH_SHORT).show()
    shareStatusMedia(mediaModel)
}

@Suppress("UNCHECKED_CAST", "DEPRECATION")
fun Intent.getMediaListExtra(key: String): ArrayList<MediaModel> {
    val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        getSerializableExtra(key, ArrayList::class.java)
    } else {
        getSerializableExtra(key)
    }
    return (result as? ArrayList<MediaModel>) ?: arrayListOf()
}
