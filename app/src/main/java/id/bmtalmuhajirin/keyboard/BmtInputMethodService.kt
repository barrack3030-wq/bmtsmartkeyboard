package id.bmtalmuhajirin.keyboard

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.text.InputType

class BmtInputMethodService : InputMethodService() {
    private var upperCase = false
    private lateinit var keyboardRoot: LinearLayout

    override fun onCreateInputView(): View {
        keyboardRoot = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(4, 6, 4, 8)
            setBackgroundColor(Color.rgb(233, 245, 235))
        }
        keyboardRoot.addView(TextView(this).apply {
            text = "BMT AL-MUHAJIRIN  •  Amanah dan Profesional"
            textSize = 12f
            setTextColor(Color.rgb(15, 77, 46))
            gravity = Gravity.CENTER
            setPadding(4, 8, 4, 8)
            setTypeface(null, Typeface.BOLD)
        })
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        toolbar.addView(toolButton("ABC") { renderKeyboard() })
        toolbar.addView(toolButton("Pesan") { showTemplates() })
        toolbar.addView(toolButton("Hitung") { showCalculator() })
        toolbar.addView(toolButton("Produk") { showProducts() })
        keyboardRoot.addView(toolbar)
        renderKeyboard()
        return keyboardRoot
    }

    private fun renderKeyboard() {
        if (!::keyboardRoot.isInitialized) return
        while (keyboardRoot.childCount > 2) keyboardRoot.removeViewAt(2)
        val rows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
        rows.forEachIndexed { index, row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            if (index == 2) line.addView(keyButton("⇧") {
                upperCase = !upperCase
                renderKeyboard()
            }, weight = 1.25f)
            row.forEach { char ->
                val label = if (upperCase) char.uppercaseChar().toString() else char.toString()
                line.addView(keyButton(label) {
                    commit(label)
                    if (upperCase) { upperCase = false; renderKeyboard() }
                }, weight = 1f)
            }
            if (index == 2) line.addView(keyButton("⌫") {
                currentInputConnection?.deleteSurroundingText(1, 0)
            }, weight = 1.25f)
            keyboardRoot.addView(line)
        }
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        bottom.addView(keyButton("?123") { commit("?123") }, weight = 1.3f)
        bottom.addView(keyButton(",") { commit(",") }, weight = 0.8f)
        bottom.addView(keyButton("Spasi") { commit(" ") }, weight = 3.5f)
        bottom.addView(keyButton(".") { commit(".") }, weight = 0.8f)
        bottom.addView(keyButton("↵") { currentInputConnection?.commitText("\n", 1) }, weight = 1.2f)
        keyboardRoot.addView(bottom)
    }

    private fun toolButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 11f
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(15, 77, 46))
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(0, 42, 1f).apply { setMargins(2, 2, 2, 5) }
    }

    private fun keyButton(label: String, action: () -> Unit, weight: Float = 1f) = Button(this).apply {
        text = label
        textSize = if (label.length > 2) 11f else 17f
        isAllCaps = false
        setTextColor(Color.rgb(25, 35, 28))
        setBackgroundColor(Color.WHITE)
        setPadding(0, 0, 0, 0)
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(0, 48, weight).apply { setMargins(2, 3, 2, 3) }
    }

    private fun commit(text: String) { currentInputConnection?.commitText(text, 1) }

    private fun showTemplates() {
        val names = arrayOf("Salam pembuka", "Penawaran pembiayaan", "Penawaran simpanan", "Follow-up calon anggota", "Pengingat angsuran", "Terima kasih")
        val messages = arrayOf(
            "Assalamu'alaikum warahmatullahi wabarakatuh. Perkenalkan, kami dari BMT Al-Muhajirin. Ada yang bisa kami bantu?",
            "Assalamu'alaikum Bapak/Ibu. BMT Al-Muhajirin menyediakan layanan pembiayaan untuk membantu kebutuhan usaha dan keluarga. Silakan hubungi kami untuk informasi lebih lanjut.",
            "Mari merencanakan keuangan bersama BMT Al-Muhajirin melalui layanan simpanan yang amanah dan profesional. Silakan hubungi kami untuk informasi produk.",
            "Assalamu'alaikum Bapak/Ibu. Izin menindaklanjuti informasi layanan BMT Al-Muhajirin yang sebelumnya kami sampaikan. Apakah ada hal yang ingin ditanyakan?",
            "Assalamu'alaikum Bapak/Ibu. Kami mengingatkan dengan hormat mengenai jadwal angsuran BMT. Jika sudah melakukan pembayaran, pesan ini dapat diabaikan. Terima kasih.",
            "Terima kasih telah menghubungi BMT Al-Muhajirin. Semoga layanan kami dapat memberikan manfaat. Amanah dan Profesional."
        )
        AlertDialog.Builder(this).setTitle("Template Resmi BMT")
            .setItems(names) { _, which -> commit(messages[which]) }
            .setNegativeButton("Tutup", null).show()
    }

    private fun showProducts() {
        val names = arrayOf("Simpanan", "Pembiayaan", "Qardhul Hasan")
        val details = arrayOf(
            "BMT Al-Muhajirin menyediakan layanan simpanan untuk membantu anggota merencanakan keuangan. Hubungi kantor BMT untuk mengetahui pilihan produk dan ketentuannya.",
            "BMT Al-Muhajirin menyediakan layanan pembiayaan sesuai ketentuan produk. Silakan konsultasikan kebutuhan dan persyaratan kepada petugas kami.",
            "Qardhul Hasan merupakan pinjaman kebajikan tanpa imbalan. Silakan hubungi petugas BMT untuk informasi ketentuan dan ketersediaannya."
        )
        AlertDialog.Builder(this).setTitle("Informasi Produk BMT")
            .setItems(names) { _, which -> commit(details[which]) }
            .setNegativeButton("Tutup", null).show()
    }

    private fun showCalculator() {
        val amount = EditText(this).apply {
            hint = "Pokok pembiayaan (contoh 10000000)"
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        val rate = EditText(this).apply {
            hint = "Margin per bulan (%)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText("2")
        }
        val months = EditText(this).apply {
            hint = "Tenor dalam bulan (contoh 12)"
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 8, 24, 0)
            addView(amount); addView(rate); addView(months)
        }
        AlertDialog.Builder(this).setTitle("Kalkulator Simulasi").setView(form)
            .setPositiveButton("Hitung") { _, _ ->
                val principal = amount.text.toString().toDoubleOrNull() ?: 0.0
                val percent = rate.text.toString().toDoubleOrNull() ?: 0.0
                val term = months.text.toString().toIntOrNull() ?: 0
                if (principal > 0 && term > 0) {
                    val total = principal + principal * percent / 100.0 * term
                    val installment = total / term
                    val result = "Simulasi pembiayaan BMT\nPokok: " + rupiah(principal) +
                        "\nMargin: " + percent + "% per bulan\nTenor: " + term +
                        " bulan\nTotal: " + rupiah(total) +
                        "\nAngsuran per bulan: " + rupiah(installment)
                    commit(result)
                }
            }.setNegativeButton("Batal", null).show()
    }

    private fun rupiah(value: Double): String =
        "Rp" + String.format("%,.0f", value).replace(",", ".")

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (::keyboardRoot.isInitialized) renderKeyboard()
    }
}
