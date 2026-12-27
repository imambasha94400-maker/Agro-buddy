package com.example.data

enum class AppLanguage(val shortLabel: String, val displayName: String, val localeTag: String) {
    ENGLISH("EN", "English", "en-IN"),
    HINDI("हिं", "हिंदी", "hi-IN"),
    TELUGU("తె", "తెలుగు", "te-IN")
}

data class SoilProfile(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val nameTe: String,
    val colorHex: String,
    val waterRetention: String,
    val idealPhRange: String,
    val descriptionEn: String
) {
    fun localizedName(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.HINDI -> nameHi
        AppLanguage.TELUGU -> nameTe
    }
}

enum class PriceTrend { UP, DOWN, STABLE }

data class CropInfo(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val nameTe: String,
    val emoji: String,
    val category: String,
    val season: String,
    val accentHex: String,
    val soilIds: List<String>,
    val soilRequirement: String,
    val minPh: Float,
    val maxPh: Float,
    val minTempC: Float,
    val maxTempC: Float,
    val minMoisturePct: Int,
    val maxMoisturePct: Int,
    val seedRatePerAcre: String,
    val npkSchedule: List<String>,
    val irrigationStages: List<String>,
    val harvestTimeline: String,
    val mandiMarket: String,
    val mandiPricePerQuintal: Int,
    val previousPrice: Int,
    val trend: PriceTrend,
    val avgYieldQuintalsPerAcre: Double
) {
    fun localizedName(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.HINDI -> nameHi
        AppLanguage.TELUGU -> nameTe
    }

    val priceDelta: Int get() = mandiPricePerQuintal - previousPrice
}

data class DiseaseReference(
    val id: String,
    val cropId: String,
    val nameEn: String,
    val nameHi: String,
    val nameTe: String,
    val severity: String,
    val pathogenType: String = "Fungal",
    val symptoms: String,
    val organicRemedy: String,
    val chemicalTreatment: String,
    val preventionSteps: List<String>
) {
    fun localizedName(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.HINDI -> nameHi
        AppLanguage.TELUGU -> nameTe
    }
}

data class AgriQaItem(
    val id: String,
    val category: String,
    val question: String,
    val answer: String,
    val keywords: String = ""
)

data class FarmingTip(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val titleTe: String,
    val bodyEn: String,
    val iconType: String
) {
    fun localizedTitle(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.HINDI -> titleHi
        AppLanguage.TELUGU -> titleTe
    }
}

data class AgriDistrict(
    val id: String,
    val name: String,
    val state: String = "Andhra Pradesh",
    val latitude: Double,
    val longitude: Double,
    val fallbackTempC: Double,
    val fallbackHumidity: Int,
    val fallbackWindKmh: Double,
    val fallbackRainProb: Int,
    val needsGeocoding: Boolean = false
)

data class AgriLandmark(
    val id: String,
    val name: String,
    val type: String, // "Mandi", "Soil Lab & KVK", "Cold Storage"
    val cityState: String,
    val latitude: Double,
    val longitude: Double,
    val services: String,
    val openHours: String
)

data class SeedInfo(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val nameTe: String,
    val emoji: String,
    val cropGroup: String, // "Vegetable" | "Fruit" | "Cereal" | "Cash Crop" | "Pulse" | "Oilseed" | "Spice"
    val varieties: String,
    val seedType: String,
    val seedRatePerAcre: String,
    val germinationDays: String,
    val daysToHarvest: String,
    val sowingSeason: String,
    val spacing: String,
    val seedTreatment: String,
    val idealTempC: String,
    val expectedYield: String,
    val storageTip: String
) {
    fun localizedName(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.HINDI -> nameHi
        AppLanguage.TELUGU -> nameTe
    }
}

data class ChemicalInfo(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val nameTe: String,
    val category: String, // "Fungicide" | "Insecticide" | "Herbicide" | "Fertilizer" | "Micronutrient" | "Bio-Agent"
    val formulation: String,
    val modeOfAction: String,
    val targetUse: String,
    val dosagePerLiter: String,
    val safeCrops: String,
    val waitingPeriodPhi: String,
    val mixingSafety: String, // "COMPATIBLE" | "CAUTION" | "RESTRICTED"
    val safetyTips: String,
    val organicAlternative: String
) {
    fun localizedName(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.HINDI -> nameHi
        AppLanguage.TELUGU -> nameTe
    }
}

data class AgriDataset(
    val soils: List<SoilProfile>,
    val crops: List<CropInfo>,
    val diseases: List<DiseaseReference>,
    val tips: List<FarmingTip>,
    val districts: List<AgriDistrict>,
    val landmarks: List<AgriLandmark> = emptyList(),
    val seeds: List<SeedInfo> = emptyList(),
    val chemicals: List<ChemicalInfo> = emptyList(),
    val qaItems: List<AgriQaItem> = emptyList()
)

data class CropDiagnosisResult(
    val diseaseName: String,
    val affectedCrop: String,
    val confidencePercent: Int,
    val severity: String,
    val symptomsObserved: String,
    val organicRemedy: String,
    val chemicalTreatment: String,
    val preventionSteps: List<String>,
    val farmerSummary: String
)

data class PlantSeedScanResult(
    val identifiedName: String,
    val itemCategory: String, // "Seed / Grain" | "Vegetable" | "Plant / Sapling" | "Fruit / Herb" | "Unknown"
    val confidencePercent: Int,
    val recommendedChemicals: List<String>,
    val organicAlternatives: String,
    val growingMediumAndSoil: String,
    val requiredConditions: List<String>,
    val requiredItemsAndTools: List<String>,
    val stepByStepGrowGuide: List<String>,
    val farmerSummary: String
)

data class SoilCropMatch(
    val crop: CropInfo,
    val scorePercent: Int,
    val matchReason: String
)

data class SoilAnalysisResult(
    val healthStatus: String,
    val healthLevel: String, // "OPTIMAL", "CAUTION", "ACTION_NEEDED"
    val healthSummary: String,
    val amendments: List<String>,
    val topMatches: List<SoilCropMatch>
)

enum class SpraySafetyLevel { SAFE, CAUTION, AVOID }

data class DailyForecastDay(
    val dateLabel: String,
    val maxTempC: Double,
    val minTempC: Double,
    val rainProbabilityPercent: Int,
    val conditionLabel: String
)

data class WeatherAdvisoryData(
    val districtName: String,
    val stateName: String = "",
    val temperatureC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val rainProbabilityPercent: Int,
    val conditionLabel: String,
    val safetyLevel: SpraySafetyLevel,
    val advisoryHeadline: String,
    val advisoryDetail: String,
    val bestSprayWindow: String,
    val isLiveNetwork: Boolean,
    val lastUpdatedLabel: String,
    val feelsLikeC: Double? = null,
    val irrigationTip: String = "",
    val forecastDays: List<DailyForecastDay> = emptyList()
)

data class TankMixResult(
    val chemicalA: String,
    val chemicalB: String,
    val compatibilityStatus: String, // "SAFE" | "CAUTION" | "INCOMPATIBLE"
    val compatibilityTitle: String,
    val compatibilitySummary: String,
    val chemicalRisks: List<String>,
    val mixingOrderSteps: List<String>,
    val jarTestSteps: List<String>,
    val safetyAndPhiNotes: String,
    val organicSaferOption: String,
    val farmerSummary: String
)

data class TankMixPresetPair(
    val id: String,
    val label: String,
    val chemicalA: String,
    val chemicalB: String
)

