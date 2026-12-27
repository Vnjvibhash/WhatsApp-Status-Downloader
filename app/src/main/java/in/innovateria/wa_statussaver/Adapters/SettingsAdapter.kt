package `in`.innovateria.wa_statussaver.Adapters

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import `in`.innovateria.wa_statussaver.Models.SettingsModel
import `in`.innovateria.wa_statussaver.R
import `in`.innovateria.wa_statussaver.Utils.showHowToUseDialog
import `in`.innovateria.wa_statussaver.databinding.ItemSettingsBinding

class SettingsAdapter(var list: ArrayList<SettingsModel>, var context: Context) :
    RecyclerView.Adapter<SettingsAdapter.ViewHolder>() {

    inner class ViewHolder(var binding: ItemSettingsBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(model: SettingsModel, isLast: Boolean) {
            binding.apply {
                settingsTitle.text = model.title
                settingsDesc.text = model.desc
                settingsIcon.setImageResource(model.iconRes)
                settingsDivider.visibility = if (isLast) View.GONE else View.VISIBLE

                root.setOnClickListener {
                    when (model.id) {
                        ACTION_HOW_TO_USE -> showHowToUseDialog(context)

                        ACTION_SAVE_FOLDER -> {
                            Toast.makeText(
                                context,
                                "Saved to ${model.desc}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        ACTION_DISCLAIMER -> {
                            MaterialAlertDialogBuilder(context)
                                .setTitle("Disclaimer")
                                .setMessage(
                                    "This app is intended for personal use only. WhatsApp is a trademark of WhatsApp Inc., and this app is not affiliated with, endorsed, or sponsored by WhatsApp Inc.\n\n" +
                                        "Please respect the privacy and intellectual property rights of others. Do not download, share, or distribute any content without permission from the owner. The creator of this app is not responsible for any misuse or legal issues that may arise from the use of this app.\n\n" +
                                        "By using this app, you agree to comply with all relevant laws and regulations regarding the downloading and sharing of content."
                                )
                                .setPositiveButton("Okay", null)
                                .show()
                        }

                        ACTION_PRIVACY -> openExternalUrl("https://vivekajee.in")

                        ACTION_SHARE -> {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name))
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Download WhatsApp statuses easily with ${context.getString(R.string.app_name)}: https://play.google.com/store/apps/details?id=${context.packageName}"
                                )
                            }
                            try {
                                context.startActivity(Intent.createChooser(shareIntent, "Share App"))
                            } catch (_: ActivityNotFoundException) {
                                Toast.makeText(context, "No app available to share", Toast.LENGTH_SHORT).show()
                            }
                        }

                        ACTION_RATE -> {
                            openExternalUrl("https://play.google.com/store/apps/details?id=${context.packageName}")
                        }
                    }
                }
            }
        }

        private fun openExternalUrl(url: String) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, "No browser app found", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(ItemSettingsBinding.inflate(LayoutInflater.from(context), parent, false))
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(model = list[position], isLast = position == list.lastIndex)
    }

    companion object {
        const val ACTION_HOW_TO_USE = 0
        const val ACTION_SAVE_FOLDER = 1
        const val ACTION_DISCLAIMER = 2
        const val ACTION_PRIVACY = 3
        const val ACTION_SHARE = 4
        const val ACTION_RATE = 5
        const val ACTION_VERSION = 6
    }
}
