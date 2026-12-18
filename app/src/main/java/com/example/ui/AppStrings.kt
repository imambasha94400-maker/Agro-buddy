package com.example.ui

import com.example.data.AppLanguage

object AppStrings {
    fun appTitle(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Agro Buddy"
        AppLanguage.HINDI -> "एग्रो बडी"
        AppLanguage.TELUGU -> "ఆగ్రో బడ్డీ"
    }

    fun appSubtitle(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Smart Farming Companion"
        AppLanguage.HINDI -> "स्मार्ट कृषि सहायक"
        AppLanguage.TELUGU -> "స్మార్ట్ వ్యవసాయ సహాయకుడు"
    }

    fun searchPlaceholder(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Search crops, diseases, farming tips..."
        AppLanguage.HINDI -> "फसल, रोग या खेती के टिप्स खोजें..."
        AppLanguage.TELUGU -> "పంటలు, తెగుళ్లు, చిట్కాలు వెతకండి..."
    }

    fun backToHome(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Home"
        AppLanguage.HINDI -> "होम"
        AppLanguage.TELUGU -> "హోమ్"
    }

    fun readAloud(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Read Aloud"
        AppLanguage.HINDI -> "सुनें"
        AppLanguage.TELUGU -> "వినండి"
    }

    fun stopReading(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Stop Audio"
        AppLanguage.HINDI -> "रोकें"
        AppLanguage.TELUGU -> "ఆపండి"
    }

    fun moduleCropDoctor(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "AI Crop Doctor"
        AppLanguage.HINDI -> "AI फसल डॉक्टर"
        AppLanguage.TELUGU -> "AI పంట డాక్టర్"
    }

    fun moduleCropDoctorSub(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Scan leaf photo"
        AppLanguage.HINDI -> "पत्ती फोटो जांचें"
        AppLanguage.TELUGU -> "ఆకు ఫోటో పరీక్ష"
    }

    fun moduleEncyclopedia(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Crop Guide"
        AppLanguage.HINDI -> "फसल ज्ञानकोश"
        AppLanguage.TELUGU -> "పంటల గైడ్"
    }

    fun moduleEncyclopediaSub(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "10 crops & calendar"
        AppLanguage.HINDI -> "10 फसलें व कैलेंडर"
        AppLanguage.TELUGU -> "10 పంటలు & క్యాలెండర్"
    }

    fun moduleSoilAnalyzer(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Soil & Water"
        AppLanguage.HINDI -> "मिट्टी व पानी जांच"
        AppLanguage.TELUGU -> "మట్టి & నీటి విశ్లేషణ"
    }

    fun moduleSoilAnalyzerSub(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "pH & best crops"
        AppLanguage.HINDI -> "pH व सही फसल"
        AppLanguage.TELUGU -> "pH & సరైన పంటలు"
    }

    fun moduleWeather(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Weather & Spray"
        AppLanguage.HINDI -> "मौसम व छिड़काव"
        AppLanguage.TELUGU -> "వాతావరణం & స్ప్రే"
    }

    fun moduleWeatherSub(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Spray safety alert"
        AppLanguage.HINDI -> "छिड़काव सुरक्षा सलाह"
        AppLanguage.TELUGU -> "పిచికారీ హెచ్చరిక"
    }

    fun moduleMandi(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Mandi Prices"
        AppLanguage.HINDI -> "मंडी भाव"
        AppLanguage.TELUGU -> "మండీ ధరలు"
    }

    fun moduleMandiSub(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Rates & trends"
        AppLanguage.HINDI -> "ताज़ा भाव व रुझान"
        AppLanguage.TELUGU -> "ధరలు & ట్రెండ్స్"
    }

    fun moduleProfit(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Profit Estimator"
        AppLanguage.HINDI -> "मुनाफा कैलकुलेटर"
        AppLanguage.TELUGU -> "లాభం అంచనా"
    }

    fun moduleProfitSub(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Yield & net profit"
        AppLanguage.HINDI -> "उपज और शुद्ध लाभ"
        AppLanguage.TELUGU -> "దిగుబడి & నికర లాభం"
    }

    fun capturePhoto(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Capture Camera Photo"
        AppLanguage.HINDI -> "कैमरे से फोटो लें"
        AppLanguage.TELUGU -> "కెమెరా ఫోటో తీయండి"
    }

    fun uploadLeafPhoto(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Upload Leaf Image"
        AppLanguage.HINDI -> "पत्ती फोटो चुनें"
        AppLanguage.TELUGU -> "ఆకు ఫోటో ఎంచుకోండి"
    }

    fun safeToSpray(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "SAFE TO SPRAY"
        AppLanguage.HINDI -> "छिड़काव के लिए सुरक्षित"
        AppLanguage.TELUGU -> "పిచికారీకి సురక్షితం"
    }

    fun cautionSpray(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "SPRAY WITH CAUTION"
        AppLanguage.HINDI -> "सावधानी से छिड़काव करें"
        AppLanguage.TELUGU -> "జాగ్రత్తతో పిచికారీ చేయండి"
    }

    fun avoidSpraying(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "AVOID SPRAYING NOW"
        AppLanguage.HINDI -> "अभी छिड़काव न करें"
        AppLanguage.TELUGU -> "ఇప్పుడు పిచికారీ వద్దు"
    }

    fun farmingModulesHeading(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Farming Tools"
        AppLanguage.HINDI -> "कृषि सेवाएं"
        AppLanguage.TELUGU -> "వ్యవసాయ సేవలు"
    }

    fun dailyTipsHeading(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Field Advisory Tips"
        AppLanguage.HINDI -> "खेती के ज़रूरी सुझाव"
        AppLanguage.TELUGU -> "వ్యవసాయ సూచనలు"
    }

    fun moduleGoogleSearch(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Live Google Search"
        AppLanguage.HINDI -> "लाइव गूगल खोज"
        AppLanguage.TELUGU -> "లైవ్ గూగుల్ సెర్చ్"
    }

    fun moduleGoogleSearchSub(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Real-time answers"
        AppLanguage.HINDI -> "ताज़ा कृषि उत्तर"
        AppLanguage.TELUGU -> "తాజా వ్యవసాయ జవాబులు"
    }

    fun moduleAgriMaps(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Agri Google Maps"
        AppLanguage.HINDI -> "कृषि गूगल मैप्स"
        AppLanguage.TELUGU -> "అగ్రి గూగుల్ మ్యాప్స్"
    }

    fun moduleAgriMapsSub(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Mandis, labs & shops"
        AppLanguage.HINDI -> "मंडी, लैब व दुकानें"
        AppLanguage.TELUGU -> "మండీలు, ల్యాబ్స్ & షాపులు"
    }
}
