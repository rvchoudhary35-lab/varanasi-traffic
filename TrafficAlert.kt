package com.varanasi.traffic.model

import androidx.compose.ui.graphics.Color
import com.google.firebase.Timestamp

enum class AlertCategory(
    val key: String,
    val labelEn: String,
    val labelHi: String,
    val topic: String,
    val markerColor: Color
) {
    TRAFFIC_JAM("traffic_jam", "Traffic Jam", "ट्रैफिक जाम", "alerts_jam", Color(0xFFDC2626)),
    ROAD_DIVERSION("road_diversion", "Road Diversion", "रूट डायवर्जन", "alerts_diversion", Color(0xFFEAB308)),
    ACCIDENT("accident", "Accident", "दुर्घटना", "alerts_accident", Color(0xFF7C3AED)),
    ROAD_CLOSED("road_closed", "Road Closed", "मार्ग बंद", "alerts_closure", Color(0xFF7F1D1D)),
    HEAVY_TRAFFIC("heavy_traffic", "Heavy Traffic", "भारी यातायात", "alerts_heavy", Color(0xFFEA580C));

    companion object {
        fun fromKey(key: String?): AlertCategory = entries.firstOrNull { it.key == key } ?: TRAFFIC_JAM
    }
}

enum class VerificationStatus(val key: String) {
    PENDING("pending"),
    VERIFIED("verified"),
    REJECTED("rejected");

    companion object {
        fun fromKey(key: String?): VerificationStatus = entries.firstOrNull { it.key == key } ?: PENDING
    }
}

data class TrafficAlert(
    val id: String = "",
    val titleEn: String = "",
    val titleHi: String = "",
    val descriptionEn: String = "",
    val descriptionHi: String = "",
    val category: AlertCategory = AlertCategory.TRAFFIC_JAM,
    val locationName: String = "",
    val lat: Double = 25.3176,
    val lng: Double = 82.9739,
    val dataSource: String = "Citizen Report",
    val verificationStatus: VerificationStatus = VerificationStatus.PENDING,
    val status: String = "active",
    val visibility: String = "public",
    val reporterUid: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class VaranasiLocality(
    val nameEn: String,
    val nameHi: String,
    val lat: Double,
    val lng: Double
)

object VaranasiDistrictData {
    val localities = listOf(
        VaranasiLocality("Varanasi Cantt Junction", "वाराणसी कैंट जंक्शन", 25.3272, 82.9866),
        VaranasiLocality("Sigra Crossing", "सिगरा चौराहा", 25.3168, 82.9889),
        VaranasiLocality("Godowlia Chowk", "गोदौलिया चौक", 25.3087, 83.0087),
        VaranasiLocality("Lanka Crossing (BHU)", "लंका चौराहा (बीएचयू)", 25.2797, 82.9999),
        VaranasiLocality("Maidagin Crossing", "मैदागिन चौराहा", 25.3193, 83.0128),
        VaranasiLocality("Pandeypur Crossing", "पांडेयपुर चौराहा", 25.3496, 83.0033),
        VaranasiLocality("Lahartara Road", "लहरतारा मार्ग", 25.3211, 82.9718),
        VaranasiLocality("Sarnath", "सारनाथ", 25.3762, 83.0227),
        VaranasiLocality("Babatpur Airport", "बाबतपुर एयरपोर्ट", 25.4524, 82.8593),
        VaranasiLocality("Ramnagar Chowk", "रामनगर चौक", 25.2719, 83.0294),
        VaranasiLocality("Rohania (NH-19)", "रोहनिया (एनएच-19)", 25.2768, 82.9123),
        VaranasiLocality("Rajatalab", "राजातालाब", 25.2528, 82.8439),
        VaranasiLocality("Pindra Tehsil", "पिंडरा तहसील", 25.4567, 82.7995),
        VaranasiLocality("Cholapur", "चोलापुर", 25.4526, 83.0258),
        VaranasiLocality("Sewapuri", "सेवापुरी", 25.3372, 82.7977),
        VaranasiLocality("Chaubepur (NH-31)", "चौबेपुर (एनएच-31)", 25.4119, 83.0956)
    )
}
