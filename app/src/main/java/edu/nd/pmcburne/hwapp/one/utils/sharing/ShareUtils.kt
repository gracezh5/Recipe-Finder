package edu.nd.pmcburne.hwapp.one.utils.sharing

import android.content.Context
import android.content.Intent

object ShareUtils {
     /**
     * Shares a community post dish with a system share sheet.
     */
    fun sharePost(context: Context, caption: String) {
        val shareMessage = """
            Check out the dish I made on Recipe Finder!
            
            "$caption"
            
        """.trimIndent()

        launchShareSheet(context, "Check out my dish!", shareMessage)
    }

    /**
     * Shares a recipe with a system share sheet.
     */
    fun shareRecipe(context: Context, recipeName: String, recipeId: String) {
        val shareMessage = """
            I found this great recipe for $recipeName on Recipe Finder!
            
        """.trimIndent()

        launchShareSheet(context, "Great Recipe: $recipeName", shareMessage)
    }

    private fun launchShareSheet(context: Context, subject: String, message: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, message)
        }
        context.startActivity(Intent.createChooser(intent, "Share via"))
    }
}
