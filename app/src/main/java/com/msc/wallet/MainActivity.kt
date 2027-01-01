
package com.msc.wallet

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 35, 24, 35)
            setBackgroundColor(Color.rgb(12, 19, 34))
        }

        fun addText(value: String, size: Float, color: Int) {
            val t = TextView(this)
            t.text = value
            t.textSize = size
            t.setTextColor(color)
            t.gravity = Gravity.CENTER
            t.setPadding(8, 14, 8, 14)
            root.addView(t)
        }

        fun addButton(value: String, message: String) {
            val b = Button(this)
            b.text = value
            b.isAllCaps = false
            b.setOnClickListener {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
            root.addView(b)
        }

        addText("MSC WALLET", 30f, Color.WHITE)
        addText("POLYGON DIGITAL WALLET", 15f, Color.CYAN)
        addText("Welcome to MSC", 23f, Color.WHITE)
        addText("Your wallet is not created yet", 16f, Color.LTGRAY)

        addButton(
            "CREATE NEW WALLET",
            "Wallet creation is not active yet."
        )

        addButton(
            "IMPORT WALLET",
            "Wallet import is not active yet."
        )

        addText("Network: Polygon Amoy Testnet", 14f, Color.CYAN)
        addText("MSC Wallet - Version 0.2.0", 13f, Color.LTGRAY)
        addText("Development preview - No real funds", 12f, Color.YELLOW)

        setContentView(root)
    }
}

