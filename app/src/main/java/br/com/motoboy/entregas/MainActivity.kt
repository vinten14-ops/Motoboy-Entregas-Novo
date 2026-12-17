
package br.com.motoboy.entregas

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private val backgroundColor = Color.rgb(17, 24, 39)
    private val cardColor = Color.rgb(38, 52, 73)
    private val greenColor = Color.rgb(22, 163, 74)
    private val blueColor = Color.rgb(37, 99, 235)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        showHome()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun showHome() {

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(30), dp(20), dp(30))
            setBackgroundColor(backgroundColor)
        }

        val title = TextView(this).apply {
            text = "MOTOBOY"
            textSize = 30f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        content.addView(
            title,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        val subtitle = TextView(this).apply {
            text = "CENTRAL DE ENTREGAS"
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        content.addView(subtitle)
        addSpace(content, 35)

        addButton(
            content,
            "＋  ADICIONAR PEDIDO",
            blueColor
        )

        addButton(
            content,
            "🗺  MINHA ROTA",
            greenColor
        )

        addButton(
            content,
            "HISTÓRICO DE ENTREGAS",
            cardColor
        )

        addSpace(content, 30)

        val message = TextView(this).apply {
            text = "Aplicativo iniciado com sucesso!\n\n" +
                    "Sua central de entregas estará aqui."
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        content.addView(message)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(backgroundColor)
            addView(content)
        }

        setContentView(scroll)
    }

    private fun addSpace(
        parent: LinearLayout,
        height: Int
    ) {
        parent.addView(
            android.view.View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun addButton(
        parent: LinearLayout,
        label: String,
        color: Int
    ) {

        val button = Button(this).apply {
            text = label
            textSize = 15f
            setTextColor(Color.WHITE)
            setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(color)
            )
            isAllCaps = false
        }

        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(58)
        )

        params.bottomMargin = dp(12)

        parent.addView(button, params)
    }
}
