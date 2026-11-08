package com.trailmate.srilanka

import android.content.Context
import android.util.Base64
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec


class AuthStore(context: Context) {
    private val prefs = context.getSharedPreferences("trailmate_auth", Context.MODE_PRIVATE)

    fun isSignedIn(): Boolean = prefs.getBoolean("signed_in", false)
    fun displayName(): String = prefs.getString("display_name", "Explorer") ?: "Explorer"
    fun email(): String = prefs.getString("email", "") ?: ""
    fun signOut() { prefs.edit().putBoolean("signed_in", false).apply() }

    @Synchronized fun register(name: String, email: String, password: String): String? {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) return "Please enter your name."
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) return "Enter a valid email address."
        if (password.length < 8 || password.none { it.isDigit() } || password.none { it.isLetter() }) return "Use at least 8 characters with letters and numbers."
        if (prefs.contains("password_hash")) return "A local account already exists on this device. Please sign in."
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = derive(password, salt)
        prefs.edit().putString("display_name", cleanName).putString("email", cleanEmail)
            .putString("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString("password_hash", Base64.encodeToString(hash, Base64.NO_WRAP))
            .putBoolean("signed_in", true).apply()
        return null
    }

    @Synchronized fun login(email: String, password: String): String? {
        val savedEmail = prefs.getString("email", null) ?: return "No local account yet. Create one first."
        if (email.trim().lowercase() != savedEmail) return "Email or password is incorrect."
        val salt = runCatching { Base64.decode(prefs.getString("salt", ""), Base64.NO_WRAP) }.getOrNull() ?: return "Account data is unavailable. Create a new install or reset app data."
        val expected = runCatching { Base64.decode(prefs.getString("password_hash", ""), Base64.NO_WRAP) }.getOrNull() ?: return "Account data is unavailable."
        val actual = derive(password, salt)
        if (!java.security.MessageDigest.isEqual(expected, actual)) return "Email or password is incorrect."
        prefs.edit().putBoolean("signed_in", true).apply()
        return null
    }

    private fun derive(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, 120_000, 256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded }
        finally { spec.clearPassword() }
    }
}
