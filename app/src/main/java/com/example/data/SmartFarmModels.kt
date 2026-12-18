package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// --- Local Room Persisted Models (Zero Login Required) ---

@Entity(tableName = "crop_plans")
data class CropPlan(
    @PrimaryKey val id: String = "",
    val userId: String = "local_farmer",
    val cropId: String = "",
    val cropName: String = "",
    val plotName: String = "",
    val acres: Double = 1.0,
    val sowingDateEpochMs: Long = 0L,
    val completedStages: List<String> = emptyList(),
    val notes: String? = null,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "khata_entries")
data class KhataEntry(
    @PrimaryKey val id: String = "",
    val userId: String = "local_farmer",
    val entryType: String = "EXPENSE", // "EXPENSE" | "INCOME"
    val category: String = "Seeds",
    val cropName: String = "",
    val amountInr: Double = 0.0,
    val entryDateEpochMs: Long = 0L,
    val note: String? = null,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey val id: String = "",
    val userId: String = "local_farmer",
    val entryKind: String = "DIAGNOSIS", // "DIAGNOSIS" | "SOIL_TEST" | "FIELD_NOTE"
    val plotName: String = "",
    val cropName: String = "",
    val title: String = "",
    val severity: String = "Moderate",
    val summary: String = "",
    val treatmentPlan: String? = null,
    val recoveryStatus: String = "MONITORING", // "MONITORING" | "TREATING" | "RECOVERED"
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "livestock_records")
data class LivestockRecord(
    @PrimaryKey val id: String = "",
    val userId: String = "local_farmer",
    val animalType: String = "CATTLE", // "CATTLE" | "BUFFALO" | "GOAT" | "POULTRY"
    val tagName: String = "",
    val count: Long = 1L,
    val avgWeightKg: Double = 350.0,
    val dailyMilkLiters: Double = 0.0,
    val lastVaccineName: String? = null,
    val nextVaccineDueEpochMs: Long = 0L,
    val healthNotes: String? = null,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "community_posts")
data class CommunityPost(
    @PrimaryKey val id: String = "",
    val userId: String = "local_farmer",
    val authorName: String = "Farmer",
    val postType: String = "EQUIPMENT_RENTAL", // "EQUIPMENT_RENTAL" | "MANDI_RATE" | "PEST_ALERT"
    val district: String = "",
    val state: String = "",
    val title: String = "",
    val details: String = "",
    val priceOrRate: String? = null,
    val locationNote: String? = null,
    val visibility: String = "DISTRICT",
    val status: String = "ACTIVE", // "ACTIVE" | "CLOSED"
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "scheme_reminders")
data class SchemeReminder(
    @PrimaryKey val id: String = "",
    val schemeId: String = "",
    val schemeName: String = "",
    val reminderType: String = "INSTALLMENT_RELEASE", // "INSTALLMENT_RELEASE" | "APPLICATION_CUTOFF" | "EKYC_CHECK" | "RENEWAL_ALERT"
    val remindAtEpochMs: Long = 0L,
    val releaseWindowLabel: String = "",
    val note: String? = null,
    val isCompleted: Boolean = false,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

// --- Domain Models for Calculators, Schemes, Irrigation, Rotation & Voice ---

data class CropCalendarStage(
    val stageIndex: Int,
    val title: String,
    val dayOffset: Int,
    val dueDateEpochMs: Long,
    val actionSummary: String,
    val category: String // "SOWING" | "IRRIGATION" | "FERTILIZER" | "PEST_WATCH" | "HARVEST"
)

enum class LandUnit(val label: String, val acresFactor: Double) {
    ACRE("Acres", 1.0),
    HECTARE("Hectares", 2.47105),
    GUNTHA("Guntha", 0.025),
    CENT("Cents", 0.01)
}

enum class NutrientLevel(val label: String, val multiplier: Double) {
    LOW("Low", 1.25),
    MEDIUM("Medium", 1.0),
    HIGH("High", 0.75)
}

data class DosageResult(
    val areaInAcres: Double,
    val seedKg: Double,
    val ureaBags45Kg: Double,
    val dapBags50Kg: Double,
    val mopBags50Kg: Double,
    val fymTonnes: Double,
    val estimatedSeedCostInr: Int,
    val estimatedFertilizerCostInr: Int,
    val totalInputCostInr: Int,
    val splitSchedule: List<String>
)

data class GovtScheme(
    val id: String,
    val name: String,
    val stateScope: String, // "All India" or specific state name
    val category: String, // "Direct Benefit" | "Insurance" | "Irrigation Subsidy" | "Credit" | "Soil & Inputs"
    val benefitHighlight: String,
    val summary: String,
    val releaseSchedule: String,
    val nextReleaseTiming: String,
    val applicationWindow: String,
    val eligibilityCriteria: List<String>,
    val requiredDocuments: List<String>,
    val portalUrl: String,
    val smallFarmerPriority: Boolean
)

enum class IrrigationMethod(val label: String, val efficiencyFactor: Double, val waterSavingPct: Int) {
    FLOOD("Flood / Basin", 1.0, 0),
    FURROW("Furrow", 0.82, 18),
    SPRINKLER("Sprinkler", 0.68, 32),
    DRIP("Drip Irrigation", 0.50, 50)
}

enum class CropGrowthStage(val label: String, val waterMultiplier: Double) {
    SEEDLING("Seedling / Germination", 0.70),
    VEGETATIVE("Vegetative Growth", 1.0),
    FLOWERING("Flowering / Fruiting (Critical)", 1.30),
    MATURITY("Maturity / Pre-Harvest", 0.55)
}

data class IrrigationRecommendation(
    val decision: String, // "IRRIGATE_TODAY" | "DELAY_RAIN" | "SCHEDULE_LATER"
    val headline: String,
    val detail: String,
    val intervalDays: Int,
    val litersPerAcre: Int,
    val totalLitersForPlot: Int,
    val estimatedPumpHours: Double,
    val waterSavedLiters: Int,
    val bestTimeOfDay: String,
    val sevenDayPlan: List<Pair<String, String>>
)

data class RotationRecommendation(
    val nextCropId: String,
    val nextCropName: String,
    val emoji: String,
    val benefitTitle: String,
    val soilBenefit: String,
    val pestBreakBenefit: String,
    val estimatedBonusYieldPct: Int
)

data class IntercropPair(
    val companionCropName: String,
    val emoji: String,
    val rowRatio: String,
    val reason: String,
    val extraIncomeEstimateInrPerAcre: Int
)

data class LivestockRationPlan(
    val dryMatterKgPerDay: Double,
    val greenFodderKgPerDay: Double,
    val dryFodderKgPerDay: Double,
    val concentrateKgPerDay: Double,
    val mineralMixGramsPerDay: Int,
    val cleanWaterLitersPerDay: Int,
    val scheduleTip: String
)

data class VoiceChatTurn(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampLabel: String
)
