package com.masteren.myapplication.network

import android.content.Context
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

class PersistentCookieJar(context: Context) : CookieJar {
    private val prefs = context.getSharedPreferences("cookie_store", Context.MODE_PRIVATE)

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val allCookies = loadAllCookies().toMutableMap()
        cookies.forEach { cookie ->
            val key = cookieKey(cookie)
            if (cookie.expiresAt < System.currentTimeMillis()) {
                allCookies.remove(key)
            } else {
                allCookies[key] = serialize(cookie)
            }
        }
        persist(allCookies)
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val now = System.currentTimeMillis()
        val all = loadAllCookies().toMutableMap()
        val valid = mutableListOf<Cookie>()
        var changed = false

        all.entries.toList().forEach { (key, value) ->
            val cookie = deserialize(value)
            if (cookie == null || cookie.expiresAt < now) {
                all.remove(key)
                changed = true
                return@forEach
            }

            if (domainMatch(url.host, cookie.domain) && url.encodedPath.startsWith(cookie.path)) {
                valid += cookie
            }
        }

        if (changed) persist(all)
        return valid
    }

    fun clear() {
        prefs.edit().clear().commit()
    }

    fun hasSessionCookie(): Boolean {
        val now = System.currentTimeMillis()
        return loadAllCookies().values
            .mapNotNull { deserialize(it) }
            .any { it.expiresAt > now }
    }

    private fun loadAllCookies(): Map<String, String> = prefs.all.mapValues { it.value.toString() }

    private fun persist(cookies: Map<String, String>) {
        val editor = prefs.edit().clear()
        cookies.forEach { (k, v) -> editor.putString(k, v) }
        editor.commit()
    }

    private fun domainMatch(host: String, cookieDomain: String): Boolean {
        val clean = cookieDomain.removePrefix(".")
        return host == clean || host.endsWith(".$clean")
    }

    private fun cookieKey(cookie: Cookie): String = "${cookie.name}|${cookie.domain}|${cookie.path}"

    private fun serialize(cookie: Cookie): String {
        return listOf(
            cookie.name,
            cookie.value,
            cookie.expiresAt.toString(),
            cookie.domain,
            cookie.path,
            cookie.secure.toString(),
            cookie.httpOnly.toString(),
            cookie.hostOnly.toString(),
            cookie.persistent.toString()
        ).joinToString("\u001F")
    }

    private fun deserialize(raw: String): Cookie? {
        val parts = raw.split("\u001F")
        if (parts.size < 9) return null

        val builder = Cookie.Builder()
            .name(parts[0])
            .value(parts[1])
            .path(parts[4])

        if (parts[7].toBoolean()) {
            builder.hostOnlyDomain(parts[3])
        } else {
            builder.domain(parts[3])
        }

        if (parts[5].toBoolean()) builder.secure()
        if (parts[6].toBoolean()) builder.httpOnly()
        if (parts[8].toBoolean()) builder.expiresAt(parts[2].toLong())

        return runCatching { builder.build() }.getOrNull()
    }
}
