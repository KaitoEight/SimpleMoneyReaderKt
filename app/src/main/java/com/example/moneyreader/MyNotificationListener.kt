package com.example.moneyreader

import android.app.Notification
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale
import java.util.regex.Pattern

class MyNotificationListener : NotificationListenerService(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null

    override fun onCreate() {
        super.onCreate()
        // Khởi tạo TextToSpeech
        tts = TextToSpeech(this, this)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)

        // 1. Lấy nội dung thông báo
        val extras = sbn?.notification?.extras
        val title = extras?.getString(Notification.EXTRA_TITLE) ?: ""
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""

        // Lấy package name của app gửi thông báo (ví dụ: com.vcbs.mobile, com.mbmobile...)
        val packageName = sbn?.packageName ?: ""

        Log.d("MoneyReader", "App: $packageName | Title: $title | Text: $text")

        // 2. Lọc thông báo (Ví dụ: Chỉ đọc nếu có từ 'VND' hoặc '+' và từ các app ngân hàng cụ thể)
        // Bạn nên thêm điều kiện packageName == "package.cua.ngan.hang" để tránh đọc tin nhắn rác
        if (text.contains("VND") || text.contains("+")) {
            processMessage(text)
        }
    }

    private fun processMessage(message: String) {
        // 3. Dùng Regex để tách số tiền
        // Pattern này tìm chuỗi số có thể chứa dấu chấm hoặc phẩy, đi sau dấu + (thường thấy trong SMS bank)
        // Ví dụ tin nhắn: "TK 1234... +500,000VND..."
        val pattern = Pattern.compile("(\\+|So du)\\s?([0-9.,]+)")
        val matcher = pattern.matcher(message)

        if (matcher.find()) {
            // Lấy nhóm số tiền tìm được (ví dụ: 500,000)
            val amountRaw = matcher.group(2)

            // Làm sạch chuỗi để đọc dễ hơn (bỏ dấu chấm/phẩy nếu cần) hoặc đọc nguyên văn
            val textToSpeak = "Bạn vừa nhận được $amountRaw đồng"

            speakOut(textToSpeak)
        }
    }

    private fun speakOut(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            // Cấu hình tiếng Việt
            val result = tts?.setLanguage(Locale("vi", "VN"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "Ngôn ngữ không được hỗ trợ")
            }
        }
    }

    override fun onDestroy() {
        if (tts != null) {
            tts?.stop()
            tts?.shutdown()
        }
        super.onDestroy()
    }
}