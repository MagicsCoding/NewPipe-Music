package org.schabi.newpipe.music

import android.os.Bundle
import android.widget.Toast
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
import org.schabi.newpipe.util.NavigationHelper

class MusicActivity : AppCompatActivity() {

    private val viewModel: MusicViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MusicApp(
                viewModel = viewModel,
                onDownloadTrack = { track -> launchDownloadDialog(track) },
                onOpenChannel = { serviceId, url, name ->
                    NavigationHelper.openChannelFragmentUsingIntent(this, serviceId, url, name)
                }
            )
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.bindPlayer()
    }

    override fun onStop() {
        super.onStop()
        viewModel.unbindPlayer()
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
}
