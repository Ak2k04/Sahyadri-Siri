package com.sahyadrisiri.app.domain.model

data class DefaultRiver(
    val name: String,
    val lat: Double,
    val lng: Double,
    val district: String
)

object DefaultRivers {
    val list = listOf(
        DefaultRiver("Kali Nadi", 14.8329, 74.3168, "Uttara Kannada"),
        DefaultRiver("Netravathi River", 12.8427, 74.8398, "Dakshina Kannada"),
        DefaultRiver("Sharavathi River", 14.2811, 74.4578, "Shimoga"),
        DefaultRiver("Varahi River", 13.6844, 74.7214, "Udupi"),
        DefaultRiver("Aghanashini River", 14.5204, 74.3725, "Uttara Kannada"),
        DefaultRiver("Tunga River", 13.9234, 75.5684, "Chikkamagaluru"),
        DefaultRiver("Bhadra River", 13.7142, 75.6421, "Chikkamagaluru"),
        DefaultRiver("Cauvery (Kaveri) River", 12.4241, 75.7431, "Kodagu"),
        DefaultRiver("Hemavati River", 12.6121, 75.9874, "Hassan"),
        DefaultRiver("Kabini (Kapila) River", 12.1154, 76.4523, "Mysore"),
        DefaultRiver("Lakshmana Tirtha River", 12.1894, 76.1245, "Kodagu"),
        DefaultRiver("Shimsha River", 12.2845, 77.0398, "Mandya"),
        DefaultRiver("Arkavathi River", 12.4156, 77.3821, "Ramanagara"),
        DefaultRiver("Krishna River", 15.9421, 74.6542, "Belagavi"),
        DefaultRiver("Malaprabha River", 15.8234, 75.1245, "Belagavi"),
        DefaultRiver("Ghataprabha River", 16.1824, 74.7891, "Belagavi"),
        DefaultRiver("Bhima River", 17.1245, 76.2341, "Kalaburagi"),
        DefaultRiver("Tungabhadra River", 15.1145, 76.1845, "Bellary"),
        DefaultRiver("Shambhavi River", 13.0841, 74.8124, "Dakshina Kannada"),
        DefaultRiver("Gurupura River", 12.9234, 74.8542, "Dakshina Kannada"),
        DefaultRiver("Gangavali (Bedthi) River", 14.6124, 74.3412, "Uttara Kannada"),
        DefaultRiver("Souparnika River", 13.6421, 74.6984, "Udupi"),
        DefaultRiver("Chakra River", 13.6542, 74.7121, "Udupi"),
        DefaultRiver("Kubja River", 13.6821, 74.6745, "Udupi"),
        DefaultRiver("Seetha River", 13.4321, 74.7845, "Udupi"),
        DefaultRiver("Swarna River", 13.3542, 74.7541, "Udupi"),
        DefaultRiver("Payaswini River", 12.5124, 75.0124, "Dakshina Kannada"),
        DefaultRiver("Kumaradhara River", 12.7231, 75.2145, "Dakshina Kannada")
    )
}
