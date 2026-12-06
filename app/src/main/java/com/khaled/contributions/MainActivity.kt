package com.khaled.contributions

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

data class Contribution(val name: String, val amount: Double)

class MainActivity : AppCompatActivity() {

    private val contributions = mutableListOf<Contribution>()
    private lateinit var adapter: ArrayAdapter<String>
    private lateinit var tvTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvTotal = findViewById(R.id.tvTotal)
        val etName = findViewById<EditText>(R.id.etName)
        val etAmount = findViewById<EditText>(R.id.etAmount)
        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val listView = findViewById<ListView>(R.id.lvContributions)

        loadData()

        adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            contributions.map { "${it.name}  —  ${String.format("%.2f", it.amount)}" }.toMutableList()
        )
        listView.adapter = adapter
        updateTotal()

        btnAdd.setOnClickListener {
            val name = etName.text.toString().trim()
            val amountStr = etAmount.text.toString().trim()

            if (name.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(this, "أدخل الاسم والمبلغ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountStr.toDoubleOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(this, "أدخل مبلغاً صحيحاً", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            contributions.add(0, Contribution(name, amount))
            saveData()
            refreshList()

            etName.text.clear()
            etAmount.text.clear()
        }

        listView.setOnItemLongClickListener { _, _, position, _ ->
            AlertDialog.Builder(this)
                .setTitle("حذف المساهمة")
                .setMessage("هل تريد حذف مساهمة ${contributions[position].name}؟")
                .setPositiveButton("حذف") { _, _ ->
                    contributions.removeAt(position)
                    saveData()
                    refreshList()
                }
                .setNegativeButton("إلغاء", null)
                .show()
            true
        }
    }

    private fun refreshList() {
        adapter.clear()
        adapter.addAll(contributions.map { "${it.name}  —  ${String.format("%.2f", it.amount)}" })
        adapter.notifyDataSetChanged()
        updateTotal()
    }

    private fun updateTotal() {
        val total = contributions.sumOf { it.amount }
        tvTotal.text = "إجمالي المساهمات: ${String.format("%.2f", total)}"
    }

    private fun saveData() {
        val prefs = getSharedPreferences("contributions_prefs", Context.MODE_PRIVATE)
        val jsonArray = JSONArray()
        for (item in contributions) {
            val obj = JSONObject()
            obj.put("name", item.name)
            obj.put("amount", item.amount)
            jsonArray.put(obj)
        }
        prefs.edit().putString("list", jsonArray.toString()).apply()
    }

    private fun loadData() {
        val prefs = getSharedPreferences("contributions_prefs", Context.MODE_PRIVATE)
        val jsonStr = prefs.getString("list", null) ?: return
        val jsonArray = JSONArray(jsonStr)
        contributions.clear()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            contributions.add(Contribution(obj.getString("name"), obj.getDouble("amount")))
        }
    }
}
