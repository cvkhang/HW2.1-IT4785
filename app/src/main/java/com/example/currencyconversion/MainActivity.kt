package com.example.currencyconversion

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import com.google.android.material.button.MaterialButton
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var spinnerFrom: Spinner
    private lateinit var spinnerTo: Spinner
    private lateinit var editTextFrom: EditText
    private lateinit var editTextTo: EditText
    private lateinit var btnSwap: MaterialButton

    private var isUpdatingFrom = false
    private var isUpdatingTo = false

    // Danh sách các loại tiền tệ
    private val currencies = listOf(
        "USD", "EUR", "GBP", "JPY", "CNY", 
        "VND", "KRW", "AUD", "CAD", "CHF", 
        "SGD", "THB", "INR"
    )

    // Tỷ giá cố định so với USD
    private val exchangeRates = mapOf(
        "USD" to 1.0,
        "EUR" to 0.92,
        "GBP" to 0.79,
        "JPY" to 149.50,
        "CNY" to 7.24,
        "VND" to 26500.0,
        "KRW" to 1320.0,
        "AUD" to 1.52,
        "CAD" to 1.36,
        "CHF" to 0.88,
        "SGD" to 1.34,
        "THB" to 35.50,
        "INR" to 83.20
    )

    private val decimalFormat = DecimalFormat("#,##0.00")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Khởi tạo views
        spinnerFrom = findViewById(R.id.spinnerFrom)
        spinnerTo = findViewById(R.id.spinnerTo)
        editTextFrom = findViewById(R.id.editTextFrom)
        editTextTo = findViewById(R.id.editTextTo)
        btnSwap = findViewById(R.id.btnSwap)

        // Thiết lập Spinner
        setupSpinners()

        // Thiết lập TextWatcher cho EditText
        setupTextWatchers()

        // Thiết lập Spinner listeners
        setupSpinnerListeners()

        // Thiết lập Swap button
        btnSwap.setOnClickListener {
            swapCurrencies()
        }
    }

    private fun setupSpinners() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            currencies
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerFrom.adapter = adapter
        spinnerTo.adapter = adapter

        // Mặc định: USD -> VND
        spinnerFrom.setSelection(currencies.indexOf("USD"))
        spinnerTo.setSelection(currencies.indexOf("VND"))
    }

    private fun setupTextWatchers() {
        editTextFrom.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (!isUpdatingFrom && !isUpdatingTo) {
                    isUpdatingTo = true
                    convertFromTo()
                    isUpdatingTo = false
                }
            }
        })

        editTextTo.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (!isUpdatingFrom && !isUpdatingTo) {
                    isUpdatingFrom = true
                    convertToFrom()
                    isUpdatingFrom = false
                }
            }
        })
    }

    private fun setupSpinnerListeners() {
        spinnerFrom.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                if (!isUpdatingFrom && !isUpdatingTo) {
                    isUpdatingTo = true
                    convertFromTo()
                    isUpdatingTo = false
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerTo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                if (!isUpdatingFrom && !isUpdatingTo) {
                    isUpdatingTo = true
                    convertFromTo()
                    isUpdatingTo = false
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun convertFromTo() {
        val fromCurrency = spinnerFrom.selectedItem as String
        val toCurrency = spinnerTo.selectedItem as String
        val amountText = editTextFrom.text.toString().trim()

        if (amountText.isEmpty() || amountText == ".") {
            editTextTo.setText("")
            return
        }

        try {
            val amount = amountText.replace(",", "").toDouble()
            val convertedAmount = convertCurrency(amount, fromCurrency, toCurrency)
            val formattedAmount = formatNumber(convertedAmount)
            editTextTo.setText(formattedAmount)
        } catch (e: NumberFormatException) {
            editTextTo.setText("")
        }
    }

    private fun convertToFrom() {
        val fromCurrency = spinnerFrom.selectedItem as String
        val toCurrency = spinnerTo.selectedItem as String
        val amountText = editTextTo.text.toString().trim()

        if (amountText.isEmpty() || amountText == ".") {
            editTextFrom.setText("")
            return
        }

        try {
            val amount = amountText.replace(",", "").toDouble()
            val convertedAmount = convertCurrency(amount, toCurrency, fromCurrency)
            val formattedAmount = formatNumber(convertedAmount)
            editTextFrom.setText(formattedAmount)
        } catch (e: NumberFormatException) {
            editTextFrom.setText("")
        }
    }

    private fun convertCurrency(amount: Double, fromCurrency: String, toCurrency: String): Double {
        // Chuyển đổi từ fromCurrency sang USD
        val fromRate = exchangeRates[fromCurrency] ?: 1.0
        val amountInUSD = amount / fromRate

        // Chuyển đổi từ USD sang toCurrency
        val toRate = exchangeRates[toCurrency] ?: 1.0
        return amountInUSD * toRate
    }

    private fun formatNumber(number: Double): String {
        return decimalFormat.format(number)
    }

    private fun swapCurrencies() {
        val fromPosition = spinnerFrom.selectedItemPosition
        val toPosition = spinnerTo.selectedItemPosition

        // Đổi chỗ spinner
        spinnerFrom.setSelection(toPosition, false)
        spinnerTo.setSelection(fromPosition, false)

        // Đổi chỗ EditText
        val fromText = editTextFrom.text.toString()
        val toText = editTextTo.text.toString()

        isUpdatingFrom = true
        isUpdatingTo = true

        editTextFrom.setText(toText)
        editTextTo.setText(fromText)

        isUpdatingFrom = false
        isUpdatingTo = false
    }
}

