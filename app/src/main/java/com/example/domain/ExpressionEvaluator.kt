package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

object ExpressionEvaluator {

    fun evaluate(rawExpression: String): String? {
        val cleaned = rawExpression
            .replace('×', '*')
            .replace('÷', '/')
            .replace(" ", "")
        if (cleaned.isEmpty()) return null

        return try {
            val tokens = tokenize(cleaned)
            if (tokens.isEmpty()) return null
            val rpn = toRpn(tokens)
            val result = evalRpn(rpn)
            formatNumber(result)
        } catch (_: Exception) {
            null
        }
    }

    private fun tokenize(expr: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        while (i < expr.length) {
            val ch = expr[i]
            val isUnaryMinus = ch == '-' && (i == 0 || expr[i - 1] in listOf('+', '-', '*', '/', '('))
            if (ch.isDigit() || ch == '.' || isUnaryMinus) {
                val sb = StringBuilder()
                sb.append(ch)
                i++
                while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) {
                    sb.append(expr[i])
                    i++
                }
                tokens.add(sb.toString())
            } else if (ch in listOf('+', '-', '*', '/', '%', '(', ')')) {
                tokens.add(ch.toString())
                i++
            } else {
                throw IllegalArgumentException("Unsupported character: $ch")
            }
        }
        return tokens
    }

    private fun precedence(op: String): Int = when (op) {
        "+", "-" -> 1
        "*", "/", "%" -> 2
        else -> 0
    }

    private fun toRpn(tokens: List<String>): List<String> {
        val output = mutableListOf<String>()
        val ops = ArrayDeque<String>()
        for (token in tokens) {
            when {
                token.toDoubleOrNull() != null -> output.add(token)
                token == "(" -> ops.addLast(token)
                token == ")" -> {
                    while (ops.isNotEmpty() && ops.last() != "(") {
                        output.add(ops.removeLast())
                    }
                    if (ops.isNotEmpty() && ops.last() == "(") {
                        ops.removeLast()
                    }
                }
                else -> {
                    while (ops.isNotEmpty() && ops.last() != "(" && precedence(ops.last()) >= precedence(token)) {
                        output.add(ops.removeLast())
                    }
                    ops.addLast(token)
                }
            }
        }
        while (ops.isNotEmpty()) {
            val op = ops.removeLast()
            if (op != "(" && op != ")") {
                output.add(op)
            }
        }
        return output
    }

    private fun evalRpn(rpn: List<String>): Double {
        val stack = ArrayDeque<Double>()
        for (token in rpn) {
            val num = token.toDoubleOrNull()
            if (num != null) {
                stack.addLast(num)
            } else {
                if (token == "%" && stack.size == 1) {
                    val a = stack.removeLast()
                    stack.addLast(a / 100.0)
                    continue
                }
                if (stack.size < 2) throw IllegalArgumentException("Invalid expression")
                val b = stack.removeLast()
                val a = stack.removeLast()
                val res = when (token) {
                    "+" -> a + b
                    "-" -> a - b
                    "*" -> a * b
                    "/" -> {
                        if (abs(b) < 1e-12) throw ArithmeticException("Division by zero")
                        a / b
                    }
                    "%" -> a * (b / 100.0)
                    else -> throw IllegalArgumentException("Unknown op: $token")
                }
                stack.addLast(res)
            }
        }
        if (stack.size != 1) throw IllegalArgumentException("Malformed expression")
        return stack.single()
    }

    fun formatNumber(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        val bd = BigDecimal.valueOf(value)
            .setScale(8, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        val plain = bd.toPlainString()
        return if (plain == "-0") "0" else plain
    }
}
