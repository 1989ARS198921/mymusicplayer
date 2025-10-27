package com.example.mymusicplayer // ЗАМЕНИ НА СВОЙ ПАКЕТ!

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var songAdapter: SongAdapter
    private val songsList = mutableListOf<SongItem>()

    // --- Переменная для ExoPlayer ---
    private var player: ExoPlayer? = null
    // --- Конец добавления ---

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d("MainActivity", "Разрешение на чтение аудио получено.")
            loadSongs()
        } else {
            Log.e("MainActivity", "Разрешение на чтение аудио отклонено.")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.song_list_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(this)

        if (hasAudioPermission()) {
            loadSongs()
        } else {
            requestAudioPermission()
        }
    }

    private fun hasAudioPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_MEDIA_AUDIO
        ) == PackageManager.PERMISSION_GRANTED ||
                (android.os.Build.VERSION.SDK_INT <= android.os.Build.VERSION_CODES.S_V2 &&
                        ContextCompat.checkSelfPermission(
                            this,
                            Manifest.permission.READ_EXTERNAL_STORAGE
                        ) == PackageManager.PERMISSION_GRANTED)
    }

    private fun requestAudioPermission() {
        when {
            android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU -> {
                requestPermissionLauncher.launch(Manifest.permission.READ_MEDIA_AUDIO)
            }
            android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M -> {
                requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
    }

    private fun loadSongs() {
        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DURATION
        )

        val sortOrder = "${MediaStore.Audio.Media.DISPLAY_NAME} ASC"
        val cursor = contentResolver.query(uri, projection, null, null, sortOrder)

        songsList.clear()
        cursor?.use {
            val idColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val nameColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val artistColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val dataColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val durationColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)

            while (it.moveToNext()) {
                val id = it.getLong(idColumn)
                val name = it.getString(nameColumn)?.substringBeforeLast('.') ?: "Unknown"
                val artist = it.getString(artistColumn) ?: "Unknown"
                val data = it.getString(dataColumn) ?: ""
                val duration = it.getLong(durationColumn)

                songsList.add(SongItem(id, name, artist, data, duration))
            }
        }

        // --- Передаём playSong как функцию в onItemClick ---
        songAdapter = SongAdapter(songsList) { song ->
            Log.d("MainActivity", "Клик на песню: ${song.title}")
            playSong(song) // Вызываем функцию воспроизведения
        }
        recyclerView.adapter = songAdapter
    }

    // --- Функция для инициализации ExoPlayer ---
    private fun initializePlayer() {
        player = ExoPlayer.Builder(this).build()
        // Здесь можно настроить слушателей событий воспроизведения, если нужно
        // player?.addListener(playerListener)
    }
    // --- Конец добавления ---

    // --- Функция для воспроизведения песни ---
    private fun playSong(song: SongItem) {
        // Инициализируем плеер, если он ещё не создан
        if (player == null) {
            initializePlayer()
        }
        player?.let { exoPlayer ->
            // Создаём MediaItem из пути к файлу
            val mediaItem = MediaItem.fromUri(song.filePath) // filePath из SongItem
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare() // Подготовка к воспроизведению
            exoPlayer.play()    // Начать воспроизведение
        }
    }
    // --- Конец добавления ---

    // --- Функция для освобождения ExoPlayer ---
    private fun releasePlayer() {
        player?.let { exoPlayer ->
            exoPlayer.release() // Освобождаем ресурсы
            player = null
        }
    }
    // --- Конец добавления ---

    // --- Управление жизненным циклом ---
    override fun onStart() {
        super.onStart()
        // Если активность снова становится видимой, можно возобновить воспроизведение
        // if (playWhenReady) {
        //     initializePlayer()
        //     player?.play()
        // }
    }

    override fun onStop() {
        super.onStop()
        // Когда активность становится невидимой, освобождаем ресурсы
        // playWhenReady = player?.playWhenReady ?: false // Сохранить состояние воспроизведения (опционально)
        releasePlayer()
    }
    // --- Конец добавления ---
}