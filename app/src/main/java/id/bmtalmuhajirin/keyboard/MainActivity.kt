package id.bmtalmuhajirin.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 40, 28, 28)
            setBackgroundColor(Color.rgb(233, 245, 235))
        }
        root.addView(TextView(this).apply {
            text = "BMT SMART KEYBOARD"
            textSize = 24f
            setTextColor(Color.rgb(15, 77, 46))
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = "Amanah dan Profesional\nKeyboard khusus tenaga marketing BMT Al-Muhajirin"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.DKGRAY)
            setPadding(0, 12, 0, 28)
        })
        root.addView(actionButton("1. Aktifkan BMT Smart Keyboard") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        root.addView(actionButton("2. Pilih sebagai keyboard aktif") {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        })
        root.addView(actionButton("Cara menggunakan") {
            android.app.AlertDialog.Builder(this)
                .setTitle("BMT Smart Keyboard")
                .setMessage("Aktifkan keyboard melalui pengaturan Android, lalu pilih BMT Smart Keyboard saat mengetik di WhatsApp atau aplikasi lain. Gunakan toolbar untuk membuka template dan kalkulator.")
                .setPositiveButton("Mengerti", null).show()
        })
        setContentView(root)
    }

    private fun actionButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(15, 77, 46))
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 8, 0, 8) }
    }
}
