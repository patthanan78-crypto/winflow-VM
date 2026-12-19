package com.example.ui.screens.vm_apps

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.components.DriverBadgePill
import com.example.ui.theme.AmberBoost
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.IndiviaEmerald
import com.example.ui.theme.SubtleBorder

enum class BrowserFlavor(
    val displayName: String,
    val homeUrl: String,
    val searchTemplate: String,
    val accentColor: Color,
    val badgeLabel: String
) {
    CHROME(
        displayName = "Google Chrome",
        homeUrl = "https://www.google.com",
        searchTemplate = "https://www.google.com/search?q=",
        accentColor = ElectricCyan,
        badgeLabel = "Chrome WebView"
    ),
    FIREFOX(
        displayName = "Mozilla Firefox",
        homeUrl = "https://duckduckgo.com",
        searchTemplate = "https://duckduckgo.com/?q=",
        accentColor = AmberBoost,
        badgeLabel = "Firefox Mode"
    )
}

private data class BookmarkItem(val title: String, val url: String)

const val BLOCKCRAFT_SERVER_PORTAL_URL = "file:///android_asset/blockcraft_server_portal.html"

private val QuickBookmarks = listOf(
    BookmarkItem("MC Server Host", BLOCKCRAFT_SERVER_PORTAL_URL),
    BookmarkItem("Google", "https://www.google.com"),
    BookmarkItem("DuckDuckGo", "https://duckduckgo.com"),
    BookmarkItem("Wikipedia", "https://en.m.wikipedia.org"),
    BookmarkItem("GitHub", "https://github.com"),
    BookmarkItem("Roblox Web", "https://www.roblox.com"),
    BookmarkItem("Classic Craft", "https://classic.minecraft.net")
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VmBrowserWindow(
    initialFlavor: BrowserFlavor,
    initialUrl: String? = null,
    onCreateServerFromWeb: ((name: String, mode: String, seed: Long, maxPlayers: Long, motd: String, joinCode: String) -> String)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val startUrl = initialUrl ?: initialFlavor.homeUrl
    var activeFlavor by remember(initialFlavor) { mutableStateOf(initialFlavor) }
    var addressText by remember(initialFlavor, startUrl) { mutableStateOf(startUrl) }
    var loadProgress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }

    val webView = remember {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            if (onCreateServerFromWeb != null) {
                addJavascriptInterface(
                    object {
                        @JavascriptInterface
                        fun createServer(
                            name: String,
                            mode: String,
                            seed: Long,
                            maxPlayers: Long,
                            motd: String,
                            joinCode: String
                        ): String = onCreateServerFromWeb(name, mode, seed, maxPlayers, motd, joinCode)
                    },
                    "BlockCraftPortal"
                )
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val uri = request?.url ?: return false
                    val scheme = uri.scheme?.lowercase()
                    if (uri.toString().startsWith("file:///android_asset/")) return false
                    return scheme != "http" && scheme != "https"
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    isLoading = true
                    url?.let { addressText = it }
                    canGoBack = view?.canGoBack() == true
                    canGoForward = view?.canGoForward() == true
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    isLoading = false
                    url?.let { addressText = it }
                    canGoBack = view?.canGoBack() == true
                    canGoForward = view?.canGoForward() == true
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    loadProgress = newProgress
                }
            }
            loadUrl(startUrl)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }

    fun navigateToInput(rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return
        val resolvedUrl = when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("file:///android_asset/") -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> activeFlavor.searchTemplate + android.net.Uri.encode(trimmed)
        }
        addressText = resolvedUrl
        webView.loadUrl(resolvedUrl)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A101C))
    ) {
        // Toolbar: Flavor switch + nav buttons + URL bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ElevatedSurface)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = { if (webView.canGoBack()) webView.goBack() },
                enabled = canGoBack,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("browser_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = if (canGoBack) Color.White else Color(0xFF475569),
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(
                onClick = { if (webView.canGoForward()) webView.goForward() },
                enabled = canGoForward,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("browser_forward_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Forward",
                    tint = if (canGoForward) Color.White else Color(0xFF475569),
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(
                onClick = { webView.reload() },
                modifier = Modifier
                    .size(36.dp)
                    .testTag("browser_reload_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Reload",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(
                onClick = {
                    addressText = activeFlavor.homeUrl
                    webView.loadUrl(activeFlavor.homeUrl)
                },
                modifier = Modifier
                    .size(36.dp)
                    .testTag("browser_home_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = "Home",
                    tint = activeFlavor.accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            OutlinedTextField(
                value = addressText,
                onValueChange = { addressText = it },
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = IndiviaEmerald,
                        modifier = Modifier.size(15.dp)
                    )
                },
                placeholder = { Text("Search or enter URL...", color = Color(0xFF64748B)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { navigateToInput(addressText) }),
                textStyle = MaterialTheme.typography.labelMedium.copy(color = Color.White),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = activeFlavor.accentColor,
                    unfocusedBorderColor = SubtleBorder
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("browser_address_input")
            )

            BrowserFlavor.entries.forEach { flavor ->
                val selected = flavor == activeFlavor
                Surface(
                    onClick = {
                        activeFlavor = flavor
                        addressText = flavor.homeUrl
                        webView.loadUrl(flavor.homeUrl)
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) flavor.accentColor.copy(alpha = 0.22f) else Color.Transparent,
                    border = BorderStroke(
                        1.dp,
                        if (selected) flavor.accentColor else SubtleBorder
                    ),
                    modifier = Modifier.testTag("browser_flavor_${flavor.name.lowercase()}")
                ) {
                    Text(
                        text = if (flavor == BrowserFlavor.CHROME) "Chrome" else "Firefox",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) flavor.accentColor else Color(0xFF94A3B8),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Bookmarks strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0E1626))
        ) {
            item {
                DriverBadgePill(
                    text = activeFlavor.badgeLabel,
                    accentColor = activeFlavor.accentColor
                )
            }
            items(QuickBookmarks) { bookmark ->
                Surface(
                    onClick = { navigateToInput(bookmark.url) },
                    shape = RoundedCornerShape(8.dp),
                    color = ElevatedSurface,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Text(
                        text = bookmark.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE2E8F0),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (isLoading && loadProgress < 100) {
            LinearProgressIndicator(
                progress = { (loadProgress / 100f).coerceIn(0f, 1f) },
                color = activeFlavor.accentColor,
                trackColor = SubtleBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
            )
        }

        AndroidView(
            factory = { webView },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}
