package com.example.moneyreader

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        checkNotificationPermission()
    }

    private fun checkNotificationPermission() {
        // Kiểm tra xem quyền đã được cấp chưa
        val enabledListeners = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        val packageName = packageName

        if (enabledListeners == null || !enabledListeners.contains(packageName)) {
            // Chưa cấp quyền -> Mở cài đặt
            Toast.makeText(this, "Vui lòng cấp quyền truy cập thông báo!", Toast.LENGTH_LONG).show()
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            startActivity(intent)
        } else {
            Toast.makeText(this, "Đã sẵn sàng nghe thông báo tiền về!", Toast.LENGTH_SHORT).show()
        }
    }
}