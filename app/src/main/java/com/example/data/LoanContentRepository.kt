package com.example.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

private const val TAG = "LoanContentRepository"

class LoanContentRepository(private val context: Context) {

    suspend fun loadFaqs(): List<FaqItem> = withContext(Dispatchers.IO) {
        try {
            val rawJson = context.assets.open("faq.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(rawJson)
            buildList(jsonArray.length()) {
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val kwArray = obj.optJSONArray("keywords")
                    val keywords = buildList {
                        if (kwArray != null) {
                            for (j in 0 until kwArray.length()) {
                                add(kwArray.getString(j))
                            }
                        }
                    }
                    add(
                        FaqItem(
                            id = obj.getInt("id"),
                            category = obj.getString("category"),
                            question = obj.getString("question"),
                            keywords = keywords,
                            answer = obj.getString("answer")
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load assets/faq.json", e)
            emptyList()
        }
    }

    val loanTypes: List<LoanTypeInfo> = listOf(
        LoanTypeInfo(
            key = "home",
            titleHi = "Home Loan",
            titleEn = "Home Loan",
            rateRangeHi = "Approx 8.3% – 10.5% p.a. (bank ke hisaab se alag)",
            rateRangeEn = "Approx 8.3% – 10.5% p.a. (varies by bank)",
            tenureHi = "20 – 30 Saal tak",
            tenureEn = "Up to 20 – 30 Years",
            descHi = "Naya ghar ya flat kharidne ya banane ke liye secured loan. Property ke papers bank ke paas security me rehte hain aur down payment (10%–25%) khud dena hota hai.",
            descEn = "Secured loan to buy or construct a house/flat. Property papers remain mortgaged with the bank, and 10%–25% down payment is paid by the borrower.",
            salariedDocs = listOf(
                "PAN Card & Aadhaar Card (KYC)",
                "Passport-size photographs",
                "Last 3–6 months Salary Slips",
                "Last 6 months Salary Account Bank Statement",
                "Form 16 / ITR of last 2 years",
                "Property Sale Agreement / Allotment Letter / Chain of Title Deeds"
            ),
            selfEmployedDocs = listOf(
                "PAN Card & Aadhaar Card (KYC)",
                "Business Proof (Udyam, GST Registration, Shop Act / Trade License)",
                "Last 2–3 years ITR with Computation of Income",
                "CA-certified Balance Sheet & Profit/Loss Statement",
                "Last 6–12 months Business & Personal Bank Statements",
                "Property Sale Agreement / Approved Building Plan / Title Deeds"
            )
        ),
        LoanTypeInfo(
            key = "personal",
            titleHi = "Personal Loan",
            titleEn = "Personal Loan",
            rateRangeHi = "Approx 10.5% – 24% p.a. (profile ke hisaab se alag)",
            rateRangeEn = "Approx 10.5% – 24% p.a. (varies by profile)",
            tenureHi = "1 – 5 Saal",
            tenureEn = "1 – 5 Years",
            descHi = "Bina kisi collateral (girvi) ke milne wala unsecured loan. Medical emergency, shaadi ya niji zaroorat ke liye use hota hai. Achha CIBIL score zaroori hota hai.",
            descEn = "Unsecured loan requiring no collateral, usable for medical emergencies, weddings, or personal needs. A strong CIBIL score helps get better terms.",
            salariedDocs = listOf(
                "PAN Card & Aadhaar Card",
                "Last 3 months Salary Slips",
                "Last 6 months Salary Account Bank Statement",
                "Employee ID Card / Official Email Verification",
                "Form 16 (agar bank maange)"
            ),
            selfEmployedDocs = listOf(
                "PAN Card & Aadhaar Card",
                "Business Existence Proof (Udyam / GST / License, min 2–3 yrs)",
                "Last 2 years ITR & Financial Statements",
                "Last 6–12 months Current/Savings Bank Statement",
                "Office Address Proof"
            )
        ),
        LoanTypeInfo(
            key = "vehicle",
            titleHi = "Car / Bike Loan",
            titleEn = "Car / Bike Loan",
            rateRangeHi = "Approx 8.8% – 16% p.a. (Car sasta, Bike thoda mehenga)",
            rateRangeEn = "Approx 8.8% – 16% p.a. (Car lower, Bike higher)",
            tenureHi = "1 – 7 Saal (Car) | 1 – 4 Saal (Bike)",
            tenureEn = "1 – 7 Years (Car) | 1 – 4 Years (Bike)",
            descHi = "Nayi ya used car aur two-wheeler kharidne ke liye. Gaadi ki RC par bank ka hypothecation rehta hai jab tak poora loan chuk nahi jaata.",
            descEn = "Financing for new or used cars and two-wheelers. The vehicle RC remains hypothecated to the lender until the loan is fully repaid.",
            salariedDocs = listOf(
                "PAN Card & Aadhaar Card",
                "Last 3 months Salary Slips",
                "Last 3–6 months Bank Statement",
                "Dealer Proforma Invoice (On-Road Price Quote)",
                "Driving License (optional / bank dependent)"
            ),
            selfEmployedDocs = listOf(
                "PAN Card & Aadhaar Card",
                "Business Proof (GST / Udyam / Shop License)",
                "Last 2 years ITR",
                "Last 6 months Bank Statement",
                "Dealer Proforma Invoice / Used Car Valuation Report"
            )
        ),
        LoanTypeInfo(
            key = "education",
            titleHi = "Education Loan",
            titleEn = "Education Loan",
            rateRangeHi = "Approx 8.5% – 14% p.a. (course & institute ke hisaab se)",
            rateRangeEn = "Approx 8.5% – 14% p.a. (varies by course & institute)",
            tenureHi = "10 – 15 Saal tak (Moratorium ke baad)",
            tenureEn = "Up to 10 – 15 Years (after moratorium)",
            descHi = "India ya videsh me higher studies (UG/PG/MBA/MS) ke liye. Tuition fee, hostel aur books cover hote hain. Parents aam taur par co-applicant hote hain.",
            descEn = "For higher studies in India or abroad covering tuition, hostel, and books. Includes study moratorium period; parents usually act as co-applicants.",
            salariedDocs = listOf(
                "Student & Co-Applicant (Parent) PAN + Aadhaar",
                "College Admission / Offer Letter & Fee Structure",
                "10th, 12th, Graduation Marksheets & Entrance Exam Score (JEE/CAT/GRE/IELTS)",
                "Co-Applicant Last 3–6 months Salary Slips & Form 16",
                "Co-Applicant Last 6 months Bank Statement",
                "Collateral Documents (sirf badi loan raashi par)"
            ),
            selfEmployedDocs = listOf(
                "Student & Co-Applicant PAN + Aadhaar",
                "College Admission Letter & Detailed Fee Schedule",
                "Academic Marksheets & Entrance Test Scores",
                "Co-Applicant Last 2–3 years ITR & Business Proof",
                "Co-Applicant Last 6–12 months Bank Statement",
                "Collateral / Property / FD Papers (agar applicable ho)"
            )
        ),
        LoanTypeInfo(
            key = "business",
            titleHi = "Business Loan",
            titleEn = "Business Loan",
            rateRangeHi = "Approx 11% – 24% p.a. (secured/unsecured ke hisaab se)",
            rateRangeEn = "Approx 11% – 24% p.a. (secured vs unsecured)",
            tenureHi = "1 – 5 Saal (Term) / Yearly (OD/CC)",
            tenureEn = "1 – 5 Years (Term) / Yearly (OD/CC)",
            descHi = "Vyapar badhane, machine kharidne ya working capital ke liye. GST returns, ITR aur bank turnover dekhkar bank eligibility tay karta hai.",
            descEn = "For business expansion, machinery purchase, or working capital. Banks assess GST returns, ITR, business vintage, and bank account turnover.",
            salariedDocs = listOf(
                "Note: Regular Business Loan aam taur par business owners ke liye hota hai.",
                "Agar job ke saath naya business shuru kar rahe hain, to Mudra / PMEGP ya Personal Loan explore karein.",
                "PAN, Aadhaar & Project Report (naye business ke liye)",
                "Last 6 months Bank Statement & Salary Slips (co-applicant / net worth proof)"
            ),
            selfEmployedDocs = listOf(
                "Proprietor / Partners / Directors PAN & Aadhaar",
                "Udyam Registration Certificate + GST Certificate",
                "Partnership Deed / MOA & AOA / Shop Act License",
                "Last 2–3 years ITR, Audited Balance Sheet & P&L",
                "Last 12 months Current Account Bank Statement & GST Returns",
                "Existing Loan Sanction Letters (agar koi loan chal raha ho)"
            )
        ),
        LoanTypeInfo(
            key = "gold",
            titleHi = "Gold Loan",
            titleEn = "Gold Loan",
            rateRangeHi = "Approx 8.5% – 15% p.a. (bank/NBFC ke hisaab se)",
            rateRangeEn = "Approx 8.5% – 15% p.a. (varies by lender)",
            tenureHi = "3 Mahine – 3 Saal",
            tenureEn = "3 Months – 3 Years",
            descHi = "18–22 karat sone ke gehne girvi rakhkar jaldi milne wala secured loan. Kam documentation aur fast process, lekin samay par bhugtan zaroori hai.",
            descEn = "Fast secured loan against 18–22 karat gold jewellery. Minimal documentation and lower interest than personal loans, subject to timely repayment.",
            salariedDocs = listOf(
                "PAN Card & Aadhaar Card (KYC)",
                "Passport-size Photo",
                "Active Bank Account Details (disbursement ke liye)",
                "18–22 Karat Gold Ornaments (bank purity check karega)",
                "Income proof aam taur par zaroori nahi hota (badi raashi par bank maang sakta hai)"
            ),
            selfEmployedDocs = listOf(
                "PAN Card & Aadhaar Card (KYC)",
                "Passport-size Photo",
                "Active Bank Account Details",
                "18–22 Karat Gold Jewellery / Bank-issued Gold Coins (rules ke hisaab se)",
                "Note: Bullion / gold bars par aam taur par loan nahi milta"
            )
        ),
        LoanTypeInfo(
            key = "mudra",
            titleHi = "Mudra Loan (PMMY)",
            titleEn = "Mudra Loan (PMMY)",
            rateRangeHi = "Bank / NBFC norms ke hisaab se (collateral-free)",
            rateRangeEn = "As per Bank / NBFC norms (collateral-free)",
            tenureHi = "1 – 5 Saal (Scheme ke hisaab se)",
            tenureEn = "1 – 5 Years (varies by scheme)",
            descHi = "Bharat Sarkar ki scheme chhote non-farm businesses ke liye: Shishu (₹50k tak), Kishore (₹50k–₹5L), Tarun (₹5L–₹10L), Tarun Plus (₹10L–₹20L sharton ke saath).",
            descEn = "Govt of India collateral-free scheme for micro/small non-farm businesses: Shishu (up to ₹50k), Kishore (₹50k–₹5L), Tarun (₹5L–₹10L), Tarun Plus (up to ₹20L, conditions apply).",
            salariedDocs = listOf(
                "Note: Mudra loan naya ya chalta hua chhota business/dukaan/service shuru karne ke liye hai.",
                "Applicant PAN Card, Aadhaar Card & Photos",
                "Simple Business Plan / Project Report (kya kaam shuru karenge)",
                "Machine / Equipment Quotation (agar kharidna hai)",
                "Last 6 months Bank Statement & Category Certificate (SC/ST/OBC/Minority agar applicable ho)"
            ),
            selfEmployedDocs = listOf(
                "Applicant PAN Card, Aadhaar Card & Passport Photos",
                "Udyam Registration (free online) / Shop License / Local Business Proof",
                "Last 6–12 months Bank Statement",
                "Quotation of Machinery / Raw Material / Business Project Report",
                "ITR / Sales-Purchase Record (Kishore / Tarun / Tarun Plus ke liye)"
            )
        )
    )

    val officialPortals: List<PortalLink> = listOf(
        PortalLink(
            name = "JanSamarth Portal",
            subtitleHi = "Sarkari Credit-Linked Schemes (Mudra, Education)",
            subtitleEn = "Govt Credit-Linked Schemes (Mudra, Education)",
            url = "https://www.jansamarth.in/"
        ),
        PortalLink(
            name = "Udyam Registration",
            subtitleHi = "Free MSME Registration Certificate",
            subtitleEn = "Free MSME Registration Certificate",
            url = "https://udyamregistration.gov.in/"
        ),
        PortalLink(
            name = "PMMY Mudra Official",
            subtitleHi = "Mudra Loan Guidelines & Schemes",
            subtitleEn = "Mudra Loan Guidelines & Schemes",
            url = "https://www.mudra.org.in/"
        ),
        PortalLink(
            name = "Vidya Lakshmi Portal",
            subtitleHi = "Education Loans & Scholarships",
            subtitleEn = "Education Loans & Scholarships",
            url = "https://www.vidyalakshmi.co.in/"
        ),
        PortalLink(
            name = "DigiLocker",
            subtitleHi = "Digital PAN, Aadhaar, RC & Verified Docs",
            subtitleEn = "Digital PAN, Aadhaar, RC & Verified Docs",
            url = "https://www.digilocker.gov.in/"
        ),
        PortalLink(
            name = "Income Tax e-Filing",
            subtitleHi = "ITR Download & PAN Verification",
            subtitleEn = "ITR Download & PAN Verification",
            url = "https://www.incometax.gov.in/"
        ),
        PortalLink(
            name = "UIDAI (Aadhaar)",
            subtitleHi = "Aadhaar Update & e-Aadhaar Services",
            subtitleEn = "Aadhaar Update & e-Aadhaar Services",
            url = "https://uidai.gov.in/"
        ),
        PortalLink(
            name = "RBI CMS Ombudsman",
            subtitleHi = "Bank / NBFC Complaint Portal (Free)",
            subtitleEn = "Bank / NBFC Complaint Portal (Free)",
            url = "https://cms.rbi.org.in/"
        )
    )

    val gyaanTopics: List<GyaanTopic> = listOf(
        GyaanTopic(
            id = "cibil",
            titleHi = "CIBIL Score (Credit Score)",
            titleEn = "CIBIL Score (Credit Score)",
            summaryHi = "CIBIL score 300 se 900 ke beech ka number hai jo batata hai ki aapne purane loans aur credit card bills kitni imaandari se samay par chukaye hain. 750+ score achha maana jaata hai aur isse kam interest rate milne ki sambhavna badhti hai.",
            summaryEn = "A 3-digit score (300–900) reflecting your loan and credit card repayment history. A score of 750+ is considered strong and helps qualify for better interest rates.",
            tipHi = "Tip: EMI aur credit card bill hamesha due date se pehle bharein aur credit limit ka 30% se kam use karein.",
            tipEn = "Tip: Always pay EMIs and full credit card bills on time, and keep credit utilization under 30%."
        ),
        GyaanTopic(
            id = "processing_fee",
            titleHi = "Processing Fee",
            titleEn = "Processing Fee",
            summaryHi = "Loan application process karne, KYC aur documents verify karne ke liye bank ek upfront fee leta hai (aam taur par loan ka 0.5% se 3% + GST). Yeh fee aksar loan amount me se kaat kar aapko baki paisa diya jaata hai aur yeh non-refundable hoti hai.",
            summaryEn = "An upfront administrative fee (usually 0.5%–3% + GST) charged by lenders to verify documents and process your loan. It is generally non-refundable.",
            tipHi = "Tip: Festival offers ya salary account bank me processing fee par chhoot ke liye zaroor negotiate karein.",
            tipEn = "Tip: Always negotiate processing fees, especially with your existing salary bank."
        ),
        GyaanTopic(
            id = "foreclosure",
            titleHi = "Foreclosure (Loan Jaldi Band Karna)",
            titleEn = "Foreclosure (Early Loan Closure)",
            summaryHi = "Tenure khatam hone se pehle poora bacha hua loan ek saath chuka dena Foreclosure kehlata hai. RBI niyam ke tahat individual floating-rate home loans par foreclosure charge ZERO hota hai, lekin fixed-rate personal/car loans par 2%–5% (+GST) charge lag sakta hai.",
            summaryEn = "Closing your loan completely before tenure ends. Under RBI norms, individual floating-rate non-business term loans have zero foreclosure fee, while fixed-rate loans may charge 2%–5% + GST.",
            tipHi = "Tip: Loan lene se pehle lock-in period aur foreclosure charges Key Fact Statement (KFS) me check karein.",
            tipEn = "Tip: Check lock-in period and foreclosure fees in the Key Fact Statement (KFS) before signing."
        ),
        GyaanTopic(
            id = "flat_vs_reducing",
            titleHi = "Flat vs Reducing Interest Rate",
            titleEn = "Flat vs Reducing Balance Rate",
            summaryHi = "Flat rate me har mahine shuruati poore loan amount par byaaj lagta hai, bhale hi aap aadha paisa chuka chuke hon. Reducing balance rate me sirf bache hue principal par byaaj lagta hai. 10% Flat rate lagbhag 17%–18% Reducing rate ke barabar mehenga padta hai!",
            summaryEn = "Flat rate charges interest on the full original principal throughout the tenure, while reducing balance charges interest only on the remaining principal. A 10% flat rate roughly equals 17%–18% reducing rate!",
            tipHi = "Tip: Hamesha bank/dealer se poochein: 'Iska Reducing Balance Rate aur APR kitna hai?'",
            tipEn = "Tip: Always ask the lender or dealer for the Reducing Balance Rate and APR."
        ),
        GyaanTopic(
            id = "hidden_charges",
            titleHi = "Hidden / Extra Charges",
            titleEn = "Hidden & Extra Charges",
            summaryHi = "Sirf kam interest rate dekhkar loan na lein. Processing fee ke alawa documentation fee, legal/valuation charges, stamp duty, franking charges, NACH setup fee, statement/NOC charges aur insurance bundle aapka total kharcha badha sakte hain.",
            summaryEn = "Beyond interest rate, check for legal/technical fees, stamp duty, documentation fee, NACH/bounce fees, and bundled insurance which increase your actual cost.",
            tipHi = "Tip: Sign karne se pehle bank se RBI mandatory 'Key Fact Statement (KFS)' zaroor maangein.",
            tipEn = "Tip: Always demand the RBI-mandated Key Fact Statement (KFS) before signing."
        ),
        GyaanTopic(
            id = "emi_bounce",
            titleHi = "EMI Bounce hone ka Asar",
            titleEn = "Impact of EMI Bounce",
            summaryHi = "Due date par bank account me paisa na hone se EMI bounce hoti hai. Isse aapke bank ka ECS/NACH return charge + lender ki late penalty lagti hai. 30 din se zyada late hone par CIBIL score tezi se girta hai, aur 90 din (3 EMIs) miss hone par loan NPA ban sakta hai.",
            summaryEn = "Insufficient balance on due date triggers bank bounce charges plus lender penal charges. Delays beyond 30 days hurt your CIBIL score sharply, and 90 days of default can classify the account as NPA.",
            tipHi = "Tip: Due date se 2 din pehle account balance check karein aur emergency fund me kam se kam 3 EMIs rakhein.",
            tipEn = "Tip: Keep sufficient balance 2 days before due date and maintain at least 3 EMIs as an emergency buffer."
        )
    )
}
