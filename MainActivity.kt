package com.swagfmlive.app

import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private var audio: MediaPlayer? = null
    private lateinit var status: TextView
    private lateinit var streamUrl: EditText
    private lateinit var youtubeUrl: EditText
    private lateinit var youtubePlayer: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        status = findViewById(R.id.status)
        streamUrl = findViewById(R.id.streamUrl)
        youtubeUrl = findViewById(R.id.youtubeUrl)
        youtubePlayer = findViewById(R.id.youtubePlayer)

        val prefs = getSharedPreferences("swag_radio", MODE_PRIVATE)
        streamUrl.setText(prefs.getString("stream_url", ""))
        youtubeUrl.setText(prefs.getString("youtube_url", ""))

        youtubePlayer.settings.javaScriptEnabled = true
        youtubePlayer.settings.domStorageEnabled = true
        youtubePlayer.webChromeClient = WebChromeClient()
        youtubePlayer.webViewClient = WebViewClient()

        findViewById<Button>(R.id.localButton).setOnClickListener { chooseLocalAudio() }
        findViewById<Button>(R.id.streamButton).setOnClickListener { playOnlineStream() }
        findViewById<Button>(R.id.youtubeButton).setOnClickListener { playYouTube() }
        findViewById<Button>(R.id.pauseButton).setOnClickListener {
            if (audio?.isPlaying == true) {
                audio?.pause()
                status.text = "PAUSED"
            } else status.text = "NO AUDIO PLAYING"
        }
        findViewById<Button>(R.id.stopButton).setOnClickListener { stopAudio() }
    }

    private fun chooseLocalAudio() {
        val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "audio/*"
        }
        startActivityForResult(pick, 101)
    }

    @Deprecated("Legacy callback retained for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 101 && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                catch (_: Exception) { }
                playUri(uri, uri.lastPathSegment?.substringAfterLast('/') ?: "Phone audio")
            }
        }
    }

    private fun playOnlineStream() {
        val url = streamUrl.text.toString().trim()
        if (!url.startsWith("https://") && !url.startsWith("http://")) {
            status.text = "ENTER A VALID DIRECT AUDIO URL"
            return
        }
        getSharedPreferences("swag_radio", MODE_PRIVATE).edit().putString("stream_url", url).apply()
        playUri(Uri.parse(url), "Online audio stream")
    }

    private fun playUri(uri: Uri, label: String) {
        stopAudio()
        try {
            status.text = "CONNECTING…"
            audio = MediaPlayer().apply {
                setAudioAttributes(AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                setDataSource(this@MainActivity, uri)
                setOnPreparedListener {
                    it.start()
                    status.text = "PLAYING • $label"
                }
                setOnErrorListener { _, _, _ ->
                    status.text = "CAN'T PLAY THIS AUDIO SOURCE"
                    true
                }
                setOnCompletionListener { status.text = "PLAYBACK FINISHED" }
                prepareAsync()
            }
        } catch (_: Exception) {
            status.text = "UNABLE TO OPEN AUDIO SOURCE"
        }
    }

    private fun playYouTube() {
        stopAudio()
        val raw = youtubeUrl.text.toString().trim()
        val id = extractYouTubeId(raw)
        if (id == null) {
            status.text = "ENTER A VALID YOUTUBE VIDEO OR LIVE LINK"
            return
        }
        getSharedPreferences("swag_radio", MODE_PRIVATE).edit().putString("youtube_url", raw).apply()
        status.text = "YOUTUBE PLAYER"
        youtubePlayer.loadUrl("https://www.youtube.com/embed/$id?playsinline=1")
    }

    private fun extractYouTubeId(value: String): String? {
        if (value.matches(Regex("^[A-Za-z0-9_-]{11}$"))) return value
        return try {
            val uri = Uri.parse(value)
            val host = uri.host?.lowercase() ?: return null
            val id = when {
                host == "youtu.be" -> uri.lastPathSegment
                host.endsWith("youtube.com") && uri.path == "/watch" -> uri.getQueryParameter("v")
                host.endsWith("youtube.com") && uri.pathSegments.firstOrNull() in listOf("live", "embed", "shorts") ->
                    uri.pathSegments.getOrNull(1)
                else -> null
            }
            id?.takeIf { it.matches(Regex("^[A-Za-z0-9_-]{11}$")) }
        } catch (_: Exception) { null }
    }

    private fun stopAudio() {
        try { audio?.stop() } catch (_: Exception) { }
        audio?.release()
        audio = null
    }

    override fun onDestroy() {
        stopAudio()
        youtubePlayer.destroy()
        super.onDestroy()
    }
}
