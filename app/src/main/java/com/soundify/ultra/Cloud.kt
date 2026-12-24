package com.soundify.ultra

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

/** Semua akses Firebase ada di sini. Tanpa google-services.json, aplikasi tetap jalan dalam mode lokal. */
class Cloud(private val context: Context) {
    val available: Boolean = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    private val auth: FirebaseAuth? = if (available) FirebaseAuth.getInstance() else null
    private val store: FirebaseFirestore? = if (available) FirebaseFirestore.getInstance() else null
    private val announcements: DatabaseReference? = if (!available) null else runCatching {
        val database = if (DATABASE_URL.isBlank()) FirebaseDatabase.getInstance()
        else FirebaseDatabase.getInstance(DATABASE_URL)
        database.reference.child("announcements")
    }.getOrNull()

    private var authListener: FirebaseAuth.AuthStateListener? = null
    private var trackListener: ListenerRegistration? = null
    private var newsListener: ValueEventListener? = null

    fun start(
        onUser: (FirebaseUser?) -> Unit,
        onTracks: (List<Track>) -> Unit,
        onNews: (List<Announcement>) -> Unit
    ) {
        authListener = FirebaseAuth.AuthStateListener { onUser(it.currentUser) }.also { auth?.addAuthStateListener(it) }
        trackListener = store?.collection("tracks")?.addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                onTracks(snapshot.documents.mapNotNull { document ->
                    val title = document.getString("title")
                    val url = document.getString("url")
                    if (title == null || url == null || !url.startsWith("https://")) null
                    else Track("cloud_${document.id}", title, document.getString("artist") ?: "Spofy",
                        url, 0L, Source.CLOUD)
                })
            }
        }
        newsListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                onNews(snapshot.children.mapNotNull { child ->
                    val title = child.child("title").getValue(String::class.java)
                    val body = child.child("body").getValue(String::class.java)
                    val time = child.child("createdAt").getValue(Long::class.java) ?: 0L
                    if (title == null || body == null) null
                    else Announcement(child.key.orEmpty(), title, body, time)
                }.sortedByDescending { it.createdAt })
            }

            override fun onCancelled(error: DatabaseError) = onNews(emptyList())
        }.also { announcements?.limitToLast(5)?.addValueEventListener(it) }
    }

    fun stop() {
        authListener?.let { auth?.removeAuthStateListener(it) }
        trackListener?.remove()
        newsListener?.let { announcements?.limitToLast(5)?.removeEventListener(it) }
    }

    suspend fun signIn(email: String, password: String, register: Boolean) {
        val client = checkNotNull(auth) { NOT_READY }
        if (register) client.createUserWithEmailAndPassword(email, password).await()
        else client.signInWithEmailAndPassword(email, password).await()
        saveProfile()
    }

    /** activity dibutuhkan untuk menampilkan pemilih akun Google. */
    suspend fun signInWithGoogle(activity: Context) {
        val client = checkNotNull(auth) { NOT_READY }
        // Nilai ini dibuat otomatis dari google-services.json.
        val resource = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        check(resource != 0) { "Aktifkan Google di Firebase Authentication, lalu unduh ulang google-services.json." }
        val option = GetSignInWithGoogleOption.Builder(context.getString(resource)).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val credential = CredentialManager.create(activity).getCredential(activity, request).credential
        check(credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            "Akun Google tidak dikenali."
        }
        val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
        client.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        saveProfile()
    }

    private fun saveProfile() {
        val user = auth?.currentUser ?: return
        store?.collection("users")?.document(user.uid)
            ?.set(mapOf("email" to user.email, "updatedAt" to System.currentTimeMillis()), SetOptions.merge())
    }

    suspend fun resetPassword(email: String) {
        checkNotNull(auth) { NOT_READY }.sendPasswordResetEmail(email).await()
    }

    fun signOut() {
        auth?.signOut()
    }

    suspend fun isAdmin(user: FirebaseUser): Boolean =
        runCatching { user.getIdToken(true).await().claims["admin"] == true }.getOrDefault(false)

    suspend fun sendAnnouncement(title: String, body: String) {
        checkNotNull(announcements) { "Realtime Database belum disiapkan." }.push()
            .setValue(mapOf("title" to title, "body" to body, "createdAt" to System.currentTimeMillis()))
            .await()
    }

    suspend fun addTrack(title: String, artist: String, url: String) {
        checkNotNull(store) { NOT_READY }.collection("tracks")
            .add(mapOf("title" to title, "artist" to artist, "url" to url))
            .await()
    }

    suspend fun backup(data: Map<String, String>) {
        val user = checkNotNull(auth?.currentUser) { "Masuk ke akun dulu." }
        checkNotNull(store) { NOT_READY }.collection("users").document(user.uid).set(data, SetOptions.merge()).await()
    }

    suspend fun restore(): Map<String, String> {
        val user = checkNotNull(auth?.currentUser) { "Masuk ke akun dulu." }
        val document = checkNotNull(store) { NOT_READY }.collection("users").document(user.uid).get().await()
        return document.data.orEmpty().mapNotNull { (key, value) -> (value as? String)?.let { key to it } }.toMap()
    }

    private fun room(code: String): DatabaseReference? = announcements?.root?.child("rooms")?.child(code)

    suspend fun writeRoom(code: String, data: Map<String, Any>) {
        val user = checkNotNull(auth?.currentUser) { "Masuk ke akun dulu." }
        checkNotNull(room(code)) { "Realtime Database belum disiapkan." }
            .setValue(data + mapOf("host" to user.uid, "at" to ServerValue.TIMESTAMP)).await()
    }

    /** Mengembalikan fungsi untuk berhenti memantau ruang. */
    fun watchRoom(code: String, onData: (DataSnapshot) -> Unit, onError: () -> Unit): () -> Unit {
        val reference = room(code) ?: return {}
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) = onData(snapshot)
            override fun onCancelled(error: DatabaseError) = onError()
        }
        reference.addValueEventListener(listener)
        return { reference.removeEventListener(listener) }
    }

    fun closeRoom(code: String) {
        room(code)?.removeValue()
    }

    companion object {
        /** Isi jika Realtime Database Anda berada di luar region us-central1. */
        private const val DATABASE_URL = ""
        private const val NOT_READY = "Firebase belum disiapkan."
    }
}
