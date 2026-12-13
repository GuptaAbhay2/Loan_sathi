package com.example.data

data class FaqMatchResult(
    val faq: FaqItem,
    val score: Double
)

object FaqMatcher {
    private val stopwords = setOf(
        "kya", "hai", "hain", "kaise", "hota", "hoti", "hote", "kab", "kahan", "kyun", "kaun",
        "kitna", "kitne", "kitni", "me", "mein", "ko", "ka", "ki", "ke", "se", "par", "pe",
        "aur", "ya", "bhi", "to", "toh", "ho", "kar", "kare", "karein", "karna", "chahiye",
        "sakta", "sakte", "sakti", "mera", "mere", "meri", "apna", "apni", "ek", "nahi", "na",
        "what", "is", "are", "how", "when", "where", "why", "who", "can", "do", "does", "the",
        "a", "an", "in", "on", "of", "for", "to", "and", "or", "with", "my", "loan"
    )

    private val panRegex = Regex("\\b[A-Z]{5}[0-9]{4}[A-Z]\\b", RegexOption.IGNORE_CASE)
    private val aadhaarRegex = Regex("\\b\\d{4}[\\s-]?\\d{4}[\\s-]?\\d{4}\\b")
    private val nonAlphaNum = Regex("[^a-z0-9\\s-]")
    private val whitespace = Regex("\\s+")

    /**
     * DPDP Act privacy guard: prevents PAN or 12-digit Aadhaar patterns from leaving the device.
     */
    fun containsSensitiveData(text: String): Boolean {
        return panRegex.containsMatchIn(text) || aadhaarRegex.containsMatchIn(text)
    }

    private fun tokenize(text: String): List<String> {
        return text.lowercase()
            .replace(nonAlphaNum, " ")
            .split(whitespace)
            .filter { it.length > 1 && it !in stopwords }
    }

    /**
     * Hybrid Step 1 & 2: Keyword + token overlap matching against the bundled 100 FAQs.
     * Returns a match if score >= 0.58 so common queries resolve locally with zero API calls.
     */
    fun findBestMatch(query: String, faqs: List<FaqItem>): FaqMatchResult? {
        if (faqs.isEmpty()) return null
        val qLower = query.lowercase().trim()
        if (qLower.isEmpty()) return null
        val qTokens = tokenize(qLower)

        var bestFaq: FaqItem? = null
        var bestScore = 0.0

        for (faq in faqs) {
            var score = 0.0
            val faqQLower = faq.question.lowercase()

            if (qLower.length >= 6 && faqQLower.contains(qLower)) {
                score += 0.90
            }

            for (kw in faq.keywords) {
                val kwLower = kw.lowercase()
                if (qLower.contains(kwLower)) {
                    score += if (kwLower.contains(" ")) 0.50 else 0.32
                }
            }

            val faqTokens = tokenize("${faq.question} ${faq.keywords.joinToString(" ")}")
            if (qTokens.isNotEmpty() && faqTokens.isNotEmpty()) {
                var overlap = 0
                for (qt in qTokens) {
                    val matched = faqTokens.any { ft ->
                        ft == qt || (qt.length >= 4 && (ft.startsWith(qt) || qt.startsWith(ft)))
                    }
                    if (matched) overlap++
                }
                score += (overlap.toDouble() / qTokens.size.toDouble()) * 0.55
            }

            if (score > bestScore) {
                bestScore = score
                bestFaq = faq
            }
        }

        return if (bestFaq != null && bestScore >= 0.58) {
            FaqMatchResult(bestFaq, bestScore)
        } else {
            null
        }
    }
}
