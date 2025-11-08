# SimpleMusicPlayer AI Coding Guide

## Architecture Overview

This is a **simple Android music player** built with **Kotlin** and **traditional Activity-based architecture**. The app demonstrates core Android patterns without complex frameworks like MVVM or Compose.

### Key Components
- `MainActivity`: Main player with MediaPlayer control and UI updates via Handler/Runnable pattern
- `SongListActivity`: Simple RecyclerView-based song browser with Activity result communication
- `MusicLibrary`: Static object providing hardcoded song data (no database/network layer)
- `Song`: Parcelable data class for cross-Activity communication
- `SongAdapter`: Standard RecyclerView.Adapter with lambda-based click handling

## Critical Patterns & Conventions

### MediaPlayer Lifecycle Management
- **Always call `releaseMediaPlayer()`** before creating new MediaPlayer instances
- Use `MediaPlayer.create()` pattern, not manual resource loading
- Handle `prepare()` failures in try-catch blocks and re-initialize on errors
- **Pause on `onPause()`**, release on `onDestroy()`

```kotlin
// Pattern: Safe MediaPlayer initialization
releaseMediaPlayer() // Always release first
mediaPlayer = MediaPlayer.create(this, song.resourceId)
```

### Handler-Based UI Updates
- Use `Handler(Looper.getMainLooper())` for seek bar updates
- **Always remove callbacks** in pause/stop/destroy methods
- Pattern: `handler.postDelayed(seekBarUpdater, 1000)` for 1-second intervals

### Activity Communication
- Use `startActivityForResult()` pattern (not newer contract APIs)
- Song selection returns `Parcelable` Song via Intent extras
- Constants defined in companion objects: `REQUEST_CODE_SELECT_SONG`, `EXTRA_SELECTED_SONG`

### Resource Management
- **Single audio file**: All songs reference `R.raw.music` (placeholder architecture)
- String resources use emoji prefixes: `🎵`, `▶️`, `⏸`, `🔊`
- Drawable naming: `bg_gradient`, `album_border`, `btn_bg` for consistent theming

## Build & Development

### Dependencies
- **Modern Android**: compileSdk 34, minSdk 25
- **Kotlin DSL**: Uses `build.gradle.kts` with version catalog (`libs.versions.toml`)
- **Parcelize**: Uses `kotlin-parcelize` plugin for data classes
- **Core libraries**: AppCompat, Material Design, RecyclerView, CardView

### Testing Setup
- Minimal testing: Only example unit tests (`ExampleUnitTest.kt`)
- **Pattern**: Add MediaPlayer testing with Robolectric for audio functionality
- **Pattern**: Add UI testing with Espresso for player controls

### UI Patterns
- **Linear layouts** with center gravity for main player
- **CardView + LinearLayout** for song list items  
- **Custom drawables** for gradients and borders instead of programmatic styling
- **SeekBar theming**: `progressTint="#FFBB00"`, `thumbTint="#FFFFFF"`

## Development Guidelines

### Adding New Songs
1. Add audio files to `app/src/main/res/raw/`
2. Update `MusicLibrary.getSongs()` with new Song objects
3. **Important**: All songs currently reference same `R.raw.music` file

### MediaPlayer State Management
- Check `mp.isPlaying` before all operations
- Use `IllegalStateException` and `IOException` catch blocks
- **Pattern**: Re-initialize player on any prepare/state errors

### Volume Control Integration
- Use `AudioManager.STREAM_MUSIC` for media volume
- **Pattern**: Sync SeekBar with system volume in `initializeVolumeControls()`
- Set volume without showing system UI: `setStreamVolume(stream, progress, 0)`

### String Formatting
- Time display: `formatTime()` uses `TimeUnit` for MM:SS format
- Dynamic strings: `getString(R.string.now_playing_format, song.title)`
- **Convention**: All UI text goes through string resources, even simple labels

## Common Tasks

### Adding New Activity
1. Create Activity class in `com.example.simplemusicplayer` package
2. Add to AndroidManifest.xml with `parentActivityName` for navigation
3. Use `startActivityForResult()` pattern for data exchange

### Extending Player Features
- **Current limitation**: Only basic play/pause/seek/volume controls
- **Add features**: Previous/Next navigation, playlist management, shuffle/repeat
- **MediaPlayer pattern**: Always check state before operations

### UI Customization  
- Modify gradient colors in `bg_gradient.xml`
- Album art styling via `album_border.xml` drawable
- **Pattern**: Use drawable resources instead of programmatic styling