const { onSchedule } = require("firebase-functions/v2/scheduler");
const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const admin = require("firebase-admin");

admin.initializeApp();
const db = admin.firestore();
const messaging = admin.messaging();

/**
 * Triggers immediately when an admin publishes a genuinely new movie or series
 * into Firestore `/catalog/{mediaId}` and pushes to subscribed FCM topics.
 */
exports.notifyOnNewRelease = onDocumentCreated("catalog/{mediaId}", async (event) => {
  const data = event.data?.data();
  if (!data || !data.title) return;

  const isTv = data.mediaType === "tv";
  const topic = isTv ? "negm_series" : "negm_movies";
  const slug = data.slug || event.params.mediaId;

  const message = {
    topic,
    notification: {
      title: isTv ? `مسلسل جديد: ${data.title}` : `فيلم جديد: ${data.title}`,
      body: data.overview?.slice(0, 140) || "متاح الآن للمشاهدة على NEGM MOVIES VIP.",
    },
    data: {
      type: isTv ? "series" : "movie",
      media_id: String(data.id || ""),
      media_type: isTv ? "tv" : "movie",
      slug: String(slug),
      image_url: String(data.posterUrl || ""),
    },
  };

  await messaging.send(message);
  await db.collection("notifications").add({
    title: message.notification.title,
    body: message.notification.body,
    type: message.data.type,
    mediaId: Number(data.id || 0),
    mediaType: message.data.media_type,
    slug: message.data.slug,
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });
});

/**
 * Hourly recommendation scheduler: sends ONLY if there is genuinely un-sent
 * curated/new content in `/catalog` marked `recommendedReady: true`, and only
 * to users who opted into `negm_hourly_recs`. Never fabricates fake releases.
 */
exports.hourlyRecommendationScheduler = onSchedule("every 60 minutes", async () => {
  const snap = await db
    .collection("catalog")
    .where("recommendedReady", "==", true)
    .where("recommendationSent", "==", false)
    .orderBy("createdAt", "desc")
    .limit(1)
    .get();

  if (snap.empty) {
    return;
  }

  const doc = snap.docs[0];
  const item = doc.data();
  const isTv = item.mediaType === "tv";

  await messaging.send({
    topic: "negm_hourly_recs",
    notification: {
      title: `ترشيح NEGM لك: ${item.title}`,
      body: item.overview?.slice(0, 140) || "عمل مميز يستحق المشاهدة الآن.",
    },
    data: {
      type: "recommendation",
      media_id: String(item.id || ""),
      media_type: isTv ? "tv" : "movie",
      slug: String(item.slug || doc.id),
    },
  });

  await doc.ref.update({
    recommendationSent: true,
    recommendedAt: admin.firestore.FieldValue.serverTimestamp(),
  });
});
