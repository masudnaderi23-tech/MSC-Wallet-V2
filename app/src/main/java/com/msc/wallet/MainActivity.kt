
package com.msc.wallet

import android.app.Activity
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

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 35, 24, 35)
            setBackgroundColor(Color.rgb(12, 19, 34))
        }

        addText("MSC WALLET", 30f, Color.WHITE)
        addText("POLYGON AMOY TESTNET", 15f, Color.CYAN)

        addButton("CREATE NEW WALLET") {
            createWallet()
        }

        addButton("CHECK POL BALANCE") {
            if (address.isEmpty()) {
                showMessage("Create or import a wallet first")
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
            address = credentials.address

            AlertDialog.Builder(this)
                .setTitle("Test wallet created")
                .setMessage(
                    "Recovery phrase:\n\n$phrase\n\n" +
                    "Address:\n\n$address\n\n" +
                    "TEST ONLY - Do not use real funds."
                )
                .setPositiveButton("OK", null)
                .show()

        } catch (e: Exception) {
            showMessage("Wallet error: ${e.message}")
        }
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

                runOnUiThread {
                    AlertDialog.Builder(this)
                        .setTitle("POL Test Balance")
                        .setMessage("$pol POL\n\nAddress:\n$address")
                        .setPositiveButton("OK", null)
                        .show()
                }

                web3.shutdown()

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


    
