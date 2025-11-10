package com.example.it4785_android_0411_ex1

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var spinnerFrom: Spinner
    private lateinit var spinnerTo: Spinner
    private lateinit var editTextFrom: EditText
    private lateinit var editTextTo: EditText

    private var isUpdating = false

    // Formatter để hiển thị số với dấu phẩy
    private val decimalFormat: DecimalFormat by lazy {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = ','
            decimalSeparator = '.'
        }
        DecimalFormat("#,##0.####", symbols).apply {
            isGroupingUsed = true
        }
    }

    // Tỷ giá so với USD (1 USD = x đơn vị tiền tệ khác)
    private val exchangeRates = mapOf(
        "USD - Đô la Mỹ" to 1.0,
        "EUR - Euro" to 0.92,
        "GBP - Bảng Anh" to 0.79,
        "JPY - Yên Nhật" to 149.50,
        "CNY - Nhân dân tệ" to 7.24,
        "KRW - Won Hàn Quốc" to 1320.50,
        "VND - Việt Nam Đồng" to 24500.0,
        "THB - Baht Thái Lan" to 35.20,
        "SGD - Đô la Singapore" to 1.34,
        "AUD - Đô la Úc" to 1.53,
        "CAD - Đô la Canada" to 1.38,
        "CHF - Franc Thụy Sĩ" to 0.88
    )

    private val currencies = exchangeRates.keys.toList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Khởi tạo views
        spinnerFrom = findViewById(R.id.spinnerFrom)
        spinnerTo = findViewById(R.id.spinnerTo)
        editTextFrom = findViewById(R.id.editTextFrom)
        editTextTo = findViewById(R.id.editTextTo)

        // Thiết lập adapter cho Spinners
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerFrom.adapter = adapter
        spinnerTo.adapter = adapter

        // Đặt giá trị mặc định
        spinnerFrom.setSelection(0) // USD
        spinnerTo.setSelection(6) // VND

        // Lắng nghe sự kiện thay đổi spinner
        spinnerFrom.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val cleanString = editTextFrom.text.toString().replace(",", "")
                convertCurrency(true, cleanString)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerTo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val cleanString = editTextFrom.text.toString().replace(",", "")
                convertCurrency(true, cleanString)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Lắng nghe sự kiện thay đổi EditText From
        editTextFrom.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (!isUpdating) {
                    // Xóa dấu phẩy trước khi chuyển đổi
                    val cleanString = s.toString().replace(",", "")
                    convertCurrency(true, cleanString)
                }
            }
        })

        // Lắng nghe sự kiện thay đổi EditText To
        editTextTo.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (!isUpdating) {
                    // Xóa dấu phẩy trước khi chuyển đổi
                    val cleanString = s.toString().replace(",", "")
                    convertCurrency(false, cleanString)
                }
            }
        })
    }

    private fun convertCurrency(fromSourceToTarget: Boolean, amountString: String = "") {
        try {
            if (fromSourceToTarget) {
                // Chuyển đổi từ EditText From sang EditText To
                val amountStr = if (amountString.isNotEmpty()) amountString else editTextFrom.text.toString().replace(",", "")
                if (amountStr.isEmpty()) {
                    isUpdating = true
                    editTextTo.setText("")
                    isUpdating = false
                    return
                }

                val amount = amountStr.toDoubleOrNull() ?: return
                val fromCurrency = currencies[spinnerFrom.selectedItemPosition]
                val toCurrency = currencies[spinnerTo.selectedItemPosition]

                val fromRate = exchangeRates[fromCurrency] ?: 1.0
                val toRate = exchangeRates[toCurrency] ?: 1.0

                // Chuyển đổi: amount -> USD -> target currency
                val result = (amount / fromRate) * toRate

                isUpdating = true
                editTextTo.setText(decimalFormat.format(result))
                isUpdating = false
            } else {
                // Chuyển đổi từ EditText To sang EditText From
                val amountStr = if (amountString.isNotEmpty()) amountString else editTextTo.text.toString().replace(",", "")
                if (amountStr.isEmpty()) {
                    isUpdating = true
                    editTextFrom.setText("")
                    isUpdating = false
                    return
                }

                val amount = amountStr.toDoubleOrNull() ?: return
                val fromCurrency = currencies[spinnerFrom.selectedItemPosition]
                val toCurrency = currencies[spinnerTo.selectedItemPosition]

                val fromRate = exchangeRates[fromCurrency] ?: 1.0
                val toRate = exchangeRates[toCurrency] ?: 1.0

                // Chuyển đổi ngược: amount -> USD -> source currency
                val result = (amount / toRate) * fromRate

                isUpdating = true
                editTextFrom.setText(decimalFormat.format(result))
                isUpdating = false
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}