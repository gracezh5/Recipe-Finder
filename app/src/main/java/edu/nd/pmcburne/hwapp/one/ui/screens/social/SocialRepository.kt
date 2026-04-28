package edu.nd.pmcburne.hwapp.one.ui.screens.social

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class SocialRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    fun getPosts(): Flow<List<Post>> = callbackFlow {
        val subscription = firestore.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val posts = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Post::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(posts)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun uploadPost(imageUri: Uri, caption: String) {
        val user = auth.currentUser ?: throw IllegalStateException("User not logged in")
        val fileName = UUID.randomUUID().toString()
        val storageRef = storage.reference.child("posts/${user.uid}/$fileName")
        
        storageRef.putFile(imageUri).await()
        val imageUrl = storageRef.downloadUrl.await().toString()

        val post = Post(
            userId = user.uid,
            userEmail = user.email ?: "Anonymous",
            imageUrl = imageUrl,
            caption = caption
        )

        firestore.collection("posts").add(post).await()
    }
}
