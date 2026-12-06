package com.sosauce.vanilla.feature.calculator.domain

import com.notkamui.keval.BigDecimal
import com.notkamui.keval.Keval
import com.notkamui.keval.KevalInvalidArgumentException
import com.notkamui.keval.KevalNumbers
import com.sosauce.vanilla.core.domain.Tokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.sqrt

class NegativeSquareRootException : RuntimeException("Be for real 3:<")
object Evaluator {

    private val KEVAL = Keval.create(KevalNumbers.BigDecimal) {
        includeDefault()
        binaryOperator {
            symbol = Tokens.MULTIPLY
            precedence = 3
            isLeftAssociative = true
            implementation = { a, b -> a * b }
        }

        unaryOperator {
            symbol = Tokens.FACTORIAL
            isPrefix = false
            implementation = { it.fac() }
        }

        unaryOperator {
            symbol = Tokens.SQUARE_ROOT
            isPrefix = true
            implementation = { arg ->
                arg.betterSqrt(32)
            }
        }

        unaryOperator {
            symbol = Tokens.MODULO
            isPrefix = false
            implementation = { arg -> arg.divide(100.toBigDecimal()) }
        }

        constant {
            name = "PI"
            value = PI.toBigDecimal()
        }

    }

    @JvmStatic
    suspend fun eval2(formula: String, precision: Int): Result<String> = withContext(Dispatchers.Default) {
        return@withContext try {
            if (formula.isEmpty()) return@withContext Result.success("")
            
            val expression = formula.expandRelativePercentages().replace(Tokens.PI.toString(), "PI")

            val result = KEVAL
                .eval(expression)
                .setScale(precision, RoundingMode.HALF_EVEN)
                .stripTrailingZeros().toPlainString()
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private val numberRegex = Regex("""\d+(?:\.\d+)?""")

    private fun Char.endsOperand() = isDigit() || this in ")!%π"

    private fun String.closingParenthesisOf(open: Int): Int? {
        var depth = 0
        for (i in open until length) {
            when (this[i]) {
                '(' -> depth++
                ')' -> if (--depth == 0) return i
            }
        }
        return null
    }

    private fun Char.isSign() = this == Tokens.ADD || this == Tokens.SUBTRACT

    private fun String.termEndFrom(start: Int): Int {
        var i = start
        while (i < length) {
            when {
                this[i] == '(' -> i = (closingParenthesisOf(i) ?: return length) + 1
                this[i].isSign() && this[i - 1].endsOperand() -> return i
                else -> i++
            }
        }
        return length
    }

    private fun String.percentTermEnd(start: Int): Int? {
        val operandEnd = if (getOrNull(start) == '(') {
            closingParenthesisOf(start)?.plus(1)
        } else {
            numberRegex.matchAt(this, start)?.range?.last?.plus(1)
        }
        if (operandEnd == null || getOrNull(operandEnd) != Tokens.MODULO) return null
        return termEndFrom(operandEnd + 1)
    }

    private fun String.expandRelativePercentages(): String {
        val out = StringBuilder()
        var i = 0
        while (i < length) {
            val c = this[i]
            val termEnd = if (c.isSign() && out.isNotEmpty() && out.last().endsOperand()) percentTermEnd(i + 1) else null
            when {
                termEnd != null -> {
                    out.insert(0, '(')
                        .append(")${Tokens.MULTIPLY}(1")
                        .append(c)
                        .append(substring(i + 1, termEnd).expandRelativePercentages())
                        .append(')')
                    i = termEnd
                }

                c == '(' -> {
                    val close = closingParenthesisOf(i) ?: return out.append(substring(i)).toString()
                    out.append('(').append(substring(i + 1, close).expandRelativePercentages()).append(')')
                    i = close + 1
                }

                else -> out.append(this[i++])
            }
        }
        return out.toString()
    }
}

// Prevent factorial freezing the app
private val MAX_FACTORIAL = BigInteger.valueOf(1_000)

private fun BigDecimal.fac(): BigDecimal {


    require(this >= BigDecimal.ZERO) { "Factorial of a negative number" }
    require(this.isWholeNumber()) { "Factorial of a non-integer" }

    val limit = toBigIntegerExact()

    require(limit <= MAX_FACTORIAL) { "Input too large (max $MAX_FACTORIAL)" }

    var result = BigInteger.ONE
    var i = BigInteger.ONE
    while (i < limit) {
        i += BigInteger.ONE
        result *= i
    }
    return result.toBigDecimal()
}

private fun BigDecimal.isWholeNumber(): Boolean {
    return remainder(BigDecimal.ONE).compareTo(BigDecimal.ZERO) == 0
}


// Source - https://stackoverflow.com/a/19743026
// Posted by barwnikk
// Retrieved 2026-05-23, License - CC BY-SA 3.0
private fun BigDecimal.betterSqrt(scale: Int): BigDecimal {

    val sign = signum()

    if (sign == -1) throw NegativeSquareRootException()
    if (sign == 0) return BigDecimal.ZERO


    val two = 2.toBigDecimal()
    var x0 = BigDecimal.ZERO
    var x1 = sqrt(this.toDouble()).toBigDecimal()

    while (x0 != x1) {
        x0 = x1
        x1 = this.divide(x0, scale, RoundingMode.HALF_UP)
        x1 = x1.add(x0)
        x1 = x1.divide(two, scale, RoundingMode.HALF_UP)
    }

    return x1
}