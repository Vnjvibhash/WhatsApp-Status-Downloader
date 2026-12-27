package `in`.innovateria.wa_statussaver.Activities

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import `in`.innovateria.wa_statussaver.Fragments.SettingsFragment
import `in`.innovateria.wa_statussaver.Fragments.StatusFragment
import `in`.innovateria.wa_statussaver.R
import `in`.innovateria.wa_statussaver.Utils.Constants
import `in`.innovateria.wa_statussaver.Utils.SharedPrefKeys
import `in`.innovateria.wa_statussaver.Utils.SharedPrefUtils
import `in`.innovateria.wa_statussaver.Utils.applyBottomSystemBarMargin
import `in`.innovateria.wa_statussaver.Utils.replaceFragment
import `in`.innovateria.wa_statussaver.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private val activity = this
    private val PERMISSION_REQUEST_CODE = 50
    private val splashHandler = Handler(Looper.getMainLooper())

    private val binding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        SharedPrefUtils.init(activity)

        binding.apply {
            bottomNavCard.applyBottomSystemBarMargin()
            splashLogic(showSplash = savedInstanceState == null)
            requestPermission()

            if (savedInstanceState != null) {
                val selectedMenuItem = savedInstanceState.getInt(KEY_SELECTED_MENU_ITEM, R.id.menu_status)
                BottomNavMenu.selectedItemId = selectedMenuItem
                BottomNavMenu.post { animateBottomNav3DSelection(selectedMenuItem) }
            } else {
                showStatusFragment(Constants.TYPE_WHATSAPP_MAIN)
                BottomNavMenu.post { animateBottomNav3DSelection(R.id.menu_status) }
            }

            BottomNavMenu.setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.menu_status -> showStatusFragment(Constants.TYPE_WHATSAPP_MAIN)
                    R.id.menu_business_status -> showStatusFragment(Constants.TYPE_WHATSAPP_BUSINESS)
                    R.id.menu_settings -> replaceFragment(SettingsFragment(), addToBackStack = false)
                }
                animateBottomNav3DSelection(item.itemId)
                true
            }
            BottomNavMenu.setOnItemReselectedListener { /* Stay on current tab */ }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.BottomNavMenu.selectedItemId != R.id.menu_status) {
                    binding.BottomNavMenu.selectedItemId = R.id.menu_status
                } else {
                    showExitConfirmationDialog()
                }
            }
        })
    }

    private fun animateBottomNav3DSelection(selectedItemId: Int) {
        val menuView = binding.BottomNavMenu.getChildAt(0) as? ViewGroup ?: return
        val liftPx = -2f * resources.displayMetrics.density
        val interpolator = OvershootInterpolator(1.6f)
        for (i in 0 until menuView.childCount) {
            val itemView = menuView.getChildAt(i)
            val isSelected = itemView.id == selectedItemId
            itemView.animate()
                .scaleX(if (isSelected) 1.07f else 1.0f)
                .scaleY(if (isSelected) 1.07f else 1.0f)
                .translationY(if (isSelected) liftPx else 0f)
                .setDuration(220L)
                .setInterpolator(interpolator)
                .start()
        }
    }

    private fun showStatusFragment(type: String) {
        val statusFragment = StatusFragment()
        val bundle = Bundle().apply {
            putString(Constants.FRAGMENT_TYPE_KEY, type)
        }
        replaceFragment(statusFragment, bundle, addToBackStack = false)
    }

    private fun showExitConfirmationDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Exit App")
            .setMessage("Are you sure you want to exit?")
            .setPositiveButton("Exit") { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_SELECTED_MENU_ITEM, binding.BottomNavMenu.selectedItemId)
    }

    private fun requestPermission() {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) {
            val isPermissionsGranted = SharedPrefUtils.getPrefBoolean(
                SharedPrefKeys.PREF_KEY_IS_PERMISSIONS_GRANTED,
                false
            )
            if (!isPermissionsGranted) {
                ActivityCompat.requestPermissions(
                    activity,
                    arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                    PERMISSION_REQUEST_CODE
                )
                Toast.makeText(activity, "Please Grant Storage Permission", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE && grantResults.isNotEmpty()) {
            val isGranted = grantResults[0] == PackageManager.PERMISSION_GRANTED
            SharedPrefUtils.putPrefBoolean(SharedPrefKeys.PREF_KEY_IS_PERMISSIONS_GRANTED, isGranted)
        }
    }

    private fun splashLogic(showSplash: Boolean) {
        binding.apply {
            if (!showSplash) {
                splashScreenHolder.visibility = View.GONE
                return
            }

            splashLayout.splashContent.alpha = 0f
            splashLayout.splashContent.scaleX = 0.9f
            splashLayout.splashContent.scaleY = 0.9f
            splashLayout.splashContent.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(450L)
                .setInterpolator(AccelerateDecelerateInterpolator())
                .start()

            splashHandler.postDelayed({
                val width = splashScreenHolder.width.toFloat().takeIf { it > 0f }
                    ?: resources.displayMetrics.widthPixels.toFloat()
                splashScreenHolder.animate()
                    .alpha(0f)
                    .translationX(width * 0.25f)
                    .setDuration(400L)
                    .setInterpolator(AccelerateDecelerateInterpolator())
                    .withEndAction {
                        splashScreenHolder.visibility = View.GONE
                    }
                    .start()
            }, 1100L)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        splashHandler.removeCallbacksAndMessages(null)
    }

    companion object {
        private const val KEY_SELECTED_MENU_ITEM = "selected_menu_item"
    }
}
