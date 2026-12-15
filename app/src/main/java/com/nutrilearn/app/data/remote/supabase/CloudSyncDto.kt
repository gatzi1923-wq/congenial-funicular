package com.nutrilearn.app.data.remote.supabase

import com.nutrilearn.app.data.backup.BackupFoodItemDto
import com.nutrilearn.app.data.backup.BackupUserProfileDto
import com.nutrilearn.app.domain.i18n.t
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.DailyTargets
import com.nutrilearn.app.domain.model.NutrientProfile
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import retrofit2.HttpException
import java.io.IOException

@Serializable
data class SupabaseCredentialsRequest(
    val email: String,
    val password: String
)

@Serializable
data class SupabaseRefreshTokenRequest(
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class SupabaseResendRequest(
    val type: String = "signup",
    val email: String
)

@Serializable
data class SupabaseAuthUserDto(
    val id: String = "",
    val email: String? = null,
    @SerialName("email_confirmed_at") val emailConfirmedAt: String? = null,
    @SerialName("confirmation_sent_at") val confirmationSentAt: String? = null,
    val identities: List<JsonElement>? = null
)

@Serializable
data class SupabaseTokenResponse(
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("refresh_token") val refreshToken: String? = null,
    @SerialName("expires_in") val expiresIn: Long = 3600L,
    @SerialName("expires_at") val expiresAt: Long? = null,
    val user: SupabaseAuthUserDto? = null,
    // Supabase /auth/v1/signup returns top-level user fields when email confirmation is required
    val id: String? = null,
    val email: String? = null,
    @SerialName("confirmation_sent_at") val confirmationSentAt: String? = null,
    val identities: List<JsonElement>? = null
)

@Serializable
data class RemoteProfileDto(
    @SerialName("user_id") val userId: String,
    @SerialName("profile_json") val profileJson: BackupUserProfileDto = BackupUserProfileDto(),
    @SerialName("targets_json") val targetsJson: DailyTargets = DailyTargets(),
    @SerialName("updated_at_millis") val updatedAtMillis: Long = 0L
)

@Serializable
data class RemoteMealLogDto(
    @SerialName("user_id") val userId: String,
    @SerialName("client_key") val clientKey: String,
    @SerialName("epoch_day") val epochDay: Long,
    @SerialName("logged_at_millis") val loggedAtMillis: Long,
    @SerialName("meal_slot") val mealSlot: String,
    @SerialName("food_name") val foodName: String,
    @SerialName("grams_or_ml") val gramsOrMl: Double,
    val unit: String = "g",
    @SerialName("mix_summary") val mixSummary: String? = null,
    @SerialName("nutrients_json") val nutrientsJson: NutrientProfile = NutrientProfile.EMPTY,
    @SerialName("updated_at_millis") val updatedAtMillis: Long = 0L,
    @SerialName("deleted_at_millis") val deletedAtMillis: Long? = null
)

@Serializable
data class RemoteFoodDto(
    @SerialName("user_id") val userId: String,
    @SerialName("food_key") val foodKey: String,
    val barcode: String? = null,
    val name: String,
    val brand: String? = null,
    val category: String = "Custom Foods",
    val source: String = "CUSTOM",
    @SerialName("food_json") val foodJson: BackupFoodItemDto,
    @SerialName("updated_at_millis") val updatedAtMillis: Long = 0L
)

@Serializable
data class RemoteLearningProgressDto(
    @SerialName("user_id") val userId: String,
    @SerialName("nutrient_type") val nutrientType: String,
    @SerialName("is_mastered") val isMastered: Boolean = false,
    @SerialName("last_reviewed_at_millis") val lastReviewedAtMillis: Long = 0L
)

object SupabaseErrorFormatter {
    fun isInvalidRefreshTokenError(throwable: Throwable): Boolean {
        if (throwable is HttpException) {
            val code = throwable.code()
            if (code == 400 || code == 401 || code == 403) {
                val body = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull().orEmpty().lowercase()
                if (body.contains("refresh_token_not_found") ||
                    body.contains("invalid refresh token") ||
                    body.contains("already used") ||
                    body.contains("invalid_grant") ||
                    body.contains("session_not_found")
                ) {
                    return true
                }
            }
        }
        val msg = throwable.message?.lowercase().orEmpty()
        return msg.contains("refresh_token_not_found") ||
            msg.contains("invalid refresh token") ||
            msg.contains("session expired")
    }

    fun sessionExpiredMessage(language: AppLanguage): String = language.t(
        "Your cloud session expired — please sign in again to resume syncing.",
        "Deine Cloud-Sitzung ist abgelaufen – bitte melde dich erneut an, um wieder zu synchronisieren."
    )

    fun format(throwable: Throwable, language: AppLanguage): String {
        if (isInvalidRefreshTokenError(throwable)) {
            return sessionExpiredMessage(language)
        }
        if (throwable is IOException) {
            return language.t(
                "No internet connection — your meals are saved locally and will sync once online.",
                "Keine Internetverbindung – deine Mahlzeiten sind lokal gespeichert und synchronisieren sobald du online bist."
            )
        }
        if (throwable is HttpException) {
            val body = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull().orEmpty()
            val rawMessage = extractMessage(body)
            val lower = rawMessage.lowercase()
            return when {
                lower.contains("email not confirmed") -> language.t(
                    "Please confirm your email first by clicking the link in your inbox, then sign in.",
                    "Bitte bestätige zuerst deine E-Mail über den Link in deinem Postfach und melde dich dann an."
                )
                lower.contains("invalid login credentials") -> language.t(
                    "Invalid email or password.",
                    "Ungültige E-Mail-Adresse oder falsches Passwort."
                )
                lower.contains("user already registered") || lower.contains("already been registered") -> language.t(
                    "An account with this email already exists. Try signing in instead.",
                    "Ein Konto mit dieser E-Mail existiert bereits. Bitte melde dich an."
                )
                lower.contains("password should be at least") || lower.contains("weak_password") -> language.t(
                    "Password must be at least 6 characters long.",
                    "Das Passwort muss mindestens 6 Zeichen lang sein."
                )
                lower.contains("rate limit") || throwable.code() == 429 -> language.t(
                    "Too many requests. Please wait a minute and try again.",
                    "Zu viele Anfragen. Bitte warte eine Minute und versuche es erneut."
                )
                rawMessage.isNotBlank() -> rawMessage
                else -> language.t(
                    "Cloud sync error (HTTP ${throwable.code()})",
                    "Cloud-Synchronisierungsfehler (HTTP ${throwable.code()})"
                )
            }
        }
        return throwable.localizedMessage ?: language.t("Cloud sync failed", "Cloud-Synchronisierung fehlgeschlagen")
    }

    private fun extractMessage(body: String): String {
        val patterns = listOf(
            Regex("\"msg\"\\s*:\\s*\"([^\"]+)\""),
            Regex("\"error_description\"\\s*:\\s*\"([^\"]+)\""),
            Regex("\"message\"\\s*:\\s*\"([^\"]+)\"")
        )
        for (regex in patterns) {
            val match = regex.find(body)?.groupValues?.getOrNull(1)
            if (!match.isNullOrBlank()) return match
        }
        return ""
    }
}
