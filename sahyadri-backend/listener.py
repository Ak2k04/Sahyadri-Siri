import os
import math
import time
import firebase_admin
from firebase_admin import credentials, firestore, messaging
from dotenv import load_dotenv

# Load environment variables
load_dotenv()

# Initialize Firebase Admin SDK
# To run this, download your service account key from:
# Firebase Console -> Project Settings -> Service Accounts -> Generate New Private Key
# Save it as "service-account.json" in this directory.
cred_path = os.path.join(os.path.dirname(__file__), "service-account.json")
if os.path.exists(cred_path):
    cred = credentials.Certificate(cred_path)
    firebase_admin.initialize_app(cred)
else:
    print("⚠️  Warning: service-account.json not found! Falling back to default application credentials.")
    try:
        firebase_admin.initialize_app()
    except Exception as e:
        print(f"❌ Could not initialize Firebase Admin SDK: {e}")
        print("Please place 'service-account.json' in the sahyadri-backend directory.")

db = firestore.client()

# In-memory dictionary to keep track of previous stream scores and last-updated timestamps
# so we can calculate the deterioration rate without relying on Firebase metadata alone
stream_cache = {}

def process_stream_change(stream_id, new_data):
    """
    Evaluates a stream's health score change and sends push alerts if critical or dropping rapidly.
    """
    stream_name = new_data.get("name", stream_id)
    new_score = new_data.get("healthScore", 100)
    
    # Retrieve previous score from cache to calculate score drop
    cache_entry = stream_cache.get(stream_id, {})
    old_score = cache_entry.get("score", 100)
    old_timestamp = cache_entry.get("timestamp", 0)
    
    # Update cache
    current_time = time.time()
    stream_cache[stream_id] = {
        "score": new_score,
        "timestamp": current_time
    }
    
    # Skip processing if this is the initial cache population
    if old_timestamp == 0:
        print(f"ℹ️  Caching initial state for {stream_name}: Score = {new_score}/100")
        return

    score_drop = old_score - new_score
    time_diff_hours = (current_time - old_timestamp) / 3600.0

    # Determine alert thresholds:
    # 1. healthScore drops > 20 points in under 6 hours
    # 2. healthScore goes below 30 (critical pollution)
    rapid_drop = (score_drop > 20) and (0 < time_diff_hours < 6.0)
    critical_level = new_score < 30

    if not rapid_drop and not critical_level:
        print(f"🟢 Stream {stream_name}: score {old_score} → {new_score} (no alert triggers met)")
        return

    # Determine alert reason
    alert_reason = new_data.get("alertReason")
    if not alert_reason:
        if critical_level:
            alert_reason = f"Critical pollution detected: score {new_score}/100"
        else:
            alert_reason = f"Rapid deterioration: {score_drop:.0f} point drop in {time_diff_hours:.1f} hours"

    print(f"🚨 ALERT TRIGGERED for {stream_name}: {alert_reason}")

    # Build downstream bounding box from stream's polyline
    polyline = new_data.get("polyline", [])
    min_lat, max_lat = 90.0, -90.0
    min_lng, max_lng = 180.0, -180.0

    for pt in polyline:
        lat = pt.get("lat")
        lng = pt.get("lng")
        if lat is not None and lng is not None:
            if lat < min_lat: min_lat = lat
            if lat > max_lat: max_lat = lat
            if lng < min_lng: min_lng = lng
            if lng > max_lng: max_lng = lng

    # Expand bounding box by ~5km downstream buffer (~0.05 degrees)
    DOWNSTREAM_BUFFER_DEG = 0.05
    min_lat -= DOWNSTREAM_BUFFER_DEG
    max_lat += DOWNSTREAM_BUFFER_DEG
    min_lng -= DOWNSTREAM_BUFFER_DEG
    max_lng += DOWNSTREAM_BUFFER_DEG

    tokens = set()

    # Query 1: Users subscribed to this specific streamId
    try:
        users_ref = db.collection("users")
        subscribed_users = users_ref.where("subscribedStreams", "array_contains", stream_id).get()
        for doc in subscribed_users:
            user_data = doc.to_dict()
            fcm_tokens = user_data.get("fcmTokens", [])
            for token in fcm_tokens:
                tokens.add(token)
        print(f"🔍 Found {len(subscribed_users)} subscribed user docs.")
    except Exception as e:
        print(f"❌ Error querying subscribed users: {e}")

    # Query 2: Users whose home coordinates fall inside the downstream bounding box
    if len(polyline) > 0:
        try:
            users_ref = db.collection("users")
            # Query by latitude bounds first (Firestore allows inequality on one field)
            nearby_users = users_ref.where("homeCoords.lat", ">=", min_lat).where("homeCoords.lat", "<=", max_lat).get()
            for doc in nearby_users:
                user_data = doc.to_dict()
                home_coords = user_data.get("homeCoords", {})
                lat = home_coords.get("lat")
                lng = home_coords.get("lng")
                if lat is not None and lng is not None:
                    # Filter by longitude bounds in-memory to satisfy Firestore constraints
                    if min_lng <= lng <= max_lng:
                        fcm_tokens = user_data.get("fcmTokens", [])
                        for token in fcm_tokens:
                            tokens.add(token)
            print(f"🔍 Found {len(nearby_users)} nearby user docs within latitude ranges.")
        except Exception as e:
            print(f"❌ Error querying nearby users: {e}")

    if not tokens:
        print("ℹ️  No active FCM devices found for target notification area. Skipping send.")
        return

    token_list = list(tokens)
    print(f"✉️  Sending push notification to {len(token_list)} device(s)...")

    # Build the multicast message
    message = messaging.MulticastMessage(
        tokens=token_list,
        notification=messaging.Notification(
            title="Water Alert 🚨",
            body=f"{stream_name}: {alert_reason}",
        ),
        data={
            "streamId": str(stream_id),
            "newScore": str(new_score),
            "oldScore": str(old_score),
            "alertReason": str(alert_reason),
            "type": "WATER_ALERT",
        },
        android=messaging.AndroidConfig(
            priority="high",
            notification=messaging.AndroidNotification(
                channel_id="water_alerts",
                color="#D32F2F",
                icon="ic_notification",
            ),
        ),
    )

    try:
        response = messaging.send_each_for_multicast(message)
        print(f"✅ FCM Multicast sent. Successes: {response.success_count}, Failures: {response.failure_count}")
        
        # Stale tokens cleanup logic
        if response.failure_count > 0:
            tokens_to_remove = []
            for idx, resp in enumerate(response.responses):
                if not resp.success:
                    err_code = resp.exception.code if resp.exception else "unknown"
                    if err_code in ["invalid-registration-token", "registration-token-not-registered"]:
                        tokens_to_remove.append(token_list[idx])

            if tokens_to_remove:
                print(f"Cleaning up {len(tokens_to_remove)} stale token(s)...")
                all_users = db.collection("users").get()
                batch = db.batch()
                for user_doc in all_users:
                    user_data = user_doc.to_dict()
                    user_tokens = user_data.get("fcmTokens", [])
                    cleaned_tokens = [t for t in user_tokens if t not in tokens_to_remove]
                    if len(cleaned_tokens) != len(user_tokens):
                        batch.update(user_doc.reference, {"fcmTokens": cleaned_tokens})
                batch.commit()
                print("Stale tokens removed from user profiles.")
    except Exception as e:
        print(f"❌ Error sending multicast FCM messages: {e}")


def watch_streams():
    """
    Subscribes to real-time snapshot events from the 'streams' Firestore collection.
    """
    print("🚀 Real-time Firestore Listener started! Watching 'streams' collection...")
    
    def on_snapshot(col_snapshot, changes, read_time):
        for change in changes:
            stream_id = change.document.id
            doc_data = change.document.to_dict()
            
            if change.type.name == "ADDED":
                # Warm up the cache with initial score without triggering alerts
                stream_cache[stream_id] = {
                    "score": doc_data.get("healthScore", 100),
                    "timestamp": time.time()
                }
            elif change.type.name == "MODIFIED":
                process_stream_change(stream_id, doc_data)
            elif change.type.name == "REMOVED":
                stream_cache.pop(stream_id, None)

    # Begin the real-time listener subscription
    db.collection("streams").on_snapshot(on_snapshot)

    # Keep the daemon script alive indefinitely
    while True:
        time.sleep(1)

if __name__ == "__main__":
    try:
        watch_streams()
    except KeyboardInterrupt:
        print("\nStopping Firestore background listener.")
