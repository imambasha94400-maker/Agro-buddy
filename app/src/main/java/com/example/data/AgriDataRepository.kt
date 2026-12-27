package com.example.data

import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.roundToInt

private const val TAG = "AgriDataRepository"

class AgriDataRepository(private val context: Context) {

    val dataset: AgriDataset by lazy { loadDatasetSafely() }

    private fun loadDatasetSafely(): AgriDataset {
        return try {
            val rawJson = context.assets.open("agri_data.json").bufferedReader().use { it.readText() }
            parseDataset(JSONObject(rawJson))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to read agri_data.json; using built-in emergency fallback", e)
            emergencyFallbackDataset()
        }
    }

    private fun parseDataset(root: JSONObject): AgriDataset {
        val soils = root.getJSONArray("soils").toObjectList().map { obj ->
            SoilProfile(
                id = obj.getString("id"),
                nameEn = obj.getString("nameEn"),
                nameHi = obj.getString("nameHi"),
                nameTe = obj.getString("nameTe"),
                colorHex = obj.getString("colorHex"),
                waterRetention = obj.getString("waterRetention"),
                idealPhRange = obj.getString("idealPhRange"),
                descriptionEn = obj.getString("descriptionEn")
            )
        }

        val crops = root.getJSONArray("crops").toObjectList().map { obj ->
            val trendStr = obj.optString("trend", "STABLE").uppercase()
            val trend = when (trendStr) {
                "UP" -> PriceTrend.UP
                "DOWN" -> PriceTrend.DOWN
                else -> PriceTrend.STABLE
            }
            CropInfo(
                id = obj.getString("id"),
                nameEn = obj.getString("nameEn"),
                nameHi = obj.getString("nameHi"),
                nameTe = obj.getString("nameTe"),
                emoji = obj.getString("emoji"),
                category = obj.getString("category"),
                season = obj.getString("season"),
                accentHex = obj.getString("accentHex"),
                soilIds = obj.getJSONArray("soilIds").toStringList(),
                soilRequirement = obj.getString("soilRequirement"),
                minPh = obj.getDouble("minPh").toFloat(),
                maxPh = obj.getDouble("maxPh").toFloat(),
                minTempC = obj.getDouble("minTempC").toFloat(),
                maxTempC = obj.getDouble("maxTempC").toFloat(),
                minMoisturePct = obj.getInt("minMoisturePct"),
                maxMoisturePct = obj.getInt("maxMoisturePct"),
                seedRatePerAcre = obj.getString("seedRatePerAcre"),
                npkSchedule = obj.getJSONArray("npkSchedule").toStringList(),
                irrigationStages = obj.getJSONArray("irrigationStages").toStringList(),
                harvestTimeline = obj.getString("harvestTimeline"),
                mandiMarket = obj.getString("mandiMarket"),
                mandiPricePerQuintal = obj.getInt("mandiPricePerQuintal"),
                previousPrice = obj.getInt("previousPrice"),
                trend = trend,
                avgYieldQuintalsPerAcre = obj.getDouble("avgYieldQuintalsPerAcre")
            )
        }

        val diseases = root.getJSONArray("diseases").toObjectList().map { obj ->
            DiseaseReference(
                id = obj.getString("id"),
                cropId = obj.getString("cropId"),
                nameEn = obj.getString("nameEn"),
                nameHi = obj.getString("nameHi"),
                nameTe = obj.getString("nameTe"),
                severity = obj.getString("severity"),
                pathogenType = obj.optString("pathogenType", "Fungal"),
                symptoms = obj.getString("symptoms"),
                organicRemedy = obj.getString("organicRemedy"),
                chemicalTreatment = obj.getString("chemicalTreatment"),
                preventionSteps = obj.getJSONArray("preventionSteps").toStringList()
            )
        }

        val tips = root.getJSONArray("tips").toObjectList().map { obj ->
            FarmingTip(
                id = obj.getString("id"),
                titleEn = obj.getString("titleEn"),
                titleHi = obj.getString("titleHi"),
                titleTe = obj.getString("titleTe"),
                bodyEn = obj.getString("bodyEn"),
                iconType = obj.getString("iconType")
            )
        }

        val districts = root.getJSONArray("districts").toObjectList().map { obj ->
            AgriDistrict(
                id = obj.getString("id"),
                name = obj.getString("name"),
                state = obj.optString("state", "Andhra Pradesh"),
                latitude = obj.getDouble("latitude"),
                longitude = obj.getDouble("longitude"),
                fallbackTempC = obj.getDouble("fallbackTempC"),
                fallbackHumidity = obj.getInt("fallbackHumidity"),
                fallbackWindKmh = obj.getDouble("fallbackWindKmh"),
                fallbackRainProb = obj.getInt("fallbackRainProb")
            )
        }

        val landmarksArray = root.optJSONArray("landmarks")
        val landmarks = if (landmarksArray != null) {
            landmarksArray.toObjectList().map { obj ->
                AgriLandmark(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    type = obj.getString("type"),
                    cityState = obj.getString("cityState"),
                    latitude = obj.getDouble("latitude"),
                    longitude = obj.getDouble("longitude"),
                    services = obj.getString("services"),
                    openHours = obj.getString("openHours")
                )
            }
        } else {
            emptyList()
        }

        val seedsArray = root.optJSONArray("seeds")
        val seeds = if (seedsArray != null) {
            seedsArray.toObjectList().map { obj ->
                SeedInfo(
                    id = obj.getString("id"),
                    nameEn = obj.getString("nameEn"),
                    nameHi = obj.getString("nameHi"),
                    nameTe = obj.getString("nameTe"),
                    emoji = obj.optString("emoji", "🌱"),
                    cropGroup = obj.getString("cropGroup"),
                    varieties = obj.getString("varieties"),
                    seedType = obj.getString("seedType"),
                    seedRatePerAcre = obj.getString("seedRatePerAcre"),
                    germinationDays = obj.getString("germinationDays"),
                    daysToHarvest = obj.getString("daysToHarvest"),
                    sowingSeason = obj.getString("sowingSeason"),
                    spacing = obj.getString("spacing"),
                    seedTreatment = obj.getString("seedTreatment"),
                    idealTempC = obj.getString("idealTempC"),
                    expectedYield = obj.getString("expectedYield"),
                    storageTip = obj.getString("storageTip")
                )
            }
        } else {
            emptyList()
        }

        val chemicalsArray = root.optJSONArray("chemicals")
        val chemicals = if (chemicalsArray != null) {
            chemicalsArray.toObjectList().map { obj ->
                ChemicalInfo(
                    id = obj.getString("id"),
                    nameEn = obj.getString("nameEn"),
                    nameHi = obj.getString("nameHi"),
                    nameTe = obj.getString("nameTe"),
                    category = obj.getString("category"),
                    formulation = obj.getString("formulation"),
                    modeOfAction = obj.getString("modeOfAction"),
                    targetUse = obj.getString("targetUse"),
                    dosagePerLiter = obj.getString("dosagePerLiter"),
                    safeCrops = obj.getString("safeCrops"),
                    waitingPeriodPhi = obj.getString("waitingPeriodPhi"),
                    mixingSafety = obj.optString("mixingSafety", "CAUTION"),
                    safetyTips = obj.getString("safetyTips"),
                    organicAlternative = obj.getString("organicAlternative")
                )
            }
        } else {
            emptyList()
        }

        val mergedDistricts = loadAllIndiaDistricts(districts)
        val qaItems = loadQaItems()

        return AgriDataset(soils, crops, diseases, tips, mergedDistricts, landmarks, seeds, chemicals, qaItems)
    }

    private fun loadAllIndiaDistricts(curatedDistricts: List<AgriDistrict>): List<AgriDistrict> {
        return try {
            val raw = context.assets.open("india_states_districts.json").bufferedReader().use { it.readText() }
            val statesArray = JSONArray(raw)
            val curatedByKey = curatedDistricts.associateBy { d ->
                normalizeDistrictKey(d.name, d.state)
            }
            val result = mutableListOf<AgriDistrict>()
            val seenIds = mutableSetOf<String>()

            for (i in 0 until statesArray.length()) {
                val stateObj = statesArray.getJSONObject(i)
                val stateName = stateObj.getString("state")
                val stateLat = stateObj.getDouble("lat")
                val stateLon = stateObj.getDouble("lon")
                val fallbackTemp = stateObj.optDouble("temp", 29.0)
                val fallbackHum = stateObj.optInt("hum", 60)
                val fallbackWind = stateObj.optDouble("wind", 10.0)
                val fallbackRain = stateObj.optInt("rain", 20)
                val distArray = stateObj.getJSONArray("districts")

                for (j in 0 until distArray.length()) {
                    val distName = distArray.getString(j).trim()
                    val key = normalizeDistrictKey(distName, stateName)
                    val curated = curatedByKey[key]
                    val slug = "${stateName}_${distName}"
                        .lowercase()
                        .replace(Regex("[^a-z0-9]+"), "_")
                        .trim('_')
                    val uniqueId = if (slug in seenIds) "${slug}_$j" else slug
                    seenIds.add(uniqueId)

                    if (curated != null) {
                        result.add(
                            curated.copy(
                                id = curated.id,
                                name = distName,
                                state = stateName,
                                needsGeocoding = false
                            )
                        )
                    } else {
                        result.add(
                            AgriDistrict(
                                id = uniqueId,
                                name = distName,
                                state = stateName,
                                latitude = stateLat,
                                longitude = stateLon,
                                fallbackTempC = fallbackTemp,
                                fallbackHumidity = fallbackHum,
                                fallbackWindKmh = fallbackWind,
                                fallbackRainProb = fallbackRain,
                                needsGeocoding = true
                            )
                        )
                    }
                }
            }
            if (result.isNotEmpty()) result else curatedDistricts
        } catch (e: Exception) {
            Log.w(TAG, "Failed to load india_states_districts.json; keeping curated districts", e)
            curatedDistricts
        }
    }

    private fun normalizeDistrictKey(districtName: String, stateName: String): String {
        val cleanDist = districtName
            .substringBefore(",")
            .substringBefore("(")
            .lowercase()
            .replace(Regex("[^a-z0-9]"), "")
        val cleanState = stateName.lowercase().replace(Regex("[^a-z0-9]"), "")
        return "${cleanState}_$cleanDist"
    }

    private fun loadQaItems(): List<AgriQaItem> {
        return try {
            val raw = context.assets.open("agri_qa.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            arr.toObjectList().map { obj ->
                AgriQaItem(
                    id = obj.getString("id"),
                    category = obj.getString("category"),
                    question = obj.getString("question"),
                    answer = obj.getString("answer"),
                    keywords = obj.optString("keywords", "")
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to load agri_qa.json", e)
            emptyList()
        }
    }

    fun analyzeSoil(
        soilId: String,
        ph: Float,
        moisturePct: Int,
        tempC: Float
    ): SoilAnalysisResult {
        val amendments = mutableListOf<String>()

        // Soil health assessment based on pH and moisture
        val (healthStatus, healthLevel, healthSummary) = when {
            ph < 5.5f -> Triple(
                "Strongly Acidic Soil (pH ${"%.1f".format(ph)})",
                "ACTION_NEEDED",
                "Low pH locks out phosphorus, calcium, and nitrogen. Neutralize acidity before sowing."
            )
            ph > 8.0f -> Triple(
                "Alkaline / Sodic Soil (pH ${"%.1f".format(ph)})",
                "ACTION_NEEDED",
                "High pH causes iron and zinc yellowing in crops. Apply gypsum and organic matter."
            )
            moisturePct < 30 -> Triple(
                "Dry / Moisture-Stressed Soil ($moisturePct%)",
                "CAUTION",
                "Soil moisture is too low for germination. Pre-sowing irrigation and mulching recommended."
            )
            moisturePct > 88 && soilId != "alluvial" -> Triple(
                "Waterlogged Risk ($moisturePct%)",
                "CAUTION",
                "Excess moisture reduces root oxygen. Open drainage furrows except for paddy fields."
            )
            ph in 6.0f..7.5f && moisturePct in 45..78 -> Triple(
                "Healthy Balanced Soil",
                "OPTIMAL",
                "Ideal pH and moisture balance for strong root growth and high nutrient uptake."
            )
            else -> Triple(
                "Moderately Suitable Soil",
                "CAUTION",
                "Usable for hardy crops; minor organic enrichment will boost harvest yield."
            )
        }

        if (ph < 5.5f) {
            amendments.add("Apply Agricultural Lime (CaCO₃) @ 400–600 kg/acre and plough deeply 15 days before sowing.")
            amendments.add("Add 4–5 tons well-rotted FYM compost or vermicompost to buffer soil acidity.")
        } else if (ph in 5.5f..5.9f) {
            amendments.add("Apply Dolomite Lime @ 150–200 kg/acre to gently raise pH toward 6.5.")
        } else if (ph > 8.0f) {
            amendments.add("Apply Agricultural Gypsum (CaSO₄) @ 500–800 kg/acre followed by light leaching irrigation.")
            amendments.add("Grow Dhaincha green manure or add 5 tons farmyard compost + 10 kg Zinc Sulphate/acre.")
        } else if (ph in 7.6f..8.0f) {
            amendments.add("Mix Gypsum @ 200 kg/acre and Neem Cake @ 100 kg/acre to unlock micronutrients.")
        } else {
            amendments.add("Maintain soil fertility with 3 tons compost/acre and Azotobacter / Rhizobium bio-fertilizers.")
        }

        if (moisturePct < 35) {
            amendments.add("Use straw mulching or drip irrigation to retain soil moisture and cut evaporation by 35%.")
        } else if (moisturePct > 85) {
            amendments.add("Create raised beds and perimeter drainage trenches to prevent root rot and fungal wilt.")
        }

        if (soilId == "sandy") {
            amendments.add("Split nitrogen fertilizers into 3–4 smaller doses so nutrients do not leach out of sandy soil.")
        } else if (soilId == "black_cotton") {
            amendments.add("Use ridge-and-furrow beds in monsoon to prevent water stagnation in heavy black clay.")
        }

        // Compute top 3 matching crops
        val scoredCrops = dataset.crops.map { crop ->
            var score = 0.0
            val reasons = mutableListOf<String>()

            // 1. Soil type match (35 pts)
            if (soilId in crop.soilIds) {
                score += 35.0
                reasons.add("thrives in this soil")
            } else {
                score += 10.0
            }

            // 2. pH match (25 pts)
            val phScore = rangeScore(ph.toDouble(), crop.minPh.toDouble(), crop.maxPh.toDouble(), tolerance = 1.6)
            score += phScore * 25.0
            if (phScore >= 0.85) reasons.add("ideal pH")

            // 3. Temperature match (20 pts)
            val tempScore = rangeScore(tempC.toDouble(), crop.minTempC.toDouble(), crop.maxTempC.toDouble(), tolerance = 10.0)
            score += tempScore * 20.0
            if (tempScore >= 0.85) reasons.add("right temperature")

            // 4. Moisture match (20 pts)
            val moistScore = rangeScore(moisturePct.toDouble(), crop.minMoisturePct.toDouble(), crop.maxMoisturePct.toDouble(), tolerance = 30.0)
            score += moistScore * 20.0
            if (moistScore >= 0.85) reasons.add("good moisture")

            val finalPct = score.roundToInt().coerceIn(25, 99)
            val reasonText = if (reasons.isNotEmpty()) {
                "Matches: " + reasons.joinToString(", ")
            } else {
                "Adaptable with soil amendments & irrigation"
            }

            SoilCropMatch(crop = crop, scorePercent = finalPct, matchReason = reasonText)
        }.sortedByDescending { it.scorePercent }.take(3)

        return SoilAnalysisResult(
            healthStatus = healthStatus,
            healthLevel = healthLevel,
            healthSummary = healthSummary,
            amendments = amendments,
            topMatches = scoredCrops
        )
    }

    private fun rangeScore(value: Double, min: Double, max: Double, tolerance: Double): Double {
        if (value in min..max) return 1.0
        val distance = if (value < min) min - value else value - max
        return (1.0 - (distance / tolerance)).coerceIn(0.0, 1.0)
    }

    private fun JSONArray.toObjectList(): List<JSONObject> =
        (0 until length()).map { getJSONObject(it) }

    private fun JSONArray.toStringList(): List<String> =
        (0 until length()).map { getString(it) }

    private fun emergencyFallbackDataset(): AgriDataset {
        return AgriDataset(
            soils = listOf(
                SoilProfile("black_cotton", "Black Cotton", "काली मिट्टी", "నల్ల రేగడి", "#3E322B", "High", "6.5–8.0", "Rich moisture-retaining clay soil."),
                SoilProfile("red_loamy", "Red Loamy", "लाल दोमट", "ఎర్ర నేల", "#A8432A", "Moderate", "5.8–7.2", "Well-drained iron-rich loam."),
                SoilProfile("alluvial", "Alluvial", "जलोढ़ मिट्टी", "ఒండ్రు నేల", "#7A6348", "Balanced", "6.0–7.8", "Fertile river valley soil."),
                SoilProfile("sandy", "Sandy", "रेतीली मिट्टी", "ఇసుక నేల", "#C8A464", "Low", "5.5–7.0", "Fast-draining light soil.")
            ),
            crops = emptyList(),
            diseases = emptyList(),
            tips = emptyList(),
            districts = listOf(
                AgriDistrict(
                    id = "guntur",
                    name = "Guntur, AP",
                    state = "Andhra Pradesh",
                    latitude = 16.3067,
                    longitude = 80.4365,
                    fallbackTempC = 32.0,
                    fallbackHumidity = 64,
                    fallbackWindKmh = 10.5,
                    fallbackRainProb = 20
                ),
                AgriDistrict(
                    id = "hyderabad",
                    name = "Hyderabad, TS",
                    state = "Telangana",
                    latitude = 17.385,
                    longitude = 78.4867,
                    fallbackTempC = 28.5,
                    fallbackHumidity = 58,
                    fallbackWindKmh = 9.5,
                    fallbackRainProb = 15
                )
            )
        )
    }
}
