
package com.msc.wallet

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object WalletSecurity {

    private const val KEY_ALIAS = "MSC_WALLET_KEY"
    private const val PREFS = "msc_secure_wallet"
    private const val DATA_KEY = "encrypted_mnemonic"
    private const val IV_KEY = "encryption_iv"

    private const val TRANSFORMATION = "AES/GCM/NoPadding"

    private fun getSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        val existing = keyStore.getKey(KEY_ALIAS, null)
        if (existing is SecretKey) return existing

        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or
                KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(
                KeyProperties.ENCRYPTION_PADDING_NONE
            )
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()

        generator.init(spec)
        return generator.generateKey()
    }

    fun saveMnemonic(context: Context, mnemonic: String) {
        require(mnemonic.isNotBlank()) {
            "Recovery phrase is empty"
        }

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())

        val encrypted = cipher.doFinal(
            mnemonic.trim().toByteArray(Charsets.UTF_8)
        )

        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        val saved = prefs.edit()
            .putString(DATA_KEY, Base64.encodeToString(
                encrypted, Base64.NO_WRAP
            ))
            .putString(IV_KEY, Base64.encodeToString(
                cipher.iv, Base64.NO_WRAP
            ))
            .commit()

        check(saved) { "Could not save wallet data" }
    }

    fun loadMnemonic(context: Context): String? {
        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        val encryptedText = prefs.getString(DATA_KEY, null)
            ?: return null

        val ivText = prefs.getString(IV_KEY, null)
            ?: return null

        val encrypted = Base64.decode(
            encryptedText, Base64.NO_WRAP
        )

        val iv = Base64.decode(ivText, Base64.NO_WRAP)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            getSecretKey(),
            GCMParameterSpec(128, iv)
        )

        return String(
            cipher.doFinal(encrypted),
            Charsets.UTF_8
        )
    }

    fun hasWallet(context: Context): Boolean {
        return context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).contains(DATA_KEY)
    }

    fun deleteWallet(context: Context) {
        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        val deleted = prefs.edit()
            .remove(DATA_KEY)
            .remove(IV_KEY)
            .commit()

        check(deleted) { "Could not delete wallet data" }

        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)
        keyStore.deleteEntry(KEY_ALIAS)
    }
}
