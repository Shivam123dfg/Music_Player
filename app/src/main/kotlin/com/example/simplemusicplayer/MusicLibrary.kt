package com.example.simplemusicplayer

object MusicLibrary {
    fun getSongs(): List<Song> {
        return listOf(
            Song(1, "Melody of Dreams", "Luna Artist", "3:45", R.raw.music),
            Song(2, "Rhythm of the Night", "Stellar Band", "4:12", R.raw.music),
            Song(3, "Echoes of Tomorrow", "Future Sound", "3:28", R.raw.music),
            Song(4, "Dancing Lights", "Neon Collective", "4:01", R.raw.music),
            Song(5, "Whispers in the Wind", "Gentle Waves", "3:53", R.raw.music),
            Song(6, "Electric Symphony", "Digital Orchestra", "5:15", R.raw.music),
            Song(7, "Midnight Serenade", "Moonlight Trio", "4:07", R.raw.music),
            Song(8, "Ocean Breeze", "Coastal Vibes", "3:39", R.raw.music),
            Song(9, "Golden Hour", "Sunset Dreams", "4:23", R.raw.music),
            Song(10, "City Lights", "Urban Pulse", "3:51", R.raw.music)
        )
    }
    
    fun getSongById(id: Int): Song? {
        return getSongs().find { it.id == id }
    }
}