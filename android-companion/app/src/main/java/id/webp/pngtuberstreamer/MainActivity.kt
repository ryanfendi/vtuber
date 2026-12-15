package id.webp.pngtuberstreamer

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
  private lateinit var endpoint: EditText
  private lateinit var status: TextView
  private lateinit var streamButton: Button
  private var streaming = false

  private val micPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
    if (granted) requestScreenCapture() else status.text = "Izin mikrofon diperlukan."
  }
  private val capturePermission = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
    val data = result.data
    if (result.resultCode == Activity.RESULT_OK && data != null) {
      val start = Intent(this, ScreenStreamService::class.java).apply {
        action = ScreenStreamService.ACTION_START
        putExtra(ScreenStreamService.EXTRA_RESULT_CODE, result.resultCode)
        putExtra(ScreenStreamService.EXTRA_RESULT_DATA, data)
        putExtra(ScreenStreamService.EXTRA_ENDPOINT, endpoint.text.toString().trim())
      }
      ContextCompat.startForegroundService(this, start)
      streaming = true
      streamButton.text = "Hentikan siaran"
      status.text = "Siaran dimulai. Periksa status koneksi pada notifikasi."
    } else status.text = "Izin berbagi layar dibatalkan."
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    val root = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      setPadding(28, 32, 28, 24)
      setBackgroundColor(0xFF171522.toInt())
    }
    root.addView(TextView(this).apply {
      text = "✦ PNGTuber Streamer"
      textSize = 25f
      setTextColor(0xFFFFFFFF.toInt())
    })
    root.addView(TextView(this).apply {
      text = "Android RTMP / RTMPS • Siaran layar + mikrofon"
      textSize = 14f
      setTextColor(0xFFCEB9E8.toInt())
      setPadding(0, 8, 0, 18)
    })
    endpoint = EditText(this).apply {
      hint = "rtmps://server/app/STREAM_KEY"
      setSingleLine(true)
      textSize = 14f
    }
    root.addView(endpoint, LinearLayout.LayoutParams(-1, -2))
    root.addView(TextView(this).apply {
      text = "Tempel URL lengkap dari YouTube atau TikTok. Stream key adalah rahasia dan tidak disimpan aplikasi."
      textSize = 13f
      setTextColor(0xFFBEB8C9.toInt())
      setPadding(0, 8, 0, 18)
    })
    streamButton = Button(this).apply {
      text = "Mulai siaran layar"
      setOnClickListener {
        if (streaming) {
          startService(Intent(this@MainActivity, ScreenStreamService::class.java).setAction(ScreenStreamService.ACTION_STOP))
          streaming = false
          text = "Mulai siaran layar"
          status.text = "Siaran dihentikan."
        } else if (endpoint.text.toString().trim().isBlank()) {
          status.text = "Masukkan URL RTMP/RTMPS."
        } else if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
          micPermission.launch(Manifest.permission.RECORD_AUDIO)
        } else requestScreenCapture()
      }
    }
    root.addView(streamButton, LinearLayout.LayoutParams(-1, -2))
    root.addView(Button(this).apply {
      text = "Buka PNGTuber Live Studio"
      setOnClickListener { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://pngtuber.web.id/#live"))) }
    }, LinearLayout.LayoutParams(-1, -2))
    status = TextView(this).apply {
      text = "Siap. Buka Live Studio dan siapkan fullscreen sebelum mulai."
      textSize = 14f
      setTextColor(0xFFFFFFFF.toInt())
      setPadding(0, 18, 0, 0)
    }
    root.addView(status)
    root.addView(TextView(this).apply {
      text = "Peringatan: Android akan membagikan seluruh layar, termasuk notifikasi yang muncul. Aktifkan Jangan Ganggu dan sembunyikan notifikasi sebelum siaran. TikTok hanya dapat digunakan bila akun menyediakan URL RTMP dan stream key."
      textSize = 12f
      setTextColor(0xFFAAA4B5.toInt())
      setPadding(0, 20, 0, 0)
    })
    setContentView(root)
  }

  private fun requestScreenCapture() {
    val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
    capturePermission.launch(manager.createScreenCaptureIntent())
  }
}
