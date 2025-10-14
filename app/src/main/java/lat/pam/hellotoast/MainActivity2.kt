package lat.pam.hellotoast

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity2 : AppCompatActivity() {

    private var mCount = 0
    private lateinit var mShowCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main2)

        mShowCount = findViewById(R.id.show_count)

        // Get count from intent as a default.
        mCount = intent.getIntExtra("count", 0)

        // Restore from saved instance state if it exists. This is more up-to-date.
        if (savedInstanceState != null) {
            mCount = savedInstanceState.getInt("count", mCount)
        }

        mShowCount.text = mCount.toString()

        val buttonCountUp = findViewById<Button>(R.id.button_count)
        val buttonToast = findViewById<Button>(R.id.button_toast)
        val buttonSwitchPage = findViewById<Button>(R.id.button_switchpage)
        val buttonBrowser = findViewById<Button>(R.id.button_browser)
        val buttonContacts = findViewById<Button>(R.id.button_contacts)
        val buttonLocation = findViewById<Button>(R.id.button_location)
        val buttonCamera = findViewById<Button>(R.id.button_camera)
        val buttonMicrophone = findViewById<Button>(R.id.button_microphone)

        buttonCountUp.setOnClickListener {
            mCount++
            Log.d("mCount", mCount.toString())
            mShowCount.text = mCount.toString()
        }

        buttonToast.setOnClickListener {
            val tulisan = mShowCount.text.toString()
            Toast.makeText(this, "Angka yang dimunculkan $tulisan", Toast.LENGTH_LONG).show()
        }

        buttonSwitchPage.setOnClickListener {
            // Finish this activity to return to the previous one, instead of creating a new MainActivity.
            finish()
        }

        buttonBrowser.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
            startActivity(intent)
        }

        buttonContacts.setOnClickListener {
            requestPermissionAndExecute(Manifest.permission.READ_CONTACTS, CONTACTS_PERMISSION_CODE) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("content://contacts/people/"))
                startActivity(intent)
            }
        }

        buttonLocation.setOnClickListener {
            requestPermissionAndExecute(Manifest.permission.ACCESS_FINE_LOCATION, LOCATION_PERMISSION_CODE) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=universitas+esa+unggul"))
                startActivity(intent)
            }
        }

        buttonCamera.setOnClickListener {
            requestPermissionAndExecute(Manifest.permission.CAMERA, CAMERA_PERMISSION_CODE) {
                val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                startActivity(intent)
            }
        }

        buttonMicrophone.setOnClickListener {
            requestPermissionAndExecute(Manifest.permission.RECORD_AUDIO, MICROPHONE_PERMISSION_CODE) {
                val intent = Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION)
                startActivity(intent)
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Save the current count to the bundle.
        outState.putInt("count", mCount)
    }

    private fun requestPermissionAndExecute(permission: String, requestCode: Int, action: () -> Unit) {
        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            action()
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(permission), requestCode)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            when (requestCode) {
                CAMERA_PERMISSION_CODE -> {
                    val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                    startActivity(intent)
                }
                CONTACTS_PERMISSION_CODE -> {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("content://contacts/people/"))
                    startActivity(intent)
                }
                LOCATION_PERMISSION_CODE -> {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=universitas+esa+unggul"))
                    startActivity(intent)
                }
                MICROPHONE_PERMISSION_CODE -> {
                    val intent = Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION)
                    startActivity(intent)
                }
            }
        } else {
            Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val CAMERA_PERMISSION_CODE = 100
        private const val CONTACTS_PERMISSION_CODE = 101
        private const val LOCATION_PERMISSION_CODE = 102
        private const val MICROPHONE_PERMISSION_CODE = 103
    }
}
