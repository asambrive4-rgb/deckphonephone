package com.example.deckphonephone.deck.domain

import java.net.URI
import java.util.Locale

sealed interface UrlNormalizationResult {
    data class Success(val url: String) : UrlNormalizationResult
    data object Invalid : UrlNormalizationResult
}

object UrlNormalizer {
    private val whitespace = Regex("\\s")
    private val ipv4 = Regex("""^(\d{1,3}\.){3}\d{1,3}$""")
    private val explicitScheme = Regex("""^[a-zA-Z][a-zA-Z0-9+.-]*:""")
    private val hostWithPortPrefix = Regex("""^[a-zA-Z0-9.-]+:\d+([/?#].*)?$""")

    fun normalize(rawUrl: String): UrlNormalizationResult {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty() || whitespace.containsMatchIn(trimmed)) {
            return UrlNormalizationResult.Invalid
        }

        val hasExplicitScheme = explicitScheme.containsMatchIn(trimmed) &&
            !hostWithPortPrefix.matches(trimmed)
        val candidate = if (hasExplicitScheme) trimmed else "https://$trimmed"
        val uri = runCatching { URI(candidate) }.getOrNull() ?: return UrlNormalizationResult.Invalid
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return UrlNormalizationResult.Invalid
        val host = uri.host ?: return UrlNormalizationResult.Invalid

        if (scheme != "http" && scheme != "https") {
            return UrlNormalizationResult.Invalid
        }
        if (!isAllowedHost(host)) {
            return UrlNormalizationResult.Invalid
        }

        return UrlNormalizationResult.Success(uri.toString())
    }

    private fun isAllowedHost(host: String): Boolean {
        if (host.equals("localhost", ignoreCase = true)) {
            return true
        }
        if (ipv4.matches(host)) {
            return hasValidIpv4Octets(host)
        }
        if (host.all { it.isDigit() || it == '.' }) {
            return false
        }
        if (host.contains(":")) {
            return true
        }
        return host.contains(".")
    }

    private fun hasValidIpv4Octets(host: String): Boolean {
        return host.split(".").all { octet ->
            octet.toIntOrNull()?.let { it in 0..255 } == true
        }
    }
}
