package com.rajnishkumar.myapplication

// 🔹 Your UI model
data class Item(
    val title: String,
    val price: Float
)

data class ProductResponse(
    val products: List<Item>
)

// 🔹 Request
data class GeminiRequest(
    val contents: List<Content>
)

data class Content(
    val parts: List<Part>
)

data class Part(
    val text: String
)

// 🔹 Response
data class GeminiResponse(
    val candidates: List<Candidate>
)

data class Candidate(
    val content: ContentResponse
)

data class ContentResponse(
    val parts: List<PartResponse>
)

data class PartResponse(
    val text: String
)