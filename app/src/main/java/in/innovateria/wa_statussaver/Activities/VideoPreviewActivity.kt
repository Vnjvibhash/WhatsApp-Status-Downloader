package `in`.innovateria.wa_statussaver.Activities

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import `in`.innovateria.wa_statussaver.Adapters.VideoPreviewAdapter
import `in`.innovateria.wa_statussaver.Models.MediaModel
import `in`.innovateria.wa_statussaver.Utils.Constants
import `in`.innovateria.wa_statussaver.Utils.applyBottomSystemBarPadding
import `in`.innovateria.wa_statussaver.Utils.applyTopSystemBarPadding
import `in`.innovateria.wa_statussaver.Utils.bindMediaModel
import `in`.innovateria.wa_statussaver.Utils.getMediaListExtra
import `in`.innovateria.wa_statussaver.databinding.ActivityVideoPreviewBinding

class VideoPreviewActivity : AppCompatActivity() {
    private val binding by lazy {
        ActivityVideoPreviewBinding.inflate(layoutInflater)
    }
    private lateinit var adapter: VideoPreviewAdapter
    private var mediaList: ArrayList<MediaModel> = arrayListOf()
    private val snapHelper = PagerSnapHelper()
    private var currentPosition = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        binding.apply {
            toolBar.applyTopSystemBarPadding()
            toolsHolder.applyBottomSystemBarPadding()

            mediaList = intent.getMediaListExtra(Constants.MEDIA_LIST_KEY)
            val scrollTo = intent.getIntExtra(Constants.MEDIA_SCROLL_KEY, 0)
                .coerceIn(0, (mediaList.size - 1).coerceAtLeast(0))

            adapter = VideoPreviewAdapter(mediaList, this@VideoPreviewActivity)
            videoRecyclerView.adapter = adapter
            snapHelper.attachToRecyclerView(videoRecyclerView)
            videoRecyclerView.scrollToPosition(scrollTo)

            updateActiveVideo(scrollTo)
            videoRecyclerView.post {
                val holder = videoRecyclerView.findViewHolderForAdapterPosition(scrollTo)
                    as? VideoPreviewAdapter.ViewHolder
                holder?.play()
            }

            toolBar.setNavigationOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }

            videoRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)
                    when (newState) {
                        RecyclerView.SCROLL_STATE_DRAGGING -> adapter.pauseAllPlayers()
                        RecyclerView.SCROLL_STATE_IDLE -> {
                            val layoutManager = recyclerView.layoutManager as? LinearLayoutManager ?: return
                            val snappedView = snapHelper.findSnapView(layoutManager) ?: return
                            val snappedPos = layoutManager.getPosition(snappedView)
                            if (snappedPos != RecyclerView.NO_POSITION) {
                                adapter.pauseAllPlayers()
                                updateActiveVideo(snappedPos)
                                (recyclerView.findViewHolderForAdapterPosition(snappedPos)
                                    as? VideoPreviewAdapter.ViewHolder)?.play()
                            }
                        }
                    }
                }
            })
        }
    }

    private fun updateActiveVideo(position: Int) {
        currentPosition = position
        val model = mediaList.getOrNull(position) ?: return
        binding.toolBar.subtitle = "${position + 1} / ${mediaList.size}"
        binding.tools.bindMediaModel(this, model)
    }

    override fun onPause() {
        super.onPause()
        if (::adapter.isInitialized) {
            adapter.pauseAllPlayers()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::adapter.isInitialized) {
            adapter.releaseAllPlayers()
        }
    }
}
