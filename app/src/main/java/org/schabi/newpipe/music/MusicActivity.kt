package org.schabi.newpipe.music

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import kotlinx.coroutines.withContext
import org.schabi.newpipe.download.DownloadDialog
import org.schabi.newpipe.music.model.MusicTrack
import org.schabi.newpipe.music.ui.MusicApp
import org.schabi.newpipe.music.viewmodel.MusicViewModel
import org.schabi.newpipe.util.ExtractorHelper

class MusicActivity : AppCompatActivity() {

    private val viewModel: MusicViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        handleIncomingIntent(intent)

        setContent {
            MusicApp(
                viewModel = viewModel,
                onDownloadTrack = { track -> launchDownloadDialog(track) }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onStart() {
        super.onStart()
        viewModel.bindPlayer()
    }

    override fun onStop() {
        super.onStop()
        viewModel.unbindPlayer()
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_OPEN_NOW_PLAYING, false) == true) {
            viewModel.setNowPlayingExpanded(true)
        }
    }

    private fun launchDownloadDialog(track: MusicTrack) {
        lifecycleScope.launch {
            val streamInfo = withContext(Dispatchers.IO) {
                runCatching {
                    ExtractorHelper.getStreamInfo(track.serviceId, track.url, false).await()
                }.getOrNull()
            }
            if (streamInfo != null && !isFinishing && !isDestroyed) {
                DownloadDialog(this@MusicActivity, streamInfo)
                    .show(supportFragmentManager, "DownloadDialog")
            } else {
                Toast.makeText(
                    this@MusicActivity,
                    "Unable to load stream info for download",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    companion object {
        const val EXTRA_OPEN_NOW_PLAYING = "open_now_playing"
    }
}
