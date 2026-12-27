package `in`.innovateria.wa_statussaver.Activities

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import `in`.innovateria.wa_statussaver.Adapters.ImagePreviewAdapter
import `in`.innovateria.wa_statussaver.Models.MediaModel
import `in`.innovateria.wa_statussaver.Utils.Constants
import `in`.innovateria.wa_statussaver.Utils.applyBottomSystemBarPadding
import `in`.innovateria.wa_statussaver.Utils.applyTopSystemBarPadding
import `in`.innovateria.wa_statussaver.Utils.bindMediaModel
import `in`.innovateria.wa_statussaver.Utils.getMediaListExtra
import `in`.innovateria.wa_statussaver.databinding.ActivityImagePreviewBinding

class ImagePreviewActivity : AppCompatActivity() {
    private val binding by lazy {
        ActivityImagePreviewBinding.inflate(layoutInflater)
    }
    private lateinit var adapter: ImagePreviewAdapter
    private var mediaList: ArrayList<MediaModel> = arrayListOf()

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

            adapter = ImagePreviewAdapter(mediaList, this@ImagePreviewActivity)
            imagesViewPager.adapter = adapter
            imagesViewPager.setCurrentItem(scrollTo, false)

            updateActiveImage(scrollTo)

            imagesViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    updateActiveImage(position)
                }
            })

            toolBar.setNavigationOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }
        }
    }

    private fun updateActiveImage(position: Int) {
        val model = mediaList.getOrNull(position) ?: return
        binding.toolBar.subtitle = "${position + 1} / ${mediaList.size}"
        binding.tools.bindMediaModel(this, model)
    }
}
