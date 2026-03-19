package com.example.myapplication

import kotlin.random.Random

class GameLogic {
    private var secretDeviceNumber: Int = generateNewNumber()
    private var currentAttempt: Int = 0
    var isGameEnded: Boolean = false
        private set

    private fun generateNewNumber(): Int = Random.nextInt(1, 11)

    fun resetGame() {
        secretDeviceNumber = generateNewNumber()
        currentAttempt = 0
        isGameEnded = false
    }

    fun processGuess(input: String): String {
        val guess = input.toIntOrNull()

        if (guess == null) return "Please enter an integer number."
        if (guess !in 1..10) return "Number must be in range 1..10."

        currentAttempt++

        return when {
            guess < secretDeviceNumber -> "Value too small"
            guess > secretDeviceNumber -> "Value too large"
            else -> handleCorrectGuess()
        }
    }

    private fun handleCorrectGuess(): String {
        return if (currentAttempt == 2) {
            isGameEnded = true
            "Correct — achieved on the 2nd attempt"
        } else {
            val oldAttempt = currentAttempt
            resetGame()
            "Correct (was $oldAttempt), but not on the 2nd attempt. Try again."
        }
    }

    fun getCurrentAttempt(): Int = currentAttempt
}
