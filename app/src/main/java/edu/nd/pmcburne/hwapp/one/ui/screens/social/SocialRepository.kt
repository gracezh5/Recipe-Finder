package edu.nd.pmcburne.hwapp.one.ui.screens.social

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class SocialRepository(
    private val context: Context,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun getPosts(): Flow<List<Post>> = callbackFlow {
        val subscription = firestore.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("SocialRepository", "Error fetching posts", error)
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

    suspend fun uploadPost(imageUri: Uri, caption: String) = withContext(Dispatchers.IO) {
        val user = auth.currentUser ?: throw IllegalStateException("User not logged in")
        
        // 1. Load and Compress Image
        val base64Image = try {
            compressAndEncodeImage(imageUri)
        } catch (e: Exception) {
            Log.e("SocialRepository", "Image compression failed", e)
            throw Exception("Failed to process image: ${e.localizedMessage}")
        }

        // 2. Create Post Object (imageUrl now stores the Base64 data URI)
        val post = Post(
            userId = user.uid,
            userEmail = user.email ?: "Anonymous",
            imageUrl = "data:image/jpeg;base64,$base64Image",
            caption = caption
        )

        // 3. Save to Firestore
        try {
            firestore.collection("posts").add(post).await()
            Log.d("SocialRepository", "Post successfully uploaded to Firestore")
        } catch (e: Exception) {
            Log.e("SocialRepository", "Firestore write failed", e)
            throw e
        }
    }

    private fun compressAndEncodeImage(uri: Uri): String {
        val inputStream = context.contentResolver.openInputStream(uri)
        val originalBitmap = BitmapFactory.decodeStream(inputStream)
        inputStream?.close()

        if (originalBitmap == null) throw Exception("Could not decode image")

        // Resize to max 600px width (plenty for social feed, very safe for 1MB limit)
        val ratio = originalBitmap.width.toFloat() / originalBitmap.height.toFloat()
        val targetWidth = 600
        val targetHeight = (targetWidth / ratio).toInt()
        val resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, targetWidth, targetHeight, true)

        val outputStream = ByteArrayOutputStream()
        // Compress to 60% quality JPEG for minimum size
        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 60, outputStream)
        val byteArray = outputStream.toByteArray()
        
        // Use NO_WRAP to prevent newlines in the Base64 string
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }
}
