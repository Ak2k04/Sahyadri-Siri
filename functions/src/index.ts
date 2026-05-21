import { onDocumentWritten } from "firebase-functions/v2/firestore";
import { setGlobalOptions } from "firebase-functions/v2";
import * as admin from "firebase-admin";

admin.initializeApp();

const db = admin.firestore();
const messaging = admin.messaging();

// Deploy to asia-south1 to match Cloud Run
setGlobalOptions({ region: "asia-south1" });

/**
 * Sahyadri Siri — Water Alert Cloud Function
 *
 * Triggers on any write to /streams/{streamId}.
 * Sends FCM push notifications when:
 *   1. healthScore drops > 20 points within 6 hours, OR
 *   2. healthScore falls below 30 (critical pollution).
 *
 * Targets users whose:
 *   - subscribedStreams array contains this streamId, OR
 *   - homeCoords falls within the downstream bounding box.
 */
export const onStreamHealthChange = onDocumentWritten(
  "streams/{streamId}",
  async (event) => {
    const streamId = event.params.streamId;
    const beforeData = event.data?.before?.data();
    const afterData = event.data?.after?.data();

    if (!afterData) {
      console.log(`Stream ${streamId} was deleted, skipping.`);
      return;
    }

    const newScore: number = afterData.healthScore ?? 100;
    const oldScore: number = beforeData?.healthScore ?? 100;
    const scoreDrop = oldScore - newScore;

    const newTimestamp: number = afterData.lastScoredMs ?? Date.now();
    const oldTimestamp: number = beforeData?.lastScoredMs ?? 0;
    const timeDiffHours = (newTimestamp - oldTimestamp) / (1000 * 60 * 60);

    // Determine if alert should fire
    const rapidDrop = scoreDrop > 20 && timeDiffHours < 6 && timeDiffHours > 0;
    const criticalLevel = newScore < 30;

    if (!rapidDrop && !criticalLevel) {
      console.log(
        `Stream ${streamId}: score ${oldScore}→${newScore}, no alert needed.`
      );
      return;
    }

    const alertReason: string =
      afterData.alertReason ??
      (criticalLevel
        ? `Critical pollution detected: score ${newScore}/100`
        : `Rapid deterioration: ${scoreDrop} point drop in ${timeDiffHours.toFixed(1)} hours`);

    const streamName: string = afterData.name ?? streamId;

    console.log(
      `🚨 ALERT for ${streamName}: score ${oldScore}→${newScore}. Reason: ${alertReason}`
    );

    // Build downstream bounding box from the stream's polyline
    const polyline: Array<{ lat: number; lng: number }> =
      afterData.polyline ?? [];
    let minLat = 90,
      maxLat = -90,
      minLng = 180,
      maxLng = -180;

    for (const pt of polyline) {
      if (pt.lat < minLat) minLat = pt.lat;
      if (pt.lat > maxLat) maxLat = pt.lat;
      if (pt.lng < minLng) minLng = pt.lng;
      if (pt.lng > maxLng) maxLng = pt.lng;
    }

    // Expand bounding box by ~5km in each direction for downstream coverage
    const DOWNSTREAM_BUFFER_DEG = 0.05;
    minLat -= DOWNSTREAM_BUFFER_DEG;
    maxLat += DOWNSTREAM_BUFFER_DEG;
    minLng -= DOWNSTREAM_BUFFER_DEG;
    maxLng += DOWNSTREAM_BUFFER_DEG;

    // Collect FCM tokens from matching users
    const tokens = new Set<string>();

    // Query 1: Users subscribed to this stream
    try {
      const subscribedSnap = await db
        .collection("users")
        .where("subscribedStreams", "array-contains", streamId)
        .get();

      for (const doc of subscribedSnap.docs) {
        const userTokens: string[] = doc.data().fcmTokens ?? [];
        userTokens.forEach((t) => tokens.add(t));
      }
      console.log(
        `Found ${subscribedSnap.size} subscribed users.`
      );
    } catch (err) {
      console.error("Error querying subscribed users:", err);
    }

    // Query 2: Users in downstream bounding box
    if (polyline.length > 0) {
      try {
        const nearbySnap = await db
          .collection("users")
          .where("homeCoords.lat", ">=", minLat)
          .where("homeCoords.lat", "<=", maxLat)
          .get();

        for (const doc of nearbySnap.docs) {
          const coords = doc.data().homeCoords;
          if (
            coords &&
            coords.lng >= minLng &&
            coords.lng <= maxLng
          ) {
            const userTokens: string[] = doc.data().fcmTokens ?? [];
            userTokens.forEach((t) => tokens.add(t));
          }
        }
        console.log(
          `Found ${nearbySnap.size} nearby users after bounding box check.`
        );
      } catch (err) {
        console.error("Error querying nearby users:", err);
      }
    }

    if (tokens.size === 0) {
      console.log("No FCM tokens found, skipping notification.");
      return;
    }

    const tokenArray = Array.from(tokens);
    console.log(`Sending FCM to ${tokenArray.length} device(s).`);

    // FCM multicast notification
    const message: admin.messaging.MulticastMessage = {
      tokens: tokenArray,
      notification: {
        title: "Water Alert 🚨",
        body: `${streamName}: ${alertReason}`,
      },
      data: {
        streamId: streamId,
        newScore: String(newScore),
        oldScore: String(oldScore),
        alertReason: alertReason,
        type: "WATER_ALERT",
      },
      android: {
        priority: "high",
        notification: {
          channelId: "water_alerts",
          color: "#D32F2F",
          icon: "ic_notification",
        },
      },
    };

    try {
      const response = await messaging.sendEachForMulticast(message);
      console.log(
        `FCM result: ${response.successCount} success, ${response.failureCount} failures.`
      );

      // Clean up invalid tokens
      if (response.failureCount > 0) {
        const tokensToRemove: string[] = [];
        response.responses.forEach((resp, idx) => {
          if (!resp.success) {
            const errorCode = resp.error?.code;
            if (
              errorCode === "messaging/invalid-registration-token" ||
              errorCode === "messaging/registration-token-not-registered"
            ) {
              tokensToRemove.push(tokenArray[idx]);
            }
          }
        });

        // Remove stale tokens from user documents
        if (tokensToRemove.length > 0) {
          console.log(`Removing ${tokensToRemove.length} stale token(s).`);
          const batch = db.batch();
          const allUsers = await db.collection("users").get();
          for (const userDoc of allUsers.docs) {
            const userTokens: string[] = userDoc.data().fcmTokens ?? [];
            const cleaned = userTokens.filter(
              (t) => !tokensToRemove.includes(t)
            );
            if (cleaned.length !== userTokens.length) {
              batch.update(userDoc.ref, { fcmTokens: cleaned });
            }
          }
          await batch.commit();
        }
      }
    } catch (err) {
      console.error("FCM send error:", err);
    }
  }
);
