package com.nova.browser

import android.app.Activity
import android.os.Bundle
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.graphics.Color
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

class MainActivity : Activity() {
    companion object {
        private var runtime: GeckoRuntime? = null
    }

    private lateinit var session: GeckoSession
    private lateinit var addressBar: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(13, 18, 34))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(12, 12, 12, 12)
            setBackgroundColor(Color.rgb(22, 29, 51))
        }

        val brand = TextView(this).apply {
            text = "✦"
            textSize = 24f
            setTextColor(Color.rgb(139, 126, 255))
            setPadding(4, 0, 10, 0)
        }

        addressBar = EditText(this).apply {
            hint = "Search or enter address"
            setSingleLine(true)
            textSize = 15f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setSelectAllOnFocus(true)
            imeOptions = EditorInfo.IME_ACTION_GO
            setBackgroundColor(Color.rgb(39, 47, 72))
            setPadding(14, 8, 14, 8)
        }

        val goButton = Button(this).apply {
            text = "Go"
            setOnClickListener { loadAddress() }
        }
        addressBar.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                loadAddress()
                true
            } else false
        }

        header.addView(brand)
        header.addView(addressBar, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(goButton)
        root.addView(header)

        val geckoView = GeckoView(this)
        root.addView(geckoView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(root)

        val geckoRuntime = runtime ?: GeckoRuntime.create(this).also { runtime = it }
        session = GeckoSession()
        session.setContentDelegate(object : GeckoSession.ContentDelegate {})
        session.open(geckoRuntime)
        geckoView.setSession(session)
        session.loadUri("https://www.google.com")
    }

    private fun loadAddress() {
        val typed = addressBar.text.toString().trim()
        if (typed.isEmpty()) return
        val destination = if (typed.contains("://")) {
            typed
        } else if (typed.contains(".") && !typed.contains(" ")) {
            "https://$typed"
        } else {
            "https://www.google.com/search?q=" + android.net.Uri.encode(typed)
        }
        session.loadUri(destination)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::session.isInitialized) {
            session.close()
        }
    }
}
