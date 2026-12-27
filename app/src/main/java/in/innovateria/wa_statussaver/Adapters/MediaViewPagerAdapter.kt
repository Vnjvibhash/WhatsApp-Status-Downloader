package `in`.innovateria.wa_statussaver.Adapters

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import `in`.innovateria.wa_statussaver.Fragments.MediaFragment
import `in`.innovateria.wa_statussaver.Utils.Constants

class MediaViewPagerAdapter(
    fragment: Fragment,
    private val imagesType: String = Constants.MEDIA_TYPE_WHATSAPP_IMAGES,
    private val videosType: String = Constants.MEDIA_TYPE_WHATSAPP_VIDEOS
) : FragmentStateAdapter(fragment) {

    override fun getItemCount() = 2

    override fun createFragment(position: Int): Fragment {
        val type = if (position == 0) imagesType else videosType
        return MediaFragment().apply {
            arguments = Bundle().apply {
                putString(Constants.MEDIA_TYPE_KEY, type)
            }
        }
    }
}
