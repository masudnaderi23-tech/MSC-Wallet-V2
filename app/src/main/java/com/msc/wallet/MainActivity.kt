
package com.msc.wallet

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

import org.web3j.crypto.Bip32ECKeyPair
import org.web3j.crypto.Credentials
import org.web3j.crypto.MnemonicUtils
import java.security.SecureRandom

class MainActivity : Activity() {

    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 35, 24, 35)
            setBackgroundColor(Color.rgb(12, 19, 34))
        }

        addText("MSC WALLET", 30f, Color.WHITE)
        addText("POLYGON DIGITAL WALLET", 15f, Color.CYAN)
        addText("Create or import your wallet", 18f, Color.WHITE)

        addButton("CREATE NEW WALLET") {
            createWallet()
        }

        addButton("IMPORT WALLET") {
            importWallet()
        }

        addText("Network: Polygon Amoy Testnet", 14f, Color.CYAN)
        addText("Experimental version", 12f, Color.YELLOW)

        setContentView(root)
    }

    private fun addText(value: String, size: Float, color: Int) {
        val t = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            setPadding(8, 14, 8, 14)
        }
        root.addView(t)
    }

    private fun addButton(value: String, action: () -> Unit) {
        val b = Button(this).apply {
            text = value
            isAllCaps = false
            setOnClickListener { action() }
        }
        root.addView(b)
    }

    private fun createWallet() {
        try {
            val entropy = ByteArray(16)
            SecureRandom().nextBytes(entropy)

            val phrase = MnemonicUtils.generateMnemonic(entropy)
            showWallet(phrase)
        } catch (e: Exception) {
            showMessage("Wallet creation failed: ${e.message}")
        }
    }

    private fun importWallet() {
        val input = EditText(this)
        input.hint = "Enter your 12 recovery words"

        AlertDialog.Builder(this)
            .setTitle("Import wallet")
            .setView(input)
            .setPositiveButton("IMPORT") { _, _ ->
                val phrase = input.text.toString().trim()
                if (MnemonicUtils.validateMnemonic(phrase)) {
                    showWallet(phrase)
                } else {
                    showMessage("Invalid recovery phrase")
                }
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    private fun showWallet(phrase: String) {
        try {
            val seed = MnemonicUtils.generateSeed(phrase, "")

            val master = Bip32ECKeyPair.generateKeyPair(seed)

            val path = intArrayOf(
                44 or Bip32ECKeyPair.HARDENED_BIT,
                60 or Bip32ECKeyPair.HARDENED_BIT,
                0 or Bip32ECKeyPair.HARDENED_BIT,
                0,
                0
            )

            val child = Bip32ECKeyPair.deriveKeyPair(master, path)
            val credentials = Credentials.create(child)

            AlertDialog.Builder(this)
                .setTitle("Wallet created")
                .setMessage(
                    "Recovery phrase:\n\n$phrase\n\n" +
                    "Wallet address:\n\n${credentials.address}\n\n" +
                    "TEST ONLY - Do not use real funds."
                )
                .setPositiveButton("OK", null)
                .show()

        } catch (e: Exception) {
            showMessage("Wallet error: ${e.message}")
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}

