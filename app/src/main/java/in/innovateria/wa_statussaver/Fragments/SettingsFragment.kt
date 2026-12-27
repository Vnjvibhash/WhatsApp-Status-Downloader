package `in`.innovateria.wa_statussaver.Fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import `in`.innovateria.wa_statussaver.Adapters.SettingsAdapter
import `in`.innovateria.wa_statussaver.BuildConfig
import `in`.innovateria.wa_statussaver.Models.SettingsModel
import `in`.innovateria.wa_statussaver.R
import `in`.innovateria.wa_statussaver.Utils.applyBottomSystemBarPadding
import `in`.innovateria.wa_statussaver.Utils.applyTopSystemBarPadding
import `in`.innovateria.wa_statussaver.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.apply {
            headerContainer.applyTopSystemBarPadding()
            settingsRecyclerView.applyBottomSystemBarPadding()
            tvAppVersion.text = getString(R.string.version_badge, BuildConfig.VERSION_NAME)

            val settingsItems = arrayListOf(
                SettingsModel(
                    id = SettingsAdapter.ACTION_HOW_TO_USE,
                    title = "How to use",
                    desc = "Know how to view and download statuses",
                    iconRes = R.drawable.ic_help
                ),
                SettingsModel(
                    id = SettingsAdapter.ACTION_SAVE_FOLDER,
                    title = "Save Location",
                    desc = "Internal Storage/Documents/${getString(R.string.app_name)}",
                    iconRes = R.drawable.ic_folder
                ),
                SettingsModel(
                    id = SettingsAdapter.ACTION_DISCLAIMER,
                    title = "Disclaimer",
                    desc = "Read our disclaimer and usage guidelines",
                    iconRes = R.drawable.ic_shield
                ),
                SettingsModel(
                    id = SettingsAdapter.ACTION_PRIVACY,
                    title = "Privacy Policy",
                    desc = "Read our Terms & Conditions",
                    iconRes = R.drawable.ic_privacy
                ),
                SettingsModel(
                    id = SettingsAdapter.ACTION_SHARE,
                    title = "Share App",
                    desc = "Share this app with friends & family",
                    iconRes = R.drawable.ic_share
                ),
                SettingsModel(
                    id = SettingsAdapter.ACTION_RATE,
                    title = "Rate Us",
                    desc = "Support our work by rating on Google Play",
                    iconRes = R.drawable.ic_star
                ),
                SettingsModel(
                    id = SettingsAdapter.ACTION_VERSION,
                    title = "App Version",
                    desc = getString(
                        R.string.version_detail,
                        BuildConfig.VERSION_NAME,
                        BuildConfig.VERSION_CODE
                    ),
                    iconRes = R.drawable.ic_info
                )
            )
            settingsRecyclerView.adapter = SettingsAdapter(settingsItems, requireActivity())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
