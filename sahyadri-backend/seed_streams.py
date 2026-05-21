import os
import sys
import math
import firebase_admin
from firebase_admin import credentials, firestore

# Ensure Windows terminal prints unicode/emojis correctly without throwing UnicodeEncodeError
if sys.platform.startswith("win"):
    sys.stdout.reconfigure(encoding="utf-8")


# Initialize Firebase Admin
cred_path = os.path.join(os.path.dirname(__file__), "service-account.json")
if os.path.exists(cred_path):
    cred = credentials.Certificate(cred_path)
    firebase_admin.initialize_app(cred)
else:
    print("❌ service-account.json not found in backend directory!")
    print("Please download it from Firebase Console -> Project Settings -> Service Accounts -> Generate New Private Key.")
    exit(1)

db = firestore.client()

# Default rivers definition matching DefaultRivers.kt
rivers_definition = [
    {"name": "Kali Nadi", "lat": 14.8329, "lng": 74.3168, "district": "Uttara Kannada", "score": 92,
     "summary": "Pristine forest waters flowing through Dandeli Reserve. High dissolved oxygen levels, suitable for aquatic fauna.",
     "kannadaSummary": "ದಾಂಡೇಲಿ ಅರಣ್ಯದ ಮೂಲಕ ಹರಿಯುವ ಶುದ್ಧ ನದಿ ನೀರು. ಹೆಚ್ಚಿನ ಕರಗಿದ ಆಮ್ಲಜನಕ ಮಟ್ಟವನ್ನು ಹೊಂದಿದೆ."},
    {"name": "Netravathi River", "lat": 12.8427, "lng": 74.8398, "district": "Dakshina Kannada", "score": 72,
     "summary": "Flows through Western Ghats into Dharmasthala. Minor agriculture runoff and organic load detected in downstream areas.",
     "kannadaSummary": "ಪಶ್ಚಿಮ ಘಟ್ಟಗಳ ಮೂಲಕ ಧರ್ಮಸ್ಥಳಕ್ಕೆ ಹರಿಯುತ್ತದೆ. ಕೆಳಭಾಗದ ಪ್ರದೇಶಗಳಲ್ಲಿ ಸಣ್ಣ ಕೃಷಿ ಕೊಚ್ಚಿಹೋಗುವಿಕೆ ಮತ್ತು ಸಾವಯವ ಲೋಡ್ ಪತ್ತೆಯಾಗಿದೆ."},
    {"name": "Sharavathi River", "lat": 14.2811, "lng": 74.4578, "district": "Shimoga", "score": 96,
     "summary": "Extremely pure stream powering the famous Jog Falls. Untouched forest canopy protection ensures exceptional quality.",
     "kannadaSummary": "ವಿಶ್ವ ಪ್ರಸಿದ್ಧ ಜೋಗ್ ಜಲಪಾತಕ್ಕೆ ಶಕ್ತಿ ನೀಡುವ ಅತ್ಯಂತ ಶುದ್ಧವಾದ ನದಿ ನೀರು."},
    {"name": "Varahi River", "lat": 13.6844, "lng": 74.7214, "district": "Udupi", "score": 48,
     "summary": "Source of rain-fed streams in the Agumbe valley. Higher turbidity levels due to local river-sand extraction and construction runoff.",
     "kannadaSummary": "ಆಗುಂಬೆ ಕಣಿವೆಯಲ್ಲಿ ಮಳೆಯಿಂದ ಕೂಡಿದ ಹೊಳೆಗಳ ಮೂಲ. ಸ್ಥಳೀಯ ನದಿ-ಮರಳು ಹೊರತೆಗೆಯುವಿಕೆಯಿಂದಾಗಿ ಹೆಚ್ಚಿನ ಮಣ್ಣಿನ ಮಟ್ಟ ಪತ್ತೆಯಾಗಿದೆ."},
    {"name": "Aghanashini River", "lat": 14.5204, "lng": 74.3725, "district": "Uttara Kannada", "score": 98,
     "summary": "One of the last completely wild and dam-free rivers in India. Exceptional ecosystem biodiversity and untouched chemistry.",
     "kannadaSummary": "ಭಾರತದ ಕೊನೆಯ ಸಂಪೂರ್ಣ ನೈಸರ್ಗಿಕ ನದಿಗಳಲ್ಲೊಂದು. ಅಪ್ರತಿಮ ಜೀವವೈವಿಧ್ಯತೆ ಹೊಂದಿದೆ."},
    {"name": "Tunga River", "lat": 13.9234, "lng": 75.5684, "district": "Chikkamagaluru", "score": 85,
     "summary": "Originates in the sacred hills of Gangamoola. Clear running water with rich mineral content supporting local agriculture.",
     "kannadaSummary": "ಗಂಗಾಮೂಲದ ಪವಿತ್ರ ಬೆಟ್ಟಗಳಲ್ಲಿ ಉದ್ಭವಿಸುತ್ತದೆ. ಸ್ಥಳೀಯ ಕೃಷಿಗೆ ಪೂರಕವಾದ ಸಮೃದ್ಧ ಖನಿಜಾಂಶಗಳನ್ನು ಹೊಂದಿರುವ ಶುದ್ಧ ನೀರು."},
    {"name": "Bhadra River", "lat": 13.7142, "lng": 75.6421, "district": "Chikkamagaluru", "score": 78,
     "summary": "Flowing from Kudremukh ranges. Generally clean stream with moderate sedimentation from forest estate areas.",
     "kannadaSummary": "ಕುದುರೆಮುಖ ಶ್ರೇಣಿಗಳಿಂದ ಹರಿಯುತ್ತದೆ. ಅರಣ್ಯ ಪ್ರದೇಶಗಳಿಂದ ಮಧ್ಯಮ ಪ್ರಮಾಣದ ಹೂಳು ಸಂಗ್ರಹಣೆಯೊಂದಿಗೆ ಸಾಮಾನ್ಯವಾಗಿ ಸ್ವಚ್ಛವಾಗಿದೆ."},
    {"name": "Cauvery (Kaveri) River", "lat": 12.4241, "lng": 75.7431, "district": "Kodagu", "score": 89,
     "summary": "Sacred life-giving river of Karnataka originating in Talakaveri. High purity in upper catchment with low turbidity.",
     "kannadaSummary": "ತಲಕಾವೇರಿಯಲ್ಲಿ ಉದ್ಭವಿಸುವ ಕರ್ನಾಟಕದ ಪವಿತ್ರ ಜೀವನದಿ. ಮೇಲ್ಭಾಗದ ಜಲಾನಯನ ಪ್ರದೇಶದಲ್ಲಿ ಕಡಿಮೆ ಮಣ್ಣಿನ ಸಾಂದ್ರತೆಯೊಂದಿಗೆ ಉತ್ತಮ ಶುದ್ಧತೆ ಹೊಂದಿದೆ."},
    {"name": "Hemavati River", "lat": 12.6121, "lng": 75.9874, "district": "Hassan", "score": 74,
     "summary": "Large tributary of Kaveri. Moderate agricultural nutrients present; water quality remains stable for domestic usage.",
     "kannadaSummary": "ಕಾವೇರಿಯ ಪ್ರಮುಖ ಉಪನದಿ. ಮಧ್ಯಮ ಪ್ರಮಾಣದ ಕೃಷಿ ಪೋಷಕಾಂಶಗಳಿದ್ದರೂ ಗೃಹಬಳಕೆಗೆ ನೀರಿನ ಗುಣಮಟ್ಟ ಸ್ಥಿರವಾಗಿದೆ."},
    {"name": "Kabini (Kapila) River", "lat": 12.1154, "lng": 76.4523, "district": "Mysore", "score": 82,
     "summary": "Vital drinking source flowing through wildlife sanctuaries. Rich in biological diversity with periodic seasonal turbidity.",
     "kannadaSummary": "ವನ್ಯಜೀವಿ ಧಾಮದ ಮೂಲಕ ಹರಿಯುವ ಪ್ರಮುಖ ಕುಡಿಯುವ ನೀರಿನ ಮೂಲ. ನಿಯತಕಾಲಿಕ ತುರ್ತು ಹೂಳುಗಳೊಂದಿಗೆ ಜೈವಿಕ ವೈವಿಧ್ಯತೆಯಿಂದ ಸಮೃದ್ಧವಾಗಿದೆ."},
    {"name": "Lakshmana Tirtha River", "lat": 12.1894, "lng": 76.1245, "district": "Kodagu", "score": 81,
     "summary": "Rushes through pristine Kodagu forests down to the plains. Clean waters with low organic contamination.",
     "kannadaSummary": "ಕೊಡಗಿನ ದಟ್ಟ ಅರಣ್ಯಗಳ ಮೂಲಕ ಹರಿಯುವ ಶುದ್ಧ ನೀರು, ಅತಿ ಕಡಿಮೆ ಜೈವಿಕ ಮಾಲಿನ್ಯವನ್ನು ಹೊಂದಿದೆ."},
    {"name": "Shimsha River", "lat": 12.2845, "lng": 77.0398, "district": "Mandya", "score": 64,
     "summary": "High nutrient levels observed due to surrounding agricultural plains. Water quality is moderate but requires filtration.",
     "kannadaSummary": "ಸುತ್ತಮುತ್ತಲಿನ ಕೃಷಿ ಬಯಲು ಪ್ರದೇಶಗಳಿಂದಾಗಿ ಹೆಚ್ಚಿನ ಪೋಷಕಾಂಶ ಮಟ್ಟ ಕಂಡುಬಂದಿದೆ. ನೀರಿನ ಗುಣಮಟ್ಟ ಮಧ್ಯಮವಾಗಿದ್ದು, ಶುದ್ಧೀಕರಣದ ಅಗತ್ಯವಿದೆ."},
    {"name": "Arkavathi River", "lat": 12.4156, "lng": 77.3821, "district": "Ramanagara", "score": 52,
     "summary": "High organic loads and urban discharge detected in downstream sections. Active rejuvenation and monitoring are recommended.",
     "kannadaSummary": "ನದಿಯ ಕೆಳಭಾಗದಲ್ಲಿ ಹೆಚ್ಚಿನ ಜೈವಿಕ ಮತ್ತು ನಗರ ತ್ಯಾಜ್ಯ ಪತ್ತೆಯಾಗಿದೆ. ಸಕ್ರಿಯ ಪುನರುಜ್ಜೀವನ ಮತ್ತು ಮೇಲ್ವಿಚಾರಣೆ ಶಿಫಾರಸು ಮಾಡಲಾಗಿದೆ."},
    {"name": "Krishna River", "lat": 15.9421, "lng": 74.6542, "district": "Belagavi", "score": 75,
     "summary": "Major peninsular river. Shows stable oxygen levels with localized sediment loads from cotton belt agriculture.",
     "kannadaSummary": "ಪ್ರಮುಖ ಪೆನಿನ್ಸುಲರ್ ನದಿ. ಹತ್ತಿ ಬೆಳೆಯುವ ಪ್ರದೇಶದಿಂದ ಸ್ಥಳೀಯ ಹೂಳಿನ ಹೊರತಾಗಿಯೂ ಸ್ಥಿರವಾದ ಆಮ್ಲಜನಕದ ಮಟ್ಟವನ್ನು ತೋರಿಸುತ್ತದೆ."},
    {"name": "Malaprabha River", "lat": 15.8234, "lng": 75.1245, "district": "Belagavi", "score": 70,
     "summary": "Feeds critical irrigation canals. Seasonal flow fluctuations; moderate mineral levels suitable for crops.",
     "kannadaSummary": "ನಿರ್ಣಾಯಕ ನೀರಾವರಿ ಕಾಲುವೆಗಳಿಗೆ ನೀರು ಒದಗಿಸುತ್ತದೆ. ಕೃಷಿಗೆ ಯೋಗ್ಯವಾದ ಮಧ್ಯಮ ಖನಿಜ ಮಟ್ಟವನ್ನು ಹೊಂದಿದೆ."},
    {"name": "Ghataprabha River", "lat": 16.1824, "lng": 74.7891, "district": "Belagavi", "score": 72,
     "summary": "Rushes over Gokak Falls. Generally healthy flow with elevated iron content typical of local red soil.",
     "kannadaSummary": "ಗೋಕಾಕ್ ಜಲಪಾತದ ಮೂಲಕ ಧುಮುಕುತ್ತದೆ. ಕೆಂಪು ಮಣ್ಣಿನ ಲಕ್ಷಣವಾದ ಕಬ್ಬಿಣದ ಅಂಶವನ್ನು ಹೊಂದಿದ್ದು, ಸಾಮಾನ್ಯವಾಗಿ ಆರೋಗ್ಯಕರ ಹರಿವು ಹೊಂದಿದೆ."},
    {"name": "Bhima River", "lat": 17.1245, "lng": 76.2341, "district": "Kalaburagi", "score": 58,
     "summary": "Slow-moving river through dry agricultural plains. High mineral hardness and seasonal low flow levels.",
     "kannadaSummary": "ಒಣ ಕೃಷಿ ಬಯಲು ಪ್ರದೇಶದ ಮೂಲಕ ನಿಧಾನವಾಗಿ ಹರಿಯುವ ನದಿ. ಹೆಚ್ಚಿನ ಖನಿಜ ಗಡಸುತನ ಮತ್ತು ಕಾಲೋಚಿತ ಕಡಿಮೆ ಹರಿವು ಹೊಂದಿದೆ."},
    {"name": "Tungabhadra River", "lat": 15.1145, "lng": 76.1845, "district": "Bellary", "score": 68,
     "summary": "Formed by the union of Tunga and Bhadra. Moderate dissolved solids detected in urban industrial corridors.",
     "kannadaSummary": "ತುಂಗಾ ಮತ್ತು ಭದ್ರಾ ನದಿಗಳ ಸಂಗಮದಿಂದ ರೂಪುಗೊಂಡಿದೆ. ನಗರ ಕೈಗಾರಿಕಾ ವಲಯಗಳಲ್ಲಿ ಮಧ್ಯಮ ಕರಗಿದ ಘನವಸ್ತುಗಳು ಪತ್ತೆಯಾಗಿವೆ."},
    {"name": "Shambhavi River", "lat": 13.0841, "lng": 74.8124, "district": "Dakshina Kannada", "score": 90,
     "summary": "Coastal river flowing through pristine evergreen foothills. High dissolved oxygen with no industrial footprints.",
     "kannadaSummary": "ದಟ್ಟವಾದ ಹಸಿರು ಪಾದಬೆಟ್ಟಗಳ ಮೂಲಕ ಹರಿಯುವ ಕರಾವಳಿ ನದಿ. ಯಾವುದೇ ಕೈಗಾರಿಕಾ ಮಾಲಿನ್ಯವಿಲ್ಲದೆ ಹೆಚ್ಚಿನ ಕರಗಿದ ಆಮ್ಲಜನಕವನ್ನು ಹೊಂದಿದೆ."},
    {"name": "Gurupura River", "lat": 12.9234, "lng": 74.8542, "district": "Dakshina Kannada", "score": 66,
     "summary": "Flows near port and industrial outskirts. Moderate organic load and thermal discharges detected in tidal zones.",
     "kannadaSummary": "ಬಂದರು ಮತ್ತು ಕೈಗಾರಿಕಾ ಹೊರವಲಯದಲ್ಲಿ ಹರಿಯುತ್ತದೆ. ಉಬ್ಬರವಿಳಿತದ ವಲಯಗಳಲ್ಲಿ ಮಧ್ಯಮ ಜೈವಿಕ ಮಾಲಿನ್ಯ ಪತ್ತೆಯಾಗಿದೆ."},
    {"name": "Gangavali (Bedthi) River", "lat": 14.6124, "lng": 74.3412, "district": "Uttara Kannada", "score": 94,
     "summary": "Forested catchment ensures high clarity and low temperature. Untouched aquatic habitat of exceptional quality.",
     "kannadaSummary": "ಅರಣ್ಯದ ಜಲಾನಯನ ಪ್ರದೇಶವು ಹೆಚ್ಚಿನ ಸ್ಪಷ್ಟತೆ ಮತ್ತು ಕಡಿಮೆ ತಾಪಮಾನವನ್ನು ಖಚಿತಪಡಿಸುತ್ತದೆ. ಅತ್ಯುತ್ತಮ ಗುಣಮಟ್ಟದ ಅಸ್ಪೃಶ್ಯ ಜಲಚರ ಆವಾಸಸ್ಥಾನ."},
    {"name": "Souparnika River", "lat": 13.6421, "lng": 74.6984, "district": "Udupi", "score": 88,
     "summary": "Flows near holy temple zones. Clean forest source with mild organic load near pilgrim bathing areas.",
     "kannadaSummary": "ಪವಿತ್ರ ಕ್ಷೇತ್ರಗಳ ಸಮೀಪ ಹರಿಯುತ್ತದೆ. ಯಾತ್ರಾರ್ಥಿ ಸ್ನಾನದ ಘಾಟ್‌ಗಳ ಬಳಿ ಸಣ್ಣ ಜೈವಿಕ ಹೊರೆಯನ್ನು ಹೊರತುಪಡಿಸಿ ಅತ್ಯಂತ ಸ್ವಚ್ಛವಾಗಿದೆ."},
    {"name": "Chakra River", "lat": 13.6542, "lng": 74.7121, "district": "Udupi", "score": 86,
     "summary": "Rushing mountain stream of Kodachadri. Exceptional clarity with gravelly riverbed promoting pristine trout habitat.",
     "kannadaSummary": "ಕೊಡಚಾದ್ರಿಯ ವೇಗದ ಪರ್ವತ ಹಳ್ಳ. ಅತ್ಯುತ್ತಮ ಸ್ಪಷ್ಟತೆ ಹೊಂದಿದ್ದು, ಕಲ್ಲುಗಳಿಂದ ಕೂಡಿದ ನದಿಪಾತ್ರವು ಜಲಚರಗಳಿಗೆ ಸೂಕ್ತವಾಗಿದೆ."},
    {"name": "Kubja River", "lat": 13.6821, "lng": 74.6745, "district": "Udupi", "score": 87,
     "summary": "Coastal tributary flowing through dense forest patches. Clean water with natural organic humus from leaf litter.",
     "kannadaSummary": "ದಟ್ಟವಾದ ಅರಣ್ಯದ ಮೂಲಕ ಹರಿಯುವ ಕರಾವಳಿ ಉಪನದಿ. ಎಲೆಗಳ ಕಸದಿಂದ ನೈಸರ್ಗಿಕ ಜೈವಿಕ ಹ್ಯೂಮಸ್ ಹೊಂದಿರುವ ಶುದ್ಧ ನೀರು."},
    {"name": "Seetha River", "lat": 13.4321, "lng": 74.7845, "district": "Udupi", "score": 93,
     "summary": "Famous for whitewater rafting. Well-oxygenated turbulent flow with superb water chemistry.",
     "kannadaSummary": "ವೈಟ್‌ವಾಟರ್ ರಾಫ್ಟಿಂಗ್‌ಗೆ ಪ್ರಸಿದ್ಧವಾಗಿದೆ. ಅತ್ಯುತ್ತಮ ನೀರಿನ ರಾಸಾಯನಿಕ ಸಮತೋಲನದೊಂದಿಗೆ ಉತ್ತಮ ಆಮ್ಲಜನಕಯುಕ್ತ ಹರಿವು ಹೊಂದಿದೆ."},
    {"name": "Swarna River", "lat": 13.3542, "lng": 74.7541, "district": "Udupi", "score": 80,
     "summary": "Main drinking water source for Udupi municipality. Stable quality with minor sediment loads from agricultural zones.",
     "kannadaSummary": "ಉಡುಪಿ ನಗರಸಭೆಯ ಪ್ರಮುಖ ಕುಡಿಯುವ ನೀರಿನ ಮೂಲ. ಕೃಷಿ ವಲಯಗಳಿಂದ ಸಣ್ಣ ಹೂಳಿನ ಹೊರೆಯಿದ್ದರೂ ಸ್ಥಿರವಾದ ಗುಣಮಟ್ಟ ಹೊಂದಿದೆ."},
    {"name": "Payaswini River", "lat": 12.5124, "lng": 75.0124, "district": "Dakshina Kannada", "score": 84,
     "summary": "Flowing through rubber plantations and evergreen forests. Good water health with light seasonal agricultural runoff.",
     "kannadaSummary": "ರಬ್ಬರ್ ತೋಟಗಳು ಮತ್ತು ನಿತ್ಯಹರಿದ್ವರ್ಣ ಕಾಡುಗಳ ಮೂಲಕ ಹರಿಯುತ್ತದೆ. ಹಗುರವಾದ ಕಾಲೋಚಿತ ಕೃಷಿ ಕೊಚ್ಚಿಹೋಗುವಿಕೆಯೊಂದಿಗೆ ಉತ್ತಮ ನೀರಿನ ಆರೋಗ್ಯ ಹೊಂದಿದೆ."},
    {"name": "Kumaradhara River", "lat": 12.7231, "lng": 75.2145, "district": "Dakshina Kannada", "score": 91,
     "summary": "Joins Netravathi after washing the pristine Western Ghats hills. Exceptionally clean with high water flow velocity.",
     "kannadaSummary": "ಪಶ್ಚಿಮ ಘಟ್ಟಗಳ ಬೆಟ್ಟಗಳನ್ನು ತೊಳೆದು ನೇತ್ರಾವತಿಯನ್ನು ಸೇರುತ್ತದೆ. ಹೆಚ್ಚಿನ ನೀರಿನ ಹರಿವಿನ ವೇಗದೊಂದಿಗೆ ಅತ್ಯಂತ ಸ್ವಚ್ಛವಾಗಿದೆ."}
]

# Set of keywords to identify west-flowing coastal rivers in Karnataka
west_flowing_keywords = [
    "kali", "netravathi", "sharavathi", "varahi", "aghanashini", "shambhavi",
    "gurupura", "gangavali", "bedthi", "souparnika", "chakra", "kubja", "seetha",
    "swarna", "payaswini", "kumaradhara"
]

def generate_polyline(name, lat, lng):
    """
    Generates a realistic winding 4-point polyline.
    West-flowing rivers flow towards the sea (decreasing longitude).
    East-flowing rivers flow inland (increasing longitude).
    """
    is_west = any(kw in name.lower() for kw in west_flowing_keywords)
    polyline = [{"lat": lat, "lng": lng}]
    
    for i in range(1, 4):
        # Add slight serpentine curve winding
        lat_wind = math.sin(i) * 0.012
        if is_west:
            lng_offset = -0.035 * i
        else:
            lng_offset = 0.035 * i
            
        polyline.append({
            "lat": round(lat + lat_wind, 5),
            "lng": round(lng + lng_offset, 5)
        })
    return polyline

def get_status(score):
    if score >= 80:
        return "CLEAN"
    elif score >= 60:
        return "WARNING"
    else:
        return "POLLUTED"

print(f"Seeding {len(rivers_definition)} Western Ghats rivers into Firestore 'streams' collection...")
batch = db.batch()

for river in rivers_definition:
    stream_id = river["name"].lower().replace(" ", "-")
    
    # Generate high-fidelity polyline
    polyline = generate_polyline(river["name"], river["lat"], river["lng"])
    
    data = {
        "name": river["name"],
        "district": river["district"],
        "polyline": polyline,
        "latitude": river["lat"],
        "longitude": river["lng"],
        "healthScore": river["score"],
        "scoreStatus": get_status(river["score"]),
        "confidence": 0.95,
        "alertTriggered": False,
        "alertReason": None,
        "summary": river["summary"],
        "kannadaSummary": river["kannadaSummary"],
        "lastScoredMs": 1715421600000,
        "reportCount": 0
    }
    
    ref = db.collection("streams").document(stream_id)
    batch.set(ref, data)
    print(f"Added to batch: {river['name']} ({stream_id})")

batch.commit()
print("🎉 Successfully seeded all 28 Western Ghats rivers into Firestore!")
