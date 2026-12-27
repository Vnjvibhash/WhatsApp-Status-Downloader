package `in`.innovateria.wa_statussaver.Fragments

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.tabs.TabLayoutMediator
import `in`.innovateria.wa_statussaver.Adapters.MediaViewPagerAdapter
import `in`.innovateria.wa_statussaver.Data.StatusRepo
import `in`.innovateria.wa_statussaver.Models.StatusViewModel
import `in`.innovateria.wa_statussaver.Models.StatusViewModelFactory
import `in`.innovateria.wa_statussaver.R
import `in`.innovateria.wa_statussaver.Utils.Constants
import `in`.innovateria.wa_statussaver.Utils.SharedPrefKeys
import `in`.innovateria.wa_statussaver.Utils.SharedPrefUtils
import `in`.innovateria.wa_statussaver.Utils.applyTopSystemBarPadding
import `in`.innovateria.wa_statussaver.Utils.createFolderPermissionIntent
import `in`.innovateria.wa_statussaver.Utils.showHowToUseDialog
import `in`.innovateria.wa_statussaver.databinding.FragmentStatusBinding

class StatusFragment : Fragment() {
    private var _binding: FragmentStatusBinding? = null
    private val binding get() = _binding!!

    private var type: String = Constants.TYPE_WHATSAPP_MAIN
    private val refreshHandler = Handler(Looper.getMainLooper())
    private var tabMediator: TabLayoutMediator? = null

    private val viewPagerTitles by lazy {
        arrayListOf(getString(R.string.images), getString(R.string.videos))
    }

    private lateinit var viewModel: StatusViewModel

    private val folderPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == AppCompatActivity.RESULT_OK) {
                val treeUri = result.data?.data ?: return@registerForActivityResult
                requireActivity().contentResolver.takePersistableUriPermission(
                    treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                if (type == Constants.TYPE_WHATSAPP_MAIN) {
                    SharedPrefUtils.putPrefString(
                        SharedPrefKeys.PREF_KEY_WP_TREE_URI,
                        treeUri.toString()
                    )
                    SharedPrefUtils.putPrefBoolean(
                        SharedPrefKeys.PREF_KEY_WP_PERMISSION_GRANTED,
                        true
                    )
                    loadWhatsAppStatuses()
                } else {
                    SharedPrefUtils.putPrefString(
                        SharedPrefKeys.PREF_KEY_WP_BUSINESS_TREE_URI,
                        treeUri.toString()
                    )
                    SharedPrefUtils.putPrefBoolean(
                        SharedPrefKeys.PREF_KEY_WP_BUSINESS_PERMISSION_GRANTED,
                        true
                    )
                    loadWhatsAppBusinessStatuses()
                }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatusBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repo = StatusRepo(requireActivity())
        viewModel = ViewModelProvider(
            requireActivity(),
            StatusViewModelFactory(repo)
        )[StatusViewModel::class.java]

        type = arguments?.getString(Constants.FRAGMENT_TYPE_KEY, Constants.TYPE_WHATSAPP_MAIN)
            ?: Constants.TYPE_WHATSAPP_MAIN

        binding.apply {
            headerContainer.applyTopSystemBarPadding()
            swipeRefreshLayout.setColorSchemeResources(R.color.colorPrimary, R.color.colorPrimaryLight)
            swipeRefreshLayout.setOnRefreshListener { refreshStatuses() }

            btnHelp.setOnClickListener {
                showHowToUseDialog(requireContext())
            }
            btnRefresh.setOnClickListener {
                if (hasFolderPermission()) {
                    swipeRefreshLayout.isRefreshing = true
                    refreshStatuses()
                } else {
                    Toast.makeText(requireContext(), "Grant folder access first", Toast.LENGTH_SHORT).show()
                }
            }

            if (type == Constants.TYPE_WHATSAPP_BUSINESS) {
                tvHeaderTitle.setText(R.string.whatsapp_w4b)
                permissionLayout.textView.setText(R.string.permission_desc_w4b)
                setupViewPager(
                    imagesType = Constants.MEDIA_TYPE_WHATSAPP_BUSINESS_IMAGES,
                    videosType = Constants.MEDIA_TYPE_WHATSAPP_BUSINESS_VIDEOS
                )
                permissionLayout.btnPermission.setOnClickListener {
                    folderPermissionLauncher.launch(
                        createFolderPermissionIntent(Constants.getWhatsappBusinessUri())
                    )
                }
                if (hasFolderPermission()) {
                    loadWhatsAppBusinessStatuses()
                } else {
                    showPermissionRequiredState()
                }
            } else {
                tvHeaderTitle.setText(R.string.whatsapp)
                permissionLayout.textView.setText(R.string.permission_desc_wp)
                setupViewPager(
                    imagesType = Constants.MEDIA_TYPE_WHATSAPP_IMAGES,
                    videosType = Constants.MEDIA_TYPE_WHATSAPP_VIDEOS
                )
                permissionLayout.btnPermission.setOnClickListener {
                    folderPermissionLauncher.launch(
                        createFolderPermissionIntent(Constants.getWhatsappUri())
                    )
                }
                if (hasFolderPermission()) {
                    loadWhatsAppStatuses()
                } else {
                    showPermissionRequiredState()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::viewModel.isInitialized && hasFolderPermission()) {
            viewModel.refreshSavedStates(requireContext())
        }
    }

    private fun setupViewPager(imagesType: String, videosType: String) {
        val viewPagerAdapter = MediaViewPagerAdapter(
            fragment = this,
            imagesType = imagesType,
            videosType = videosType
        )
        binding.statusViewPager.adapter = viewPagerAdapter
        tabMediator?.detach()
        tabMediator = TabLayoutMediator(binding.tabLayout, binding.statusViewPager) { tab, pos ->
            tab.text = viewPagerTitles[pos]
        }.also { it.attach() }
    }

    private fun hasFolderPermission(): Boolean {
        return if (type == Constants.TYPE_WHATSAPP_BUSINESS) {
            SharedPrefUtils.getPrefBoolean(
                SharedPrefKeys.PREF_KEY_WP_BUSINESS_PERMISSION_GRANTED,
                false
            )
        } else {
            SharedPrefUtils.getPrefBoolean(
                SharedPrefKeys.PREF_KEY_WP_PERMISSION_GRANTED,
                false
            )
        }
    }

    private fun showPermissionRequiredState() {
        binding.permissionLayoutHolder.visibility = View.VISIBLE
        binding.swipeRefreshLayout.isEnabled = false
        binding.statusViewPager.visibility = View.INVISIBLE
    }

    private fun showMediaState() {
        binding.permissionLayoutHolder.visibility = View.GONE
        binding.swipeRefreshLayout.isEnabled = true
        binding.statusViewPager.visibility = View.VISIBLE
    }

    private fun refreshStatuses() {
        if (type == Constants.TYPE_WHATSAPP_MAIN) {
            Toast.makeText(requireActivity(), "Refreshing WhatsApp Statuses", Toast.LENGTH_SHORT).show()
            loadWhatsAppStatuses()
        } else {
            Toast.makeText(requireActivity(), "Refreshing Business Statuses", Toast.LENGTH_SHORT).show()
            loadWhatsAppBusinessStatuses()
        }

        refreshHandler.removeCallbacksAndMessages(null)
        refreshHandler.postDelayed({
            _binding?.swipeRefreshLayout?.isRefreshing = false
        }, 1200L)
    }

    private fun loadWhatsAppStatuses() {
        showMediaState()
        viewModel.getWhatsAppStatuses()
    }

    private fun loadWhatsAppBusinessStatuses() {
        showMediaState()
        Log.d(TAG, "loadWhatsAppBusinessStatuses: Getting WP Business Statuses")
        viewModel.getWhatsAppBusinessStatuses()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        refreshHandler.removeCallbacksAndMessages(null)
        tabMediator?.detach()
        tabMediator = null
        _binding = null
    }

    companion object {
        private const val TAG = "FragmentStatus"
    }
}
