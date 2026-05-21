package com.sahyadrisiri.app.data.local

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Pre-populates the wiki_articles table with educational content
 * about water quality, Western Ghats ecology, and citizen science.
 * Runs only once (when the table is empty).
 */
@Singleton
class WikiSeeder @Inject constructor(
    private val wikiDao: WikiDao
) {
    suspend fun seedIfEmpty() {
        // Overwrite/insert default articles to ensure the latest Kannada translations are always available
        wikiDao.insertAll(defaultArticles())
    }

    private fun defaultArticles(): List<WikiArticleEntity> = listOf(
        WikiArticleEntity(
            id = "wq_basics",
            title = "What is Water Quality?",
            titleKannada = "ನೀರಿನ ಗುಣಮಟ್ಟ ಎಂದರೇನು?",
            body = """Water quality refers to the chemical, physical, and biological characteristics of water. It measures how suitable water is for a particular use — drinking, bathing, agriculture, or supporting aquatic life.

Key parameters include:
• **Clarity / Turbidity** — How clear or cloudy the water appears. Murky water often carries sediment, algae, or pollutants.
• **Dissolved Oxygen (DO)** — Essential for fish and aquatic organisms. Low DO indicates pollution.
• **pH Level** — Measures acidity or alkalinity. Natural streams are typically 6.5–8.5.
• **Flow Rate** — Faster flow generally means better oxygenation and less stagnation.
• **Smell** — A foul odor indicates decomposition, sewage, or chemical contamination.

In the Western Ghats, streams originate from pristine mountain springs. As they flow through villages and towns, human activity can degrade water quality rapidly.""",
            bodyKannada = """ನೀರಿನ ಗುಣಮಟ್ಟವು ನೀರಿನ ರಾಸಾಯನಿಕ, ಭೌತಿಕ ಮತ್ತು ಜೈವಿಕ ಗುಣಲಕ್ಷಣಗಳನ್ನು ಸೂಚಿಸುತ್ತದೆ. ಇದು ನೀರು ಒಂದು ನಿರ್ದಿಷ್ಟ ಬಳಕೆಗೆ — ಅಂದರೆ ಕುಡಿಯಲು, ಸ್ನಾನ ಮಾಡಲು, ಕೃಷಿಗೆ ಅಥವಾ ಜಲಚರಗಳ ಜೀವನಕ್ಕೆ ಎಷ್ಟು ಸೂಕ್ತವಾಗಿದೆ ಎಂಬುದನ್ನು ಅಳೆಯುತ್ತದೆ.

ಪ್ರಮುಖ ನಿಯತಾಂಕಗಳು (Parameters) ಸೇರಿವೆ:
• **ಸ್ಪಷ್ಟತೆ / ಮಬ್ಬುತನ (Clarity / Turbidity)** — ನೀರು ಎಷ್ಟು ಸ್ವಚ್ಛವಾಗಿದೆ ಅಥವಾ ಮಬ್ಬಾಗಿದೆ ಎಂಬುದನ್ನು ತೋರಿಸುತ್ತದೆ. ಮಸುಕಾದ ನೀರು ಸಾಮಾನ್ಯವಾಗಿ ಕೆಸರು, ಪಾಚಿ ಅಥವಾ ಮಾಲಿನ್ಯಕಾರಕಗಳನ್ನು ಹೊಂದಿರುತ್ತದೆ.
• **ಕರಗಿದ ಆಮ್ಲಜನಕ (Dissolved Oxygen - DO)** — ಮೀನು ಮತ್ತು ಜಲಚರಗಳಿಗೆ ಅತ್ಯಗತ್ಯ. ಕಡಿಮೆ ಆಮ್ಲಜನಕದ ಮಟ್ಟವು ಮಾಲಿನ್ಯವನ್ನು ಸೂಚಿಸುತ್ತದೆ.
• **pH ಮಟ್ಟ (pH Level)** — ಆಮ್ಲೀಯತೆ ಅಥವಾ ಕ್ಷಾರತೆಯನ್ನು ಅಳೆಯುತ್ತದೆ. ನೈಸರ್ಗಿಕ ತೊರೆಗಳ pH ಸಾಮಾನ್ಯವಾಗಿ 6.5-8.5 ಇರುತ್ತದೆ.
• **ಹರಿವಿನ ದರ (Flow Rate)** — ವೇಗವಾದ ಹರಿವು ಸಾಮಾನ್ಯವಾಗಿ ಉತ್ತಮ ಆಮ್ಲಜನಕೀಕರಣ ಮತ್ತು ಕಡಿಮೆ ನಿರಸನತೆಯನ್ನು (Stagnation) ಸೂಚಿಸುತ್ತದೆ.
• **ವಾಸನೆ (Smell)** — ಕೆಟ್ಟ ವಾಸನೆಯು ಕೊಳೆಯುವಿಕೆ, ಒಳಚರಂಡಿ ತ್ಯಾಜ್ಯ ಅಥವಾ ರಾಸಾಯನಿಕ ಮಾಲಿನ್ಯವನ್ನು ಸೂಚಿಸುತ್ತದೆ.

ಪಶ್ಚಿಮ ಘಟ್ಟಗಳಲ್ಲಿ, ತೊರೆಗಳು ಶುದ್ಧವಾದ ಪರ್ವತ ಬುಗ್ಗೆಗಳಿಂದ ಹುಟ್ಟಿಕೊಳ್ಳುತ್ತವೆ. ಆದರೆ ಅವು ಹಳ್ಳಿಗಳು ಮತ್ತು ಪಟ್ಟಣಗಳ ಮೂಲಕ ಹರಿಯುವಾಗ, ಮಾನವ ಚಟುವಟಿಕೆಗಳು ನೀರಿನ ಗುಣಮಟ್ಟವನ್ನು ವೇಗವಾಗಿ ಹದಗೆಡಿಸಬಹುದು.""",
            category = "water_quality",
            iconName = "water_drop"
        ),

        WikiArticleEntity(
            id = "wg_ecology",
            title = "Western Ghats: A Biodiversity Hotspot",
            titleKannada = "ಪಶ್ಚಿಮ ಘಟ್ಟಗಳು: ಜೀವವೈವಿಧ್ಯ ತಾಣ",
            body = """The Western Ghats (Sahyadri) is one of the world's eight "hottest hotspots" of biological diversity. This 1,600 km mountain range along India's western coast hosts:

• Over 7,400 species of flowering plants (2,000+ endemic)
• 508 bird species
• 179 amphibian species (80% found nowhere else on Earth)
• Thousands of streams and rivers that provide water to over 400 million people

The streams of the Sahyadri are the lifelines of Karnataka, Goa, Kerala, and Maharashtra. They feed the Krishna, Cauvery, Godavari, and hundreds of smaller rivers.

**Why monitoring matters:** Even small changes in water quality upstream can affect millions of people downstream. Citizen science — ordinary people reporting what they observe — is the fastest way to detect problems before they become crises.""",
            bodyKannada = """ಪಶ್ಚಿಮ ಘಟ್ಟಗಳು (ಸಹ್ಯಾದ್ರಿ) ಪ್ರಪಂಚದ ಎಂಟು ಪ್ರಮುಖ ಜೀವವೈವಿಧ್ಯ ತಾಣಗಳಲ್ಲಿ (Biodiversity Hotspots) ಒಂದಾಗಿದೆ. ಭಾರತದ ಪಶ್ಚಿಮ ಕರಾವಳಿಯುದ್ದಕ್ಕೂ ಹರಡಿರುವ ಈ 1,600 ಕಿಮೀ ಉದ್ದದ ಪರ್ವತ ಶ್ರೇಣಿಯು ಈ ಕೆಳಗಿನವುಗಳನ್ನು ಹೊಂದಿದೆ:

• 7,400 ಕ್ಕೂ ಹೆಚ್ಚು ಹೂಬಿಡುವ ಸಸ್ಯ ಪ್ರಭೇದಗಳು (ಅವುಗಳಲ್ಲಿ 2,000 ಕ್ಕೂ ಹೆಚ್ಚು ಸ್ಥಳೀಯ ತಳಿಗಳು)
• 508 ಪಕ್ಷಿ ಪ್ರಭೇದಗಳು
• 179 ಉಭಯಚರ ಪ್ರಭೇದಗಳು (ಶೇಕಡಾ 80 ರಷ್ಟು ಭೂಮಿಯ ಮೇಲೆ ಬೇರೆಲ್ಲೂ ಕಂಡುಬರುವುದಿಲ್ಲ)
• 40 ಕೋಟಿಗೂ ಹೆಚ್ಚು ಜನರಿಗೆ ನೀರನ್ನು ಒದಗಿಸುವ ಸಾವಿರಾರು ತೊರೆಗಳು ಮತ್ತು ನದಿಗಳು

ಸಹ್ಯಾದ್ರಿಯ ತೊರೆಗಳು ಕರ್ನಾಟಕ, ಗೋವಾ, ಕೇರಳ ಮತ್ತು ಮಹಾರಾಷ್ಟ್ರದ ಜೀವನಾಡಿಗಳಾಗಿವೆ. ಇವು ಕೃಷ್ಣಾ, ಕಾವೇರಿ, ಗೋದಾವರಿ ಮತ್ತು ನೂರಾರು ಸಣ್ಣ ನದಿಗಳಿಗೆ ನೀರುಣಿಸುತ್ತವೆ.

**ಮೇಲ್ವಿಚಾರಣೆ ಏಕೆ ಮುಖ್ಯ:** ನದಿಯ ಮೇಲ್ಭಾಗದಲ್ಲಿ ನೀರಿನ ಗುಣಮಟ್ಟದಲ್ಲಿ ಕಂಡುಬರುವ ಸಣ್ಣ ಬದಲಾವಣೆಗಳು ಸಹ ಕೆಳಭಾಗದಲ್ಲಿರುವ ಲಕ್ಷಾಂತರ ಜನರ ಮೇಲೆ ಪರಿಣಾಮ ಬೀರಬಹುದು. ನಾಗರಿಕ ವಿಜ್ಞಾನ (Citizen Science) — ಅಂದರೆ ಸಾಮಾನ್ಯ ಜನರು ತಾವು ಗಮನಿಸಿದ ವಿಷಯಗಳನ್ನು ವರದಿ ಮಾಡುವುದು — ಸಮಸ್ಯೆಗಳು ದೊಡ್ಡ ಬಿಕ್ಕಟ್ಟಾಗಿ ಬದಲಾಗುವ ಮುನ್ನವೇ ಅವುಗಳನ್ನು ಪತ್ತೆಹಚ್ಚಲು ಇರುವ ಅತ್ಯಂತ ವೇಗದ ಮಾರ್ಗವಾಗಿದೆ.""",
            category = "ecology",
            iconName = "forest"
        ),

        WikiArticleEntity(
            id = "how_report",
            title = "How to Report Water Quality",
            titleKannada = "ನೀರಿನ ಗುಣಮಟ್ಟವನ್ನು ಹೇಗೆ ವರದಿ ಮಾಡುವುದು",
            body = """Follow these steps to submit an accurate water quality report:

1. **Stand near the stream** — Get within 5 meters of the water's edge.
2. **Tap "Detect Location"** — This pins your GPS coordinates to the report.
3. **Observe clarity** — Look at the water from above. Can you see the bottom?
   - 5 = Crystal clear, can see stones on the bottom
   - 3 = Slightly murky, some suspended particles
   - 1 = Opaque, cannot see more than a few centimeters deep
4. **Check the flow** — Is the water moving fast, medium, or barely flowing?
5. **Smell test** — Stand downwind. Any chemical, sewage, or rotting smell?
6. **Look for pollution** — Foam, oil slicks, discoloration, garbage, dead fish.
7. **Take a photo** — Optional, but helps AI verification.
8. **Submit** — Your report is saved locally and synced when you have internet.

**Pro tip:** Report at the same spot regularly. Trends over time are more valuable than single readings.""",
            bodyKannada = """ನಿಖರವಾದ ನೀರಿನ ಗುಣಮಟ್ಟದ ವರದಿಯನ್ನು ಸಲ್ಲಿಸಲು ಈ ಕೆಳಗಿನ ಹಂತಗಳನ್ನು ಅನುಸರಿಸಿ:

1. **ತೊರೆಯ ಹತ್ತಿರ ನಿಲ್ಲಿ** — ನೀರಿನ ಅಂಚಿನಿಂದ ಕನಿಷ್ಠ 5 ಮೀಟರ್ ಒಳಗೆ ಇರಿ.
2. **'ಸ್ಥಳ ಪತ್ತೆ ಹಚ್ಚಿ' (Detect Location) ಒತ್ತಿ** — ಇದು ನಿಮ್ಮ ಜಿಪಿಎಸ್ (GPS) ನಿರ್ದೇಶಾಂಕಗಳನ್ನು ವರದಿಗೆ ಸೇರಿಸುತ್ತದೆ.
3. **ಸ್ಪಷ್ಟತೆಯನ್ನು ಗಮನಿಸಿ** — ನೀರನ್ನು ಮೇಲಿನಿಂದ ನೋಡಿ. ತಳಭಾಗವು ಕಾಣಿಸುತ್ತದೆಯೇ?
   - 5 = ಸ್ಪಟಿಕದಂತೆ ಸ್ಪಷ್ಟವಾಗಿದೆ, ತಳದಲ್ಲಿರುವ ಕಲ್ಲುಗಳು ಕಾಣಿಸುತ್ತವೆ
   - 3 = ಸ್ವಲ್ಪ ಮಸುಕಾಗಿದೆ, ಕೆಲವು ತೇಲುವ ಕಣಗಳಿವೆ
   - 1 = ಸಂಪೂರ್ಣ ಮಸುಕು, ಕೆಲವೇ ಸೆಂಟಿಮೀಟರ್ ಆಳದವರೆಗೂ ಏನೂ ಕಾಣಿಸುವುದಿಲ್ಲ
4. **ಹರಿವನ್ನು ಪರಿಶೀಲಿಸಿ** — ನೀರು ವೇಗವಾಗಿ, ಮಧ್ಯಮವಾಗಿ ಅಥವಾ ಹರಿಯದೆ ನಿಂತಿದೆಯೇ?
5. **ವಾಸನೆ ಪರೀಕ್ಷಿಸಿ** — ಗಾಳಿ ಬೀಸುವ ದಿಕ್ಕಿನಲ್ಲಿ ನಿಂತು ನೋಡಿ. ಯಾವುದೇ ರಾಸಾಯನಿಕ, ಒಳಚರಂಡಿ ಅಥವಾ ಕೊಳೆತ ವಾಸನೆ ಇದೆಯೇ?
6. **ಮಾಲಿನ್ಯವನ್ನು ಹುಡುಕಿ** — ನೊರೆ, ತೈಲ ಪದರಗಳು, ಬಣ್ಣ ಬದಲಾವಣೆ, ಕಸ ಅಥವಾ ಸತ್ತ ಮೀನುಗಳು ಕಂಡುಬರುತ್ತವೆಯೇ?
7. **ಫೋಟೋ ತೆಗೆದುಕೊಳ್ಳಿ** — ಇದು ಕಡ್ಡಾಯವಲ್ಲ, ಆದರೆ AI ಪರಿಶೀಲನೆಗೆ ಸಹಾಯ ಮಾಡುತ್ತದೆ.
8. **ವರದಿ ಸಲ್ಲಿಸಿ** — ನಿಮ್ಮ ವರದಿಯನ್ನು ಸ್ಥಳೀಯವಾಗಿ ಉಳಿಸಲಾಗುತ್ತದೆ ಮತ್ತು ಇಂಟರ್ನೆಟ್ ಸಿಕ್ಕಾಗ ಸ್ವಯಂಚಾಲಿತವಾಗಿ ಸಿಂಕ್ ಆಗುತ್ತದೆ.

**ಉಪಯುಕ್ತ ಸಲಹೆ:** ನಿಯಮಿತವಾಗಿ ಒಂದೇ ಸ್ಥಳದಲ್ಲಿ ವರದಿ ಮಾಡಿ. ಒಂದೇ ಒಂದು ವರದಿಗಿಂತ ಕಾಲಾನಂತರದಲ್ಲಿ ಕಂಡುಬರುವ ಪ್ರವೃತ್ತಿಗಳು (Trends) ಹೆಚ್ಚು ಮೌಲ್ಯಯುತವಾಗಿವೆ.""",
            category = "how_to",
            iconName = "assignment"
        ),

        WikiArticleEntity(
            id = "safety_tips",
            title = "Water Safety Tips for Villages",
            titleKannada = "ಹಳ್ಳಿಗಳಿಗೆ ನೀರಿನ ಸುರಕ್ಷತಾ ಸಲಹೆಗಳು",
            body = """If you suspect stream water is contaminated:

🚫 **DO NOT** drink directly from the stream without boiling or filtering.
🚫 **DO NOT** let children play in water that smells bad or looks discolored.
🚫 **DO NOT** wash food or utensils in polluted water.

✅ **DO** boil water for at least 1 minute before drinking.
✅ **DO** report the issue on this app so authorities and neighbors are alerted.
✅ **DO** use stored rainwater or well water as a temporary alternative.
✅ **DO** contact your Gram Panchayat or local health officer.

**Emergency contacts:**
- Karnataka State Pollution Control Board: 080-25589111
- Water Quality Helpline: 1800-425-4747 (toll-free)""",
            bodyKannada = """ತೊರೆಯ ನೀರು ಕಲುಷಿತಗೊಂಡಿದೆ ಎಂದು ನಿಮಗೆ ಅನುಮಾನವಿದ್ದರೆ ಈ ನಿಯಮಗಳನ್ನು ಪಾಲಿಸಿ:

🚫 ಕುದಿಸದೆ ಅಥವಾ ಶೋಧಿಸದೆ ತೊರೆಯ ನೀರನ್ನು ನೇರವಾಗಿ **ಕುಡಿಯಬೇಡಿ**.
🚫 ಕೆಟ್ಟ ವಾಸನೆ ಇರುವ ಅಥವಾ ಬಣ್ಣಗೆಟ್ಟ ನೀರಿನಲ್ಲಿ ಮಕ್ಕಳು ಆಡಲು **ಬಿಡಬೇಡಿ**.
🚫 ಕಲುಷಿತ ನೀರಿನಲ್ಲಿ ಆಹಾರ ಪದಾರ್ಥಗಳನ್ನು ಅಥವಾ ಪಾತ್ರೆಗಳನ್ನು **ತೊಳೆಯಬೇಡಿ**.

✅ ಕುಡಿಯುವ ಮೊದಲು ನೀರನ್ನು ಕನಿಷ್ಠ 1 ನಿಮಿಷ ಚೆನ್ನಾಗಿ **ಕುದಿಸಿ**.
✅ ಅಧಿಕಾರಿಗಳು ಮತ್ತು ನೆರೆಹೊರೆಯವರಿಗೆ ಎಚ್ಚರಿಕೆ ನೀಡಲು ಈ ಅಪ್ಲಿಕೇಶನ್‌ನಲ್ಲಿ ತಕ್ಷಣ **ವರದಿ ಮಾಡಿ**.
✅ ತಾತ್ಕಾಲಿಕ ಪರ್ಯಾಯವಾಗಿ ಸಂಗ್ರಹಿಸಿದ ಮಳೆನೀರು ಅಥವಾ ಬಾವಿ ನೀರನ್ನು **ಬಳಸಿ**.
✅ ನಿಮ್ಮ ಗ್ರಾಮ ಪಂಚಾಯತ್ ಅಥವಾ ಸ್ಥಳೀಯ ಆರೋಗ್ಯ ಅಧಿಕಾರಿಯನ್ನು ತಕ್ಷಣ **ಸಂಪರ್ಕಿಸಿ**.

**ತುರ್ತು ಸಂಪರ್ಕ ಸಂಖ್ಯೆಗಳು:**
- ಕರ್ನಾಟಕ ರಾಜ್ಯ ಮಾಲಿನ್ಯ ನಿಯಂತ್ರಣ ಮಂಡಳಿ: 080-25589111
- ನೀರಿನ ಗುಣಮಟ್ಟ ಸಹಾಯವಾಣಿ: 1800-425-4747 (ಉಚಿತ ಕರೆ)""",
            category = "safety",
            iconName = "health_and_safety"
        ),

        WikiArticleEntity(
            id = "pollution_types",
            title = "Common Pollution Sources in Streams",
            titleKannada = "ತೊರೆಗಳಲ್ಲಿ ಸಾಮಾನ್ಯ ಮಾಲಿನ್ಯ ಮೂಲಗಳು",
            body = """Understanding where pollution comes from helps identify solutions:

**1. Agricultural Runoff**
Fertilizers and pesticides wash into streams during rain. Look for green algae blooms (nutrient overload) or dead fish.

**2. Sewage & Domestic Waste**
Untreated sewage is the #1 cause of stream pollution in Karnataka. Signs: gray/brown water, foul smell, foam.

**3. Industrial Discharge**
Factory effluent can contain heavy metals and chemicals. Signs: unusual colors (orange, purple), oily sheen, chemical smell.

**4. Solid Waste Dumping**
Plastic, construction debris, and garbage block natural flow and release toxins as they decompose.

**5. Sand Mining**
Illegal sand extraction destroys riverbeds, increases turbidity, and harms aquatic habitats.

**6. Deforestation**
Removing trees along stream banks increases erosion and sediment load, making water murky.""",
            bodyKannada = """ಮಾಲಿನ್ಯವು ಎಲ್ಲಿಂದ ಬರುತ್ತದೆ ಎಂಬುದನ್ನು ಅರ್ಥಮಾಡಿಕೊಳ್ಳುವುದು ಸೂಕ್ತ ಪರಿಹಾರಗಳನ್ನು ಕಂಡುಹಿಡಿಯಲು ಸಹಾಯ ಮಾಡುತ್ತದೆ:

**1. ಕೃಷಿ ಹರಿವು (Agricultural Runoff)**
ಮಳೆಯ ಸಮಯದಲ್ಲಿ ರಸಗೊಬ್ಬರಗಳು ಮತ್ತು ಕೀಟನಾಶಕಗಳು ತೊರೆಗಳಿಗೆ ಕೊಚ್ಚಿ ಹೋಗುತ್ತವೆ. ಹಸಿರು ಪಾಚಿಗಳು ಹೆಚ್ಚಾಗಿ ಬೆಳೆಯುವುದು (ಹೆಚ್ಚಿನ ಪೋಷಕಾಂಶಗಳ ಕಾರಣ) ಅಥವಾ ಸತ್ತ ಮೀನುಗಳು ಕಂಡುಬರುವುದು ಇದರ ಲಕ್ಷಣಗಳಾಗಿವೆ.

**2. ಒಳಚರಂಡಿ ಮತ್ತು ಗೃಹಬಳಕೆಯ ತ್ಯಾಜ್ಯ**
ಸಂಸ್ಕರಿಸದ ಕೊಳಚೆ ನೀರು ಕರ್ನಾಟಕದ ತೊರೆಗಳ ಮಾಲಿನ್ಯಕ್ಕೆ ಪ್ರಮುಖ ಕಾರಣವಾಗಿದೆ. ಲಕ್ಷಣಗಳು: ಬೂದು/ಕಂದು ಬಣ್ಣದ ನೀರು, ದುರ್ವಾಸನೆ, ಮತ್ತು ನೊರೆ.

**3. ಕೈಗಾರಿಕಾ ತ್ಯಾಜ್ಯ (Industrial Discharge)**
ಕಾರ್ಖಾನೆಗಳ ಹೊರಸೂಸುವಿಕೆಯಲ್ಲಿ ಭಾರ ಲೋಹಗಳು ಮತ್ತು ಹಾನಿಕಾರಕ ರಾಸಾಯನಿಕಗಳು ಇರಬಹುದು. ಲಕ್ಷಣಗಳು: ಅಸಾಮಾನ್ಯ ಬಣ್ಣಗಳು (ಕಿತ್ತಳೆ, ನೇರಳೆ), ಎಣ್ಣೆಯುಕ್ತ ಪದರ ಮತ್ತು ರಾಸಾಯನಿಕ ವಾಸನೆ.

**4. ಘನ ತ್ಯಾಜ್ಯ ಸುರಿಯುವುದು**
ಪ್ಲಾಸ್ಟಿಕ್, ಕಟ್ಟಡದ ಅವಶೇಷಗಳು ಮತ್ತು ಕಸವು ನೀರಿನ ನೈಸರ್ಗಿಕ ಹರಿವನ್ನು ತಡೆಯುತ್ತದೆ ಮತ್ತು ಕೊಳೆಯುವಾಗ ವಿಷಕಾರಿ ವಸ್ತುಗಳನ್ನು ಬಿಡುಗಡೆ ಮಾಡುತ್ತದೆ.

**5. ಮರಳು ಗಣಿಗಾರಿಕೆ**
ಅಕ್ರಮ ಮರಳು ಗಣಿಗಾರಿಕೆಯು ನದಿ ಪಾತ್ರಗಳನ್ನು ನಾಶಪಡಿಸುತ್ತದೆ, ನೀರಿನ ಮಬ್ಬುತನವನ್ನು ಹೆಚ್ಚಿಸುತ್ತದೆ ಮತ್ತು ಜಲಚರಗಳ ಆವಾಸಸ್ಥಾನಗಳಿಗೆ ಹಾನಿ ಮಾಡುತ್ತದೆ.

**6. ಅರಣ್ಯನಾಶ**
ತೊರೆಗಳ ದಡದಲ್ಲಿರುವ ಮರಗಳನ್ನು ಕಡಿಯುವುದರಿಂದ ಮಣ್ಣಿನ ಸವೆತ ಹೆಚ್ಚಾಗುತ್ತದೆ ಮತ್ತು ಕೆಸರು ನೀರಿನಲ್ಲಿ ಬೆರೆತು ನೀರು ಮಸುಕಾಗುವಂತೆ ಮಾಡುತ್ತದೆ.""",
            category = "water_quality",
            iconName = "warning"
        ),

        WikiArticleEntity(
            id = "ai_scoring",
            title = "How Our AI Scores Water Health",
            titleKannada = "ನಮ್ಮ AI ನೀರಿನ ಆರೋಗ್ಯವನ್ನು ಹೇಗೆ ಅಂಕ ನೀಡುತ್ತದೆ",
            body = """Sahyadri Siri uses Google's Gemini AI to analyze citizen reports and generate a health score (0–100) for each stream.

**How it works:**
1. You submit a report with clarity, flow, smell, and pollution observations.
2. All reports from the last 6 hours are batched together.
3. The AI weighs each factor:
   - Clarity has the strongest impact on the score
   - Strong smell automatically caps the score at 30
   - Visible pollution with a description reduces the score further
   - Multiple consistent reports increase confidence
4. The AI generates a summary in both English and Kannada.
5. If the score drops critically, an automatic alert is sent to nearby users.

**Score ranges:**
- 80–100 (Blue): Clean — Safe for most uses
- 50–79 (Amber): Warning — Use with caution, possible contamination
- 0–49 (Red/Brown): Polluted — Do not use without treatment

**Why AI?** A single human report might be inaccurate. By combining multiple reports and applying consistent rules, the AI provides a more reliable assessment than any individual observation.""",
            bodyKannada = """ಸಹ್ಯಾದ್ರಿ ಸಿರಿಯು ಸಾರ್ವಜನಿಕರ ವರದಿಗಳನ್ನು ವಿಶ್ಲೇಷಿಸಲು ಮತ್ತು ಪ್ರತಿ ತೊರೆಗೆ ಆರೋಗ್ಯದ ಅಂಕಗಳನ್ನು (0-100) ನೀಡಲು ಗೂಗಲ್‌ನ ಜೆಮಿನಿ ಎಐ (Google Gemini AI) ಅನ್ನು ಬಳಸುತ್ತದೆ.

**ಇದು ಹೇಗೆ ಕೆಲಸ ಮಾಡುತ್ತದೆ:**
1. ನೀವು ನೀರಿನ ಸ್ಪಷ್ಟತೆ, ಹರಿವು, ವಾಸನೆ ಮತ್ತು ಮಾಲಿನ್ಯದ ಅವಲೋಕನಗಳೊಂದಿಗೆ ವರದಿಯನ್ನು ಸಲ್ಲಿಸುತ್ತೀರಿ.
2. ಕಳೆದ 6 ಗಂಟೆಗಳಲ್ಲಿ ಬಂದ ಎಲ್ಲಾ ವರದಿಗಳನ್ನು ಒಟ್ಟಾಗಿ ಸೇರಿಸಿ ವಿಶ್ಲೇಷಿಸಲಾಗುತ್ತದೆ.
3. AI ಪ್ರತಿ ನಿಯತಾಂಕವನ್ನು ಪರಿಗಣಿಸುತ್ತದೆ:
   - ನೀರಿನ ಸ್ಪಷ್ಟತೆಯು ಸ್ಕೋರ್‌ನ ಮೇಲೆ ಅತ್ಯಂತ ಬಲವಾದ ಪ್ರಭಾವ ಬೀರುತ್ತದೆ.
   - ತೀವ್ರವಾದ ದುರ್ವಾಸನೆ ಇದ್ದರೆ ಸ್ಕೋರ್ ಸ್ವಯಂಚಾಲಿತವಾಗಿ ಗರಿಷ್ಠ 30 ಕ್ಕೆ ಸೀಮಿತಗೊಳ್ಳುತ್ತದೆ.
   - ಕಣ್ಣಿಗೆ ಕಾಣುವ ಮಾಲಿನ್ಯ ಮತ್ತು ಅದರ ವಿವರಣೆಯು ಸ್ಕೋರ್ ಅನ್ನು ಮತ್ತಷ್ಟು ಕಡಿಮೆ ಮಾಡುತ್ತದೆ.
   - ಒಂದೇ ರೀತಿಯ ಹಲವು ವರದಿಗಳು ಬಂದಾಗ ವರದಿಯ ವಿಶ್ವಾಸಾರ್ಹತೆ ಹೆಚ್ಚುತ್ತದೆ.
4. AI ಇಂಗ್ಲಿಷ್ ಮತ್ತು ಕನ್ನಡ ಎರಡರಲ್ಲೂ ಸಾರಾಂಶವನ್ನು ರಚಿಸುತ್ತದೆ.
5. ಸ್ಕೋರ್ ಗಂಭೀರವಾಗಿ ಕುಸಿದರೆ, ಹತ್ತಿರದ ಬಳಕೆದಾರರಿಗೆ ಸ್ವಯಂಚಾಲಿತ ಎಚ್ಚರಿಕೆ (Alert) ಕಳುಹಿಸಲಾಗುತ್ತದೆ.

**ಅಂಕಗಳ ಶ್ರೇಣಿ (Score ranges):**
- 80–100 (ನೀಲಿ): ಸ್ವಚ್ಛ — ಹೆಚ್ಚಿನ ಬಳಕೆಗಳಿಗೆ ಸುರಕ್ಷಿತವಾಗಿದೆ
- 50–79 (ಅಂಬರ್): ಎಚ್ಚರಿಕೆ — ಎಚ್ಚರಿಕೆಯಿಂದ ಬಳಸಿ, ಮಾಲಿನ್ಯದ ಸಾಧ್ಯತೆ ಇದೆ
- 0–49 (ಕೆಂಪು/ಕಂದು): ಕಲುಷಿತ — ಸಂಸ್ಕರಣೆಯಿಲ್ಲದೆ ಬಳಸಬೇಡಿ

**AI ಏಕೆ?** ಒಬ್ಬ ವ್ಯಕ್ತಿಯ ವರದಿಯು ಕೆಲವೊಮ್ಮೆ ತಪ್ಪಾಗಿರಬಹುದು. ಆದರೆ ಹಲವು ವರದಿಗಳನ್ನು ಒಟ್ಟುಗೂಡಿಸಿ, ಸ್ಥಿರವಾದ ನಿಯಮಗಳನ್ನು ಅನ್ವಯಿಸುವ ಮೂಲಕ, AI ಯಾವುದೇ ವೈಯಕ್ತಿಕ ವೀಕ್ಷಣೆಗಿಂತ ಹೆಚ್ಚು ನಿಖರವಾದ ಮೌಲ್ಯಮಾಪನವನ್ನು ಒದಗಿಸುತ್ತದೆ.""",
            category = "how_to",
            iconName = "smart_toy"
        ),

        WikiArticleEntity(
            id = "monsoon_safety",
            title = "Monsoon Season Water Precautions",
            titleKannada = "ಮಳೆಗಾಲದ ನೀರಿನ ಮುನ್ನೆಚ್ಚರಿಕೆಗಳು",
            body = """During the monsoon (June–September), stream water quality changes dramatically:

**Increased risks:**
- Floodwaters carry sewage, pesticides, and animal waste into streams
- Turbidity increases sharply (water looks brown/muddy)
- Waterborne diseases spike: cholera, typhoid, leptospirosis
- Existing treatment plants may overflow

**What to do:**
- Report more frequently during monsoon — early warnings save lives
- Never cross a flooded stream, even if it looks shallow
- Store clean water before heavy rains are forecast
- If your well floods, do not use the water until tested
- Watch for unusual foam or discoloration after industrial areas flood

**Your reports matter most during monsoon.** This is when streams change fastest and communities are most vulnerable.""",
            bodyKannada = """ಮಳೆಗಾಲದಲ್ಲಿ (ಜೂನ್-ಸೆಪ್ಟೆಂಬರ್), ತೊರೆಗಳ ನೀರಿನ ಗುಣಮಟ್ಟವು ನಾಟಕೀಯವಾಗಿ ಬದಲಾಗುತ್ತದೆ:

**ಹೆಚ್ಚಿದ ಅಪಾಯಗಳು:**
- ಪ್ರವಾಹದ ನೀರು ಒಳಚರಂಡಿ ತ್ಯಾಜ್ಯ, ಕೀಟನಾಶಕಗಳು ಮತ್ತು ಪ್ರಾಣಿಗಳ ಮಲವಿಸರ್ಜನೆಯನ್ನು ತೊರೆಗಳಿಗೆ ಒಯ್ಯುತ್ತದೆ.
- ನೀರಿನ ಮಬ್ಬುತನವು ತೀವ್ರವಾಗಿ ಹೆಚ್ಚಾಗುತ್ತದೆ (ನೀರು ಕಂದು/ಕೆಸರು ಬಣ್ಣಕ್ಕೆ ತಿರುಗುತ್ತದೆ).
- ಜಲಜನ್ಯ ಕಾಯಿಲೆಗಳು ವೇಗವಾಗಿ ಹರಡುತ್ತವೆ: ಕಾಲರಾ, ಟೈಫಾಯಿಡ್, ಲೆಪ್ಟೊಸ್ಪೈರೋಸಿಸ್ ಇತ್ಯಾದಿ.
- ಅಸ್ತಿತ್ವದಲ್ಲಿರುವ ನೀರು ಸಂಸ್ಕರಣಾ ಘಟಕಗಳು ತುಂಬಿ ಹರಿಯಬಹುದು.

**ಏನು ಮಾಡಬೇಕು:**
- ಮಳೆಗಾಲದಲ್ಲಿ ಹೆಚ್ಚು ನಿಯಮಿತವಾಗಿ ವರದಿ ಮಾಡಿ — ಆರಂಭಿಕ ಎಚ್ಚರಿಕೆಗಳು ಜೀವಗಳನ್ನು ಉಳಿಸುತ್ತವೆ.
- ಪ್ರವಾಹವಿರುವ ತೊರೆಯನ್ನು ಎಂದಿಗೂ ದಾಟಬೇಡಿ, ಅದು ಮೇಲ್ನೋಟಕ್ಕೆ ಆಳವಿಲ್ಲದಂತೆ ಕಂಡರೂ ಸಹ.
- ಭಾರೀ ಮಳೆಯ ಮುನ್ಸೂಚನೆ ಇರುವ ಮುನ್ನವೇ ಸ್ವಚ್ಛವಾದ ನೀರನ್ನು ಸಂಗ್ರಹಿಸಿಟ್ಟುಕೊಳ್ಳಿ.
- ನಿಮ್ಮ ಬಾವಿಗೆ ಪ್ರವಾಹದ ನೀರು ನುಗ್ಗಿದ್ದರೆ, ಅದನ್ನು ಪರೀಕ್ಷಿಸುವವರೆಗೆ ಆ ನೀರನ್ನು ಬಳಸಬೇಡಿ.
- ಕೈಗಾರಿಕಾ ಪ್ರದೇಶಗಳಲ್ಲಿ ಪ್ರವಾಹ ಬಂದಾಗ ನೀರಿನಲ್ಲಿ ಅಸಾಮಾನ್ಯ ನೊರೆ ಅಥವಾ ಬಣ್ಣ ಬದಲಾವಣೆಯನ್ನು ಗಮನಿಸಿ.

**ಮಳೆಗಾಲದಲ್ಲಿ ನಿಮ್ಮ ವರದಿಗಳು ಅತ್ಯಂತ ಮುಖ್ಯವಾಗಿವೆ.** ಏಕೆಂದರೆ ಈ ಸಮಯದಲ್ಲಿ ತೊರೆಗಳು ವೇಗವಾಗಿ ಬದಲಾಗುತ್ತವೆ ಮತ್ತು ನಮ್ಮ ಸಮುದಾಯಗಳು ಹೆಚ್ಚು ಅಪಾಯಕ್ಕೆ ಒಳಗಾಗುತ್ತವೆ.""",
            category = "safety",
            iconName = "thunderstorm"
        ),

        WikiArticleEntity(
            id = "citizen_science",
            title = "The Power of Citizen Science",
            titleKannada = "ನಾಗರಿಕ ವಿಜ್ಞಾನದ ಶಕ್ತಿ",
            body = """You don't need a lab coat to be a scientist. Every report you submit contributes to real environmental data.

**Why citizen science works:**
- **Coverage:** Government agencies can't monitor every stream. You can.
- **Speed:** By the time a lab tests water, conditions may have changed. Your real-time report is immediate.
- **Trends:** One report is an observation. Hundreds of reports over months reveal patterns that predict future problems.
- **Accountability:** Public data holds polluters accountable.

**Global examples:**
- In the UK, citizen scientists discovered 90% of sewage spills that regulators missed.
- In India's Ganga basin, community monitoring led to the closure of 150+ illegal discharge points.

**Your impact:** Each Sahyadri Siri report feeds into an AI model that gets smarter with every observation. Together, we build the most detailed water health map of the Western Ghats ever created.""",
            bodyKannada = """ವಿಜ್ಞಾನಿಯಾಗಲು ನಿಮಗೆ ಬಿಳಿ ಕೋಟು ಅಥವಾ ಪ್ರಯೋಗಾಲಯದ ಅಗತ್ಯವಿಲ್ಲ. ನೀವು ಸಲ್ಲಿಸುವ ಪ್ರತಿಯೊಂದು ವರದಿಯು ನೈಜ ಪರಿಸರ ದತ್ತಾಂಶಕ್ಕೆ (Data) ಅಮೂಲ್ಯವಾದ ಕೊಡುಗೆ ನೀಡುತ್ತದೆ.

**ನಾಗರಿಕ ವಿಜ್ಞಾನ ಏಕೆ ಯಶಸ್ವಿಯಾಗುತ್ತದೆ:**
- **ವ್ಯಾಪ್ತಿ (Coverage):** ಸರ್ಕಾರಿ ಸಂಸ್ಥೆಗಳಿಗೆ ಪ್ರತಿಯೊಂದು ಸಣ್ಣ ತೊರೆಯನ್ನು ಮೇಲ್ವಿಚಾರಣೆ ಮಾಡಲು ಸಾಧ್ಯವಿಲ್ಲ. ಆದರೆ ನಿಮ್ಮಿಂದ ಸಾಧ್ಯ.
- **ವೇಗ (Speed):** ಪ್ರಯೋಗಾಲಯವು ನೀರನ್ನು ಪರೀಕ್ಷಿಸುವಷ್ಟರಲ್ಲಿ ನೀರಿನ ಪರಿಸ್ಥಿತಿಯು ಬದಲಾಗಿರಬಹುದು. ನಿಮ್ಮ ನೈಜ-ಸಮಯದ (Real-time) ವರದಿಯು ತಕ್ಷಣದ ಮಾಹಿತಿ ನೀಡುತ್ತದೆ.
- **ಪ್ರವೃತ್ತಿಗಳು (Trends):** ಒಂದು ವರದಿಯು ಕೇವಲ ಒಂದು ವೀಕ್ಷಣೆಯಾಗಿರುತ್ತದೆ. ಆದರೆ ತಿಂಗಳುಗಳ ಕಾಲ ಬರುವ ನೂರಾರು ವರದಿಗಳು ಭವಿಷ್ಯದ ಸಮಸ್ಯೆಗಳನ್ನು ಊಹಿಸುವ ಮಾದರಿಗಳನ್ನು ಬಹಿರಂಗಪಡಿಸುತ್ತವೆ.
- **ಜವಾಬ್ದಾರಿ (Accountability):** ಸಾರ್ವಜನಿಕ ದತ್ತಾಂಶವು ಮಾಲಿನ್ಯಕಾರಕರನ್ನು ಹೊಣೆಗಾರರನ್ನಾಗಿ ಮಾಡುತ್ತದೆ.

**ಜಾಗತಿಕ ಉದಾಹರಣೆಗಳು:**
-  ಯುಕೆ (UK) ನಲ್ಲಿ, ನಿಯಂತ್ರಕರು ಪತ್ತೆಹಚ್ಚಲು ವಿಫಲವಾದ ಶೇಕಡಾ 90 ರಷ್ಟು ಒಳಚರಂಡಿ ಸೋರಿಕೆಯನ್ನು ನಾಗರಿಕ ವಿಜ್ಞಾನಿಗಳು ಪತ್ತೆಹಚ್ಚಿದ್ದಾರೆ.
- ಭಾರತದ ಗಂಗಾ ನದಿ ಪಾತ್ರದಲ್ಲಿ, ಸಮುದಾಯದ ಮೇಲ್ವಿಚಾರಣೆಯಿಂದಾಗಿ 150 ಕ್ಕೂ ಹೆಚ್ಚು ಅಕ್ರಮ ತ್ಯಾಜ್ಯ ಹೊರಸೂಸುವಿಕೆ ಕೇಂದ್ರಗಳನ್ನು ಮುಚ್ಚಲಾಯಿತು.

**ನಿಮ್ಮ ಪ್ರಭಾವ:** ಪ್ರತಿಯೊಂದು ಸಹ್ಯಾದ್ರಿ ಸಿರಿಯ ವರದಿಯು ಪ್ರತಿ ವೀಕ್ಷಣೆಯೊಂದಿಗೆ ಇನ್ನಷ್ಟು ಬುದ್ಧಿವಂತವಾಗುವ AI ಮಾದರಿಗೆ ದತ್ತಾಂಶವನ್ನು ಒದಗಿಸುತ್ತದೆ. ನಾವೆಲ್ಲರೂ ಒಟ್ಟಾಗಿ ಪಶ್ಚಿಮ ಘಟ್ಟಗಳ ಅತ್ಯಂತ ವಿವರವಾದ ನೀರಿನ ಆರೋಗ್ಯ ನಕ್ಷೆಯನ್ನು ನಿರ್ಮಿಸುತ್ತಿದ್ದೇವೆ.""",
            category = "ecology",
            iconName = "groups"
        )
    )
}
