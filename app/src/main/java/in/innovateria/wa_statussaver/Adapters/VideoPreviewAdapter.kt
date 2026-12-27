package `in`.innovateria.wa_statussaver.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.recyclerview.widget.RecyclerView
import `in`.innovateria.wa_statussaver.Models.MediaModel
import `in`.innovateria.wa_statussaver.databinding.ItemVideoPreviewBinding

class VideoPreviewAdapter(val list: ArrayList<MediaModel>, val context: Context) :
    RecyclerView.Adapter<VideoPreviewAdapter.ViewHolder>() {

    private val activeHolders = mutableSetOf<ViewHolder>()

    inner class ViewHolder(val binding: ItemVideoPreviewBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private var player: ExoPlayer? = null

        fun bind(mediaModel: MediaModel) {
            releasePlayer()
            val newPlayer = ExoPlayer.Builder(context).build().also { exo ->
                exo.setMediaItem(MediaItem.fromUri(mediaModel.pathUri))
                exo.prepare()
            }
            player = newPlayer
            binding.playerView.player = newPlayer
        }

        fun play() {
            player?.playWhenReady = true
        }

        fun pausePlayer() {
            player?.pause()
        }

        fun releasePlayer() {
            binding.playerView.player = null
            player?.release()
            player = null
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val holder = ViewHolder(
            ItemVideoPreviewBinding.inflate(LayoutInflater.from(context), parent, false)
        )
        activeHolders.add(holder)
        return holder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun onViewRecycled(holder: ViewHolder) {
        super.onViewRecycled(holder)
        holder.releasePlayer()
    }

    fun pauseAllPlayers() {
        for (holder in activeHolders) {
            holder.pausePlayer()
        }
    }

    fun releaseAllPlayers() {
        for (holder in activeHolders) {
            holder.releasePlayer()
        }
        activeHolders.clear()
    }

    override fun getItemCount() = list.size
}
