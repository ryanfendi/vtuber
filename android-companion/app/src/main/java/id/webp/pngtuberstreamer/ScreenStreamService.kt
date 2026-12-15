package id.webp.pngtuberstreamer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import android.content.pm.ServiceInfo
import com.pedro.common.ConnectChecker
import com.pedro.encoder.input.sources.audio.MicrophoneSource
import com.pedro.encoder.input.sources.video.NoVideoSource
import com.pedro.encoder.input.sources.video.ScreenSource
import com.pedro.library.generic.GenericStream

class ScreenStreamService : Service(), ConnectChecker {
  companion object {
    const val ACTION_START = "id.webp.pngtuberstreamer.START"
    const val ACTION_STOP = "id.webp.pngtuberstreamer.STOP"
    const val EXTRA_RESULT_CODE = "projection_result"
    const val EXTRA_RESULT_DATA = "projection_data"
    const val EXTRA_ENDPOINT = "stream_endpoint"
    private const val CHANNEL_ID = "pngtuber_stream"
    private const val NOTIFICATION_ID = 4127
  }

  private var stream: GenericStream? = null
  private var projection: MediaProjection? = null

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == ACTION_STOP) {
      stopStreaming()
      return START_NOT_STICKY
    }
    if (intent?.action != ACTION_START) return START_NOT_STICKY

    createNotificationChannel()
    ServiceCompat.startForeground(this, NOTIFICATION_ID, notification("Menyiapkan encoder…"), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
    try {
      val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, 0)
      val data = if (Build.VERSION.SDK_INT >= 33) {
        intent.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
      } else {
        @Suppress("DEPRECATION")
        intent.getParcelableExtra(EXTRA_RESULT_DATA) as? Intent
      }
      val endpoint = intent.getStringExtra(EXTRA_ENDPOINT).orEmpty()
      require(endpoint.startsWith("rtmp://") || endpoint.startsWith("rtmps://")) {
        "URL harus diawali rtmp:// atau rtmps://"
      }
      require(data != null) { "Izin berbagi layar tidak tersedia" }

      val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
      projection = manager.getMediaProjection(resultCode, data!!)
      val encoder = GenericStream(this, this, NoVideoSource(), MicrophoneSource())
      check(encoder.prepareVideo(720, 1280, 2_000_000, rotation = 0)) { "Persiapan video gagal" }
      check(encoder.prepareAudio(44_100, true, 128_000, echoCanceler = true, noiseSuppressor = true)) {
        "Persiapan audio gagal"
      }
      encoder.changeVideoSource(ScreenSource(applicationContext, projection!!))
      encoder.getGlInterface().setForceRender(true, 30)
      stream = encoder
      encoder.startStream(endpoint)
      updateNotification("Menghubungkan ke server live…")
    } catch (e: Exception) {
      updateNotification("Gagal memulai: ${e.message ?: "kesalahan encoder"}")
      stopStreaming()
    }
    return START_NOT_STICKY
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = getSystemService(NotificationManager::class.java)
      manager.createNotificationChannel(
        NotificationChannel(CHANNEL_ID, "PNGTuber Live", NotificationManager.IMPORTANCE_LOW)
      )
    }
  }

  private fun notification(message: String): Notification =
    NotificationCompat.Builder(this, CHANNEL_ID)
      .setSmallIcon(android.R.drawable.presence_video_online)
      .setContentTitle("PNGTuber Streamer")
      .setContentText(message)
      .setOngoing(true)
      .build()

  private fun updateNotification(message: String) {
    getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification(message))
  }

  private fun stopStreaming() {
    stream?.let {
      if (it.isStreaming) it.stopStream()
      it.release()
    }
    stream = null
    projection?.stop()
    projection = null
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
      stopForeground(STOP_FOREGROUND_REMOVE)
    } else {
      @Suppress("DEPRECATION")
      stopForeground(true)
    }
    stopSelf()
  }

  override fun onDestroy() {
    stopStreaming()
    super.onDestroy()
  }

  override fun onConnectionStarted(url: String) { updateNotification("Menghubungkan…") }
  override fun onConnectionSuccess() { updateNotification("LIVE • koneksi berhasil") }
  override fun onConnectionFailed(reason: String) { updateNotification("Koneksi gagal: $reason"); stopStreaming() }
  override fun onNewBitrate(bitrate: Long) { updateNotification("LIVE • ${bitrate / 1000} kbps") }
  override fun onDisconnect() { updateNotification("Koneksi terputus"); stopStreaming() }
  override fun onAuthError() { updateNotification("Stream key ditolak"); stopStreaming() }
  override fun onAuthSuccess() { updateNotification("Autentikasi berhasil") }
}
