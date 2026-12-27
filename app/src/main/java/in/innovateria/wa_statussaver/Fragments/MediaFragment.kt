package `in`.innovateria.wa_statussaver.Fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import `in`.innovateria.wa_statussaver.Adapters.MediaAdapter
import `in`.innovateria.wa_statussaver.Data.StatusRepo
import `in`.innovateria.wa_statussaver.Models.MediaModel
import `in`.innovateria.wa_statussaver.Models.StatusViewModel
import `in`.innovateria.wa_statussaver.Models.StatusViewModelFactory
import `in`.innovateria.wa_statussaver.Utils.Constants
import `in`.innovateria.wa_statussaver.Utils.applyBottomSystemBarPadding
import `in`.innovateria.wa_statussaver.databinding.FragmentMediaBinding

class MediaFragment : Fragment() {
    private var _binding: FragmentMediaBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: StatusViewModel
    private lateinit var adapter: MediaAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMediaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repo = StatusRepo(requireActivity())
        viewModel = ViewModelProvider(
            requireActivity(),
            StatusViewModelFactory(repo)
        )[StatusViewModel::class.java]

        adapter = MediaAdapter(arrayListOf(), requireActivity())
        binding.mediaRecyclerView.apply {
            applyBottomSystemBarPadding()
            adapter = this@MediaFragment.adapter
        }

        val mediaType = arguments?.getString(Constants.MEDIA_TYPE_KEY, "") ?: ""
        val targetLiveData = when (mediaType) {
            Constants.MEDIA_TYPE_WHATSAPP_IMAGES -> viewModel.whatsAppImagesLiveData
            Constants.MEDIA_TYPE_WHATSAPP_VIDEOS -> viewModel.whatsAppVideosLiveData
            Constants.MEDIA_TYPE_WHATSAPP_BUSINESS_IMAGES -> viewModel.whatsAppBusinessImagesLiveData
            Constants.MEDIA_TYPE_WHATSAPP_BUSINESS_VIDEOS -> viewModel.whatsAppBusinessVideosLiveData
            else -> null
        }

        targetLiveData?.observe(viewLifecycleOwner) { unFilteredList ->
            val uniqueList = ArrayList(unFilteredList.distinctBy { it.fileName })
            adapter.updateList(uniqueList)
            binding.tempMediaLayout.visibility = if (uniqueList.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
