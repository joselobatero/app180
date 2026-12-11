package com.example.app180.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast

object MusicIntegrationHelper {

    enum class MusicPlatform {
        SPOTIFY, APPLE_MUSIC, YOUTUBE_MUSIC
    }

    /**
     * Attempts to open the user's preferred music platform to play their selected rescue song.
     * @param context The application or activity context.
     * @param platform The preferred music platform.
     * @param songUri The specific URI or URL of the song/playlist. 
     *                (e.g., spotify:track:4cOdK2wGLETKBW3PvgPWqT or https://music.youtube.com/watch?v=...)
     */
    fun playRescueSong(context: Context, platform: MusicPlatform, songUri: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(songUri)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

        // Try to force the intent to open in the specific app if possible
        when (platform) {
            MusicPlatform.SPOTIFY -> intent.setPackage("com.spotify.music")
            MusicPlatform.APPLE_MUSIC -> intent.setPackage("com.apple.android.music")
            MusicPlatform.YOUTUBE_MUSIC -> intent.setPackage("com.google.android.apps.youtube.music")
        }

        try {
            context.startActivity(intent)
            Log.d("MusicIntegration", "Lanzando música en $platform")
        } catch (e: Exception) {
            Log.e("MusicIntegration", "La aplicación $platform no está instalada. Abriendo en el navegador...")
            
            // Fallback: If the specific app is not installed, remove the package restriction and try again (opens browser)
            intent.setPackage(null)
            try {
                context.startActivity(intent)
            } catch (fallbackEx: Exception) {
                Log.e("MusicIntegration", "No se pudo abrir la canción en ninguna aplicación.", fallbackEx)
                // En un entorno real, podríamos reproducir un MP3 local de respaldo aquí.
            }
        }
    }
}
