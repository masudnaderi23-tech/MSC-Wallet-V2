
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
import org.web3j.protocol.Web3j
import org.web3j.protocol.http.HttpService
import org.web3j.utils.Convert
import java.security.SecureRandom
import java.util.concurrent.Executors

class MainActivity : Activity() {

    private lateinit var root: LinearLayout
    private var address = ""
    private val executor = Executors.newSingleThreadExecutor()
    private val rpcUrl = "https://rpc-amoy.polygon.technology"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun showHome() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 35, 24, 35)
            setBackgroundColor(Color.rgb(12, 19, 34))
        }

        addText("MSC WALLET", 30f, Color.WHITE)
        addText("POLYGON AMOY TESTNET", 15f, Color.CYAN)

        if (WalletSecurity.hasWallet(this)) {
            addText("Wallet saved on this device", 16f, Color.GREEN)
            addButton("OPEN WALLET") {
                openWallet()
            }
        } else {
            addText("No wallet found", 16f, Color.LTGRAY)
            addButton("CREATE NEW WALLET") {
                createWallet()
            }
            addButton("IMPORT WALLET") {
                importWallet()
            }
        }

        addButton("CHECK POL BALANCE") {
            if (address.isEmpty()) {
                showMessage("Open your wallet first")
            } else {
                checkBalance()
            }
        }

        setContentView(root)
    }

    private fun addText(value: String, size: Float, color: Int) {
        root.addView(TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            setPadding(8, 14, 8, 14)
        })
    }

    private fun addButton(value: String, action: () -> Unit) {
        root.addView(Button(this).apply {
            text = value
            isAllCaps = false
            setOnClickListener { action() }
        })
    }

    private fun createWallet() {
        try {
            val entropy = ByteArray(16)
            SecureRandom().nextBytes(entropy)
            val phrase = MnemonicUtils.generateMnemonic(entropy)
            saveAndShowWallet(phrase)
        } catch (e: Exception) {
            showMessage("Creation failed: ${e.message}")
        }
    }

    private fun importWallet() {
        val input = EditText(this)
        input.hint = "12 recovery words"

        AlertDialog.Builder(this)
            .setTitle("Import wallet")
            .setView(input)
            .setPositiveButton("IMPORT") { _, _ ->
                val phrase = input.text.toString().trim()
                if (MnemonicUtils.validateMnemonic(phrase)) {
                    saveAndShowWallet(phrase)
                } else {
                    showMessage("Invalid recovery phrase")
                }
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    private fun saveAndShowWallet(phrase: String) {
        try {
            WalletSecurity.saveMnemonic(this, phrase)
            address = deriveAddress(phrase)
            showMessage("Wallet encrypted and saved on this device")
            showWalletDetails(phrase)
        } catch (e: Exception) {
            showMessage("Save failed: ${e.message}")
        }
    }

    private fun openWallet() {
        try {
            val phrase = WalletSecurity.loadMnemonic(this)
                ?: throw Exception("Wallet data not found")
            address = deriveAddress(phrase)
            showWalletDetails(phrase)
        } catch (e: Exception) {
            showMessage("Cannot open wallet: ${e.message}")
        }
    }

    private fun deriveAddress(phrase: String): String {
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
        return Credentials.create(child).address
    }

    private fun showWalletDetails(phrase: String) {
        AlertDialog.Builder(this)
            .setTitle("MSC Wallet")
            .setMessage(
                "Wallet address:\n\n$address\n\n" +
                "Your recovery phrase is stored encrypted.\n\n" +
                "Keep your recovery phrase private. " +
                "Never share it with anyone."
            )
            .setPositiveButton("OK", null)
            .setNeutralButton("SHOW RECOVERY PHRASE") { _, _ ->
                AlertDialog.Builder(this)
                    .setTitle("Recovery phrase - private")
                    .setMessage(phrase)
                    .setPositiveButton("CLOSE", null)
                    .show()
            }
            .show()
    }

    private fun checkBalance() {
        showMessage("Checking Polygon Amoy...")

        executor.execute {
            try {
                val web3 = Web3j.build(HttpService(rpcUrl))
                val balance = web3.ethGetBalance(
                    address,
                    org.web3j.protocol.core.DefaultBlockParameterName.LATEST
                ).send().balance

                val pol = Convert.fromWei(
                    balance.toBigDecimal(),
                    Convert.Unit.ETHER
                )

                web3.shutdown()

                runOnUiThread {
                    AlertDialog.Builder(this)
                        .setTitle("POL Test Balance")
                        .setMessage("$pol POL\n\n$address")
                        .setPositiveButton("OK", null)
                        .show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    showMessage("Network error: ${e.message}")
                }
            }
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }
}

    

    
