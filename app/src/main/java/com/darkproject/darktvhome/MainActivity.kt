package com.darkproject.darktvhome

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.KeyEvent
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private var browser: WebView? = null
    private val dark = Color.rgb(10, 10, 14)
    private val card = Color.rgb(31, 31, 39)
    private val red = Color.rgb(190, 55, 65)
    private val muted = Color.rgb(165, 165, 175)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        showHome()
    }

    private fun makeRoot(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(dark)
        setPadding(48, 28, 48, 28)
        isFocusableInTouchMode = true
    }

    private fun label(value: String, size: Float, color: Int) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        gravity = Gravity.CENTER_VERTICAL
    }

    private fun actionButton(value: String, action: () -> Unit) = Button(this).apply {
        text = value
        textSize = 18f
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(card)
        isFocusable = true
        setOnClickListener { action() }
    }

    private fun showHome() {
        browser?.destroy()
        browser = null
        root = makeRoot()
        root.addView(label("DARK  TV  HOME", 32f, red), LinearLayout.LayoutParams(-1, 72))
        root.addView(label("Домашний экран • версия 0.1.0", 16f, muted),
            LinearLayout.LayoutParams(-1, 44))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val web = actionButton("Открыть браузер") { showBrowser("https://www.google.com") }
        val info = actionButton("О проекте") { showAbout() }
        row.addView(web, LinearLayout.LayoutParams(0, 76, 1f).apply { rightMargin = 12 })
        row.addView(info, LinearLayout.LayoutParams(0, 76, 1f).apply { leftMargin = 12 })
        root.addView(row, LinearLayout.LayoutParams(-1, 104))
        root.addView(label("Управление кнопками пульта. Системный HOME пока оставляет выбор лаунчера за Android TV.", 14f, muted),
            LinearLayout.LayoutParams(-1, 60))
        setContentView(root)
        web.requestFocus()
    }

    private fun showAbout() {
        root = makeRoot()
        root.addView(label("DARK TV HOME", 30f, red), LinearLayout.LayoutParams(-1, 70))
        root.addView(label("Первый тестовый выпуск. Лаунчер запускается отдельно и не отключает штатный экран Mi Box S.", 18f, Color.WHITE),
            LinearLayout.LayoutParams(-1, 120))
        root.addView(actionButton("Назад") { showHome() }, LinearLayout.LayoutParams(220, 64))
        setContentView(root)
    }

    private fun showBrowser(start: String) {
        root = makeRoot()
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(card)
        }
        val address = EditText(this).apply {
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(muted)
            hint = "Адрес сайта или поисковый запрос"
            setText(start)
            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_GO
            setOnEditorActionListener { _, _, _ -> navigate(this.text.toString()); true }
        }
        bar.addView(address, LinearLayout.LayoutParams(0, 56, 1f))
        bar.addView(actionButton("Перейти") { navigate(address.text.toString()) },
            LinearLayout.LayoutParams(150, 56))
        val view = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
        }
        browser = view
        root.addView(bar, LinearLayout.LayoutParams(-1, 64))
        root.addView(view, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        view.loadUrl(start)
        address.requestFocus()
    }

    private fun navigate(input: String) {
        var value = input.trim()
        if (value.isBlank()) return
        if (!value.contains("://")) {
            value = if (value.contains(".") && !value.contains(" "))
                "https://$value"
            else "https://www.google.com/search?q=" + android.net.Uri.encode(value)
        }
        browser?.loadUrl(value)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK && browser?.canGoBack() == true) {
            browser?.goBack()
            return true
        }
        if (keyCode == KeyEvent.KEYCODE_BACK && browser != null) {
            showHome()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        browser?.destroy()
        super.onDestroy()
    }
}
