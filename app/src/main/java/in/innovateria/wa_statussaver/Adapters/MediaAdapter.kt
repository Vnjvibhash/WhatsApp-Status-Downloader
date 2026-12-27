package `in`.innovateria.wa_statussaver.Adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.net.toUri
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import `in`.innovateria.wa_statussaver.Activities.ImagePreviewActivity
import `in`.innovateria.wa_statussaver.Activities.VideoPreviewActivity
import `in`.innovateria.wa_statussaver.Models.MEDIA_TYPE_IMAGE
import `in`.innovateria.wa_statussaver.Models.MEDIA_TYPE_VIDEO
import `in`.innovateria.wa_statussaver.Models.MediaModel
import `in`.innovateria.wa_statussaver.R
import `in`.innovateria.wa_statussaver.Utils.Constants
import `in`.innovateria.wa_statussaver.Utils.saveStatus
import `in`.innovateria.wa_statussaver.databinding.ItemMediaBinding

class MediaAdapter(val list: ArrayList<MediaModel>, val context: Context) :
    RecyclerView.Adapter<MediaAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemMediaBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(mediaModel: MediaModel) {
            binding.apply {
                Glide.with(context)
                    .load(mediaModel.pathUri.toUri())
                    .into(statusImage)

                statusPlay.visibility =
                    if (mediaModel.type == MEDIA_TYPE_VIDEO) View.VISIBLE else View.GONE

                updateDownloadIndicator(mediaModel.isDownloaded)

                cardStatus.setOnClickListener {
                    val pos = bindingAdapterPosition
                    if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
                    val targetActivity = if (mediaModel.type == MEDIA_TYPE_IMAGE) {
                        ImagePreviewActivity::class.java
                    } else {
                        VideoPreviewActivity::class.java
                    }
                    Intent(context, targetActivity).apply {
                        putExtra(Constants.MEDIA_LIST_KEY, list)
                        putExtra(Constants.MEDIA_SCROLL_KEY, pos)
                        context.startActivity(this)
                    }
                }

                statusDownload.setOnClickListener {
                    val isDownloaded = context.saveStatus(mediaModel)
                    if (isDownloaded) {
                        Toast.makeText(context, "Saved to Documents", Toast.LENGTH_SHORT).show()
                        mediaModel.isDownloaded = true
                        updateDownloadIndicator(true)
                    } else {
                        Toast.makeText(context, "Unable to Save", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        private fun ItemMediaBinding.updateDownloadIndicator(isDownloaded: Boolean) {
            if (isDownloaded) {
                statusDownload.setImageResource(R.drawable.ic_downloaded)
                statusDownload.setBackgroundResource(R.drawable.round_saved_badge)
                statusDownload.contentDescription = context.getString(R.string.saved)
            } else {
                statusDownload.setImageResource(R.drawable.ic_download)
                statusDownload.setBackgroundResource(R.drawable.round_gradient)
                statusDownload.contentDescription = context.getString(R.string.save)
            }
        }
    }

    fun updateList(newList: List<MediaModel>) {
        val diffCallback = object : DiffUtil.Callback() {
            override fun getOldListSize() = list.size
            override fun getNewListSize() = newList.size
            override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                return list[oldItemPosition].fileName == newList[newItemPosition].fileName &&
                    list[oldItemPosition].pathUri == newList[newItemPosition].pathUri
            }

            override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                return list[oldItemPosition] == newList[newItemPosition]
            }
        }
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        list.clear()
        list.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(ItemMediaBinding.inflate(LayoutInflater.from(context), parent, false))
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }
}
