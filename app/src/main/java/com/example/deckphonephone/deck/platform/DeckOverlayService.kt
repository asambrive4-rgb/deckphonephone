// 역할: 윈도우 매니저 기반 오버레이 뷰 서빙 및 Ready Gate 생명주기 관리
package com.example.deckphonephone.deck.platform

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.IBinder
import android.view.Display
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.Toast
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
import androidx.annotation.RequiresApi
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.setViewTreeLifecycleOwner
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class DeckOverlayService : LifecycleService(), SavedStateRegistryOwner {
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private val appContainer by lazy {
        DeckAppContainer.getInstance(applicationContext)
    }

    private var overlayView: View? = null
    private var overlayComposeView: ComposeView? = null
    private var overlayViewModel: DeckOverlayViewModel? = null
    private var overlayWindowContext: Context? = null
    private var overlayWindowManager: WindowManager? = null
    private var overlayLayoutParams: WindowManager.LayoutParams? = null
    private var isFinishingOverlay = false
    private var lastStartId = 0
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
        super.onStartCommand(intent, flags, startId)
        lastStartId = startId
        if (intent == null) {
            stopSelfResult(startId)
            return START_NOT_STICKY
        }
        showOverlay(intent.requestedDisplayId())
        return START_NOT_STICKY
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
        isFinishingOverlay = false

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
            setContent {
                DeckphonephoneTheme {
                    DeckOverlayScreen(
                        viewModel = viewModel,
                        onSettingsClicked = ::openSettings,
                    )
                }
            }
        }
        overlayComposeView = composeView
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
            if (isFinishingOverlay || overlayView != null) {
                if (overlayView == null) {
                    removeOverlay()
                }
                return@launch
            }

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
        removeOverlay()
        showToast("오버레이를 표시하지 못했습니다.")
        stopSelfResult(lastStartId)
        return false
    }

    private fun openSettings() {
        if (isFinishingOverlay) return
        isFinishingOverlay = true
        val targetDisplayId = runCatching {
            overlayWindowContext?.display?.displayId
        }.getOrNull() ?: Display.DEFAULT_DISPLAY
        if (!DeckSurfacePolicy.canShowTogether(DeckSurface.Overlay, DeckSurface.Settings)) {
            removeOverlay()
        }
        val intent = DeckEntryPointRouter.createSettingIntent(this).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        val options = ActivityOptions.makeBasic().apply {
            launchDisplayId = targetDisplayId
        }
        val launched = runCatching {
            startActivity(intent, options.toBundle())
        }.recoverCatching {
            startActivity(intent)
        }.isSuccess
        if (!launched) {
            showToast("설정 화면을 열지 못했습니다.")
        }
        stopSelfResult(lastStartId)
    }

    private fun finishOverlay() {
        if (isFinishingOverlay) return
        isFinishingOverlay = true
        removeOverlay()
        stopSelfResult(lastStartId)
    }

    private fun removeOverlay() {
        attachJob?.cancel()
        attachJob = null

        overlayViewModel?.clear()
        overlayViewModel = null

        overlayComposeView?.disposeComposition()
        overlayComposeView = null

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
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            createWindowContext(
                display,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                null,
            )
        } else {
            createDisplayContext(display).createWindowContext(
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                null,
            )
        }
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
        private var backInvokedCallback: OnBackInvokedCallback? = null

        override fun onAttachedToWindow() {
            super.onAttachedToWindow()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerBackInvokedCallback()
            }
        }

        override fun onDetachedFromWindow() {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                unregisterBackInvokedCallback()
            }
            super.onDetachedFromWindow()
        }

        override fun dispatchKeyEvent(event: KeyEvent): Boolean {
            if (event.keyCode == KeyEvent.KEYCODE_BACK) {
                if (event.action == KeyEvent.ACTION_UP && !event.isCanceled) {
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

        @RequiresApi(Build.VERSION_CODES.TIRAMISU)
        private fun registerBackInvokedCallback() {
            val dispatcher = findOnBackInvokedDispatcher() ?: return
            val callback = OnBackInvokedCallback { onBackPressed() }
            backInvokedCallback = callback
            dispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                callback,
            )
        }

        @RequiresApi(Build.VERSION_CODES.TIRAMISU)
        private fun unregisterBackInvokedCallback() {
            val callback = backInvokedCallback ?: return
            backInvokedCallback = null
            findOnBackInvokedDispatcher()?.unregisterOnBackInvokedCallback(callback)
        }
    }

    companion object {
        private const val EXTRA_DISPLAY_ID = "overlay_display_id"

        fun start(context: Context) {
            val displayId = runCatching { context.display?.displayId }
                .getOrNull() ?: Display.DEFAULT_DISPLAY
            val intent = Intent(context, DeckOverlayService::class.java).apply {
                putExtra(EXTRA_DISPLAY_ID, displayId)
            }
            runCatching {
                context.startService(intent)
            }
        }
    }
}
