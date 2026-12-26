package com.switchcontrol.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import com.switchcontrol.app.domain.model.ScanTarget
import com.switchcontrol.app.domain.model.TargetAction

/**
 * Walks the accessibility tree of the active window and turns it into a flat,
 * ordered list of [ScanTarget]s that the scanner can step through.
 *
 * Only elements the platform exposes as interactive are included; when an
 * element can't be activated the controller handles it gracefully instead of
 * claiming the app can control everything (Android does not allow that).
 */
class NodeScanner(private val service: AccessibilityService) {

    data class Collected(
        val targets: List<ScanTarget>,
        val nodes: Map<String, AccessibilityNodeInfo>
    )

    fun collect(): Collected {
        val root: AccessibilityNodeInfo? = runCatching { service.rootInActiveWindow }.getOrNull()
        val interactiveNodes = ArrayList<AccessibilityNodeInfo>()
        if (root != null) traverse(root, interactiveNodes, depth = 0)

        val targets = ArrayList<ScanTarget>(interactiveNodes.size + GLOBAL_TARGETS.size)
        val nodes = HashMap<String, AccessibilityNodeInfo>()
        val seenBounds = HashSet<String>()
        var counter = 0

        for (node in interactiveNodes) {
            val bounds = boundsOf(node) ?: continue
            val key = "${bounds.toShortString()}|${labelOf(node)}"
            if (!seenBounds.add(key)) continue
            val id = "node_${counter++}"
            targets += ScanTarget(
                id = id,
                label = labelOf(node),
                role = roleOf(node),
                bounds = bounds,
                action = actionFor(node)
            )
            nodes[id] = node
        }

        // System navigation actions are always reachable with one switch, even
        // in apps that expose nothing useful.
        for (global in GLOBAL_TARGETS) {
            targets += ScanTarget(
                id = global.first,
                label = global.second,
                role = "System action",
                bounds = null,
                action = global.third
            )
        }

        return Collected(targets = targets, nodes = nodes)
    }

    private fun traverse(node: AccessibilityNodeInfo, out: MutableList<AccessibilityNodeInfo>, depth: Int) {
        if (out.size >= MAX_TARGETS || depth > MAX_DEPTH) return
        if (!node.isVisibleToUser) return
        if (isInteractive(node)) out.add(node)
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            traverse(child, out, depth + 1)
        }
    }

    private fun isInteractive(node: AccessibilityNodeInfo): Boolean =
        node.isEnabled && (
            node.isClickable || node.isLongClickable || node.isEditable ||
                node.isCheckable || node.isScrollable
            )

    private fun actionFor(node: AccessibilityNodeInfo): TargetAction = when {
        node.isEditable -> TargetAction.FOCUS
        node.isClickable -> TargetAction.CLICK
        node.isLongClickable -> TargetAction.LONG_CLICK
        node.isScrollable -> TargetAction.SCROLL_FORWARD
        else -> TargetAction.FOCUS
    }

    private fun labelOf(node: AccessibilityNodeInfo): String {
        val candidates = listOf(
            node.text?.toString(),
            node.contentDescription?.toString(),
            node.hintText?.toString()
        )
        val readable = candidates.firstOrNull { !it.isNullOrBlank() }?.trim()
        if (readable != null) return readable.take(MAX_LABEL)

        return when {
            node.isEditable -> "Text field"
            node.isScrollable -> "Scrollable area"
            node.isCheckable -> "Check box"
            else -> roleOf(node)
        }
    }

    private fun roleOf(node: AccessibilityNodeInfo): String {
        val className = node.className?.toString().orEmpty()
        return when {
            className.contains("Button") -> "Button"
            className.contains("EditText") -> "Text field"
            className.contains("CheckBox") -> "Check box"
            className.contains("Switch") -> "Switch"
            className.contains("RadioButton") -> "Radio button"
            className.contains("Image") -> "Image"
            className.contains("RecyclerView") || className.contains("ListView") -> "List"
            className.contains("ScrollView") -> "Scroll area"
            className.contains("TextView") -> "Text"
            className.isBlank() -> "Element"
            else -> className.substringAfterLast('.')
        }
    }

    private fun boundsOf(node: AccessibilityNodeInfo): Rect? {
        val rect = Rect()
        node.getBoundsInScreen(rect)
        return rect.takeIf { !it.isEmpty && it.width() > 0 && it.height() > 0 }
    }

    /** Performs the target's action on a real node. Never throws. */
    fun perform(node: AccessibilityNodeInfo, action: TargetAction): Boolean = runCatching {
        when (action) {
            TargetAction.CLICK -> node.performAction(AccessibilityNodeInfo.ACTION_CLICK) ||
                node.performAction(AccessibilityNodeInfo.ACTION_FOCUS)

            TargetAction.LONG_CLICK -> node.performAction(AccessibilityNodeInfo.ACTION_LONG_CLICK)

            TargetAction.FOCUS -> node.performAction(AccessibilityNodeInfo.ACTION_FOCUS) or
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK)

            TargetAction.SCROLL_FORWARD -> node.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            TargetAction.SCROLL_BACKWARD -> node.performAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)
            else -> performGlobal(action)
        }
    }.getOrDefault(false)

    fun performGlobal(action: TargetAction): Boolean {
        val globalAction = when (action) {
            TargetAction.GLOBAL_BACK -> AccessibilityService.GLOBAL_ACTION_BACK
            TargetAction.GLOBAL_HOME -> AccessibilityService.GLOBAL_ACTION_HOME
            TargetAction.GLOBAL_RECENTS -> AccessibilityService.GLOBAL_ACTION_RECENTS
            TargetAction.GLOBAL_NOTIFICATIONS -> AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS
            else -> return false
        }
        return runCatching { service.performGlobalAction(globalAction) }.getOrDefault(false)
    }

    private companion object {
        const val MAX_TARGETS = 120
        const val MAX_DEPTH = 40
        const val MAX_LABEL = 64

        val GLOBAL_TARGETS = listOf(
            Triple("global_back", "Back", TargetAction.GLOBAL_BACK),
            Triple("global_home", "Home", TargetAction.GLOBAL_HOME),
            Triple("global_recents", "Recent apps", TargetAction.GLOBAL_RECENTS),
            Triple("global_notifications", "Notifications", TargetAction.GLOBAL_NOTIFICATIONS)
        )
    }
}
