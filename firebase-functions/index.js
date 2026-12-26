const { onDocumentCreated } = require('firebase-functions/v2/firestore');
const admin = require('firebase-admin');

admin.initializeApp();

/**
 * Triggers whenever a notification document is created in Firestore `notifications/{id}`
 * (from Admin Web or Android App) and sends a real FCM push notification to the user's device.
 */
exports.sendComplaintNotification = onDocumentCreated(
  'notifications/{notificationId}',
  async (event) => {
    const data = event.data?.data();
    if (!data || !data.userId) return;

    const userSnap = await admin.firestore().collection('users').doc(data.userId).get();
    const fcmToken = userSnap.data()?.fcmToken;
    if (!fcmToken) return;

    const statusLabel =
      data.status === 'RESOLVED'
        ? 'Resolved'
        : data.status === 'IN_PROGRESS'
          ? 'In Progress'
          : data.status === 'PENDING'
            ? 'Pending'
            : null;
    const baseTitle = data.title || 'CampusCare Update';
    const notifTitle = statusLabel ? `${baseTitle} (${statusLabel})` : baseTitle;

    await admin.messaging().send({
      token: fcmToken,
      notification: {
        title: notifTitle,
        body: data.message || 'Your complaint has a new update.',
      },
      data: {
        complaintId: String(data.complaintId || ''),
        notificationId: String(event.params.notificationId || ''),
      },
      android: {
        priority: 'high',
        notification: {
          channelId: 'campuscare_updates',
        },
      },
    });
  },
);
