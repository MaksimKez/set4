package com.example.myapplication

class GreetingLogic {
    fun formatGreeting(input: String): String {
        val trimmed = input.trim()
        return if (trimmed.isEmpty()) {
            "Przedstaw się."
        } else {
            "Witaj $trimmed"
        }
    }
}