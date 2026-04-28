package edu.nd.pmcburne.hwapp.one.utils.sharing

import android.content.Context
import android.content.Intent

object ShareUtils {
    /**
     * Launches the system share sheet with a pre-defined message.
     * In a real app, 'appLink' would be a deep link to the specific post.
     */
    fun sharePost(context: Context, caption: String) {
        val appLink = "https://recipefinder.example.com/social" // Placeholder app link
        val shareMessage = """
            Check out the dish I made on Recipe Finder!
            
            "$caption"
            
            See more on the app: $appLink
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Check out my dish!")
            putExtra(Intent.EXTRA_TEXT, shareMessage)
        }

        context.startActivity(Intent.createChooser(intent, "Share via"))
    }
}
