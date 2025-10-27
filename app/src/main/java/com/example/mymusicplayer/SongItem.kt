package com.example.mymusicplayer // ЗАМЕНИ НА СВОЙ ПАКЕТ!

data class SongItem(
    val id: Long, // Уникальный ID песни из медиа-стора
    val title: String,
    val artist: String,
    val filePath: String, // Путь к файлу - теперь с именем
    val duration: Long // Длительность в миллисекундах
)