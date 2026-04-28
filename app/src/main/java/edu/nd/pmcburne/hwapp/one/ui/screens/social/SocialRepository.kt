package edu.nd.pmcburne.hwapp.one.ui.screens.social

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.exifinterface.media.ExifInterface
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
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
    fun getCurrentUserId(): String? = auth.currentUser?.uid
    fun getCurrentUserEmail(): String? = auth.currentUser?.email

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
        
        val base64Image = try {
            compressAndEncodeImage(imageUri)
        } catch (e: Exception) {
            Log.e("SocialRepository", "Image compression failed", e)
            throw Exception("Failed to process image: ${e.localizedMessage}")
        }

        val post = Post(
            userId = user.uid,
            userEmail = user.email ?: "Anonymous",
            imageUrl = "data:image/jpeg;base64,$base64Image",
            caption = caption,
            likedBy = emptyList()
        )

        try {
            firestore.collection("posts").add(post).await()
        } catch (e: Exception) {
            Log.e("SocialRepository", "Firestore write failed", e)
            throw e
        }
    }

    suspend fun deletePost(postId: String) {
        firestore.collection("posts").document(postId).delete().await()
    }

    suspend fun updatePostCaption(postId: String, newCaption: String) {
        firestore.collection("posts").document(postId).update("caption", newCaption).await()
    }

    // --- Likes ---
    suspend fun toggleLike(postId: String) {
        val userId = getCurrentUserId() ?: return
        val postRef = firestore.collection("posts").document(postId)

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(postRef)
            @Suppress("UNCHECKED_CAST")
            val likedBy = (snapshot.get("likedBy") as? List<String>) ?: emptyList()

            val updatedLikedBy = if (likedBy.contains(userId)) {
                likedBy - userId
            } else {
                likedBy + userId
            }
            transaction.update(postRef, "likedBy", updatedLikedBy)
        }.await()
    }

    // --- Comments ---
    fun getComments(postId: String): Flow<List<Comment>> = callbackFlow {
        val subscription = firestore.collection("posts").document(postId)
            .collection("comments")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val comments = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Comment::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(comments)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun addComment(postId: String, text: String) {
        val user = auth.currentUser ?: return
        val comment = Comment(
            userId = user.uid,
            userEmail = user.email ?: "Anonymous",
            text = text
        )
        firestore.collection("posts").document(postId)
            .collection("comments")
            .add(comment)
            .await()
    }

    suspend fun deleteComment(postId: String, commentId: String) {
        firestore.collection("posts").document(postId)
            .collection("comments")
            .document(commentId)
            .delete()
            .await()
    }

    private fun compressAndEncodeImage(uri: Uri): String {
        val inputStream = context.contentResolver.openInputStream(uri)
        val originalBitmap = BitmapFactory.decodeStream(inputStream)
        inputStream?.close()

        if (originalBitmap == null) throw Exception("Could not decode image")

        val correctedBitmap = try {
            val exifInputStream = context.contentResolver.openInputStream(uri)
            val exif = exifInputStream?.use { ExifInterface(it) }
            val orientation = exif?.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            
            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            }
            
            if (orientation != ExifInterface.ORIENTATION_NORMAL && orientation != 0) {
                Bitmap.createBitmap(originalBitmap, 0, 0, originalBitmap.width, originalBitmap.height, matrix, true)
            } else {
                originalBitmap
            }
        } catch (e: Exception) {
            originalBitmap
        }

        val ratio = correctedBitmap.width.toFloat() / correctedBitmap.height.toFloat()
        val targetWidth = 600
        val targetHeight = (targetWidth / ratio).toInt()
        val resizedBitmap = Bitmap.createScaledBitmap(correctedBitmap, targetWidth, targetHeight, true)

        val outputStream = ByteArrayOutputStream()
        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 60, outputStream)
        val byteArray = outputStream.toByteArray()
        
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }
}
