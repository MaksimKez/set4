package com.example.myapplication

import java.util.Stack
import kotlin.math.pow

object HistoryManager {
    val historyLog = mutableListOf<String>()

    fun add(entry: String) {
        historyLog.add(entry)
    }
}

class CalculatorLogic {
    var isExpressionMode = false
    
    // Sequential State
    var currentInput = ""
    var previousResult: Double? = null
    var currentOperator: String? = null
    var display = "0"
    var isError = false
    var justEvaluated = false

    // Expression State
    var expressionInput = ""

    fun onDigit(digit: String) {
        if (isError) reset()
        if (isExpressionMode) {
            expressionInput += digit
            display = expressionInput
        } else {
            if (justEvaluated) {
                reset()
                currentInput = digit
            } else {
                if (currentInput == "0") currentInput = digit
                else currentInput += digit
            }
            display = formatDisplay(currentInput)
        }
    }

    fun onOperator(op: String) {
        if (isError) return
        if (isExpressionMode) {
            val symbol = if (op == "num") "^" else op
            expressionInput += " $symbol "
            display = expressionInput
        } else {
            if (currentOperator != null && !justEvaluated && currentInput.isNotEmpty()) {
                evaluateSequentialStep()
            } else if (previousResult == null && currentInput.isNotEmpty()) {
                previousResult = currentInput.toDoubleOrNull() ?: 0.0
            } else if (previousResult == null && currentInput.isEmpty()) {
                previousResult = 0.0 
            }
            
            val symbol = if (op == "num") "^" else op
            currentOperator = symbol
            currentInput = ""
            justEvaluated = false
            display = formatDisplay(previousResult.toString()) + " " + symbol
        }
    }

    fun onEquals() {
        if (isError) return
        if (isExpressionMode) {
            evaluateExpression()
        } else {
            if (currentOperator != null && currentInput.isNotEmpty()) {
                val fullExpr = "${formatDisplay(previousResult.toString())} $currentOperator $currentInput"
                evaluateSequentialStep()
                if (!isError) {
                    HistoryManager.add("$fullExpr = $display")
                }
            } else if (currentOperator != null && currentInput.isEmpty() && previousResult != null) {
                // Ignore pressing = cleanly
            }
            currentOperator = null
            justEvaluated = true
        }
    }

    fun onClear() {
        reset()
    }

    private fun reset() {
        currentInput = ""
        previousResult = null
        currentOperator = null
        display = "0"
        isError = false
        justEvaluated = false
        expressionInput = ""
    }

    private fun formatDisplay(value: String): String {
        if (value.isEmpty() || value == "null") return "0"
        val d = value.toDoubleOrNull() ?: return value
        if (d % 1.0 == 0.0) return d.toLong().toString()
        return d.toString()
    }

    private fun evaluateSequentialStep() {
        val left = previousResult ?: 0.0
        val right = currentInput.toDoubleOrNull() ?: 0.0
        var res = 0.0
        when (currentOperator) {
            "+" -> res = left + right
            "-" -> res = left - right
            "*" -> res = left * right
            "/" -> {
                if (right == 0.0) {
                    isError = true
                    display = "Error"
                    return
                }
                res = left / right
            }
            "^" -> res = left.pow(right)
        }
        previousResult = res
        display = formatDisplay(res.toString())
    }

    fun getBase(radix: Int): String {
        if (isError || display == "Error") return "Error"
        val valueParts = display.split(" ")
        val numberString = if (justEvaluated) display else if (valueParts.isNotEmpty()) valueParts.first() else display
        val d = numberString.toDoubleOrNull() ?: return "Error"
        return d.toLong().toString(radix).uppercase()
    }

    private fun evaluateExpression() {
        try {
            val tokens = expressionInput.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            if (tokens.isEmpty()) return
            
            val rpn = shuntingYard(tokens)
            val res = evaluateRpn(rpn)
            val fullExpr = expressionInput
            display = formatDisplay(res.toString())
            HistoryManager.add("$fullExpr = $display")
            
            expressionInput = formatDisplay(res.toString())
            justEvaluated = true
        } catch (e: Exception) {
            isError = true
            display = "Error"
            justEvaluated = true
        }
    }

    private fun shuntingYard(tokens: List<String>): List<String> {
        val output = mutableListOf<String>()
        val ops = Stack<String>()
        val precedence = mapOf("+" to 1, "-" to 1, "*" to 2, "/" to 2, "^" to 3)
        val rightAssoc = setOf("^")

        for (token in tokens) {
            if (token.toDoubleOrNull() != null) {
                output.add(token)
            } else if (precedence.containsKey(token)) {
                while (ops.isNotEmpty() && precedence.containsKey(ops.peek())) {
                    val opPrecedence = precedence[token]!!
                    val stackPrecedence = precedence[ops.peek()]!!
                    if ((!rightAssoc.contains(token) && opPrecedence <= stackPrecedence) ||
                        (rightAssoc.contains(token) && opPrecedence < stackPrecedence)) {
                        output.add(ops.pop())
                    } else {
                        break
                    }
                }
                ops.push(token)
            }
        }
        while (ops.isNotEmpty()) {
            output.add(ops.pop())
        }
        return output
    }

    private fun evaluateRpn(tokens: List<String>): Double {
        val stack = Stack<Double>()
        for (token in tokens) {
            val d = token.toDoubleOrNull()
            if (d != null) {
                stack.push(d)
            } else {
                val b = stack.pop()
                val a = stack.pop()
                when (token) {
                    "+" -> stack.push(a + b)
                    "-" -> stack.push(a - b)
                    "*" -> stack.push(a * b)
                    "/" -> {
                        if (b == 0.0) throw ArithmeticException("Div by 0")
                        stack.push(a / b)
                    }
                    "^" -> stack.push(a.pow(b))
                }
            }
        }
        return stack.pop()
    }
}
