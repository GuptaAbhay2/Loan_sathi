package com.example.data

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.roundToLong

object LoanCalculators {
    private val indianLocale = Locale.Builder().setLanguage("en").setRegion("IN").build()

    fun formatInr(amount: Double): String {
        if (!amount.isFinite() || amount.isNaN()) return "₹0"
        val formatter = NumberFormat.getNumberInstance(indianLocale)
        formatter.maximumFractionDigits = 0
        return "₹${formatter.format(amount.roundToLong())}"
    }

    fun formatShortInr(amount: Double): String {
        if (!amount.isFinite() || amount.isNaN()) return "₹0"
        return when {
            amount >= 10_000_000.0 -> String.format(indianLocale, "₹%.2fCr", amount / 10_000_000.0)
            amount >= 100_000.0 -> String.format(indianLocale, "₹%.2fL", amount / 100_000.0)
            amount >= 1_000.0 -> String.format(indianLocale, "₹%.1fK", amount / 1_000.0)
            else -> formatInr(amount)
        }
    }

    /**
     * Standard EMI formula: EMI = P * r * (1+r)^n / ((1+r)^n - 1)
     */
    fun calculateEmi(principal: Double, annualRatePercent: Double, tenureYears: Double): EmiResult {
        val months = (tenureYears * 12.0).roundToInt()
        if (principal <= 0.0 || months <= 0) {
            return EmiResult(0.0, 0.0, 0.0, 0)
        }
        val monthlyRate = annualRatePercent / 12.0 / 100.0
        val emi = if (monthlyRate <= 0.0) {
            principal / months
        } else {
            val factor = (1.0 + monthlyRate).pow(months)
            (principal * monthlyRate * factor) / (factor - 1.0)
        }
        val totalPayment = emi * months
        val totalInterest = max(0.0, totalPayment - principal)
        return EmiResult(emi, totalPayment, totalInterest, months)
    }

    /**
     * Eligibility based on standard 50% FOIR (Fixed Obligation to Income Ratio)
     */
    fun calculateEligibility(
        netMonthlyIncome: Double,
        existingMonthlyEmi: Double,
        annualRatePercent: Double,
        tenureYears: Double
    ): EligibilityResult {
        val safeEmi = max(0.0, netMonthlyIncome * 0.50 - existingMonthlyEmi)
        val months = (tenureYears * 12.0).roundToInt()
        val monthlyRate = annualRatePercent / 12.0 / 100.0

        val maxLoan = if (safeEmi <= 0.0 || months <= 0) {
            0.0
        } else if (monthlyRate <= 0.0) {
            safeEmi * months
        } else {
            val factor = (1.0 + monthlyRate).pow(months)
            (safeEmi * (factor - 1.0)) / (monthlyRate * factor)
        }
        return EligibilityResult(safeEmi, maxLoan)
    }

    /**
     * Month-by-month amortization simulation with lump-sum prepayment and/or extra monthly EMI
     */
    fun calculatePrepayment(
        principal: Double,
        annualRatePercent: Double,
        tenureYears: Double,
        lumpSumAmount: Double,
        prepaymentMonth: Int,
        extraMonthlyPayment: Double
    ): PrepaymentResult {
        val base = calculateEmi(principal, annualRatePercent, tenureYears)
        if (principal <= 0.0 || base.months <= 0) {
            return PrepaymentResult(0.0, 0.0, 0.0, 0)
        }

        val r = annualRatePercent / 12.0 / 100.0
        var balance = principal
        var newTotalInterest = 0.0
        var monthsPaid = 0
        val safetyCap = base.months * 2

        while (balance > 1.0 && monthsPaid < safetyCap) {
            monthsPaid++
            val monthlyInterest = balance * r
            newTotalInterest += monthlyInterest

            var principalPaid = base.emi - monthlyInterest + max(0.0, extraMonthlyPayment)
            if (monthsPaid == prepaymentMonth && lumpSumAmount > 0.0) {
                principalPaid += lumpSumAmount
            }
            if (principalPaid <= 0.0) break
            if (principalPaid >= balance) {
                balance = 0.0
                break
            }
            balance -= principalPaid
        }

        val interestSaved = max(0.0, base.totalInterest - newTotalInterest)
        val monthsSaved = max(0, base.months - monthsPaid)
        return PrepaymentResult(
            normalInterest = base.totalInterest,
            newInterest = newTotalInterest,
            interestSaved = interestSaved,
            monthsSaved = monthsSaved
        )
    }

    /**
     * Compare two loan offers side-by-side including processing fees
     */
    fun compareLoans(
        amountA: Double,
        rateA: Double,
        tenureA: Double,
        feePctA: Double,
        amountB: Double,
        rateB: Double,
        tenureB: Double,
        feePctB: Double
    ): ComparisonResult {
        val resA = calculateEmi(amountA, rateA, tenureA)
        val resB = calculateEmi(amountB, rateB, tenureB)
        val feeA = (amountA * max(0.0, feePctA)) / 100.0
        val feeB = (amountB * max(0.0, feePctB)) / 100.0
        val totalA = resA.totalPayment + feeA
        val totalB = resB.totalPayment + feeB
        val diff = abs(totalA - totalB)
        val winner = when {
            totalA.roundToLong() < totalB.roundToLong() -> 1
            totalB.roundToLong() < totalA.roundToLong() -> 2
            else -> 0
        }
        return ComparisonResult(
            emiA = resA.emi,
            interestA = resA.totalInterest,
            feeA = feeA,
            totalOutflowA = totalA,
            emiB = resB.emi,
            interestB = resB.totalInterest,
            feeB = feeB,
            totalOutflowB = totalB,
            savingsAmount = diff,
            winnerBank = winner
        )
    }
}
