package com.chifaa.app

import android.content.Context
import android.content.res.Configuration
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringArrayResource
import java.security.KeyStore
import java.util.Locale
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private fun prefs(c: Context) = c.getSharedPreferences("session", Context.MODE_PRIVATE)

private fun key(): SecretKey {
    val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    (store.getKey("token", null) as? SecretKey)?.let { return it }
    val spec = KeyGenParameterSpec.Builder("token",
        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build()
    return KeyGenerator.getInstance("AES", "AndroidKeyStore").apply { init(spec) }.generateKey()
}

fun saveToken(c: Context, token: String?) {
    if (token == null) {
        prefs(c).edit().remove("token").apply()
        return
    }
    val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, key()) }
    val data = cipher.iv + cipher.doFinal(token.toByteArray())
    prefs(c).edit().putString("token", Base64.encodeToString(data, Base64.NO_WRAP)).apply()
}

fun loadToken(c: Context): String? = runCatching {
    val data = Base64.decode(prefs(c).getString("token", null)!!, Base64.NO_WRAP)
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, data, 0, 12))
    String(cipher.doFinal(data, 12, data.size - 12))
}.getOrNull()

fun localized(base: Context): Context {
    val config = Configuration(base.resources.configuration)
    val locale = Locale(prefs(base).getString("lang", "fr")!!)
    config.setLocale(locale)
    config.fontScale *= prefs(base).getFloat("scale", 1f)
    config.setLayoutDirection(locale)
    return base.createConfigurationContext(config)
}

fun toggleLanguage(c: Context) {
    val next = if (prefs(c).getString("lang", "fr") == "fr") "ar" else "fr"
    prefs(c).edit().putString("lang", next).commit()
}

fun nextTextSize(c: Context) {
    val next = when (prefs(c).getFloat("scale", 1f)) { 1f -> 1.2f; 1.2f -> 1.4f; else -> 1f }
    prefs(c).edit().putFloat("scale", next).commit()
}

/** Translated label of a database code, or the code itself. */
@Composable
fun tr(code: String): String {
    val i = stringArrayResource(R.array.codes).indexOf(code)
    return if (i < 0) code else stringArrayResource(R.array.code_labels)[i]
}
