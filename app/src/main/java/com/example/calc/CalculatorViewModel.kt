package com.example.calc

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import net.objecthunter.exp4j.ExpressionBuilder

class CalculatorViewModel : ViewModel() {
    var expression by mutableStateOf("")
    var result by mutableStateOf("")

    fun append(symbol: String) {
        if (expression.isEmpty()) {
            if (symbol in "0123456789(" || symbol == "-") {
                expression += symbol
            }
            return
        }

        val lastChar = expression.last()

        when (symbol) {
            "." -> {
                val operators = "+-*/()%"
                val lastChar = expression.lastOrNull()

                val currentNumber = expression.split(Regex("[+\\-*/()%]")).last()

                if (lastChar != null &&
                    lastChar != '.' &&
                    !operators.contains(lastChar) &&
                    !currentNumber.contains('.')
                ) {
                    expression += "."
                }
            }

            "%" -> {
                if (lastChar.isDigit() || lastChar == ')') {
                    expression += "%"
                }
            }

            ")" -> {
                val openCount = expression.count { it == '(' }
                val closeCount = expression.count { it == ')' }
                if (closeCount < openCount) {
                    expression += symbol
                }
            }

            "+", "-", "*", "/" -> {
                if (lastChar in "+-*/") {
                    expression = expression.dropLast(1) + symbol
                } else if (lastChar != '(') {
                    expression += symbol
                }
            }

            else -> {
                expression += symbol
            }
        }
    }

    fun clear() {
        expression = ""
        result = ""
    }

    fun balanceBrackets(expr: String): String {
        val openCount = expr.count { it == '(' }
        val closeCount = expr.count { it == ')' }
        return expr + ")".repeat(openCount - closeCount.coerceAtMost(openCount))
    }

    fun calculate() {
        try {
            if (expression.isNotEmpty() && !expression.last().isDigit() && expression.last() != ')' && expression.last() != '%') {
                expression = expression.dropLast(1)
            }
            val balancedExpression = balanceBrackets(expression).replace("%", "/100")
            val exp = ExpressionBuilder(balancedExpression).build()
            val res = exp.evaluate()
            result = res.toString().removeSuffix(".0")
        } catch (e: Exception) {
            result = "Ошибка"
        }
    }
}
