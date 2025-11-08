package com.example.simplemusicplayer

import androidx.appcompat.app.AppCompatActivity
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import java.io.IOException
import java.util.Locale
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var btnPlay: Button
    private lateinit var btnRestart: Button
    private lateinit var btnStop: Button
    private lateinit var btnSongList: Button
    private lateinit var timeText: TextView
    private lateinit var songTitle: TextView
    private lateinit var seekBar: SeekBar
    private lateinit var volumeSeekBar: SeekBar
    private var mediaPlayer: MediaPlayer? = null
    private lateinit var audioManager: AudioManager
    private val handler = Handler(Looper.getMainLooper())
    private var currentSong: Song? = null

    private val seekBarUpdater = object : Runnable {
        override fun run() {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    val currentPosition = mp.currentPosition
                    seekBar.progress = currentPosition
                    timeText.text = getString(
                        R.string.time_format,
                        formatTime(currentPosition),
                        formatTime(mp.duration)
                    )
                    handler.postDelayed(this, 1000)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize Views
        btnPlay = findViewById(R.id.btnPlay)
        btnRestart = findViewById(R.id.btnRestart)
        btnStop = findViewById(R.id.btnStop)
        btnSongList = findViewById(R.id.btnSongList)
        songTitle = findViewById(R.id.songTitle)
        timeText = findViewById(R.id.timeText)
        seekBar = findViewById(R.id.seekBar)
        volumeSeekBar = findViewById(R.id.volumeSeekBar)

        // Initialize with first song from library
        currentSong = MusicLibrary.getSongs().firstOrNull()
        updateSongInfo()

        initializeVolumeControls()
        setupClickListeners()
        setupSeekBarListeners()
    }

    private fun initializePlayer() {
        releaseMediaPlayer() // Release any old player first
        
        currentSong?.let { song ->
            mediaPlayer = MediaPlayer.create(this, song.resourceId)

            mediaPlayer?.let { mp ->
                btnPlay.setText(R.string.play_button_label)
                seekBar.progress = 0
                seekBar.max = mp.duration
                timeText.text = getString(
                    R.string.time_format,
                    "00:00",
                    formatTime(mp.duration)
                )

                mp.setOnCompletionListener {
                    btnPlay.setText(R.string.play_button_label)
                    seekBar.progress = mp.duration
                    handler.removeCallbacks(seekBarUpdater)
                }
            } ?: run {
                Toast.makeText(this, R.string.error_music_file, Toast.LENGTH_SHORT).show()
                btnPlay.isEnabled = false
                btnRestart.isEnabled = false
                btnStop.isEnabled = false
            }
        }
    }

    private fun initializeVolumeControls() {
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)

        volumeSeekBar.max = maxVolume
        volumeSeekBar.progress = currentVolume

        volumeSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, progress, 0)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupClickListeners() {
        btnPlay.setOnClickListener {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    pauseMusic()
                } else {
                    playMusic()
                }
            }
        }

        btnRestart.setOnClickListener {
            mediaPlayer?.let { mp ->
                mp.seekTo(0)
                if (!mp.isPlaying) {
                    playMusic()
                }
            }
        }

        btnStop.setOnClickListener { stopMusic() }
        
        btnSongList.setOnClickListener {
            val intent = Intent(this, SongListActivity::class.java)
            startActivityForResult(intent, SongListActivity.REQUEST_CODE_SELECT_SONG)
        }
    }

    private fun setupSeekBarListeners() {
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    mediaPlayer?.seekTo(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) {
                        handler.removeCallbacks(seekBarUpdater)
                    }
                }
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) {
                        handler.post(seekBarUpdater)
                    }
                }
            }
        })
    }

    private fun playMusic() {
        mediaPlayer?.let { mp ->
            mp.start()
            btnPlay.setText(R.string.pause_button)
            handler.post(seekBarUpdater)
        }
    }

    private fun pauseMusic() {
        mediaPlayer?.let { mp ->
            mp.pause()
            btnPlay.setText(R.string.play_button_label)
            handler.removeCallbacks(seekBarUpdater)
        }
    }

    private fun stopMusic() {
        mediaPlayer?.let { mp ->
            if (mp.isPlaying) {
                mp.stop()
            }
            try {
                mp.prepare() // Re-prepare the player for next use
                mp.seekTo(0)
                seekBar.progress = 0
                btnPlay.setText(R.string.play_button_label)
                handler.removeCallbacks(seekBarUpdater)
            } catch (e: IOException) {
                Log.e("SimpleMusicPlayer", "Error on prepare after stop", e)
                initializePlayer() // If prepare fails, re-initialize everything
            } catch (e: IllegalStateException) {
                Log.e("SimpleMusicPlayer", "Error on prepare after stop", e)
                initializePlayer() // If prepare fails, re-initialize everything
            }
        }
    }

    private fun formatTime(millis: Int): String {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis.toLong())
        val seconds = TimeUnit.MILLISECONDS.toSeconds(millis.toLong()) - TimeUnit.MINUTES.toSeconds(minutes)
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }

    override fun onResume() {
        super.onResume()
        initializePlayer() // Initialize player when the app is visible
    }

    override fun onPause() {
        super.onPause()
        mediaPlayer?.let { mp ->
            if (mp.isPlaying) {
                pauseMusic() // Pause music if user leaves the app
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        releaseMediaPlayer() // Clean up all resources
    }

    private fun releaseMediaPlayer() {
        mediaPlayer?.let { mp ->
            handler.removeCallbacks(seekBarUpdater)
            mp.release()
            mediaPlayer = null
        }
    }

    private fun updateSongInfo() {
        currentSong?.let { song ->
            songTitle.text = getString(R.string.now_playing_format, song.title)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SongListActivity.REQUEST_CODE_SELECT_SONG && resultCode == Activity.RESULT_OK) {
            data?.getParcelableExtra<Song>(SongListActivity.EXTRA_SELECTED_SONG)?.let { selectedSong ->
                currentSong = selectedSong
                updateSongInfo()
                initializePlayer()
            }
        }
    }
}