package com.example.numberfilterapp

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.sqrt

class MainActivity : AppCompatActivity() {

    private lateinit var edtNumber: EditText
    private lateinit var radioGroup1: RadioGroup
    private lateinit var radioGroup2: RadioGroup
    private lateinit var listView: ListView
    private lateinit var tvMessage: TextView

    private val listNumbers = ArrayList<Int>()
    private lateinit var adapter: ArrayAdapter<Int>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        edtNumber = findViewById(R.id.edtNumber)
        radioGroup1 = findViewById(R.id.radioGroup1)
        radioGroup2 = findViewById(R.id.radioGroup2)
        listView = findViewById(R.id.listView)
        tvMessage = findViewById(R.id.tvMessage)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, listNumbers)
        listView.adapter = adapter

        // Đảm bảo chỉ 1 radio được chọn (giữa 2 RadioGroup)
        setupExclusiveSelection(radioGroup1, radioGroup2)

        // Khi thay đổi text -> cập nhật
        edtNumber.addTextChangedListener(object: TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Khi thay đổi chọn radio -> cập nhật
        val rgListener = RadioGroup.OnCheckedChangeListener { _, _ -> updateList() }
        radioGroup1.setOnCheckedChangeListener(rgListener)
        radioGroup2.setOnCheckedChangeListener(rgListener)
    }

    private fun setupExclusiveSelection(g1: RadioGroup, g2: RadioGroup) {
        g1.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) g2.clearCheck()
            updateList()
        }
        g2.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) g1.clearCheck()
            updateList()
        }
    }

    private fun updateList() {
        listNumbers.clear()

        val text = edtNumber.text.toString().trim()
        if (text.isEmpty()) {
            adapter.notifyDataSetChanged()
            tvMessage.visibility = TextView.VISIBLE
            tvMessage.text = "Nhập số nguyên để hiển thị"
            return
        }

        val n = try {
            text.toInt()
        } catch (e: NumberFormatException) {
            tvMessage.visibility = TextView.VISIBLE
            tvMessage.text = "Giá trị không hợp lệ"
            adapter.notifyDataSetChanged()
            return
        }

        if (n <= 0) {
            // không liệt kê số nhỏ hơn hoặc bằng 0 theo yêu cầu (tuỳ bài)
            adapter.notifyDataSetChanged()
            tvMessage.visibility = TextView.VISIBLE
            tvMessage.text = "Không có số nào thỏa mãn"
            return
        }

        val checkedId = getCheckedRadioId()
        if (checkedId == -1) {
            tvMessage.visibility = TextView.VISIBLE
            tvMessage.text = "Vui lòng chọn loại số"
            adapter.notifyDataSetChanged()
            return
        }

        for (i in 1 until n) {
            if (isValid(i, checkedId)) listNumbers.add(i)
        }

        if (listNumbers.isEmpty()) {
            tvMessage.visibility = TextView.VISIBLE
            tvMessage.text = "Không có số nào thỏa mãn"
        } else {
            tvMessage.visibility = TextView.GONE
        }

        adapter.notifyDataSetChanged()
    }

    private fun getCheckedRadioId(): Int {
        var id = radioGroup1.checkedRadioButtonId
        if (id == -1) id = radioGroup2.checkedRadioButtonId
        return id
    }

    private fun isValid(num: Int, radioId: Int): Boolean {
        return when (radioId) {
            R.id.radioOdd -> num % 2 != 0
            R.id.radioEven -> num % 2 == 0
            R.id.radioPrime -> isPrime(num)
            R.id.radioPerfect -> isPerfect(num)
            R.id.radioSquare -> isSquare(num)
            R.id.radioFibo -> isFibonacci(num)
            else -> false
        }
    }

    private fun isPrime(n: Int): Boolean {
        if (n < 2) return false
        if (n == 2) return true
        if (n % 2 == 0) return false
        val limit = sqrt(n.toDouble()).toInt()
        for (i in 3..limit step 2) if (n % i == 0) return false
        return true
    }

    private fun isPerfect(n: Int): Boolean {
        if (n <= 1) return false
        var sum = 1
        val limit = sqrt(n.toDouble()).toInt()
        for (i in 2..limit) {
            if (n % i == 0) {
                val j = n / i
                sum += i
                if (j != i) sum += j
            }
        }
        return sum == n
    }

    private fun isSquare(n: Int): Boolean {
        val r = sqrt(n.toDouble()).toInt()
        return r * r == n
    }

    private fun isFibonacci(n: Int): Boolean {
        // Sử dụng kiểm tra perfect square cho (5*n*n + 4) hoặc (5*n*n - 4)
        fun isPerfectSquare(x: Long): Boolean {
            val r = kotlin.math.sqrt(x.toDouble()).toLong()
            return r * r == x
        }
        val nn = n.toLong()
        val v1 = 5L * nn * nn + 4L
        val v2 = 5L * nn * nn - 4L
        return isPerfectSquare(v1) || isPerfectSquare(v2)
    }
}
