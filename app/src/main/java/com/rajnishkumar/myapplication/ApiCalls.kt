package com.rajnishkumar.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ApiCalls : AppCompatActivity() {

    private lateinit var publicdata: Button
    private lateinit var aidata: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RecyclerViewAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_api_calls)

        publicdata = findViewById(R.id.publicData)
        aidata = findViewById(R.id.aiData)
        recyclerView = findViewById(R.id.dataRecyclerView)

        recyclerView.layoutManager = LinearLayoutManager(this)

        // 🔹 PUBLIC API
        publicdata.setOnClickListener {

            RetrofitClient.productApi.getProducts()
                .enqueue(object : Callback<ProductResponse> {

                    override fun onResponse(
                        call: Call<ProductResponse>,
                        response: Response<ProductResponse>
                    ) {

                        if (response.isSuccessful) {

                            val data = response.body()

                            if (data != null) {

                                val list = data.products   // ✅ FIXED

                                adapter = RecyclerViewAdapter(list)
                                recyclerView.adapter = adapter
                            }
                        }
                    }

                    override fun onFailure(call: Call<ProductResponse>, t: Throwable) {
                        Toast.makeText(this@ApiCalls, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }

        // 🔹 GEMINI API
        aidata.setOnClickListener {

            val prompt = """
                Return ONLY valid JSON.
                Do not include explanation or markdown.
                Do not use ```json formatting.

                Format:
                {
                  "products": [
                    { "title": "Laptop", "price": 50000 }
                  ]
                }

                Give exactly 5 products.
            """.trimIndent()

            val request = GeminiRequest(
                listOf(Content(listOf(Part(prompt))))
            )

            val geminiApikey = "AIzaSyBM"

            RetrofitClient.geminiApi.generateContent(geminiApikey, request)
                .enqueue(object : Callback<GeminiResponse> {

                    override fun onResponse(
                        call: Call<GeminiResponse>,
                        response: Response<GeminiResponse>
                    ) {

                        if (response.isSuccessful) {

                            val data = response.body()

                            if (data != null) {

                                val text = data.candidates[0].content.parts[0].text

                                extractJson(text)
                            }
                        }
                    }

                    override fun onFailure(
                        call: Call<GeminiResponse>,
                        t: Throwable
                    ) {
                        Toast.makeText(this@ApiCalls, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }
    }

    // 🔹 JSON Parsing (no wrapper class used)
    private fun extractJson(text: String) {

        try {

            val cleanJson = text
                .replace("```json", "")
                .replace("```", "")
                .trim()

            val jsonObject = JSONObject(cleanJson)
            val jsonArray = jsonObject.getJSONArray("products")

            val list = ArrayList<Item>()

            for (i in 0 until jsonArray.length()) {

                val obj = jsonArray.getJSONObject(i)

                val title = obj.getString("title")
                val price = obj.getDouble("price").toFloat()

                list.add(Item(title, price))
            }

            adapter = RecyclerViewAdapter(list)
            recyclerView.adapter = adapter

        } catch (e: Exception) {
            Toast.makeText(this, "Parsing error", Toast.LENGTH_SHORT).show()
        }
    }
}