package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.UUID

class SmartFarmRepository(
    private val dao: SmartFarmDao
) {
    private val localUserId = "local_farmer"

    // ==================== 1. CROP CALENDAR ====================

    fun observeCropPlans(userId: String = localUserId): Flow<List<CropPlan>> =
        dao.observeCropPlans()

    suspend fun addCropPlan(
        cropId: String,
        cropName: String,
        plotName: String,
        acres: Double,
        sowingDateEpochMs: Long,
        notes: String? = null
    ): Result<String> {
        return try {
            val cleanPlot = plotName.trim().take(80)
            require(cleanPlot.isNotBlank()) { "Plot name cannot be empty." }
            require(acres in 0.05..1000.0) { "Area must be between 0.05 and 1000 acres." }
            val now = System.currentTimeMillis()
            val id = UUID.randomUUID().toString()
            dao.insertCropPlan(
                CropPlan(
                    id = id,
                    userId = localUserId,
                    cropId = cropId.trim().take(60),
                    cropName = cropName.trim().take(80),
                    plotName = cleanPlot,
                    acres = acres,
                    sowingDateEpochMs = sowingDateEpochMs,
                    completedStages = emptyList(),
                    notes = notes?.trim()?.take(400)?.takeIf { it.isNotEmpty() },
                    createdAtEpochMs = now,
                    updatedAtEpochMs = now
                )
            )
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleCropStage(planId: String, updatedStages: List<String>): Result<Unit> {
        return try {
            val bounded = updatedStages.distinct().take(20)
            dao.updateCropStages(planId, bounded, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCropPlan(planId: String): Result<Unit> {
        return try {
            dao.deleteCropPlan(planId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== 2. FARM KHATA LEDGER ====================

    fun observeKhataEntries(userId: String = localUserId): Flow<List<KhataEntry>> =
        dao.observeKhataEntries()

    suspend fun addKhataEntry(
        entryType: String,
        category: String,
        cropName: String,
        amountInr: Double,
        entryDateEpochMs: Long,
        note: String? = null
    ): Result<String> {
        return try {
            require(entryType == "EXPENSE" || entryType == "INCOME") { "Invalid ledger entry type." }
            require(amountInr > 0.0 && amountInr <= 10_000_000.0) { "Amount must be greater than ₹0." }
            val cleanCrop = cropName.trim().take(80)
            require(cleanCrop.isNotBlank()) { "Please enter a crop or farm item." }
            val now = System.currentTimeMillis()
            val id = UUID.randomUUID().toString()
            dao.insertKhataEntry(
                KhataEntry(
                    id = id,
                    userId = localUserId,
                    entryType = entryType,
                    category = category.trim().take(40),
                    cropName = cleanCrop,
                    amountInr = amountInr,
                    entryDateEpochMs = entryDateEpochMs,
                    note = note?.trim()?.take(300)?.takeIf { it.isNotEmpty() },
                    createdAtEpochMs = now,
                    updatedAtEpochMs = now
                )
            )
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteKhataEntry(entryId: String): Result<Unit> {
        return try {
            dao.deleteKhataEntry(entryId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== 3. DIAGNOSIS HISTORY & FIELD JOURNAL ====================

    fun observeJournalEntries(userId: String = localUserId): Flow<List<JournalEntry>> =
        dao.observeJournalEntries()

    suspend fun addJournalEntry(
        entryKind: String,
        plotName: String,
        cropName: String,
        title: String,
        severity: String,
        summary: String,
        treatmentPlan: String? = null
    ): Result<String> {
        return try {
            val cleanTitle = title.trim().take(120)
            val cleanSummary = summary.trim().take(1200)
            require(cleanTitle.isNotBlank()) { "Journal title cannot be empty." }
            require(cleanSummary.isNotBlank()) { "Journal summary cannot be empty." }
            val now = System.currentTimeMillis()
            val id = UUID.randomUUID().toString()
            dao.insertJournalEntry(
                JournalEntry(
                    id = id,
                    userId = localUserId,
                    entryKind = entryKind,
                    plotName = plotName.trim().ifBlank { "Main Field" }.take(80),
                    cropName = cropName.trim().ifBlank { "General Crop" }.take(80),
                    title = cleanTitle,
                    severity = severity.trim().ifBlank { "Note" }.take(40),
                    summary = cleanSummary,
                    treatmentPlan = treatmentPlan?.trim()?.take(1200)?.takeIf { it.isNotEmpty() },
                    recoveryStatus = "MONITORING",
                    createdAtEpochMs = now,
                    updatedAtEpochMs = now
                )
            )
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateJournalRecoveryStatus(entryId: String, status: String): Result<Unit> {
        return try {
            require(status in setOf("MONITORING", "TREATING", "RECOVERED")) { "Invalid status." }
            dao.updateJournalRecoveryStatus(entryId, status, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteJournalEntry(entryId: String): Result<Unit> {
        return try {
            dao.deleteJournalEntry(entryId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== 4. LIVESTOCK & DAIRY CARE ====================

    fun observeLivestock(userId: String = localUserId): Flow<List<LivestockRecord>> =
        dao.observeLivestock()

    suspend fun addLivestockRecord(
        animalType: String,
        tagName: String,
        count: Long,
        avgWeightKg: Double,
        dailyMilkLiters: Double,
        lastVaccineName: String? = null,
        nextVaccineDueEpochMs: Long,
        healthNotes: String? = null
    ): Result<String> {
        return try {
            val cleanTag = tagName.trim().take(80)
            require(cleanTag.isNotBlank()) { "Please enter an animal or herd name." }
            require(count in 1..5000) { "Count must be at least 1." }
            val now = System.currentTimeMillis()
            val id = UUID.randomUUID().toString()
            dao.insertLivestock(
                LivestockRecord(
                    id = id,
                    userId = localUserId,
                    animalType = animalType,
                    tagName = cleanTag,
                    count = count,
                    avgWeightKg = avgWeightKg.coerceIn(0.5, 1500.0),
                    dailyMilkLiters = dailyMilkLiters.coerceIn(0.0, 500.0),
                    lastVaccineName = lastVaccineName?.trim()?.take(80)?.takeIf { it.isNotEmpty() },
                    nextVaccineDueEpochMs = nextVaccineDueEpochMs,
                    healthNotes = healthNotes?.trim()?.take(400)?.takeIf { it.isNotEmpty() },
                    createdAtEpochMs = now,
                    updatedAtEpochMs = now
                )
            )
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logLivestockVaccination(
        animalId: String,
        vaccineName: String,
        nextVaccineDueEpochMs: Long
    ): Result<Unit> {
        return try {
            val cleanVaccine = vaccineName.trim().take(80)
            require(cleanVaccine.isNotBlank()) { "Vaccine name cannot be empty." }
            dao.updateLivestockVaccination(animalId, cleanVaccine, nextVaccineDueEpochMs, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteLivestockRecord(animalId: String): Result<Unit> {
        return try {
            dao.deleteLivestock(animalId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== 5. EQUIPMENT RENTAL & DISTRICT BOARD ====================

    fun observeCommunityPosts(userId: String = localUserId, districtFilter: String?): Flow<List<CommunityPost>> =
        if (!districtFilter.isNullOrBlank()) {
            dao.observeDistrictCommunityPosts(districtFilter)
        } else {
            dao.observeAllActiveCommunityPosts()
        }

    suspend fun createCommunityPost(
        postType: String,
        district: String,
        state: String,
        title: String,
        details: String,
        priceOrRate: String? = null,
        locationNote: String? = null
    ): Result<String> {
        return try {
            val cleanTitle = title.trim().take(120)
            val cleanDetails = details.trim().take(600)
            require(cleanTitle.isNotBlank()) { "Please enter a short headline." }
            require(cleanDetails.isNotBlank()) { "Please enter details for fellow farmers." }
            val now = System.currentTimeMillis()
            val id = UUID.randomUUID().toString()
            dao.insertCommunityPost(
                CommunityPost(
                    id = id,
                    userId = localUserId,
                    authorName = "Farmer",
                    postType = postType,
                    district = district.trim().take(80),
                    state = state.trim().take(80),
                    title = cleanTitle,
                    details = cleanDetails,
                    priceOrRate = priceOrRate?.trim()?.take(60)?.takeIf { it.isNotEmpty() },
                    locationNote = locationNote?.trim()?.take(120)?.takeIf { it.isNotEmpty() },
                    visibility = "DISTRICT",
                    status = "ACTIVE",
                    createdAtEpochMs = now,
                    updatedAtEpochMs = now
                )
            )
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun closeCommunityPost(postId: String): Result<Unit> {
        return try {
            dao.closeCommunityPost(postId, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCommunityPost(postId: String): Result<Unit> {
        return try {
            dao.deleteCommunityPost(postId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== 6. KISAN GOVT SCHEME REMINDERS ====================

    fun observeSchemeReminders(): Flow<List<SchemeReminder>> =
        dao.observeSchemeReminders()

    suspend fun addSchemeReminder(
        schemeId: String,
        schemeName: String,
        reminderType: String,
        remindAtEpochMs: Long,
        releaseWindowLabel: String,
        note: String? = null
    ): Result<String> {
        return try {
            require(schemeId.isNotBlank() && schemeName.isNotBlank()) { "Scheme details missing." }
            val validTypes = setOf("INSTALLMENT_RELEASE", "APPLICATION_CUTOFF", "EKYC_CHECK", "RENEWAL_ALERT")
            require(reminderType in validTypes) { "Invalid reminder type." }
            val id = UUID.randomUUID().toString()
            dao.insertSchemeReminder(
                SchemeReminder(
                    id = id,
                    schemeId = schemeId.trim().take(60),
                    schemeName = schemeName.trim().take(120),
                    reminderType = reminderType,
                    remindAtEpochMs = remindAtEpochMs,
                    releaseWindowLabel = releaseWindowLabel.trim().take(160),
                    note = note?.trim()?.take(240)?.takeIf { it.isNotEmpty() },
                    isCompleted = false,
                    createdAtEpochMs = System.currentTimeMillis()
                )
            )
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleSchemeReminderDone(reminderId: String, completed: Boolean): Result<Unit> {
        return try {
            dao.updateSchemeReminderCompleted(reminderId, completed)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSchemeReminder(reminderId: String): Result<Unit> {
        return try {
            dao.deleteSchemeReminder(reminderId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
