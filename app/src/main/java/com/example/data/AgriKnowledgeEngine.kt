package com.example.data

import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pure agronomy calculation & knowledge engine powering:
 * - Crop Calendar stage generation
 * - Fertilizer & Seed Dosage Calculator
 * - Government Schemes & Subsidy Directory
 * - Smart Irrigation Planner
 * - Crop Rotation & Intercropping Advisor
 * - Livestock Feed Ration & Vaccination Schedules
 */
object AgriKnowledgeEngine {

    private const val DAY_MS = 86_400_000L

    // ==================== 1. CROP CALENDAR GENERATOR ====================

    fun generateStagesForPlan(plan: CropPlan, crop: CropInfo?): List<CropCalendarStage> {
        val base = plan.sowingDateEpochMs
        val durationDays = inferCropDurationDays(plan.cropId, crop?.harvestTimeline)
        val basalHint = crop?.npkSchedule?.firstOrNull() ?: "Apply recommended basal NPK & well-rotted FYM"
        val topDressHint = crop?.npkSchedule?.getOrNull(1) ?: "Apply split Urea top-dressing with light irrigation"
        val irrigHint = crop?.irrigationStages?.firstOrNull() ?: "Ensure critical root-zone moisture without waterlogging"

        return listOf(
            CropCalendarStage(
                stageIndex = 0,
                title = "Sowing & Basal Nutrition",
                dayOffset = 0,
                dueDateEpochMs = base,
                actionSummary = "Seed rate: ${crop?.seedRatePerAcre ?: "Standard recommended rate"}. $basalHint.",
                category = "SOWING"
            ),
            CropCalendarStage(
                stageIndex = 1,
                title = "Germination & Gap Filling",
                dayOffset = 10,
                dueDateEpochMs = base + 10 * DAY_MS,
                actionSummary = "Check uniform emergence across ${"%.1f".format(plan.acres)} acres. Re-sow gaps & give light life irrigation.",
                category = "IRRIGATION"
            ),
            CropCalendarStage(
                stageIndex = 2,
                title = "1st Weeding & Top-Dressing",
                dayOffset = (durationDays * 0.25).roundToInt().coerceIn(20, 35),
                dueDateEpochMs = base + (durationDays * 0.25).roundToInt().coerceIn(20, 35) * DAY_MS,
                actionSummary = "Remove competing weeds early. $topDressHint.",
                category = "FERTILIZER"
            ),
            CropCalendarStage(
                stageIndex = 3,
                title = "Vegetative Pest & Foliar Watch",
                dayOffset = (durationDays * 0.45).roundToInt().coerceIn(38, 60),
                dueDateEpochMs = base + (durationDays * 0.45).roundToInt().coerceIn(38, 60) * DAY_MS,
                actionSummary = "Inspect leaf undersides for sucking pests/spots. Spray Neem oil 3ml/L preventively in calm morning wind.",
                category = "PEST_WATCH"
            ),
            CropCalendarStage(
                stageIndex = 4,
                title = "Flowering & Critical Irrigation",
                dayOffset = (durationDays * 0.65).roundToInt().coerceIn(55, 85),
                dueDateEpochMs = base + (durationDays * 0.65).roundToInt().coerceIn(55, 85) * DAY_MS,
                actionSummary = "Critical yield window! $irrigHint. Avoid moisture stress and apply potash booster if needed.",
                category = "IRRIGATION"
            ),
            CropCalendarStage(
                stageIndex = 5,
                title = "Maturity & Harvest Readiness",
                dayOffset = durationDays,
                dueDateEpochMs = base + durationDays * DAY_MS,
                actionSummary = "Stop irrigation 7–10 days before harvest. Harvest at peak maturity (${crop?.harvestTimeline ?: "$durationDays days"}) & check Mandi prices.",
                category = "HARVEST"
            )
        )
    }

    private fun inferCropDurationDays(cropId: String, timelineText: String?): Int {
        val text = timelineText.orEmpty()
        val match = Regex("(\\d{2,3})").find(text)?.groupValues?.getOrNull(1)?.toIntOrNull()
        if (match != null && match in 45..365) return match
        return when (cropId.lowercase()) {
            "paddy", "rice" -> 125
            "cotton" -> 160
            "chilli" -> 150
            "maize" -> 105
            "groundnut" -> 110
            "tomato" -> 95
            "turmeric" -> 240
            "sugarcane" -> 310
            "bengal_gram", "chickpea", "black_gram" -> 90
            "onion" -> 115
            "potato" -> 100
            "brinjal" -> 120
            "okra" -> 85
            "cauliflower", "cabbage" -> 80
            "carrot" -> 95
            "bitter_gourd", "bottle_gourd" -> 95
            "spinach" -> 50
            "green_peas" -> 75
            "garlic" -> 145
            "watermelon" -> 80
            "muskmelon" -> 75
            "banana" -> 330
            "papaya" -> 285
            "mango", "guava", "pomegranate", "grapes", "sweet_orange", "sapota" -> 150
            else -> 115
        }
    }

    // ==================== 2. FERTILIZER & SEED DOSAGE CALCULATOR ====================

    private data class CropNutrientProfile(
        val seedKgPerAcre: Double,
        val seedPricePerKg: Int,
        val nKgPerAcre: Double,
        val pKgPerAcre: Double,
        val kKgPerAcre: Double,
        val fymTonnesPerAcre: Double
    )

    private fun nutrientProfileFor(cropId: String): CropNutrientProfile = when (cropId.lowercase()) {
        "paddy", "rice" -> CropNutrientProfile(25.0, 48, 48.0, 24.0, 20.0, 4.0)
        "cotton" -> CropNutrientProfile(1.0, 1700, 48.0, 24.0, 24.0, 4.0)
        "chilli" -> CropNutrientProfile(0.6, 4200, 60.0, 25.0, 25.0, 6.0)
        "tomato" -> CropNutrientProfile(0.18, 12000, 50.0, 25.0, 25.0, 6.0)
        "maize" -> CropNutrientProfile(8.0, 320, 50.0, 24.0, 20.0, 4.0)
        "groundnut" -> CropNutrientProfile(45.0, 115, 10.0, 18.0, 20.0, 3.0)
        "sugarcane" -> CropNutrientProfile(3200.0, 4, 100.0, 40.0, 45.0, 8.0)
        "turmeric" -> CropNutrientProfile(850.0, 45, 70.0, 25.0, 50.0, 8.0)
        "wheat" -> CropNutrientProfile(45.0, 45, 48.0, 24.0, 16.0, 3.0)
        "onion" -> CropNutrientProfile(4.0, 2200, 45.0, 22.0, 30.0, 6.0)
        "potato" -> CropNutrientProfile(700.0, 38, 60.0, 30.0, 45.0, 6.0)
        "brinjal" -> CropNutrientProfile(0.10, 14000, 45.0, 24.0, 25.0, 5.0)
        "okra" -> CropNutrientProfile(3.0, 1600, 36.0, 18.0, 18.0, 4.0)
        "cauliflower" -> CropNutrientProfile(0.14, 18000, 50.0, 24.0, 28.0, 6.0)
        "cabbage" -> CropNutrientProfile(0.14, 15000, 55.0, 24.0, 30.0, 6.0)
        "carrot" -> CropNutrientProfile(2.2, 1800, 26.0, 18.0, 32.0, 5.0)
        "bitter_gourd" -> CropNutrientProfile(0.7, 5200, 38.0, 20.0, 24.0, 4.0)
        "bottle_gourd" -> CropNutrientProfile(0.6, 3800, 38.0, 20.0, 24.0, 5.0)
        "spinach" -> CropNutrientProfile(11.0, 360, 32.0, 14.0, 14.0, 4.0)
        "green_peas" -> CropNutrientProfile(32.0, 160, 12.0, 24.0, 18.0, 3.0)
        "garlic" -> CropNutrientProfile(200.0, 140, 40.0, 22.0, 28.0, 6.0)
        "watermelon" -> CropNutrientProfile(0.35, 16000, 40.0, 24.0, 36.0, 5.0)
        "muskmelon" -> CropNutrientProfile(0.30, 18000, 36.0, 22.0, 32.0, 4.0)
        "banana" -> CropNutrientProfile(1250.0, 16, 120.0, 35.0, 150.0, 10.0)
        "papaya" -> CropNutrientProfile(0.11, 26000, 65.0, 30.0, 75.0, 8.0)
        "mango", "sapota", "guava", "sweet_orange" -> CropNutrientProfile(60.0, 120, 40.0, 22.0, 45.0, 6.0)
        "pomegranate", "grapes" -> CropNutrientProfile(350.0, 45, 55.0, 28.0, 60.0, 8.0)
        else -> CropNutrientProfile(12.0, 160, 40.0, 20.0, 20.0, 4.0)
    }

    fun calculateDosage(
        crop: CropInfo,
        areaValue: Double,
        unit: LandUnit,
        nitrogenLevel: NutrientLevel,
        phosphorusLevel: NutrientLevel,
        potashLevel: NutrientLevel
    ): DosageResult {
        val acres = (areaValue * unit.acresFactor).coerceAtLeast(0.05)
        val profile = nutrientProfileFor(crop.id)

        val targetN = profile.nKgPerAcre * nitrogenLevel.multiplier * acres
        val targetP = profile.pKgPerAcre * phosphorusLevel.multiplier * acres
        val targetK = profile.kKgPerAcre * potashLevel.multiplier * acres

        // DAP (18-46-0) supplies P first, and also contributes 18% N
        val dapKg = targetP / 0.46
        val nFromDap = dapKg * 0.18
        val remainingN = max(0.0, targetN - nFromDap)
        // Urea (46-0-0) supplies remaining N
        val ureaKg = remainingN / 0.46
        // MOP (0-0-60) supplies K
        val mopKg = targetK / 0.60

        val ureaBags = ureaKg / 45.0
        val dapBags = dapKg / 50.0
        val mopBags = mopKg / 50.0
        val seedKg = profile.seedKgPerAcre * acres
        val fymTonnes = profile.fymTonnesPerAcre * acres

        // Standard subsidized Indian MRP estimates
        val seedCost = (seedKg * profile.seedPricePerKg).roundToInt()
        val fertCost = (ureaBags * 268.0 + dapBags * 1350.0 + mopBags * 1650.0).roundToInt()

        val basalUrea = ureaBags * 0.35
        val firstSplitUrea = ureaBags * 0.35
        val secondSplitUrea = ureaBags * 0.30

        val schedule = listOf(
            "Basal (At Sowing): Apply full ${"%.1f".format(dapBags)} bags DAP + ${"%.1f".format(mopBags * 0.5)} bags MOP + ${"%.1f".format(basalUrea)} bags Urea + ${"%.1f".format(fymTonnes)} t organic compost.",
            "1st Top-Dress (25–30 DAS): Broadcast ${"%.1f".format(firstSplitUrea)} bags Urea after weeding & light irrigation.",
            "2nd Top-Dress (50–60 DAS): Apply ${"%.1f".format(secondSplitUrea)} bags Urea + remaining ${"%.1f".format(mopBags * 0.5)} bags MOP at flowering/panicle stage."
        )

        return DosageResult(
            areaInAcres = acres,
            seedKg = seedKg,
            ureaBags45Kg = ureaBags,
            dapBags50Kg = dapBags,
            mopBags50Kg = mopBags,
            fymTonnes = fymTonnes,
            estimatedSeedCostInr = seedCost,
            estimatedFertilizerCostInr = fertCost,
            totalInputCostInr = seedCost + fertCost,
            splitSchedule = schedule
        )
    }

    // ==================== 4. GOVERNMENT SCHEMES & SUBSIDY GUIDE ====================

    val allGovtSchemes: List<GovtScheme> = listOf(
        GovtScheme(
            id = "pm_kisan",
            name = "PM-KISAN Samman Nidhi",
            stateScope = "All India",
            category = "Direct Benefit",
            benefitHighlight = "₹6,000 / year direct to bank (3 installments)",
            summary = "Central income support scheme transferring ₹2,000 every 4 months directly into Aadhaar-seeded bank accounts of landholding farmer families.",
            releaseSchedule = "Every 4 months: Apr–Jul • Aug–Nov • Dec–Mar",
            nextReleaseTiming = "Dec–Mar Installment Window (₹2,000 DBT batch)",
            applicationWindow = "Open Year-Round (eKYC mandatory before batch cutoff)",
            eligibilityCriteria = listOf(
                "Landholding farmer family with cultivable land record (RoR / Pattadar Passbook)",
                "Aadhaar linked with bank account (eKYC completed)",
                "Not an income-tax payer or institutional landholder"
            ),
            requiredDocuments = listOf("Aadhaar Card", "Land Record / Passbook", "Bank Passbook with IFSC", "Active Mobile Number"),
            portalUrl = "https://pmkisan.gov.in",
            smallFarmerPriority = true
        ),
        GovtScheme(
            id = "pmfby",
            name = "PM Fasal Bima Yojana (PMFBY)",
            stateScope = "All India",
            category = "Insurance",
            benefitHighlight = "Crop loss cover at 2% Kharif / 1.5% Rabi premium",
            summary = "Comprehensive crop insurance covering yield losses from unseasonal rain, cyclone, drought, hailstorm, pests, and post-harvest damage.",
            releaseSchedule = "Claims settled within 2 months post-harvest yield audit",
            nextReleaseTiming = "Rabi Enrollment & Premium Cutoff: 31 Dec (Kharif: 31 Jul)",
            applicationWindow = "Seasonal: June–July (Kharif) & Nov–Dec (Rabi)",
            eligibilityCriteria = listOf(
                "All farmers including sharecroppers and tenant farmers growing notified crops",
                "Enroll before seasonal cut-off date via bank, CSC, or PMFBY portal",
                "Report localized calamity within 72 hours"
            ),
            requiredDocuments = listOf("Aadhaar Card", "Land Lease or Ownership Proof", "Sowing Certificate", "Bank Account Proof"),
            portalUrl = "https://pmfby.gov.in",
            smallFarmerPriority = true
        ),
        GovtScheme(
            id = "pmksy_drip",
            name = "PMKSY — Per Drop More Crop (Micro Irrigation)",
            stateScope = "All India",
            category = "Irrigation Subsidy",
            benefitHighlight = "55%–90% subsidy on Drip & Sprinkler systems",
            summary = "Subsidizes drip and sprinkler micro-irrigation installation to cut water usage by up to 50% and boost horticulture & field crop yield.",
            releaseSchedule = "Subsidy sanctioned 30–45 days after field geo-tag inspection",
            nextReleaseTiming = "FY 2026–27 District Target Allocation Open Now",
            applicationWindow = "Rolling applications via State Horticulture / MIP portal",
            eligibilityCriteria = listOf(
                "Small & marginal farmers receive 55%+ subsidy (higher state top-ups in AP/TS/KA/TN)",
                "Available water source (borewell, open well, farm pond, or canal)",
                "Up to 5 hectares eligible per beneficiary"
            ),
            requiredDocuments = listOf("Aadhaar Card", "Land Record (1B / Adangal)", "Water Source Proof", "Quotation from empanelled drip vendor"),
            portalUrl = "https://pmksy.gov.in",
            smallFarmerPriority = true
        ),
        GovtScheme(
            id = "kcc",
            name = "Kisan Credit Card (KCC)",
            stateScope = "All India",
            category = "Credit",
            benefitHighlight = "Crop & dairy loans at effective 4% interest",
            summary = "Short-term revolving credit for seeds, fertilizers, labor, and livestock working capital with 3% prompt-repayment interest subvention.",
            releaseSchedule = "Sanctioned in 14 days; annual renewal before crop harvest",
            nextReleaseTiming = "Rabi / Summer Limit Renewal & 3% Interest Rebate Window",
            applicationWindow = "Open All Year at Rural / Co-op / PSU Banks & CSC",
            eligibilityCriteria = listOf(
                "Owner cultivators, tenant farmers, dairy & fisheries farmers",
                "Collateral-free limit up to ₹1.6 lakh (higher with land mortgage)",
                "Prompt repayment within due date unlocks effective 4% p.a. rate"
            ),
            requiredDocuments = listOf("Aadhaar & PAN", "Land Records / Dairy Society Letter", "2 Passport Photos", "Bank KYC"),
            portalUrl = "https://www.myscheme.gov.in/schemes/kcc",
            smallFarmerPriority = true
        ),
        GovtScheme(
            id = "soil_health_card",
            name = "Soil Health Card Scheme",
            stateScope = "All India",
            category = "Soil & Inputs",
            benefitHighlight = "Free soil NPK & micronutrient lab report",
            summary = "Provides crop-wise soil nutrient status and exact fertilizer dosage recommendations every 2 years to prevent overuse of Urea and DAP.",
            releaseSchedule = "Lab cards issued 15–21 days after sample collection",
            nextReleaseTiming = "Pre-Sowing Soil Sampling Drive (Before Kharif & Rabi)",
            applicationWindow = "Submit soil sample anytime at local KVK or RSK",
            eligibilityCriteria = listOf(
                "All farmers across India can submit soil samples at nearest KVK or Agriculture Office",
                "Zero testing fee for standard 12-parameter soil card"
            ),
            requiredDocuments = listOf("Aadhaar Card", "Survey / Plot Number", "Mobile Number"),
            portalUrl = "https://soilhealth.dac.gov.in",
            smallFarmerPriority = true
        ),
        GovtScheme(
            id = "pm_kusum",
            name = "PM-KUSUM Solar Water Pump Subsidy",
            stateScope = "All India",
            category = "Irrigation Subsidy",
            benefitHighlight = "60% subsidy + 30% bank loan on Solar Pumps",
            summary = "Helps farmers install standalone solar irrigation pumps (2 HP to 10 HP) so they save diesel costs and irrigate during daytime power cuts.",
            releaseSchedule = "State DISCOM / Nodal Agency releases district lottery slots quarterly",
            nextReleaseTiming = "Q4 State Solar Pump Vendor Selection & Subsidy Slot",
            applicationWindow = "State-wise Portal Window (Check District Nodal Office)",
            eligibilityCriteria = listOf(
                "Individual farmers, FPOs, or water user associations",
                "Farmer pays ~10% upfront; 60% shared by Central & State governments"
            ),
            requiredDocuments = listOf("Aadhaar Card", "Land & Borewell Proof", "Bank Account Passbook"),
            portalUrl = "https://pmkusum.mnre.gov.in",
            smallFarmerPriority = false
        ),
        GovtScheme(
            id = "ap_annadata",
            name = "AP Annadata Sukhibhava & APMIP Drip Top-Up",
            stateScope = "Andhra Pradesh",
            category = "Direct Benefit",
            benefitHighlight = "Up to ₹20,000/yr input aid + 90% APMIP drip grant",
            summary = "Andhra Pradesh state farmer investment assistance combined with PM-KISAN plus enhanced micro-irrigation subsidies for SC/ST and small farmers.",
            releaseSchedule = "Disbursed in 3 seasonal tranches aligned with Kharif & Rabi",
            nextReleaseTiming = "Rabi Tranche Release after RSK e-Crop Verification",
            applicationWindow = "Verify e-Crop & eKYC at Village Rythu Seva Kendra (RSK)",
            eligibilityCriteria = listOf(
                "Resident farmer of Andhra Pradesh with e-Crop registration",
                "Valid Pattadar Passbook / CCRC tenant card",
                "Verified at local Rythu Seva Kendra (RSK)"
            ),
            requiredDocuments = listOf("Aadhaar Card", "Pattadar Passbook / CCRC", "e-Crop Booking Receipt", "Bank Account"),
            portalUrl = "https://apagrisnet.gov.in",
            smallFarmerPriority = true
        ),
        GovtScheme(
            id = "ts_rythu_bharosa",
            name = "Telangana Rythu Bharosa & Crop Loan Support",
            stateScope = "Telangana",
            category = "Direct Benefit",
            benefitHighlight = "Seasonal per-acre investment support",
            summary = "Telangana state direct investment support for Kharif (Vanakalam) and Rabi (Yasangi) agricultural inputs.",
            releaseSchedule = "Twice yearly: Vanakalam (Jun–Jul) & Yasangi (Dec–Jan)",
            nextReleaseTiming = "Yasangi (Rabi) Per-Acre Release Window (Dec–Jan)",
            applicationWindow = "Automatic via Dharani land records & MeeSeva grievance window",
            eligibilityCriteria = listOf(
                "Cultivating farmers in Telangana with Dharani land records",
                "Active bank account linked to Aadhaar"
            ),
            requiredDocuments = listOf("Aadhaar Card", "Dharani Passbook", "Bank Details"),
            portalUrl = "https://agri.telangana.gov.in",
            smallFarmerPriority = true
        ),
        GovtScheme(
            id = "enam",
            name = "e-NAM Digital Mandi Trading",
            stateScope = "All India",
            category = "Soil & Inputs",
            benefitHighlight = "Transparent online bidding across APMC Mandis",
            summary = "Pan-India electronic trading portal connecting APMC mandis so farmers receive competitive bids and direct bank settlement.",
            releaseSchedule = "Direct online payment settled within 24–48 hrs of lot acceptance",
            nextReleaseTiming = "Daily Live APMC E-Bidding (6:00 AM – 5:00 PM)",
            applicationWindow = "Instant free registration online or at APMC Mandi gate",
            eligibilityCriteria = listOf(
                "Any farmer selling produce at an e-NAM integrated mandi",
                "Free registration at mandi gate or online portal"
            ),
            requiredDocuments = listOf("Aadhaar Card", "Bank Account & IFSC", "Mobile Number"),
            portalUrl = "https://www.enam.gov.in",
            smallFarmerPriority = false
        )
    )

    // ==================== 6. SMART IRRIGATION PLANNER ====================

    fun calculateIrrigationPlan(
        crop: CropInfo,
        stage: CropGrowthStage,
        soil: SoilProfile?,
        method: IrrigationMethod,
        acres: Double,
        weather: WeatherAdvisoryData?
    ): IrrigationRecommendation {
        val tempC = weather?.temperatureC ?: 31.0
        val humidity = weather?.humidityPercent ?: 58
        val rainProb = weather?.rainProbabilityPercent ?: 20

        // Base water need per acre per irrigation (liters)
        val baseLitersPerAcre = when (crop.id.lowercase()) {
            "paddy", "rice" -> 180_000
            "sugarcane", "banana" -> 150_000
            "chilli", "tomato", "brinjal", "cabbage", "cauliflower" -> 85_000
            "onion", "garlic", "carrot", "okra", "spinach" -> 68_000
            "watermelon", "muskmelon", "bitter_gourd", "bottle_gourd" -> 76_000
            "papaya", "grapes", "pomegranate", "sweet_orange", "mango", "guava", "sapota" -> 92_000
            "cotton", "maize", "turmeric", "potato" -> 105_000
            "groundnut", "green_peas" -> 78_000
            else -> 95_000
        }

        // Soil water retention modifier
        val soilIntervalBonus = when (soil?.id?.lowercase()) {
            "black_cotton", "clay" -> 2
            "alluvial", "loamy" -> 1
            "red_sandy", "sandy" -> -1
            else -> 0
        }

        val tempFactor = when {
            tempC >= 37.0 -> 1.25
            tempC >= 32.0 -> 1.10
            tempC <= 22.0 -> 0.85
            else -> 1.0
        }
        val humidityFactor = if (humidity < 45) 1.12 else if (humidity > 78) 0.88 else 1.0

        val floodLitersPerAcre = (baseLitersPerAcre * stage.waterMultiplier * tempFactor * humidityFactor).roundToInt()
        val effectiveLitersPerAcre = (floodLitersPerAcre * method.efficiencyFactor).roundToInt()
        val totalLiters = (effectiveLitersPerAcre * acres.coerceAtLeast(0.1)).roundToInt()
        val savedLiters = max(0, ((floodLitersPerAcre - effectiveLitersPerAcre) * acres.coerceAtLeast(0.1)).roundToInt())

        val baseInterval = when (method) {
            IrrigationMethod.DRIP -> 2
            IrrigationMethod.SPRINKLER -> 4
            IrrigationMethod.FURROW -> 6
            IrrigationMethod.FLOOD -> 7
        }
        val adjustedInterval = (baseInterval + soilIntervalBonus - (if (tempC >= 36.0) 1 else 0) - (if (stage == CropGrowthStage.FLOWERING) 1 else 0))
            .coerceIn(if (method == IrrigationMethod.DRIP) 1 else 2, 10)

        // Typical 5 HP pump discharges ~22,000 L/hr
        val pumpHours = (totalLiters / 22_000.0).coerceAtLeast(0.3)

        val (decision, headline, detail) = when {
            rainProb >= 60 -> Triple(
                "DELAY_RAIN",
                "Hold Irrigation — High Rain Chance ($rainProb%)",
                "Forecast shows $rainProb% rain probability in ${weather?.districtName ?: "your area"}. Pause watering for 24–48 hours to avoid root rot and save pump power."
            )
            stage == CropGrowthStage.FLOWERING || tempC >= 35.0 || soil?.id?.contains("sandy") == true -> Triple(
                "IRRIGATE_TODAY",
                "Irrigate Today (${method.label})",
                "At ${"%.1f".format(tempC)}°C during ${stage.label.lowercase()}, ${crop.nameEn} needs steady root moisture. Apply ~${effectiveLitersPerAcre / 1000}k L/acre early morning."
            )
            else -> Triple(
                "SCHEDULE_LATER",
                "Irrigate Every $adjustedInterval Days",
                "Weather is moderate (${"%.1f".format(tempC)}°C, $humidity% RH). Follow a $adjustedInterval-day ${method.label.lowercase()} cycle for optimal root aeration."
            )
        }

        val bestTime = if (tempC >= 32.0) "5:30 AM – 8:30 AM (minimizes evaporation loss)" else "6:00 AM – 9:30 AM or 4:30 PM – 6:30 PM"

        val dayLabels = listOf("Today", "Day 2", "Day 3", "Day 4", "Day 5", "Day 6", "Day 7")
        val sevenDay = dayLabels.mapIndexed { idx, label ->
            val task = when {
                idx == 0 && decision == "DELAY_RAIN" -> "Skip (Monitor Rainfall)"
                idx == 0 && decision == "IRRIGATE_TODAY" -> "Water (${"%.1f".format(pumpHours)} hrs)"
                (idx + (if (decision == "DELAY_RAIN") 1 else 0)) % adjustedInterval == 0 -> "Water (${"%.1f".format(pumpHours)} hrs)"
                else -> "Rest & Soil Check"
            }
            label to task
        }

        return IrrigationRecommendation(
            decision = decision,
            headline = headline,
            detail = detail,
            intervalDays = adjustedInterval,
            litersPerAcre = effectiveLitersPerAcre,
            totalLitersForPlot = totalLiters,
            estimatedPumpHours = pumpHours,
            waterSavedLiters = savedLiters,
            bestTimeOfDay = bestTime,
            sevenDayPlan = sevenDay
        )
    }

    // ==================== 7. CROP ROTATION & INTERCROPPING ADVISOR ====================

    fun getRotationRecommendations(previousCropId: String): List<RotationRecommendation> {
        return when (previousCropId.lowercase()) {
            "paddy", "rice" -> listOf(
                RotationRecommendation("groundnut", "Groundnut / Black Gram", "🥜", "Nitrogen Fixation Boost", "Legume roots fix 25–35 kg natural Nitrogen/acre, restoring depleted paddy soils.", "Breaks brown planthopper and stem borer life cycles.", 18),
                RotationRecommendation("maize", "Zero-Till Maize", "🌽", "High Residual Moisture Use", "Uses leftover paddy field moisture with minimal tillage cost.", "Disrupts rice blast fungal spores.", 15),
                RotationRecommendation("cotton", "Sesame / Pulses", "🌿", "Low Water Follow-up", "Deep taproots loosen compacted puddled soil layers.", "Cuts soil-borne sheath blight pressure.", 14)
            )
            "cotton" -> listOf(
                RotationRecommendation("groundnut", "Groundnut / Chickpea", "🥜", "Soil Restorer Legume", "Replenishes organic nitrogen after heavy cotton nutrient draw.", "Breaks Pink Bollworm pupae carryover in soil.", 22),
                RotationRecommendation("maize", "Maize / Sorghum", "🌽", "Deep-Shallow Root Balance", "Fibrous cereal roots improve topsoil structure and humus.", "Non-host crop for cotton wilt and whitefly.", 16),
                RotationRecommendation("chilli", "Green Gram (Moong)", "🌱", "Short 65-Day Cash Cycle", "Fast income between main seasons while enriching soil microbes.", "Interrupts sucking pest reservoirs.", 15)
            )
            "chilli", "tomato" -> listOf(
                RotationRecommendation("maize", "Maize / Pearl Millet", "🌽", "Solanaceae Disease Break", "Cereal canopy shields soil and builds organic biomass.", "Eliminates bacterial wilt, leaf curl, and root-knot nematode buildup.", 24),
                RotationRecommendation("groundnut", "Groundnut / Cowpea", "🥜", "Nitrogen & Mulch Cover", "Fixes nitrogen and covers soil against summer heat.", "Breaks Phytophthora blight & thrips cycles.", 19),
                RotationRecommendation("paddy", "Paddy (Kharif Flooded)", "🌾", "Flooding Sterilization", "Anaerobic puddled phase naturally suppresses dryland nematodes.", "Clears Fusarium wilt pressure completely.", 20)
            )
            "groundnut" -> listOf(
                RotationRecommendation("maize", "Maize / Jowar", "🌽", "Cash In Fixed Nitrogen", "Directly converts leftover legume nitrogen into higher grain yield.", "Reduces Tikka leaf spot and stem rot inoculum.", 20),
                RotationRecommendation("chilli", "Chilli / Cotton", "🌶️", "High-Value Follow-Up", "Thrives on well-aerated, nitrogen-enriched post-groundnut soil.", "Lowers root grub density.", 17)
            )
            "onion", "garlic" -> listOf(
                RotationRecommendation("maize", "Maize / Groundnut", "🌽", "Break Thrips & Purple Blotch", "Restores topsoil nutrients and prevents bulb fungal buildup.", "Non-host crop cuts onion thrips carryover.", 21),
                RotationRecommendation("okra", "Okra / Cowpea", "🫛", "Fast Warm-Season Cycle", "Uses balanced residual potash well while adding legume nitrogen.", "Suppresses basal rot fungi.", 17)
            )
            "potato", "brinjal" -> listOf(
                RotationRecommendation("green_peas", "Green Peas / Beans", "🫛", "Nitrogen Recovery Break", "Legumes replenish soil after heavy tuber/fruit feeding.", "Stops late blight & bacterial wilt.", 22),
                RotationRecommendation("maize", "Sweet Corn / Maize", "🌽", "Solanaceae Soil Break", "Adds deep organic humus to compact ridge beds.", "Clears root-knot nematodes naturally.", 19)
            )
            "watermelon", "muskmelon", "bitter_gourd", "bottle_gourd" -> listOf(
                RotationRecommendation("groundnut", "Groundnut / Black Gram", "🥜", "Cucurbit Disease Break", "Fixes natural nitrogen after fast summer vine crops.", "Breaks downy mildew and fruit fly pupae.", 20),
                RotationRecommendation("onion", "Onion / Garlic", "🧅", "Pest-Repelling Follow-Up", "Bulb crops leave natural sulphur residues that deter soil pests.", "Reduces vine wilt inoculum.", 18)
            )
            else -> listOf(
                RotationRecommendation("groundnut", "Groundnut / Pulses", "🥜", "Natural Nitrogen Replenishment", "Legumes naturally restore soil nitrogen and improve microbial health.", "Breaks monoculture pest and fungal cycles.", 18),
                RotationRecommendation("maize", "Maize", "🌽", "Soil Structure & Biomass", "Strong root mass adds organic carbon and prevents erosion.", "Non-host break for broadleaf crop pests.", 15),
                RotationRecommendation("chilli", "Marigold / Vegetables", "🌼", "Nematode Suppression", "Marigold root exudates suppress soil nematodes for the next cash crop.", "Attracts beneficial ladybugs and pollinators.", 16)
            )
        }
    }

    fun getIntercropPairs(mainCropId: String): List<IntercropPair> {
        return when (mainCropId.lowercase()) {
            "cotton" -> listOf(
                IntercropPair("Green Gram / Black Gram", "🌱", "1 : 2 rows", "Fixes nitrogen between wide cotton rows and suppresses early weeds.", 9500),
                IntercropPair("Red Gram (Pigeon Pea)", "🌿", "6 : 1 rows", "Acts as windbreak and provides drought-proof backup income.", 12000),
                IntercropPair("Marigold Border Trap", "🌼", "Border 2 rows", "Traps Helicoverpa bollworm moths away from cotton bolls.", 5500)
            )
            "chilli", "tomato" -> listOf(
                IntercropPair("Onion / Coriander", "🧅", "2 : 1 rows", "Aromatic scent repels thrips and aphids while yielding fast cash in 45 days.", 14000),
                IntercropPair("Marigold Trap Crop", "🌼", "16 : 1 rows", "Controls root-knot nematodes and fruit borers naturally.", 6500)
            )
            "maize" -> listOf(
                IntercropPair("Cowpea / Soybean", "🫘", "2 : 2 rows", "Nitrogen-fixing climber/bush covers soil and boosts protein fodder.", 11000),
                IntercropPair("Groundnut", "🥜", "1 : 3 rows", "Utilizes sunlight beneath tall maize with minimal water competition.", 13500)
            )
            "sugarcane", "turmeric" -> listOf(
                IntercropPair("Onion / Fenugreek / Black Gram", "🧅", "Inter-row", "Generates harvest income in the first 70 days while main crop establishes.", 16000),
                IntercropPair("Castor Border", "🌿", "Boundary", "Provides partial shade for turmeric and attracts defoliator pests away.", 5000)
            )
            "groundnut" -> listOf(
                IntercropPair("Red Gram (Pigeon Pea)", "🌿", "7 : 1 rows", "Classic dryland insurance pair — deep roots harvest lower-layer moisture.", 10500),
                IntercropPair("Sunflower Border", "🌻", "Border", "Attracts honeybees for pollination and acts as bird perch.", 6000)
            )
            "brinjal", "okra", "cabbage", "cauliflower" -> listOf(
                IntercropPair("Coriander / Spinach", "🌿", "Inter-row", "Quick 30-day leafy income while repelling aphids and borers.", 13000),
                IntercropPair("Marigold / Mustard Trap", "🌼", "Border 2 rows", "Mustard traps diamondback moth; marigold traps fruit borer & nematodes.", 6500)
            )
            "mango", "banana", "papaya", "guava", "pomegranate", "sapota", "sweet_orange" -> listOf(
                IntercropPair("Onion / Garlic / Ginger", "🧅", "Wide alleys", "Earns steady cash in young orchards without hurting tree roots.", 22000),
                IntercropPair("Cowpea / Groundnut", "🥜", "Orchard floor", "Fixes nitrogen, suppresses weeds, and cools orchard topsoil.", 14000)
            )
            else -> listOf(
                IntercropPair("Pulses (Moong / Urad)", "🌱", "4 : 2 rows", "Adds nitrogen, suppresses weeds, and provides quick household cash.", 9000),
                IntercropPair("Marigold Border", "🌼", "Boundary", "Natural pest trap and pollinator magnet.", 5000)
            )
        }
    }

    // ==================== 10. LIVESTOCK FEED RATION & VACCINE ENGINE ====================

    fun calculateLivestockRation(
        animalType: String,
        count: Int,
        avgWeightKg: Double,
        dailyMilkLiters: Double
    ): LivestockRationPlan {
        val safeCount = count.coerceAtLeast(1)
        val safeWeight = avgWeightKg.coerceAtLeast(1.0)
        val safeMilk = dailyMilkLiters.coerceAtLeast(0.0)

        return when (animalType.uppercase()) {
            "CATTLE", "BUFFALO" -> {
                val isBuffalo = animalType.equals("BUFFALO", ignoreCase = true)
                val dmPerAnimal = safeWeight * (if (isBuffalo) 0.030 else 0.025) + safeMilk * 0.35
                val greenPerAnimal = dmPerAnimal * 2.2
                val dryPerAnimal = dmPerAnimal * 0.45
                val concPerAnimal = (1.2 + safeMilk * (if (isBuffalo) 0.45 else 0.40))
                val mineralPerAnimal = 40 + (safeMilk * 3).roundToInt()
                val waterPerAnimal = (35 + safeMilk * 3.5).roundToInt()
                LivestockRationPlan(
                    dryMatterKgPerDay = dmPerAnimal * safeCount,
                    greenFodderKgPerDay = greenPerAnimal * safeCount,
                    dryFodderKgPerDay = dryPerAnimal * safeCount,
                    concentrateKgPerDay = concPerAnimal * safeCount,
                    mineralMixGramsPerDay = mineralPerAnimal * safeCount,
                    cleanWaterLitersPerDay = waterPerAnimal * safeCount,
                    scheduleTip = "Split concentrate into morning & evening milking times. Always provide clean shaded drinking water."
                )
            }
            "GOAT" -> {
                val dmPerAnimal = safeWeight * 0.038
                val greenPerAnimal = dmPerAnimal * 2.4
                val dryPerAnimal = dmPerAnimal * 0.35
                val concPerAnimal = 0.25 + safeMilk * 0.35
                LivestockRationPlan(
                    dryMatterKgPerDay = dmPerAnimal * safeCount,
                    greenFodderKgPerDay = greenPerAnimal * safeCount,
                    dryFodderKgPerDay = dryPerAnimal * safeCount,
                    concentrateKgPerDay = concPerAnimal * safeCount,
                    mineralMixGramsPerDay = 10 * safeCount,
                    cleanWaterLitersPerDay = 4 * safeCount,
                    scheduleTip = "Offer leguminous tree leaves (Subabul/Gliricidia) + dry hay and deworm every 3 months."
                )
            }
            else -> { // POULTRY
                val feedPerBirdKg = 0.115
                LivestockRationPlan(
                    dryMatterKgPerDay = feedPerBirdKg * safeCount,
                    greenFodderKgPerDay = 0.015 * safeCount,
                    dryFodderKgPerDay = 0.0,
                    concentrateKgPerDay = feedPerBirdKg * safeCount,
                    mineralMixGramsPerDay = (2 * safeCount),
                    cleanWaterLitersPerDay = max(1, (0.25 * safeCount).roundToInt()),
                    scheduleTip = "Provide balanced layer/broiler mash twice daily with clean cool water (2x feed weight)."
                )
            }
        }
    }

    fun recommendedVaccinesFor(animalType: String): List<Pair<String, String>> = when (animalType.uppercase()) {
        "CATTLE", "BUFFALO" -> listOf(
            "FMD (Foot & Mouth Disease)" to "Every 6 months (Feb & Aug)",
            "HS (Haemorrhagic Septicaemia)" to "Annual — before monsoon (May/June)",
            "BQ (Black Quarter)" to "Annual — before monsoon",
            "Brucellosis (Female calves)" to "Once at 4–8 months age"
        )
        "GOAT" -> listOf(
            "PPR (Goat Plague)" to "Once every 3 years",
            "ET (Enterotoxaemia)" to "Annual — pre-monsoon",
            "FMD & Goat Pox" to "Annual booster"
        )
        else -> listOf(
            "Ranikhet (Lasota / R2B)" to "Day 7, Day 28, and every 6 months",
            "IBD (Gumboro)" to "Day 14 & Day 21",
            "Fowl Pox" to "Week 6–8"
        )
    }
}
