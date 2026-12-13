package com.example.data

enum class AppLanguage(val code: String) {
    HINGLISH("hi"),
    ENGLISH("en")
}

enum class MainDestination(val route: String) {
    CALCULATORS("calculators"),
    LOANS("loans"),
    GYAAN("gyaan"),
    CHATBOT("chatbot"),
    PRIVACY("privacy")
}

enum class CalculatorTab {
    EMI, ELIGIBILITY, PREPAYMENT, COMPARE
}

enum class EmploymentType {
    SALARIED, SELF_EMPLOYED
}

data class FaqItem(
    val id: Int,
    val category: String,
    val question: String,
    val keywords: List<String>,
    val answer: String
)

data class LoanTypeInfo(
    val key: String,
    val titleHi: String,
    val titleEn: String,
    val rateRangeHi: String,
    val rateRangeEn: String,
    val tenureHi: String,
    val tenureEn: String,
    val descHi: String,
    val descEn: String,
    val salariedDocs: List<String>,
    val selfEmployedDocs: List<String>
)

data class PortalLink(
    val name: String,
    val subtitleHi: String,
    val subtitleEn: String,
    val url: String
)

data class GyaanTopic(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val summaryHi: String,
    val summaryEn: String,
    val tipHi: String,
    val tipEn: String
)

enum class ChatSender {
    USER, BOT
}

data class ChatMessage(
    val id: String,
    val text: String,
    val sender: ChatSender,
    val sourceBadge: String = "",
    val isStreaming: Boolean = false,
    val isError: Boolean = false
)

data class EmiResult(
    val emi: Double,
    val totalPayment: Double,
    val totalInterest: Double,
    val months: Int
)

data class EligibilityResult(
    val safeMonthlyEmi: Double,
    val maxEligibleLoan: Double
)

data class PrepaymentResult(
    val normalInterest: Double,
    val newInterest: Double,
    val interestSaved: Double,
    val monthsSaved: Int
)

data class ComparisonResult(
    val emiA: Double,
    val interestA: Double,
    val feeA: Double,
    val totalOutflowA: Double,
    val emiB: Double,
    val interestB: Double,
    val feeB: Double,
    val totalOutflowB: Double,
    val savingsAmount: Double,
    val winnerBank: Int // 1 = Bank A, 2 = Bank B, 0 = Tie
)
