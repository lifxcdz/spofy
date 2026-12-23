// Jalankan di komputer sendiri: npm install firebase-admin
// GOOGLE_APPLICATION_CREDENTIALS=serviceAccount.json node set-admin.js email@anda.com
const { initializeApp, applicationDefault } = require('firebase-admin/app');
const { getAuth } = require('firebase-admin/auth');

const email = process.argv[2];
if (!email) {
  console.error('Pemakaian: node set-admin.js email@anda.com');
  process.exit(1);
}
initializeApp({ credential: applicationDefault() });
getAuth().getUserByEmail(email)
  .then((user) => getAuth().setCustomUserClaims(user.uid, { admin: true }))
  .then(() => console.log('Admin aktif untuk ' + email))
  .catch((error) => { console.error(error.message); process.exit(1); });
