package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.CalculatorTab
import com.example.data.ChatMessage
import com.example.data.ChatSender
import com.example.data.ComparisonResult
import com.example.data.EligibilityResult
import com.example.data.EmiResult
import com.example.data.EmploymentType
import com.example.data.FaqItem
import com.example.data.FaqMatcher
import com.example.data.GyaanTopic
import com.example.data.LoanAiRepository
import com.example.data.LoanCalculators
import com.example.data.LoanContentRepository
import com.example.data.LoanTypeInfo
import com.example.data.LocalPreferencesRepository
import com.example.data.MainDestination
import com.example.data.PortalLink
import com.example.data.PrepaymentResult
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "LoanSaathiViewModel"

data class LoanSaathiUiState(
    val selectedDestination: MainDestination = MainDestination.CALCULATORS,
    val selectedCalculatorTab: CalculatorTab = CalculatorTab.EMI,
    val language: AppLanguage = AppLanguage.HINGLISH,

    // EMI Calculator Inputs & Result
    val emiAmount: Double = 500_000.0,
    val emiRate: Double = 10.5,
    val emiTenureYears: Double = 5.0,
    val emiResult: EmiResult = LoanCalculators.calculateEmi(500_000.0, 10.5, 5.0),

    // Eligibility Calculator Inputs & Result
    val eligIncome: String = "50000",
    val eligExistingEmi: String = "5000",
    val eligRate: String = "9.5",
    val eligTenure: String = "15",
    val eligResult: EligibilityResult = LoanCalculators.calculateEligibility(50_000.0, 5_000.0, 9.5, 15.0),

    // Prepayment Calculator Inputs & Result
    val preAmount: String = "2000000",
    val preRate: String = "9.0",
    val preTenure: String = "15",
    val preLumpSum: String = "200000",
    val preMonth: String = "12",
    val preExtraMonthly: String = "2000",
    val preResult: PrepaymentResult = LoanCalculators.calculatePrepayment(
        2_000_000.0, 9.0, 15.0, 200_000.0, 12, 2_000.0
    ),

    // Compare 2 Loans Inputs & Result
    val cmpAmtA: String = "1000000",
    val cmpRateA: String = "10.5",
    val cmpTenA: String = "5",
    val cmpFeeA: String = "1.5",
    val cmpAmtB: String = "1000000",
    val cmpRateB: String = "9.8",
    val cmpTenB: String = "5",
    val cmpFeeB: String = "2.0",
    val comparisonResult: ComparisonResult = LoanCalculators.compareLoans(
        1_000_000.0, 10.5, 5.0, 1.5,
        1_000_000.0, 9.8, 5.0, 2.0
    ),

    // Loans & Checklist
    val loanTypes: List<LoanTypeInfo> = emptyList(),
    val selectedLoanKey: String = "home",
    val employmentType: EmploymentType = EmploymentType.SALARIED,
    val checkedDocKeys: Set<String> = emptySet(),
    val officialPortals: List<PortalLink> = emptyList(),

    // Loan Gyaan
    val gyaanTopics: List<GyaanTopic> = emptyList(),

    // FAQs & Hybrid Chatbot
    val allFaqs: List<FaqItem> = emptyList(),
    val faqSearchQuery: String = "",
    val selectedFaqCategory: String = "ALL",
    val chatMessages: List<ChatMessage> = emptyList(),
    val isAiResponding: Boolean = false,
    val aiUsedToday: Int = 0,
    val dailyAiLimit: Int = LocalPreferencesRepository.DAILY_AI_LIMIT,

    // Toast/Banner feedback
    val dataClearedMessage: Boolean = false
) {
    val remainingAiQuota: Int
        get() = (dailyAiLimit - aiUsedToday).coerceAtLeast(0)

    val faqCategories: List<String>
        get() = listOf("ALL") + allFaqs.map { it.category }.distinct()

    val filteredFaqs: List<FaqItem>
        get() {
            val q = faqSearchQuery.trim().lowercase()
            return allFaqs.filter { faq ->
                val matchCat = selectedFaqCategory == "ALL" || faq.category == selectedFaqCategory
                val matchQuery = q.isEmpty() ||
                    faq.question.lowercase().contains(q) ||
                    faq.answer.lowercase().contains(q) ||
                    faq.keywords.any { it.lowercase().contains(q) }
                matchCat && matchQuery
            }
        }
}

class LoanSaathiViewModel(application: Application) : AndroidViewModel(application) {

    private val contentRepo = LoanContentRepository(application)
    private val prefsRepo = LocalPreferencesRepository(application)
    private val aiRepo = LoanAiRepository()

    // Explicit multi-turn history sent to Firebase AI Logic
    private val aiHistory = mutableListOf<Content>()

    private val _uiState = MutableStateFlow(
        LoanSaathiUiState(
            loanTypes = contentRepo.loanTypes,
            officialPortals = contentRepo.officialPortals,
            gyaanTopics = contentRepo.gyaanTopics,
            chatMessages = listOf(welcomeMessage(AppLanguage.HINGLISH))
        )
    )
    val uiState: StateFlow<LoanSaathiUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val faqs = contentRepo.loadFaqs()
            _uiState.update { it.copy(allFaqs = faqs) }
        }
        viewModelScope.launch {
            prefsRepo.prefsFlow.collect { prefs ->
                _uiState.update { state ->
                    state.copy(
                        language = prefs.language,
                        checkedDocKeys = prefs.checkedDocKeys,
                        aiUsedToday = prefs.aiUsedToday
                    )
                }
            }
        }
    }

    private fun welcomeMessage(lang: AppLanguage): ChatMessage {
        val text = if (lang == AppLanguage.HINGLISH) {
            "Namaste! Main LoanSaathi hoon. Aap mujhse Home, Personal, Car, Education, Mudra loan, EMI ya CIBIL ke baare me Hinglish me pooch sakte hain! (100 FAQs instant aur free hain!)"
        } else {
            "Hello! I am LoanSaathi. Ask me anything about Home, Personal, Car, Education, Mudra loans, EMI, or CIBIL scores. Common questions answer instantly from our 100 FAQs!"
        }
        return ChatMessage(
            id = "welcome_${UUID.randomUUID()}",
            text = text,
            sender = ChatSender.BOT,
            sourceBadge = "LoanSaathi Assistant"
        )
    }

    fun selectDestination(destination: MainDestination) {
        _uiState.update { it.copy(selectedDestination = destination) }
    }

    fun selectCalculatorTab(tab: CalculatorTab) {
        _uiState.update { it.copy(selectedCalculatorTab = tab) }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.HINGLISH) {
            AppLanguage.ENGLISH
        } else {
            AppLanguage.HINGLISH
        }
        viewModelScope.launch {
            prefsRepo.setLanguage(next)
        }
    }

    // --- EMI Calculator ---
    fun updateEmiInputs(amount: Double? = null, rate: Double? = null, tenureYears: Double? = null) {
        _uiState.update { s ->
            val newAmt = (amount ?: s.emiAmount).coerceIn(1_000.0, 50_000_000.0)
            val newRate = (rate ?: s.emiRate).coerceIn(0.0, 40.0)
            val newTenure = (tenureYears ?: s.emiTenureYears).coerceIn(1.0, 35.0)
            s.copy(
                emiAmount = newAmt,
                emiRate = newRate,
                emiTenureYears = newTenure,
                emiResult = LoanCalculators.calculateEmi(newAmt, newRate, newTenure)
            )
        }
    }

    // --- Eligibility Calculator ---
    fun updateEligibilityInputs(
        income: String? = null,
        existingEmi: String? = null,
        rate: String? = null,
        tenure: String? = null
    ) {
        _uiState.update { s ->
            val inc = income ?: s.eligIncome
            val ex = existingEmi ?: s.eligExistingEmi
            val rt = rate ?: s.eligRate
            val tn = tenure ?: s.eligTenure
            val result = LoanCalculators.calculateEligibility(
                netMonthlyIncome = inc.toDoubleOrNull() ?: 0.0,
                existingMonthlyEmi = ex.toDoubleOrNull() ?: 0.0,
                annualRatePercent = rt.toDoubleOrNull() ?: 0.0,
                tenureYears = tn.toDoubleOrNull() ?: 1.0
            )
            s.copy(
                eligIncome = inc,
                eligExistingEmi = ex,
                eligRate = rt,
                eligTenure = tn,
                eligResult = result
            )
        }
    }

    // --- Prepayment Calculator ---
    fun updatePrepaymentInputs(
        amount: String? = null,
        rate: String? = null,
        tenure: String? = null,
        lumpSum: String? = null,
        month: String? = null,
        extraMonthly: String? = null
    ) {
        _uiState.update { s ->
            val a = amount ?: s.preAmount
            val r = rate ?: s.preRate
            val t = tenure ?: s.preTenure
            val l = lumpSum ?: s.preLumpSum
            val m = month ?: s.preMonth
            val e = extraMonthly ?: s.preExtraMonthly
            val result = LoanCalculators.calculatePrepayment(
                principal = a.toDoubleOrNull() ?: 0.0,
                annualRatePercent = r.toDoubleOrNull() ?: 0.0,
                tenureYears = t.toDoubleOrNull() ?: 1.0,
                lumpSumAmount = l.toDoubleOrNull() ?: 0.0,
                prepaymentMonth = (m.toIntOrNull() ?: 12).coerceIn(1, 360),
                extraMonthlyPayment = e.toDoubleOrNull() ?: 0.0
            )
            s.copy(
                preAmount = a,
                preRate = r,
                preTenure = t,
                preLumpSum = l,
                preMonth = m,
                preExtraMonthly = e,
                preResult = result
            )
        }
    }

    // --- 2 Loans Comparison ---
    fun updateComparisonInputs(
        amtA: String? = null,
        rateA: String? = null,
        tenA: String? = null,
        feeA: String? = null,
        amtB: String? = null,
        rateB: String? = null,
        tenB: String? = null,
        feeB: String? = null
    ) {
        _uiState.update { s ->
            val a1 = amtA ?: s.cmpAmtA
            val r1 = rateA ?: s.cmpRateA
            val t1 = tenA ?: s.cmpTenA
            val f1 = feeA ?: s.cmpFeeA
            val a2 = amtB ?: s.cmpAmtB
            val r2 = rateB ?: s.cmpRateB
            val t2 = tenB ?: s.cmpTenB
            val f2 = feeB ?: s.cmpFeeB
            val result = LoanCalculators.compareLoans(
                amountA = a1.toDoubleOrNull() ?: 0.0,
                rateA = r1.toDoubleOrNull() ?: 0.0,
                tenureA = t1.toDoubleOrNull() ?: 1.0,
                feePctA = f1.toDoubleOrNull() ?: 0.0,
                amountB = a2.toDoubleOrNull() ?: 0.0,
                rateB = r2.toDoubleOrNull() ?: 0.0,
                tenureB = t2.toDoubleOrNull() ?: 1.0,
                feePctB = f2.toDoubleOrNull() ?: 0.0
            )
            s.copy(
                cmpAmtA = a1, cmpRateA = r1, cmpTenA = t1, cmpFeeA = f1,
                cmpAmtB = a2, cmpRateB = r2, cmpTenB = t2, cmpFeeB = f2,
                comparisonResult = result
            )
        }
    }

    // --- Loans & Docs ---
    fun selectLoanType(key: String) {
        _uiState.update { it.copy(selectedLoanKey = key) }
    }

    fun selectEmploymentType(type: EmploymentType) {
        _uiState.update { it.copy(employmentType = type) }
    }

    fun toggleDocumentCheck(docKey: String) {
        viewModelScope.launch {
            prefsRepo.toggleDocTick(docKey)
        }
    }

    // --- FAQ Search & Filter ---
    fun updateFaqSearch(query: String) {
        _uiState.update { it.copy(faqSearchQuery = query) }
    }

    fun selectFaqCategory(category: String) {
        _uiState.update { it.copy(selectedFaqCategory = category) }
    }

    // --- Hybrid Chatbot ---
    fun clearChat() {
        aiHistory.clear()
        _uiState.update {
            it.copy(
                chatMessages = listOf(welcomeMessage(it.language)),
                isAiResponding = false
            )
        }
    }

    fun sendChatMessage(rawText: String) {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty() || _uiState.value.isAiResponding) return

        val userMsg = ChatMessage(
            id = "u_${UUID.randomUUID()}",
            text = trimmed,
            sender = ChatSender.USER
        )
        _uiState.update { it.copy(chatMessages = it.chatMessages + userMsg) }

        // DPDP Safety Guard: Never transmit PAN or Aadhaar patterns
        if (FaqMatcher.containsSensitiveData(trimmed)) {
            val guardMsg = ChatMessage(
                id = "guard_${UUID.randomUUID()}",
                text = "Safety Alert: Aapke message me PAN ya Aadhaar number jaisa pattern dikha hai. Kripya personal details chat me share na karein. Bina personal number likhe apna sawal dobara poochein.",
                sender = ChatSender.BOT,
                sourceBadge = "DPDP Safety Guard"
            )
            _uiState.update { it.copy(chatMessages = it.chatMessages + guardMsg) }
            return
        }

        // STEP 1 & 2: Match against local 100 FAQs first (Zero API call!)
        val localMatch = FaqMatcher.findBestMatch(trimmed, _uiState.value.allFaqs)
        if (localMatch != null) {
            val faqMsg = ChatMessage(
                id = "faq_${UUID.randomUUID()}",
                text = "${localMatch.faq.answer}\n\n(Note: Yeh general jaankari hai, final shartein bank se confirm karein.)",
                sender = ChatSender.BOT,
                sourceBadge = "Instant FAQ • ${localMatch.faq.category}"
            )
            _uiState.update { it.copy(chatMessages = it.chatMessages + faqMsg) }
            return
        }

        // STEP 6: Daily user AI quota check
        if (_uiState.value.remainingAiQuota <= 0) {
            appendFaqSuggestions(
                reason = "Aapki aaj ki free AI chat limit (${_uiState.value.dailyAiLimit} messages) poori ho gayi hai. Kal phir se naye AI messages milenge!"
            )
            return
        }

        // STEP 3 & 4: Call Firebase AI Logic (Gemini) with streaming & automatic failover
        val botMessageId = "ai_${UUID.randomUUID()}"
        val placeholderBot = ChatMessage(
            id = botMessageId,
            text = "Soch raha hoon...",
            sender = ChatSender.BOT,
            sourceBadge = "LoanSaathi AI • Gemini",
            isStreaming = true
        )
        _uiState.update {
            it.copy(
                chatMessages = it.chatMessages + placeholderBot,
                isAiResponding = true
            )
        }

        viewModelScope.launch {
            try {
                val reply = aiRepo.streamReply(
                    history = aiHistory.toList(),
                    userMessage = trimmed,
                    onPartialText = { partial ->
                        updateBotMessage(
                            id = botMessageId,
                            text = partial,
                            isStreaming = true
                        )
                    }
                )

                if (reply.isNotBlank()) {
                    aiHistory.add(content("user") { text(trimmed) })
                    aiHistory.add(content("model") { text(reply) })
                    // Keep recent history compact (last 6 turns = 12 messages)
                    while (aiHistory.size > 12) {
                        aiHistory.removeAt(0)
                    }
                    prefsRepo.incrementDailyAiQuota()
                    updateBotMessage(
                        id = botMessageId,
                        text = reply,
                        isStreaming = false
                    )
                } else {
                    updateBotMessage(
                        id = botMessageId,
                        text = "Model ne koi jawab return nahi kiya. Kripya apna sawal thoda clear likhkar dobara try karein.",
                        isStreaming = false,
                        isError = true
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini streaming timed out after fallback", e)
                updateBotMessage(
                    id = botMessageId,
                    text = "AI response me zyada samay lag gaya (timeout). Kripya thodi der baad dobara try karein ya neeche diye gaye 100 FAQs search karein.",
                    isStreaming = false,
                    isError = true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini AI inference failed", e)
                if (aiRepo.isRateLimitError(e)) {
                    // STEP 5: Friendly rate limit message + FAQ suggestions
                    updateBotMessage(
                        id = botMessageId,
                        text = "Abhi free AI limit temporary full ho gayi hai. Thodi der baad try karein!\n\nTab tak in popular FAQs ko pooch sakte hain:\n• Flat aur reducing rate me kya fark hai?\n• CIBIL score kaise sudharein?\n• Mudra loan ke liye kaise apply karein?\n• EMI bounce hone se kya nuksan hota hai?",
                        isStreaming = false,
                        isError = false,
                        sourceBadge = "Rate Limit • FAQ Suggestions"
                    )
                } else {
                    updateBotMessage(
                        id = botMessageId,
                        text = e.localizedMessage
                            ?: "AI service se abhi connect nahi ho paaya. Kripya apna internet check karein aur dobara try karein.",
                        isStreaming = false,
                        isError = true
                    )
                }
            } finally {
                _uiState.update { it.copy(isAiResponding = false) }
            }
        }
    }

    private fun updateBotMessage(
        id: String,
        text: String,
        isStreaming: Boolean,
        isError: Boolean = false,
        sourceBadge: String? = null
    ) {
        _uiState.update { state ->
            state.copy(
                chatMessages = state.chatMessages.map { msg ->
                    if (msg.id == id) {
                        msg.copy(
                            text = text,
                            isStreaming = isStreaming,
                            isError = isError,
                            sourceBadge = sourceBadge ?: msg.sourceBadge
                        )
                    } else {
                        msg
                    }
                }
            )
        }
    }

    private fun appendFaqSuggestions(reason: String) {
        val text = "$reason\n\nTab tak aap in popular FAQs par tap kar sakte hain ya 100 FAQs search karein:\n" +
            "• Flat aur reducing rate me kya fark hai?\n" +
            "• CIBIL score kaise sudharein?\n" +
            "• Mudra loan ke liye kaise apply karein?\n" +
            "• EMI bounce hone se kya nuksan hota hai?"
        val msg = ChatMessage(
            id = "sug_${UUID.randomUUID()}",
            text = text,
            sender = ChatSender.BOT,
            sourceBadge = "FAQ Suggestions"
        )
        _uiState.update { it.copy(chatMessages = it.chatMessages + msg) }
    }

    // --- DPDP Local Data Reset ---
    fun clearAllLocalData() {
        viewModelScope.launch {
            prefsRepo.clearAllLocalData()
            aiHistory.clear()
            _uiState.update {
                it.copy(
                    chatMessages = listOf(welcomeMessage(AppLanguage.HINGLISH)),
                    dataClearedMessage = true
                )
            }
        }
    }

    fun dismissDataClearedBanner() {
        _uiState.update { it.copy(dataClearedMessage = false) }
    }
}
