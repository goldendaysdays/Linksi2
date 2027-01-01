package com.linksi.app.utils

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Stores the app PIN as a salted hash instead of plain text. */
object PinStorage {
    private const val PREFIX = "v1:"

    fun hash(pin: String): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return PREFIX + encode(salt) + ":" + encode(derive(pin, salt))
    }

    fun verify(entered: String, stored: String): Boolean {
        if (stored.isEmpty()) return false
        if (!stored.startsWith(PREFIX)) return entered == stored // old plain PIN
        val parts = stored.removePrefix(PREFIX).split(":")
        if (parts.size != 2) return false
        return MessageDigest.isEqual(derive(entered, decode(parts[0])), decode(parts[1]))
    }

    suspend fun migrateIfNeeded(context: Context) {
        context.dataStore.edit { prefs ->
            val stored = prefs[SECURITY_PIN] ?: ""
            if (stored.isNotEmpty() && !stored.startsWith(PREFIX)) {
                prefs[SECURITY_PIN] = hash(stored)
            }
        }
    }

    private fun derive(pin: String, salt: ByteArray): ByteArray =
        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(PBEKeySpec(pin.toCharArray(), salt, 20_000, 256))
            .encoded

    private fun encode(bytes: ByteArray) = Base64.encodeToString(bytes, Base64.NO_WRAP)
    private fun decode(text: String) = Base64.decode(text, Base64.NO_WRAP)
}

/** Checks the original Linksi project for a newer release. */
object UpdateChecker {
    private const val LATEST = "https://api.github.com/repos/AsukaAzure/Linksi/releases/latest"

    suspend fun fetchLatestVersion(): String? = withContext(Dispatchers.IO) {
        runCatching {
            val connection = URL(LATEST).openConnection() as HttpURLConnection
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            try {
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                Regex("\"tag_name\"\\s*:\\s*\"[vV]?([^\"]+)\"").find(body)?.groupValues?.get(1)
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
    }

    fun isNewerVersion(latest: String, current: String): Boolean {
        fun numbers(v: String) = v.trim().removePrefix("v").split(".")
            .map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
        val a = numbers(latest)
        val b = numbers(current)
        for (i in 0 until maxOf(a.size, b.size)) {
            val difference = a.getOrElse(i) { 0 } - b.getOrElse(i) { 0 }
            if (difference != 0) return difference > 0
        }
        return false
    }
}

/** Removes known tracking tags from links. */
object UrlCleaner {
    sealed class Result {
        data class Cleaned(val cleanedUrl: String, val removedParameters: List<String>) : Result()
        object Invalid : Result()
    }

    private val tracking = setOf(
        "fbclid", "gclid", "msclkid", "yclid", "dclid", "igshid",
        "mc_cid", "mc_eid", "_ga", "_gl"
    )

    fun clean(url: String): Result {
        val host = runCatching { URI(url).host }.getOrNull()?.lowercase()
            ?: return Result.Invalid
        val beforeFragment = url.substringBefore('#')
        val fragment = url.removePrefix(beforeFragment)
        if (!beforeFragment.contains('?')) return Result.Cleaned(url, emptyList())

        val extra = when {
            host.endsWith("facebook.com") -> setOf("mibextid", "rdid", "share_url")
            host.endsWith("pinterest.com") -> setOf("invite_code", "sender", "sfo")
            else -> emptySet()
        }
        val removed = mutableListOf<String>()
        val kept = beforeFragment.substringAfter('?').split('&').filter { pair ->
            val name = pair.substringBefore('=').lowercase()
            val drop = name.startsWith("utm_") || name in tracking || name in extra
            if (drop) removed.add(name)
            !drop
        }
        if (removed.isEmpty()) return Result.Cleaned(url, removed)
        val query = if (kept.isEmpty()) "" else "?" + kept.joinToString("&")
        return Result.Cleaned(beforeFragment.substringBefore('?') + query + fragment, removed)
    }
}

/** Finds the first web link inside shared text. */
object UrlTextExtractor {
    private val link = Regex("(?i)\\b(?:https?://|www\\.)[^\\s<>\"]+")

    fun firstActionableUrl(text: String): String? {
        var url = link.find(text)?.value ?: return null
        while (url.isNotEmpty()) {
            val last = url.last()
            val extraBracket =
                (last == ')' && url.count { it == ')' } > url.count { it == '(' }) ||
                    (last == ']' && url.count { it == ']' } > url.count { it == '[' })
            if (last in ".,;:!?'}" || extraBracket) url = url.dropLast(1) else break
        }
        return url.takeUnless { it.endsWith("://") || it.equals("www", ignoreCase = true) }
    }
}

/**
 * Placeholder: the official Reddit API code is not in this repository.
 * Returning null makes the app use its normal Reddit previews instead.
 */
object RedditApiClient {
    data class Post(
        val title: String,
        val selftext: String,
        val score: Int,
        val numComments: Int,
        val imageUrl: String
    )

    fun init(context: Context) = Unit
    fun setClientId(id: String?) = Unit
    fun resolvePost(url: String): Post? = null
}
