package com.example.simplemusicplayer

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SongListActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_SELECTED_SONG = "selected_song"
        const val REQUEST_CODE_SELECT_SONG = 1001
    }

    private lateinit var recyclerViewSongs: RecyclerView
    private lateinit var btnBack: Button
    private lateinit var songAdapter: SongAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_song_list)

        initializeViews()
        setupRecyclerView()
        setupClickListeners()
    }

    private fun initializeViews() {
        recyclerViewSongs = findViewById(R.id.recyclerViewSongs)
        btnBack = findViewById(R.id.btnBack)
    }

    private fun setupRecyclerView() {
        val songs = MusicLibrary.getSongs()
        
        songAdapter = SongAdapter(songs) { selectedSong ->
            // Return the selected song to MainActivity
            val resultIntent = Intent().apply {
                putExtra(EXTRA_SELECTED_SONG, selectedSong)
            }
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }

        recyclerViewSongs.apply {
            layoutManager = LinearLayoutManager(this@SongListActivity)
            adapter = songAdapter
        }
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            finish()
        }
    }
}