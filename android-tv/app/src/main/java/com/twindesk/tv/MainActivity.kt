// TwinDesk — Copyright (C) 2026 inukaasith. GPL-3.0, see LICENSE.
// The TV's app, plain Views for the remote's D-pad, laid out as TV settings are: a rail on the left (the
// logo, then Overview, Connection, Screen, Sound, Files; moving the focus onto one opens it) and that page
// on the right. Connection pairs and connects (the code shows here and on the computer), Screen shows the
// computer's screen (Mirror or Extend, Resolution, Smoothness), Sound plays it here, Files sends and lists.
// Another app's Share to TwinDesk TV lands here too and goes to the connected computer.
package com.twindesk.tv

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var tv: Tv
    private lateinit var locale: TvLocale
    private fun tr(key: String, vararg vars: Pair<String, Any?>) = locale.text(key, *vars)
    private lateinit var title: TextView
    private lateinit var status: TextView
    private lateinit var body: LinearLayout
    private lateinit var scroller: ScrollView
    private val rail = LinkedHashMap<String, Button>()
    private var tab = "overview"
    private var drawn = ""
    private val redraw: () -> Unit = { render() }
    private var pendingShare: List<Uri> = emptyList()
    private val dp get() = resources.displayMetrics.density

    private val tabs = listOf("overview" to "Overview", "connection" to "Connection", "screen" to "Screen", "sound" to "Sound", "files" to "Files", "general" to "General", "about" to "About")
    private val icons = mapOf("overview" to R.drawable.ic_overview, "connection" to R.drawable.ic_connection, "screen" to R.drawable.ic_screen, "sound" to R.drawable.ic_sound,
        "files" to R.drawable.ic_files, "general" to R.drawable.ic_general, "about" to R.drawable.ic_about)
    private lateinit var dot: View
    private lateinit var linkLine: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tv = Tv.get(this)
        locale = TvLocale(this, tv.store)
        val d = dp
        val root = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setBackgroundColor(0xFF111114.toInt()) }

        // The rail: the logo and the tabs.
        val side = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF0A0A0D.toInt())
            setPadding((24 * d).toInt(), (32 * d).toInt(), (24 * d).toInt(), (24 * d).toInt())
        }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        brand.addView(ImageView(this).apply { setImageResource(R.drawable.twindesk_logo) }, LinearLayout.LayoutParams((44 * d).toInt(), (44 * d).toInt()))
        brand.addView(TextView(this).apply { text = "TwinDesk TV"; textSize = 22f; setTextColor(0xFFFFFFFF.toInt()); typeface = Typeface.DEFAULT_BOLD; setPadding((12 * d).toInt(), 0, 0, 0) })
        side.addView(brand)
        // Under the title: a dot (green while connected), the computer and the ping.
        val state = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding((4 * d).toInt(), (10 * d).toInt(), 0, (24 * d).toInt()) }
        dot = View(this)
        state.addView(dot, LinearLayout.LayoutParams((10 * d).toInt(), (10 * d).toInt()))
        linkLine = TextView(this).apply { textSize = 15f; setTextColor(0xFFB0B0B8.toInt()); setPadding((10 * d).toInt(), 0, 0, 0); maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END }
        state.addView(linkLine)
        side.addView(state)
        for ((id, label) in tabs) {
            // OK on a tab goes into its page; a tap (a phone's trackpad, touch mode) opens it.
            val b = button(tr(label), "tab:$id") { if (tab != id) { tab = id; render() } else firstInBody()?.requestFocus() }
            b.gravity = Gravity.CENTER_VERTICAL or Gravity.START
            b.setCompoundDrawablesRelativeWithIntrinsicBounds(icons.getValue(id), 0, 0, 0)
            b.compoundDrawablePadding = (16 * d).toInt()
            b.compoundDrawableTintList = resources.getColorStateList(R.color.button_text, theme)
            b.setOnFocusChangeListener { _, has -> if (has && tab != id) { tab = id; render() } }
            rail[id] = b
            side.addView(b, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { setMargins(0, (4 * d).toInt(), 0, (4 * d).toInt()) })
        }
        root.addView(ScrollView(this).apply { addView(side); isFillViewport = true; setBackgroundColor(0xFF0A0A0D.toInt()) }, LinearLayout.LayoutParams((280 * d).toInt(), ViewGroup.LayoutParams.MATCH_PARENT))

        // The page.
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding((48 * d).toInt(), (32 * d).toInt(), (48 * d).toInt(), (24 * d).toInt()) }
        title = TextView(this).apply { textSize = 30f; setTextColor(0xFFFFFFFF.toInt()); typeface = Typeface.DEFAULT_BOLD; setPadding(0, 0, 0, (14 * d).toInt()) }
        status = TextView(this).apply { textSize = 16f; setTextColor(0xFFB0B0B8.toInt()); setPadding(0, (6 * d).toInt(), 0, (14 * d).toInt()) }
        page.addView(title)
        page.addView(status)
        body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        // Not focusable itself, so a page without buttons (About) doesn't take the focus and scroll away.
        scroller = ScrollView(this).apply { addView(body); isFillViewport = true; isFocusable = false; descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS }
        page.addView(scroller, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        root.addView(page, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
        setContentView(root)

        // Android 7 to 9 save received files straight into Downloads: that needs the storage permission.
        if (Build.VERSION.SDK_INT < 29 && checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.WRITE_EXTERNAL_STORAGE), 2)
        }
        shared(intent)
        rail.getValue(tab).requestFocus()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        shared(intent)
    }

    // Share to TwinDesk TV from another app: to the connected computer, or once one connects.
    @Suppress("DEPRECATION")
    private fun shared(i: Intent?) {
        val uris = when (i?.action) {
            Intent.ACTION_SEND -> listOfNotNull(i.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))
            Intent.ACTION_SEND_MULTIPLE -> i.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM).orEmpty()
            else -> emptyList()
        }
        if (uris.isEmpty()) return
        tab = "files"
        if (tv.link.connected) tv.files.send(uris) else { pendingShare = uris; Toast.makeText(this, tr("Connect to a computer to send"), Toast.LENGTH_LONG).show() }
    }

    override fun onStart() {
        super.onStart()
        tv.watch(redraw)
        tv.shown(true)
        drawn = ""
        render()
    }

    override fun onStop() {
        tv.unwatch(redraw)
        tv.shown(false)
        super.onStop()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 1 || resultCode != RESULT_OK || data == null) return
        val uris = data.clipData?.let { c -> (0 until c.itemCount).map { c.getItemAt(it).uri } } ?: listOfNotNull(data.data)
        tv.files.send(uris)
    }

    private fun openWebViewStore() {
        val pkg = "com.google.android.webview"
        val ok = runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))) }.isSuccess
        if (!ok) Toast.makeText(this, tr("Find Android System WebView in your TV’s app store and update it."), Toast.LENGTH_LONG).show()
    }

    private fun pickFiles() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*").putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        val ok = runCatching { startActivityForResult(i, 1) }.isSuccess
        if (!ok) Toast.makeText(this, tr("This TV has no file picker. Use Share in another app and pick TwinDesk TV."), Toast.LENGTH_LONG).show()
    }

    private fun showScreen() = startActivity(Intent(this, ViewerActivity::class.java))

    // ---- what's shown ----

    private fun render() {
        val link = tv.link
        val p = link.pair
        val h = link.host
        val s = tv.store
        val ph = tv.phones
        val pp = ph.pairing
        status.text = when {
            p != null -> tr("Pairing with {name}", "name" to p.name)
            link.connected -> ""
            link.state == "connecting" -> tr("Connecting to {name}…", "name" to (h?.name ?: tr("Computer")))
            link.message.isNotEmpty() -> tr(link.message)
            tv.discovery.error.isNotEmpty() -> tv.discovery.error
            else -> tr("Not connected. Open TwinDesk on your computer, on the same network as this TV.")
        }
        status.visibility = if (status.text.isEmpty()) View.GONE else View.VISIBLE
        for ((id, b) in rail) b.isActivated = id == tab
        val color = when { link.connected || ph.connected -> 0xFF34C759; link.state == "connecting" || p != null || pp != null -> 0xFFFFB020; else -> 0xFF6E6E76 }.toInt()
        dot.background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(color) }
        linkLine.text = when {
            link.connected -> (h?.name ?: tr("Connected")) + (link.rttMs?.let { ", $it ms" } ?: "")
            ph.connected -> ph.name
            p != null || pp != null -> tr("Pairing")
            link.state == "connecting" -> tr("Connecting…")
            else -> tr("Not connected")
        }
        // Rebuilt only when something on it changed, so the focus stays where it was.
        val key = listOf(tab, link.state, p?.phase, p?.code, p?.error, h?.id, h?.name, tv.files.line, tv.files.recent.joinToString(), InputService.running != null, tv.inputAsked,
            s.sound, s.volume, s.mode, s.value("res", "1080"), s.value("pace", "fast"), s.autoConnect, s.autoShow, storageOk(), tv.screen.sharing, tv.screen.modes, tv.screen.mode,
            tv.discovery.list().joinToString { it.id + it.name + it.invited }, s.hosts().joinToString { it.id + it.name },
            ph.connected, ph.name, pp?.name, pp?.code, pp?.allowed, ph.paired().joinToString()).joinToString("|")
        if (key == drawn) return
        drawn = key
        val focus = currentFocus?.takeIf { isInBody(it) }?.tag
        if (title.tag != tab) scroller.scrollTo(0, 0)
        title.tag = tab
        body.removeAllViews()
        title.text = if (p != null || pp != null) tr("Pairing") else tr(tabs.first { it.first == tab }.second)
        when {
            p != null -> pairing(p)
            pp != null -> phonePairing(pp)
            tab == "connection" -> connection()
            tab == "screen" -> screen()
            tab == "sound" -> sound()
            tab == "files" -> files()
            tab == "general" -> general()
            tab == "about" -> about()
            else -> overview()
        }
        if (link.connected && pendingShare.isNotEmpty()) { tv.files.send(pendingShare); pendingShare = emptyList() }
        // Back on the same button after a rebuild when the focus was on the page (a pairing code takes it).
        if (focus != null || p?.phase == "code" || pp?.code?.isNotEmpty() == true) (all().firstOrNull { focus != null && it.tag == focus } ?: firstInBody())?.requestFocus()
    }

    private fun all(): List<View> {
        val out = ArrayList<View>()
        fun walk(v: View) { if (v is ViewGroup) for (i in 0 until v.childCount) walk(v.getChildAt(i)) else out.add(v) }
        walk(body)
        return out
    }

    private fun firstInBody() = all().firstOrNull { it.isFocusable }

    private fun isInBody(v: View): Boolean {
        var x: View? = v
        while (x != null) { if (x === body) return true; x = x.parent as? View }
        return false
    }

    private fun needsComputer(what: String): Boolean {
        if (tv.link.connected) return false
        text(what, 18f)
        row(button(tr("Go to Connection"), "goconn") { rail.getValue("connection").requestFocus() })
        return true
    }

    private fun overview() {
        val h = tv.link.host
        if (!tv.link.connected || h == null) {
            text(tr("TwinDesk TV shows a computer’s screen and plays its sound, sends files both ways and takes its mouse and keyboard."), 18f)
            val paired = tv.store.hosts()
            if (paired.isNotEmpty()) {
                heading(tr("Your computers"))
                for (c in paired) row(button(tr("Connect to {name}", "name" to c.name), "c:${c.id}") { tv.connect(c) })
            }
            row(button(tr("Pair with a computer"), "goconn") { rail.getValue("connection").requestFocus() })
            if (tv.phones.connected) { heading(tr("Phone")); text(tr("{name} is connected. Its trackpad moves a pointer on this TV.", "name" to tv.phones.name), 16f) }
            return
        }
        big(h.name)
        text(osName(h.os), 16f)
        if (tv.webViewOk) row(button(tr("Show {name}’s screen", "name" to h.name), "show") { showScreen() }, button(tr("Send files"), "send") { pickFiles() }, button(tr("Disconnect"), "disconnect") { tv.disconnect() })
        else row(button(tr("Send files"), "send") { pickFiles() }, button(tr("Disconnect"), "disconnect") { tv.disconnect() })
        heading(tr("At a glance"))
        fact(tr("Screen"), if (!tv.webViewOk) tr("Needs a newer Android System WebView") else listOf(
            if (tv.screen.sharing) tr("Showing") else tr("Not showing"),
            if (tv.screen.mode == "extend") tr("Extend") else tr("Mirror"),
            tv.RES.firstOrNull { it.first.toString() == tv.store.value("res", "1080") }?.second?.let { tr(it) } ?: "1080p",
            tv.PACE.firstOrNull { it.first == tv.store.value("pace", "fast") }?.second?.let { tr(it) } ?: tr("Fast"),
        ).joinToString(", "))
        fact(tr("Sound"), if (tv.store.sound) tr("On, {volume}%", "volume" to tv.store.volume) else tr("Off"))
        fact(tr("Cursor and keyboard"), if (InputService.running != null) tr("On") else tr("Off, switch on in Connection"))
        if (tv.phones.connected) fact(tr("Phone"), tr("{name}, trackpad", "name" to tv.phones.name))
        fact(tr("Files"), tv.files.line?.text(locale) ?: tr("Downloads › TwinDesk"))
    }

    private fun connection() {
        val h = tv.link.host
        if (tv.link.connected && h != null) {
            big(h.name)
            text(osName(h.os), 16f)
            row(button(tr("Disconnect"), "disconnect") { tv.disconnect() })
        }
        if ((tv.link.connected && h != null) || tv.phones.connected) {
            heading(tr("Cursor and keyboard"))
            val who = listOfNotNull(h?.takeIf { tv.link.connected }?.let { tr("{name}’s mouse and keyboard", "name" to it.name) }, tv.phones.takeIf { it.connected }?.let { tr("{name}’s trackpad", "name" to it.name) }).joinToString(if (locale.language == "zh-CN") "和" else " and ")
            if (InputService.running != null) text(if (tv.link.connected && h != null) tr("On. Move the pointer past the edge of {name}’s screen towards this TV, as you place it on {name}.", "name" to h.name) else tr("On. {name}’s trackpad moves the pointer here.", "name" to tv.phones.name), 16f)
            else {
                text((if (tv.inputAsked && h != null) tr("{name}’s cursor came over. ", "name" to h.name) else "") + tr("To use {who} here, switch on TwinDesk TV in Accessibility.", "who" to who), 16f)
                row(button(tr("Open Accessibility settings"), "a11y") { tv.openInputSettings() })
            }
        }
        phones()
        val paired = tv.store.hosts().filter { it.id != h?.id || !tv.link.connected }
        val found = tv.discovery.list()
        if (paired.isNotEmpty()) {
            heading(if (tv.link.connected) tr("Your other computers") else tr("Your computers"))
            for (c in paired) {
                val here = found.any { it.id == c.id }
                row(button(tr("Connect to {name}", "name" to c.name) + if (here) "" else tr(" (not seen)"), "c:${c.id}") { tv.connect(c) }, button(tr("Forget"), "f:${c.id}") { tv.forget(c.id) })
            }
            if (tv.link.state == "failed") text(tr(tv.link.message), 16f)
        }
        val known = tv.store.hosts()
        val others = found.filter { f -> known.none { it.id == f.id } }
        if (others.isNotEmpty() || !tv.link.connected) {
            heading(if (others.isEmpty()) tr("Looking for computers…") else tr("Pair with a computer"))
            for (f in others) row(button((if (f.invited) tr("Pair: {name} asked", "name" to f.name) else tr("Pair with {name}", "name" to f.name)) + " (${osName(f.os)})", "p:${f.id}") { tv.pair(f) })
            if (others.isEmpty()) text(tr("Computers with TwinDesk open on this network show here."), 16f)
        }
    }

    private fun storageOk() = Build.VERSION.SDK_INT >= 29 || checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) == android.content.pm.PackageManager.PERMISSION_GRANTED

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        render()
    }

    private fun general() {
        choices(tr("Language"), listOf("" to tr("Follow system"), "en" to "English", "zh-CN" to "简体中文"), tv.store.language) { code ->
            if (code != tv.store.language) {
                tv.store.language = code
                for ((id, label) in tabs) rail.getValue(id).text = tr(label)
                drawn = ""
                render()
            }
        }
        choices(tr("Connect when this app opens"), listOf("on" to tr("On"), "off" to tr("Off")), if (tv.store.autoConnect) "on" else "off") { tv.store.autoConnect = it == "on"; tv.changed() }
        text(tr("Connects to the computer this TV used last."), 15f)
        choices(tr("Open the screen when a computer shares"), listOf("on" to tr("On"), "off" to tr("Off")), if (tv.store.autoShow) "on" else "off") { tv.store.autoShow = it == "on"; tv.changed() }
        text(tr("When a computer picks this TV in Share screen, its screen opens here. With Off, open it from Screen."), 15f)
        heading(tr("This TV’s name"))
        text(tr("Computers see this TV as {name}. Change it in the TV’s Settings, under Device Preferences › About › Device name.", "name" to tv.store.deviceName), 16f)
        if (Build.VERSION.SDK_INT < 29) {
            heading(tr("Storage"))
            if (storageOk()) text(tr("Allowed. Received files go to Downloads › TwinDesk."), 16f)
            else {
                text(tr("Allow storage so this TV can save files it receives."), 16f)
                row(button(tr("Allow storage"), "storage") { requestPermissions(arrayOf(android.Manifest.permission.WRITE_EXTERNAL_STORAGE), 2) })
            }
        }
    }

    private fun about() {
        val version = runCatching { @Suppress("DEPRECATION") packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull() ?: ""
        val r = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, 0, 0, (12 * dp).toInt()) }
        r.addView(ImageView(this).apply { setImageResource(R.drawable.twindesk_logo) }, LinearLayout.LayoutParams((88 * dp).toInt(), (88 * dp).toInt()))
        val words = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding((20 * dp).toInt(), 0, 0, 0) }
        words.addView(TextView(this).apply { text = "TwinDesk TV"; textSize = 26f; setTextColor(0xFFFFFFFF.toInt()); typeface = Typeface.DEFAULT_BOLD })
        words.addView(TextView(this).apply { text = tr("Version {version}", "version" to version); textSize = 16f; setTextColor(0xFFB0B0B8.toInt()) })
        r.addView(words)
        body.addView(r)
        text(tr("A computer’s screen, sound, files, mouse and keyboard on this TV. Works with TwinDesk on Mac, Windows and Linux."), 16f)
        heading(tr("This TV"))
        fact(tr("Name"), tv.store.deviceName)
        fact(tr("Model"), listOf(Build.MANUFACTURER.replaceFirstChar { it.uppercase() }, Build.MODEL).joinToString(" "))
        fact("Android", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        fact(tr("System WebView"), when { tv.webView == 0 -> tr("Unknown"); tv.webViewOk -> "${tv.webView}"; else -> tr("{version}, needs 72 or later", "version" to tv.webView) })
        heading("TwinDesk")
        fact(tr("License"), "GPL-3.0")
        fact(tr("Source"), "github.com/InukaAsith/TwinDesk")
        text("Copyright © 2026 inukaasith", 15f)
    }

    private fun screen() {
        if (needsComputer(tr("Connect to a computer to see its screen here."))) return
        val h = tv.link.host ?: return
        if (!tv.webViewOk) {
            text(tr("This TV’s Android System WebView (version {version}) is too old for {name}’s screen and sound. Update Android System WebView in the Play Store, then open TwinDesk TV again. Files and the cursor work now.", "version" to tv.webView, "name" to h.name), 16f)
            row(button(tr("Open the Play Store"), "webview") { openWebViewStore() })
            return
        }
        if (tv.screen.sharing) row(button(tr("Show {name}’s screen", "name" to h.name), "show") { showScreen() }, button(tr("Stop sharing"), "stop") { tv.screen.end() })
        else row(button(tr("Show {name}’s screen", "name" to h.name), "show") { showScreen() })
        val modes = listOf("mirror" to tr("Mirror"), "extend" to tr("Extend")).filter { it.first in tv.screen.modes }
        choices(tr("Mode"), modes, tv.screen.mode) { tv.screen.pick(it) }
        text(if (tv.screen.mode == "extend") tr("This TV is a second screen next to {name}’s.", "name" to h.name) else tr("This TV shows what is on {name}’s screen.", "name" to h.name), 15f)
        choices(tr("Resolution"), tv.RES.map { it.first.toString() to it.second }, tv.store.value("res", "1080")) { tv.setValue("res", it.toInt()) }
        choices(tr("Smoothness"), tv.PACE.map { it.first to tr(it.second) }, tv.store.value("pace", "fast")) { tv.setValue("pace", it) }
        text(tr("The same settings as Share screen on {name}: a change on either one changes both.", "name" to h.name), 15f)
    }

    private fun sound() {
        if (needsComputer(tr("Connect to a computer to play its sound here."))) return
        val h = tv.link.host ?: return
        if (!tv.webViewOk) { text(tr("Sound needs a newer Android System WebView. See Screen."), 16f); return }
        choices(tr("Play {name}’s sound here", "name" to h.name), listOf("on" to tr("On"), "off" to tr("Off")), if (tv.store.sound) "on" else "off") { tv.setSound(it == "on") }
        heading(tr("Volume"))
        val r = row(
            button("−", "vol-") { tv.setVolume(tv.store.volume - 10) },
            TextView(this).apply { text = "${tv.store.volume}%"; textSize = 22f; setTextColor(0xFFFFFFFF.toInt()); gravity = Gravity.CENTER; minWidth = (90 * dp).toInt() },
            button("+", "vol+") { tv.setVolume(tv.store.volume + 10) },
        )
        r.tag = "volrow"
        text(tr("Over the TV’s own volume. The computer keeps playing on its own speakers too unless you mute it there."), 15f)
    }

    private fun files() {
        if (needsComputer(tr("Connect to a computer to send and receive files."))) return
        val h = tv.link.host ?: return
        row(button(tr("Send files to {name}", "name" to h.name), "send") { pickFiles() })
        text(tr("Files from {name} go to Downloads › TwinDesk. You can also use Share in another app and pick TwinDesk TV.", "name" to h.name), 15f)
        heading(tr("Recent"))
        val recent = tv.files.recent.toList()
        if (recent.isEmpty()) text(tv.files.line?.text(locale) ?: tr("Nothing yet."), 16f)
        else {
            tv.files.line?.takeIf { it.ongoing }?.let { text(it.text(locale), 16f) }
            for (l in recent) text(l.text(locale), 16f)
        }
    }

    private fun pairing(p: PairState) {
        when (p.phase) {
            "code" -> {
                text(tr("Check that {name} shows the same code:", "name" to p.name), 18f)
                body.addView(TextView(this).apply { text = p.code.chunked(3).joinToString(" "); textSize = 64f; setTextColor(0xFFFFFFFF.toInt()); typeface = Typeface.MONOSPACE; setPadding(0, 12, 0, 24) })
                row(button(tr("The codes match"), "match") { tv.link.confirmCode() }, button(tr("Cancel"), "cancel") { tv.link.cancelPairing() })
            }
            "failed" -> { text(tr(p.error), 18f); row(button(tr("Back"), "back") { tv.link.cancelPairing() }) }
            "waiting" -> { text(tr("Waiting for {name} to confirm…", "name" to p.name), 18f); row(button(tr("Cancel"), "cancel") { tv.link.cancelPairing() }) }
            else -> { text(tr("Connecting to {name}…", "name" to p.name), 18f); row(button(tr("Cancel"), "cancel") { tv.link.cancelPairing() }) }
        }
    }

    // A phone pairing with this TV (Phones.kt): the code shows here and on the phone.
    private fun phonePairing(p: Phones.PairReq) {
        when {
            p.code.isEmpty() -> { text(tr("Pairing with {name}…", "name" to p.name), 18f); row(button(tr("Cancel"), "pcancel") { tv.phones.respondPair(false) }) }
            p.allowed -> { text(tr("Waiting for {name}: tap Pair there when the codes match.", "name" to p.name), 18f); row(button(tr("Cancel"), "pcancel") { tv.phones.respondPair(false) }) }
            else -> {
                text(tr("Check that {name} shows the same code:", "name" to p.name), 18f)
                body.addView(TextView(this).apply { text = p.code.chunked(3).joinToString(" "); textSize = 64f; setTextColor(0xFFFFFFFF.toInt()); typeface = Typeface.MONOSPACE; setPadding(0, 12, 0, 24) })
                row(button(tr("The codes match"), "pmatch") { tv.phones.respondPair(true) }, button(tr("Cancel"), "pcancel") { tv.phones.respondPair(false) })
            }
        }
    }

    // Phones: the one connected (its trackpad), the paired ones, how to add one.
    private fun phones() {
        val ph = tv.phones
        heading(tr("Phones"))
        if (ph.connected) {
            text(tr("{name} is connected. Its trackpad moves a pointer on this TV.", "name" to ph.name), 16f)
            row(button(tr("Disconnect {name}", "name" to ph.name), "pdisc") { ph.disconnect() })
        }
        for ((pid, pname) in ph.paired().filter { it.first != ph.id || !ph.connected }) row(button(tr("Forget {name}", "name" to pname), "pf:$pid") { ph.forget(pid) })
        text(tr("On a phone, open TwinDesk, then Connection › Connect with Android, and pick this TV."), 15f)
    }

    private fun osName(os: String) = when (os) { "mac" -> "Mac"; "linux" -> "Linux"; else -> "PC" }

    // ---- views ----

    private fun heading(s: String) = body.addView(TextView(this).apply {
        text = s; textSize = 20f; setTextColor(0xFFFFFFFF.toInt()); typeface = Typeface.DEFAULT_BOLD; setPadding(0, (22 * dp).toInt(), 0, 8)
    })

    private fun big(s: String) = body.addView(TextView(this).apply { text = s; textSize = 26f; setTextColor(0xFFFFFFFF.toInt()); typeface = Typeface.DEFAULT_BOLD })

    private fun text(s: String, size: Float) = body.addView(TextView(this).apply { text = s; textSize = size; setTextColor(0xFFD0D0D8.toInt()); setPadding(0, 6, 0, 10) })

    private fun fact(label: String, value: String) {
        val r = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, (4 * dp).toInt(), 0, (4 * dp).toInt()) }
        r.addView(TextView(this).apply { text = label; textSize = 17f; setTextColor(0xFFB0B0B8.toInt()) }, LinearLayout.LayoutParams((220 * dp).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT))
        r.addView(TextView(this).apply { text = value; textSize = 17f; setTextColor(0xFFFFFFFF.toInt()) })
        body.addView(r)
    }

    // A heading and its options in a row; the chosen one is blue.
    private fun choices(label: String, options: List<Pair<String, String>>, chosen: String, pick: (String) -> Unit) {
        heading(label)
        val group = if (options.any { it.first == "zh-CN" }) "language" else label
        row(*options.map { (id, name) -> button(name, "$group:$id") { pick(id) }.apply { isActivated = id == chosen } }.toTypedArray())
    }

    private fun row(vararg views: View): LinearLayout {
        val r = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val m = (8 * dp).toInt()
        for (v in views) r.addView(v, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { setMargins(0, m / 2, m, m / 2) })
        body.addView(r)
        return r
    }

    private fun button(label: String, id: String, click: () -> Unit) = Button(this).apply {
        text = label
        tag = id
        isAllCaps = false
        textSize = 18f
        setTextColor(resources.getColorStateList(R.color.button_text, theme))
        setBackgroundResource(R.drawable.button)
        setPadding((22 * dp).toInt(), (10 * dp).toInt(), (22 * dp).toInt(), (10 * dp).toInt())
        isFocusable = true
        setOnClickListener { click() }
    }
}
