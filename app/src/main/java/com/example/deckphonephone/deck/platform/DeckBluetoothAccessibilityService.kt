package com.example.deckphonephone.deck.platform

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

class DeckBluetoothAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private val pendingRequestListener: () -> Unit = {
        handler.post { processPendingRequest() }
        Unit
    }
    private val retryRunnable = Runnable {
        isRetryScheduled = false
        processPendingRequest()
    }
    private var isRetryScheduled = false
    private var isClickInProgress = false
    @Volatile
    private var isServiceActive = false

    override fun onCreate() {
        super.onCreate()
        BluetoothSettingsAutomationCoordinator.setPendingRequestListener(pendingRequestListener)
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        isServiceActive = true
        BluetoothSettingsAutomationCoordinator.setPendingRequestListener(pendingRequestListener)
        processPendingRequest()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (BluetoothSettingsAutomationCoordinator.current() == null) return
        val eventPackage = event?.packageName?.toString()
        if (eventPackage != null && !isBluetoothSettingsPackage(eventPackage)) return
        processPendingRequest()
    }

    override fun onInterrupt() {
        cancelScheduledRetry()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        cleanupRuntimeState()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        cleanupRuntimeState()
        super.onDestroy()
    }

    private fun cleanupRuntimeState() {
        isServiceActive = false
        BluetoothSettingsAutomationCoordinator.clearPendingRequestListener(pendingRequestListener)
        cancelScheduledRetry()
        isClickInProgress = false
        handler.removeCallbacksAndMessages(null)
    }

    private fun processPendingRequest() {
        BluetoothSettingsAutomationCoordinator.expireIfNeeded()?.let { expiredRequest ->
            cancelScheduledRetry()
            isClickInProgress = false
            showToast("${expiredRequest.deviceName}을 Bluetooth 설정에서 찾지 못했습니다.")
            return
        }

        if (BluetoothSettingsAutomationCoordinator.clickedRequest() != null) return
        if (isClickInProgress) return

        val request = BluetoothSettingsAutomationCoordinator.current() ?: return
        val root = rootInActiveWindow
        val rootPackage = root?.packageName?.toString()
        if (root == null || !isBluetoothSettingsPackage(rootPackage)) {
            scheduleRetry()
            return
        }

        when (
            val match = BluetoothSettingsNodeMatcher.findTarget(
                candidates = collectCandidates(root),
                deviceName = request.deviceName,
                deviceAddress = request.deviceAddress,
            )
        ) {
            is BluetoothSettingsNodeMatch.Found -> {
                cancelScheduledRetry()
                clickCandidate(
                    candidate = match.candidate.value,
                    stateBeforeClick = match.state,
                )
            }

            BluetoothSettingsNodeMatch.Ambiguous -> {
                cancelScheduledRetry()
                BluetoothSettingsAutomationCoordinator.finish()
                showToast("같은 이름의 Bluetooth 기기가 있어 자동으로 선택하지 못했습니다.")
            }

            BluetoothSettingsNodeMatch.NotFound -> {
                scheduleRetry()
            }
        }
    }

    private fun isBluetoothSettingsPackage(packageName: String?): Boolean {
        if (packageName.isNullOrBlank()) return false
        if (packageName == applicationContext.packageName) return false
        return packageName == "com.android.settings" ||
            packageName == "com.samsung.android.settings" ||
            packageName.contains("settings", ignoreCase = true)
    }

    private fun clickCandidate(
        candidate: AccessibilityNodeInfo,
        stateBeforeClick: BluetoothSettingsDeviceState,
    ) {
        if (candidate.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
            markClickedAndReturn(stateBeforeClick)
            return
        }

        tapNodeCenter(
            node = candidate,
            onCompleted = {
                isClickInProgress = false
                markClickedAndReturn(stateBeforeClick)
            },
            onCancelled = {
                isClickInProgress = false
                finishWithClickFailure()
            },
        )
    }

    private fun tapNodeCenter(
        node: AccessibilityNodeInfo,
        onCompleted: () -> Unit,
        onCancelled: () -> Unit,
    ) {
        val bounds = Rect()
        node.getBoundsInScreen(bounds)
        if (bounds.isEmpty) {
            onCancelled()
            return
        }

        val path = Path().apply {
            moveTo(bounds.exactCenterX(), bounds.exactCenterY())
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, TAP_DURATION_MS))
            .build()

        isClickInProgress = true
        val dispatched = dispatchGesture(
            gesture,
            object : AccessibilityService.GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) {
                    if (!isServiceActive) return
                    onCompleted()
                }

                override fun onCancelled(gestureDescription: GestureDescription?) {
                    if (!isServiceActive) return
                    onCancelled()
                }
            },
            handler,
        )

        if (!dispatched) {
            isClickInProgress = false
            onCancelled()
        }
    }

    private fun markClickedAndReturn(stateBeforeClick: BluetoothSettingsDeviceState) {
        cancelScheduledRetry()
        BluetoothSettingsAutomationCoordinator.markClicked(stateBeforeClick)?.let {
            showToast("Bluetooth 기기를 실행했습니다.")
            performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
            BluetoothSettingsAutomationCoordinator.finish()
        }
    }

    private fun finishWithClickFailure() {
        cancelScheduledRetry()
        BluetoothSettingsAutomationCoordinator.finish()
        showToast("기기를 자동으로 선택하지 못했습니다.")
    }

    private fun scheduleRetry() {
        if (isRetryScheduled) return
        isRetryScheduled = true
        handler.postDelayed(retryRunnable, RETRY_DELAY_MS)
    }

    private fun cancelScheduledRetry() {
        if (!isRetryScheduled) return
        isRetryScheduled = false
        handler.removeCallbacks(retryRunnable)
    }

    private fun collectCandidates(
        root: AccessibilityNodeInfo,
    ): List<BluetoothSettingsRowCandidate<AccessibilityNodeInfo>> {
        val candidates = mutableListOf<BluetoothSettingsRowCandidate<AccessibilityNodeInfo>>()
        val seenKeys = mutableSetOf<String>()

        visitNodes(root) { node ->
            val clickableNode = findClickableNode(node) ?: return@visitNodes
            val key = clickableNode.candidateKey()
            if (!seenKeys.add(key)) return@visitNodes

            val metadata = collectNodeMetadata(clickableNode)
            if (metadata.texts.isNotEmpty()) {
                candidates += BluetoothSettingsRowCandidate(
                    value = clickableNode,
                    texts = metadata.texts,
                    isPrimaryClickTarget = metadata.hasDeviceTitle,
                )
            }
        }

        return candidates
    }

    private fun visitNodes(
        root: AccessibilityNodeInfo,
        onNode: (AccessibilityNodeInfo) -> Unit,
    ) {
        val nodes = ArrayDeque<AccessibilityNodeInfo>()
        nodes.add(root)
        while (nodes.isNotEmpty()) {
            val node = nodes.removeFirst()
            onNode(node)
            repeat(node.childCount) { index ->
                node.getChild(index)?.let(nodes::add)
            }
        }
    }

    private fun findClickableNode(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        var current: AccessibilityNodeInfo? = node
        var depth = 0
        while (current != null && depth < MAX_CLICKABLE_PARENT_DEPTH) {
            if (current.isClickable) return current
            current = current.parent
            depth += 1
        }
        return null
    }

    private fun collectNodeMetadata(root: AccessibilityNodeInfo): ClickableNodeMetadata {
        val texts = mutableListOf<String>()
        var hasTitle = false
        visitNodes(root) { node ->
            if (!hasTitle && node.viewIdResourceName == DEVICE_TITLE_VIEW_ID) {
                hasTitle = true
            }
            node.text?.toString()?.takeIf { it.isNotBlank() }?.let(texts::add)
            node.contentDescription?.toString()?.takeIf { it.isNotBlank() }?.let(texts::add)
        }
        return ClickableNodeMetadata(texts = texts, hasDeviceTitle = hasTitle)
    }

    private data class ClickableNodeMetadata(
        val texts: List<String>,
        val hasDeviceTitle: Boolean,
    )

    private fun AccessibilityNodeInfo.candidateKey(): String {
        val bounds = Rect()
        getBoundsInScreen(bounds)
        return listOf(
            viewIdResourceName.orEmpty(),
            className?.toString().orEmpty(),
            bounds.flattenToString(),
        ).joinToString(separator = "|")
    }

    private fun showToast(message: String) {
        Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
    }

    private companion object {
        const val RETRY_DELAY_MS = 600L
        const val TAP_DURATION_MS = 80L
        const val MAX_CLICKABLE_PARENT_DEPTH = 6
        const val DEVICE_TITLE_VIEW_ID = "android:id/title"
    }
}
