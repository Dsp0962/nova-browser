package com.nova.browser

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

class MainActivity : Activity() {
    companion object {
        private var runtime: GeckoRuntime? = null
        private const val NAVY = 0xFF101B3B.toInt()
        private const val PANEL = 0xFF292B35.toInt()
        private const val PURPLE = 0xFFB18CFF.toInt()
    }
    private lateinit var session: GeckoSession
    private lateinit var browserView: GeckoView
    private lateinit var addressBar: EditText
    private lateinit var pageArea: LinearLayout
    private var currentUrl = ""
    private var tabCount = 1
    private val history = mutableListOf<String>()
    private val bookmarks = mutableListOf<String>()
    private val shortcuts = listOf(
        "Google" to "https://www.google.com", "YouTube" to "https://www.youtube.com",
        "Wikipedia" to "https://www.wikipedia.org", "GitHub" to "https://github.com",
        "PTI" to "https://www.ptinews.com", "IMD" to "https://mausam.imd.gov.in",
        "IRCTC" to "https://www.irctc.co.in", "ChatGPT" to "https://chatgpt.com"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("nova_browser", MODE_PRIVATE)
        history.addAll(prefs.getStringSet("history", emptySet()) ?: emptySet())
        bookmarks.addAll(prefs.getStringSet("bookmarks", emptySet()) ?: emptySet())
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(NAVY) }
        root.addView(buildToolbar())
        pageArea = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(NAVY) }
        root.addView(pageArea, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(buildBottomBar())
        setContentView(root)
        val geckoRuntime = runtime ?: GeckoRuntime.create(this).also { runtime = it }
        session = GeckoSession()
        session.open(geckoRuntime)
        browserView = GeckoView(this).apply { setSession(this@MainActivity.session) }
        showHome()
    }

    private fun buildToolbar(): View {
        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(12), dp(10), dp(8), dp(10)) }
        val search = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; background = rounded(PANEL, 36); setPadding(dp(10), dp(4), dp(10), dp(4)) }
        search.addView(label("G", 23f, Color.WHITE, true).apply { gravity = Gravity.CENTER; background = rounded(0xFF17191F.toInt(), 28); setPadding(dp(12), dp(7), dp(12), dp(7)) })
        addressBar = EditText(this).apply {
            hint = "Search or enter address"; setSingleLine(true); textSize = 16f
            setTextColor(Color.WHITE); setHintTextColor(0xFFBFC2CE.toInt())
            imeOptions = EditorInfo.IME_ACTION_GO; setPadding(dp(8), 0, dp(5), 0); background = null
            setOnEditorActionListener { _, action, _ -> if (action == EditorInfo.IME_ACTION_GO) { loadAddress(); true } else false }
        }
        search.addView(addressBar, LinearLayout.LayoutParams(0, dp(48), 1f))
        bar.addView(search, LinearLayout.LayoutParams(0, -2, 1f))
        bar.addView(actionText("▢ $tabCount", 18f) { showTabs() })
        bar.addView(actionText("⋮", 27f) { showMenu() })
        return bar
    }

    private fun showHome() {
        pageArea.removeAllViews()
        addressBar.setText("")
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL; setPadding(dp(18), dp(28), dp(18), dp(20)) }
        content.addView(label("✦  Nova", 34f, Color.WHITE, true).apply { gravity = Gravity.CENTER; setPadding(0, dp(25), 0, dp(38)) })
        shortcuts.chunked(4).forEach { group ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
            group.forEach { (name, url) ->
                val tile = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(dp(3), dp(8), dp(3), dp(18)); setOnClickListener { openUrl(url) } }
                val iconColor = when (name) {
                    "Google" -> 0xFF4285F4.toInt()
                    "YouTube" -> 0xFFE62117.toInt()
                    "Wikipedia" -> 0xFF555B66.toInt()
                    "GitHub" -> 0xFF24292F.toInt()
                    "PTI" -> 0xFF168A39.toInt()
                    "IMD" -> 0xFF168A39.toInt()
                    "IRCTC" -> 0xFF5B16A8.toInt()
                    "ChatGPT" -> 0xFF147D68.toInt()
                    else -> 0xFF30323B.toInt()
                }
                tile.addView(label(name.take(1), 28f, Color.WHITE, true).apply { gravity = Gravity.CENTER; background = rounded(iconColor, 40); layoutParams = LinearLayout.LayoutParams(dp(68), dp(68)) })
                tile.addView(label(name, 13f, Color.WHITE, true).apply { gravity = Gravity.CENTER; setPadding(0, dp(7), 0, 0) })
                row.addView(tile, LinearLayout.LayoutParams(0, -2, 1f))
            }
            repeat(4 - group.size) { row.addView(View(this), LinearLayout.LayoutParams(0, dp(1), 1f)) }
            content.addView(row)
        }
        content.addView(actionText("⌄  Show all", 16f) {
            AlertDialog.Builder(this).setTitle("Shortcuts").setItems(shortcuts.map { it.first }.toTypedArray()) { _, i -> openUrl(shortcuts[i].second) }.show()
        })
        content.addView(label("♢  You're protected", 16f, PURPLE, true).apply {
            gravity = Gravity.CENTER; background = rounded(PANEL, 28); setPadding(dp(22), dp(13), dp(22), dp(13))
        }, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(28); bottomMargin = dp(32) })
        content.addView(label("Continue", 20f, Color.WHITE, true).apply { gravity = Gravity.START; setPadding(0, dp(6), 0, dp(12)) })
        content.addView(label(if (history.isEmpty()) "Your recent pages will appear here." else history.last(), 15f, Color.WHITE, false).apply {
            background = rounded(PANEL, 18); setPadding(dp(18), dp(20), dp(18), dp(20))
            setOnClickListener { if (history.isNotEmpty()) openUrl(history.last()) }
        }, LinearLayout.LayoutParams(-1, -2))
        scroll.addView(content)
        pageArea.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
    }

    private fun buildBottomBar(): View {
        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(dp(5), dp(8), dp(5), dp(8)); setBackgroundColor(0xFF1B2239.toInt()) }
        listOf("⌂\nHome", "⌕\nSearch", "▢\nTabs", "⚙\nSettings").forEachIndexed { i, name ->
            bar.addView(label(name, 15f, if (i == 0) PURPLE else Color.WHITE, true).apply {
                gravity = Gravity.CENTER; setOnClickListener { when (i) {
                    0 -> showHome()
                    1 -> { addressBar.requestFocus(); (getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager).showSoftInput(addressBar, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT) }
                    2 -> showTabs()
                    3 -> showSettings()
                } }
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        return bar
    }

    private fun loadAddress() { val value = addressBar.text.toString().trim(); if (value.isNotEmpty()) openUrl(resolveAddress(value)) }
    private fun resolveAddress(v: String) = if (v.contains("://")) v else if (v.contains(".") && !v.contains(" ")) "https://$v" else "https://www.google.com/search?q=" + android.net.Uri.encode(v)
    private fun openUrl(url: String) {
        currentUrl = url
        if (!history.contains(url)) history.add(url)
        getSharedPreferences("nova_browser", MODE_PRIVATE).edit().putStringSet("history", history.toSet()).apply()
        addressBar.setText(url); pageArea.removeAllViews()
        pageArea.addView(browserView, LinearLayout.LayoutParams(-1, 0, 1f))
        session.loadUri(url)
    }
    private fun showTabs() {
        AlertDialog.Builder(this).setTitle("Tabs ($tabCount)")
            .setMessage("The tab interface is being built. Full independent multi-tab sessions are not implemented yet.")
            .setPositiveButton("New tab") { _, _ -> tabCount++; showHome() }.setNegativeButton("Close", null).show()
    }
    private fun showMenu() {
        val items = arrayOf("New tab", "Bookmarks", "History", "Add bookmark", "Settings", "Home")
        AlertDialog.Builder(this).setTitle("Nova Browser").setItems(items) { _, i -> when (i) {
            0 -> { tabCount++; showHome() }
            1 -> showSavedList("Bookmarks", bookmarks)
            2 -> showSavedList("History", history)
            3 -> if (currentUrl.isNotBlank()) { if (!bookmarks.contains(currentUrl)) bookmarks.add(currentUrl); getSharedPreferences("nova_browser", MODE_PRIVATE).edit().putStringSet("bookmarks", bookmarks.toSet()).apply() }
            4 -> showSettings()
            5 -> showHome()
        } }.show()
    }
    private fun showSavedList(title: String, entries: List<String>) {
        val reversed = entries.reversed()
        AlertDialog.Builder(this).setTitle(title).setItems(reversed.toTypedArray()) { _, i -> openUrl(reversed[i]) }.setNegativeButton("Close", null).show()
    }
    private fun showSettings() {
        AlertDialog.Builder(this).setTitle("Settings")
            .setItems(arrayOf("Search engine: Google", "Bookmarks", "History", "Private browsing (planned)", "Secret Space (planned)")) { _, i -> when (i) { 1 -> showSavedList("Bookmarks", bookmarks); 2 -> showSavedList("History", history) } }
            .setPositiveButton("Close", null).show()
    }
    private fun label(value: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color); if (bold) setTypeface(typeface, Typeface.BOLD)
    }
    private fun actionText(value: String, size: Float, action: () -> Unit) = label(value, size, Color.WHITE, true).apply {
        gravity = Gravity.CENTER; setPadding(dp(10), dp(10), dp(10), dp(10)); setOnClickListener { action() }
    }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    @Suppress("DEPRECATION")
    override fun onBackPressed() { if (pageArea.childCount > 0 && pageArea.getChildAt(0) === browserView) showHome() else super.onBackPressed() }
    override fun onDestroy() { super.onDestroy(); if (::session.isInitialized) session.close() }
}
