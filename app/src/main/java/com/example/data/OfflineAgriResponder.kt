package com.example.data

import com.example.ai.AgriSearchAiService

object OfflineAgriResponder {

    data class OfflineReply(
        val text: String,
        val matchedSources: Int,
        val suggestGoogleSearch: Boolean
    )

    fun answerFromDataset(question: String, dataset: AgriDataset): OfflineReply {
        val q = question.trim().lowercase()
        val tokens = q
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 3 && it !in STOP_WORDS }
            .distinct()

        if (tokens.isEmpty()) {
            return OfflineReply(
                text = "Ask me anything about any of our ${dataset.crops.size} Indian crops, ${dataset.diseases.size} plant diseases, ${dataset.seeds.size} seed guides, ${dataset.chemicals.size} farm chemicals, seasons (Kharif/Rabi/Zaid), or soil care!\n\nIf you need today's live market prices or breaking scheme news, tap \"Search Google\" below.",
                matchedSources = 0,
                suggestGoogleSearch = false
            )
        }

        val qaHits = dataset.qaItems.map { item ->
            val hay = "${item.question} ${item.keywords} ${item.category} ${item.answer}".lowercase()
            val score = tokens.count { hay.contains(it) } +
                if (item.question.lowercase().contains(q)) 4 else 0
            item to score
        }.filter { it.second >= 2 }.sortedByDescending { it.second }.take(2)

        val cropHits = dataset.crops.map { crop ->
            val hay = "${crop.nameEn} ${crop.nameHi} ${crop.nameTe} ${crop.category} ${crop.season} ${crop.soilRequirement}".lowercase()
            val exactBonus = if (crop.nameEn.lowercase().split(" ", "(", ")").any { it.length >= 3 && it in q }) 4 else 0
            val score = tokens.count { hay.contains(it) } + exactBonus
            crop to score
        }.filter { it.second >= 2 }.sortedByDescending { it.second }.take(2)

        val diseaseHits = dataset.diseases.map { dis ->
            val hay = "${dis.nameEn} ${dis.nameHi} ${dis.nameTe} ${dis.pathogenType} ${dis.symptoms} ${dis.organicRemedy}".lowercase()
            val exactBonus = if (q.contains(dis.nameEn.lowercase().take(12))) 4 else 0
            val score = tokens.count { hay.contains(it) } + exactBonus
            dis to score
        }.filter { it.second >= 2 }.sortedByDescending { it.second }.take(2)

        val chemHits = dataset.chemicals.map { chem ->
            val hay = "${chem.nameEn} ${chem.category} ${chem.targetUse} ${chem.safeCrops}".lowercase()
            val score = tokens.count { hay.contains(it) }
            chem to score
        }.filter { it.second >= 2 }.sortedByDescending { it.second }.take(1)

        val parts = mutableListOf<String>()
        var hits = 0

        qaHits.forEach { (qa, _) ->
            parts.add("• ${qa.question}\n${qa.answer}")
            hits++
        }
        diseaseHits.forEach { (d, _) ->
            parts.add(
                "• Disease: ${d.nameEn} (${d.pathogenType} • ${d.severity} severity)\n" +
                    "Symptoms: ${d.symptoms}\n" +
                    "Organic: ${d.organicRemedy}\n" +
                    "Chemical: ${d.chemicalTreatment}"
            )
            hits++
        }
        cropHits.forEach { (c, _) ->
            parts.add(
                "• Crop: ${c.emoji} ${c.nameEn} (${c.category} • ${c.season})\n" +
                    "Soil: ${c.soilRequirement} (pH ${c.minPh}–${c.maxPh}, ${c.minTempC.toInt()}–${c.maxTempC.toInt()}°C)\n" +
                    "Seed Rate: ${c.seedRatePerAcre}\n" +
                    "Harvest: ${c.harvestTimeline}\n" +
                    "Typical Mandi Rate: ₹${c.mandiPricePerQuintal}/qtl (${c.mandiMarket})"
            )
            hits++
        }
        chemHits.forEach { (ch, _) ->
            parts.add(
                "• Input: ${ch.nameEn} (${ch.category})\n" +
                    "Targets: ${ch.targetUse} | Dose: ${ch.dosagePerLiter}\n" +
                    "Safe Crops: ${ch.safeCrops} | PHI: ${ch.waitingPeriodPhi}"
            )
            hits++
        }

        val suggestSearch = hits == 0 || AgriSearchAiService.shouldSuggestWebSearch(question)
        return if (parts.isNotEmpty()) {
            val footer = if (suggestSearch) {
                "\n\nNeed today's live verified updates? Tap \"Search Google\" below."
            } else {
                ""
            }
            OfflineReply(
                text = parts.joinToString("\n\n") + footer,
                matchedSources = hits,
                suggestGoogleSearch = suggestSearch
            )
        } else {
            OfflineReply(
                text = "I didn't find an exact offline match in the local Agro Buddy library for \"$question\".\n\nTap \"Search Google for More Info\" below to look up live web answers.",
                matchedSources = 0,
                suggestGoogleSearch = true
            )
        }
    }

    private val STOP_WORDS = setOf(
        "the", "and", "for", "with", "what", "how", "can", "are", "from", "that", "this",
        "when", "where", "which", "who", "why", "about", "best", "crop", "crops", "plant",
        "plants", "farm", "farming", "give", "tell", "need", "does", "should", "into", "your"
    )
}
