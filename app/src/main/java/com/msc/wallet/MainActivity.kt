package com.msc.wallet

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 48, 28, 28)
            setBackgroundColor(Color.rgb(12, 19, 34))
        }

        fun label(
            text: String,
            size: Float,
            color: Int,
            bold: Boolean = false
        ) = TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) {
                setTypeface(null, android.graphics.Typeface.BOLD)
            }
            setPadding(8, 14, 8, 14)
        }

        root.addView(label("MSC WALLET", 28f, Color.WHITE, true))
        root.addView(label("Polygon Digital Wallet", 16f, Color.LTGRAY))
        root.addView(label("0.00 MSC", 36f, Color.WHITE, true))
        root.addView(label("Your wallet balance", 14f, Color.LTGRAY))

        root.addView(
            label(
                "Network: Polygon Amoy Testnet",
                16f,
                Color.rgb(80, 190, 255),
                true
            )
        )

        root.addView(label("RECEIVE       SEND", 18f, Color.WHITE, true))
        root.addView(label("MSC Wallet - Version 0.1.0", 13f, Color.LTGRAY))
        root.addView(
            label(
                "Preview only - No real transactions yet",
                12f,
                Color.YELLOW
            )
        )

        setContentView(root)
    }
}
