@file:Suppress("DEPRECATION")

package com.example.deckphonephone.deck.platform

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.os.IBinder
import android.view.Display
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.Toast
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.setViewTreeLifecycleOwner
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.deckphonephone.DeckAppContainer
import com.example.deckphonephone.DeckEntryPointRouter
import com.example.deckphonephone.deck.application.DeckSurface
import com.example.deckphonephone.deck.application.DeckSurfacePolicy
import com.example.deckphonephone.deck.application.OverlayPanelAnchor
import com.example.deckphonephone.deck.application.OverlayPanelLayoutPolicy
import com.example.deckphonephone.deck.ui.DeckOverlayScreen
import com.example.deckphonephone.deck.ui.DeckOverlayViewModel
import com.example.deckphonephone.ui.theme.DeckphonephoneTheme

class DeckOverlayService : LifecycleService(), SavedStateRegistryOwner {
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private val appContainer by lazy {
        DeckAppContainer(applicationContext)
    }

    private var overlayView: View? = null
    private var overlayViewModel: DeckOverlayViewModel? = null
    private var overlayWindowContext: Context? = null
    private var overlayWindowManager: WindowManager? = null
    private var overlayLayoutParams: WindowManager.LayoutParams? = null
    private var isFinishingOverlay = false
    private var attachJob: Job? = null

    override fun onCreate() {
        savedStateRegistryController.performAttach()
        savedStateRegistryController.performRestore(null)
        super.onCreate()
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val result = super.onStartCommand(intent, flags, startId)
        showOverlay(intent.requestedDisplayId())
        return result
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateOverlayLayout()
    }

    override fun onDestroy() {
        removeOverlay()
        super.onDestroy()
    }

    private fun showOverlay(displayId: Int) {
        if (overlayView != null || attachJob != null) return

        val windowContext = createOverlayWindowContext(displayId)
        val windowManager = windowContext.getSystemService(WindowManager::class.java)
        overlayWindowContext = windowContext
        overlayWindowManager = windowManager

        val viewModel = DeckOverlayViewModel(
            useCases = appContainer.useCases,
            onFinished = ::finishOverlay,
            onTransientMessage = ::showToast,
        )
        overlayViewModel = viewModel

        val rootView = DeckOverlayRootView(
            context = windowContext,
            onBackPressed = viewModel::goBack,
            onOutsideTouch = ::finishOverlay,
        ).apply {
            setViewTreeLifecycleOwner(this@DeckOverlayService)
            setViewTreeSavedStateRegistryOwner(this@DeckOverlayService)
            isFocusable = true
            isFocusableInTouchMode = true
        }

        val composeView = ComposeView(windowContext).apply {
            setViewTreeLifecycleOwner(this@DeckOverlayService)
            setViewTreeSavedStateRegistryOwner(this@DeckOverlayService)
            setContent {
                val isDarkTheme by appContainer.useCases.observeDarkTheme().collectAsState()
                val colorTheme by appContainer.useCases.observeColorTheme().collectAsState()
                DeckphonephoneTheme(
                    darkTheme = isDarkTheme,
                    colorTheme = colorTheme,
                ) {
                    DeckOverlayScreen(
                        viewModel = viewModel,
                        onSettingsClicked = ::openSettings,
                    )
                }
            }
        }
        rootView.addView(
            composeView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
            ),
        )

        val overlayHandPreference = appContainer.useCases.observeOverlayHandPreference().value
        val displayMetrics = windowContext.resources.displayMetrics
        val overlayPanelLayout = OverlayPanelLayoutPolicy.layout(
            screenWidthPx = windowManager.currentWindowMetrics.bounds.width(),
            density = displayMetrics.density,
            overlayHandPreference = overlayHandPreference,
        )
        val params = WindowManager.LayoutParams(
            overlayPanelLayout.widthPx,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = overlayPanelGravity(overlayPanelLayout.anchor)
            x = overlayPanelLayout.horizontalMarginPx
        }
        overlayLayoutParams = params

        attachJob = lifecycleScope.launch {
            withTimeoutOrNull(350L) {
                viewModel.uiState.first { it.isReady }
            }
            attachJob = null
            if (isFinishingOverlay || overlayView != null) return@launch

            if (!addOverlayView(windowManager, rootView, params)) return@launch

            overlayView = rootView
            rootView.post { rootView.requestFocus() }
        }
    }

    private fun overlayPanelGravity(anchor: OverlayPanelAnchor): Int {
        return Gravity.CENTER_VERTICAL or when (anchor) {
            OverlayPanelAnchor.Left -> Gravity.LEFT
            OverlayPanelAnchor.Right -> Gravity.RIGHT
        }
    }

    private fun addOverlayView(
        windowManager: WindowManager,
        rootView: View,
        params: WindowManager.LayoutParams,
    ): Boolean {
        val result = runCatching {
            windowManager.addView(rootView, params)
        }
        if (result.isSuccess) return true

        isFinishingOverlay = true
        overlayViewModel?.clear()
        overlayViewModel = null
        runCatching {
            windowManager.removeView(rootView)
        }
        showToast("오버레이를 표시하지 못했습니다.")
        stopSelf()
        return false
    }

    private fun openSettings() {
        if (isFinishingOverlay) return
        isFinishingOverlay = true
        if (!DeckSurfacePolicy.canShowTogether(DeckSurface.Overlay, DeckSurface.Settings)) {
            removeOverlay()
        }
        val intent = DeckEntryPointRouter.createSettingIntent(this).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        val options = ActivityOptions.makeBasic().apply {
            launchDisplayId = overlayWindowContext?.display?.displayId ?: Display.DEFAULT_DISPLAY
        }
        startActivity(intent, options.toBundle())
        stopSelf()
    }

    private fun finishOverlay() {
        if (isFinishingOverlay) return
        isFinishingOverlay = true
        removeOverlay()
        stopSelf()
    }

    private fun removeOverlay() {
        attachJob?.cancel()
        attachJob = null

        overlayViewModel?.clear()
        overlayViewModel = null

        val view = overlayView
        overlayView = null
        val windowManager = overlayWindowManager
        if (view != null) {
            runCatching {
                windowManager?.removeView(view)
            }
        }
        overlayLayoutParams = null
        overlayWindowManager = null
        overlayWindowContext = null
    }

    private fun updateOverlayLayout() {
        val view = overlayView ?: return
        val windowContext = overlayWindowContext ?: return
        val windowManager = overlayWindowManager ?: return
        val params = overlayLayoutParams ?: return
        val overlayHandPreference = appContainer.useCases.observeOverlayHandPreference().value
        val displayMetrics = windowContext.resources.displayMetrics
        val overlayPanelLayout = OverlayPanelLayoutPolicy.layout(
            screenWidthPx = windowManager.currentWindowMetrics.bounds.width(),
            density = displayMetrics.density,
            overlayHandPreference = overlayHandPreference,
        )

        params.width = overlayPanelLayout.widthPx
        params.gravity = overlayPanelGravity(overlayPanelLayout.anchor)
        params.x = overlayPanelLayout.horizontalMarginPx
        runCatching {
            windowManager.updateViewLayout(view, params)
        }
    }

    private fun createOverlayWindowContext(displayId: Int): Context {
        val displayManager = getSystemService(DisplayManager::class.java)
        val display = displayManager.getDisplay(displayId)
            ?: displayManager.getDisplay(Display.DEFAULT_DISPLAY)
            ?: return this
        return createDisplayContext(display).createWindowContext(
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            null,
        )
    }

    private fun Intent?.requestedDisplayId(): Int {
        return this?.getIntExtra(EXTRA_DISPLAY_ID, Display.DEFAULT_DISPLAY)
            ?: Display.DEFAULT_DISPLAY
    }

    private fun showToast(message: String) {
        Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
    }

    private class DeckOverlayRootView(
        context: Context,
        private val onBackPressed: () -> Unit,
        private val onOutsideTouch: () -> Unit,
    ) : FrameLayout(context) {
        override fun dispatchKeyEvent(event: KeyEvent): Boolean {
            if (event.keyCode == KeyEvent.KEYCODE_BACK) {
                if (event.action == KeyEvent.ACTION_UP) {
                    onBackPressed()
                }
                return true
            }
            return super.dispatchKeyEvent(event)
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (event.action == MotionEvent.ACTION_OUTSIDE) {
                onOutsideTouch()
                return true
            }
            return super.onTouchEvent(event)
        }
    }

    companion object {
        private const val EXTRA_DISPLAY_ID = "overlay_display_id"

        fun start(context: Context) {
            val displayId = context.display?.displayId ?: Display.DEFAULT_DISPLAY
            val intent = Intent(context, DeckOverlayService::class.java).apply {
                putExtra(EXTRA_DISPLAY_ID, displayId)
            }
            context.startService(intent)
        }
    }
}
