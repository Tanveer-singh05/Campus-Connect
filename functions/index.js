const nodemailer = require("nodemailer");

const transporter = nodemailer.createTransport({
  service: "gmail",
  auth: {
    user: "your-email@gmail.com",
    pass: "gqezqubhoutmgvds",
  },
});
const functions = require("firebase-functions");
const admin = require("firebase-admin");

admin.initializeApp();
exports.generateCCID = functions.https.onCall(async (data, context) => {
  const uid = context.auth.uid;
  const email = context.auth.token.email;

  const ccid = "CCID" + Math.floor(1000 + Math.random() * 9000);

  await admin.firestore().collection("faculty").doc(uid).update({
    ccid: ccid,
    ccidGenerated: true,
  });

  await admin.firestore().collection("campus_ids").doc(ccid).set({
    email: email,
  });

  await transporter.sendMail({
    from: "Campus Connect <your-email@gmail.com>",
    to: email,
    subject: "Your Campus Connect ID",
    text: `Your CCID is: ${ccid}`,
  });

  return {ccid: ccid};
});
exports.deleteOldEvents = functions.pubsub
    .schedule("every 24 hours")
    .onRun(async (context) => {
      const db = admin.firestore();
      const now = new Date();

      const snapshot = await db.collection("events").get();

      snapshot.forEach(async (doc) => {
        const event = doc.data();

        if (event.date) {
          const eventDate = event.date.toDate();

          // +30 days
          const expiryDate = new Date(eventDate);
          expiryDate.setDate(expiryDate.getDate() + 30);

          if (expiryDate < now) {
            await db.collection("events").doc(doc.id).delete();
            console.log("Deleted event:", doc.id);
          }
        }
      });

      return null;
    });
exports.sendNotification = functions.https.onRequest(async (req, res) => {
const token = req.body.token;
const title = req.body.title;
const body = req.body.body;

  const message = {
    notification: { title, body },
    token: token,
  };

  try {
    await admin.messaging().send(message);
    res.status(200).send("Notification sent");
  } catch (error) {
    res.status(500).send(error);
  }
});
