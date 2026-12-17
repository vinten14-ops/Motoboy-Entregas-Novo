
package br.com.motoboy.entregas

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.text.InputType
import java.text.NumberFormat
import java.util.Locale

class MainActivity : Activity() {

    private val backgroundColor = Color.rgb(17, 24, 39)
    private val cardColor = Color.rgb(38, 52, 73)
    private val greenColor = Color.rgb(22, 163, 74)
    private val blueColor = Color.rgb(37, 99, 235)
    private val orangeColor = Color.rgb(249, 115, 22)

    private lateinit var db: DeliveryDb
    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = DeliveryDb(this)
        showHome()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun showHome() {
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(18), dp(25), dp(18), dp(30))
            setBackgroundColor(backgroundColor)
        }

        addText(content, "MOTOBOY", 30, Color.WHITE, true)
        addText(content, "CENTRAL DE ENTREGAS", 16, Color.LTGRAY)
        addSpace(content, 22)

        addButton(content, "＋  ADICIONAR PEDIDO", blueColor) {
            showForm()
        }
        addButton(content, "PEDIDOS PENDENTES", greenColor) {
            showList(false)
        }
        addButton(content, "HISTÓRICO DE ENTREGAS", cardColor) {
            showList(true)
        }

        addSpace(content, 20)
        addText(
            content,
            "Organize seus pedidos em um só lugar.",
            15,
            Color.WHITE
        )

        showContent()
    }

    private fun showForm(
        delivery: Delivery? = null,
        finished: Boolean = false
    ) {
        content.removeAllViews()

        addText(
            content,
            if (delivery == null) "NOVO PEDIDO" else "EDITAR PEDIDO",
            25,
            Color.WHITE,
            true
        )
        addSpace(content, 15)

        val orderInput = editField("Número da comanda")
        orderInput.setText(delivery?.orderNumber ?: "")
        content.addView(orderInput)

        val sourceSpinner = Spinner(this)
        val sources = listOf("Pizzaria", "iFood")
        sourceSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            sources
        )
        sourceSpinner.setSelection(
            if (delivery?.source == "iFood") 1 else 0
        )
        content.addView(sourceSpinner, fieldParams())

        val trackerInput = editField("Localizador iFood (8 dígitos)")
        trackerInput.inputType = InputType.TYPE_CLASS_NUMBER
        trackerInput.setText(delivery?.tracker ?: "")
        content.addView(trackerInput)

        sourceSpinner.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(
                    parent: android.widget.AdapterView<*>?
                ) {}

                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    trackerInput.visibility =
                        if (position == 1) View.VISIBLE else View.GONE
                }
            }

        val addressInput = editField("Endereço completo")
        addressInput.minLines = 2
        addressInput.gravity = Gravity.TOP
        addressInput.setText(delivery?.address ?: "")
        content.addView(addressInput)

        val amountInput = editField("Valor a cobrar (ex.: 35,50)")
        amountInput.inputType =
            InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_FLAG_DECIMAL
        if (delivery != null) {
            amountInput.setText(
                delivery.amount.toString().replace(".", ",")
            )
        }
        content.addView(amountInput)

        val drinkCheck = CheckBox(this).apply {
            text = "  ESTE PEDIDO TEM BEBIDA"
            textSize = 15f
            setTextColor(orangeColor)
            buttonTintList =
                android.content.res.ColorStateList.valueOf(orangeColor)
            isChecked = delivery?.hasDrink ?: false
        }
        content.addView(drinkCheck, fieldParams())

        addSpace(content, 12)

        addButton(
            content,
            if (delivery == null) "SALVAR PEDIDO" else "SALVAR ALTERAÇÕES",
            greenColor
        ) {
            val order = orderInput.text.toString().trim()
            val source = sourceSpinner.selectedItem.toString()
            val tracker = trackerInput.text.toString().trim()
            val address = addressInput.text.toString().trim()
            val amountText = amountInput.text.toString()
                .trim().replace(",", ".")
            val amount = amountText.toDoubleOrNull()

            when {
                order.isEmpty() ->
                    toast("Informe o número da comanda.")

                source == "iFood" &&
                    !tracker.matches(Regex("\\d{8}")) ->
                    toast("O localizador do iFood deve ter 8 dígitos.")

                address.isEmpty() ->
                    toast("Informe o endereço completo.")

                amount == null || amount < 0 ->
                    toast("Informe um valor válido.")

                else -> {
                    val success = if (delivery == null) {
                        db.add(
                            order,
                            source,
                            tracker,
                            address,
                            amount,
                            drinkCheck.isChecked
                        ) != -1L
                    } else {
                        db.update(
                            delivery.id,
                            order,
                            source,
                            tracker,
                            address,
                            amount,
                            drinkCheck.isChecked
                        )
                    }

                    if (success) {
                        toast(
                            if (delivery == null)
                                "Pedido salvo com sucesso!"
                            else
                                "Pedido atualizado com sucesso!"
                        )
                        showList(finished)
                    } else {
                        toast("Não foi possível salvar as informações.")
                    }
                }
            }
        }

        addButton(content, "CANCELAR", cardColor) {
            if (delivery == null) {
                showHome()
            } else {
                showList(finished)
            }
        }

        showContent()
    }

    private fun showList(finished: Boolean) {
        content.removeAllViews()

        addText(
            content,
            if (finished) "HISTÓRICO" else "PEDIDOS PENDENTES",
            23,
            Color.WHITE,
            true
        )
        addSpace(content, 12)

        val deliveries = db.all(finished)

        if (deliveries.isEmpty()) {
            addText(
                content,
                if (finished) "Nenhuma entrega concluída ainda."
                else "Nenhum pedido pendente.",
                16,
                Color.LTGRAY
            )
        }

        deliveries.forEach { delivery ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(14), dp(14), dp(14))
                setBackgroundColor(cardColor)
            }

            val sourceColor =
                if (delivery.source == "iFood") orangeColor else greenColor

            val titleRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val title = TextView(this).apply {
                text = "COMANDA ${delivery.orderNumber}"
                textSize = 21f
                setTextColor(Color.WHITE)
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER_VERTICAL
            }

            titleRow.addView(
                title,
                LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
                )
            )

            val editButton = Button(this).apply {
                text = "✎"
                textSize = 20f
                isAllCaps = false
                setTextColor(Color.WHITE)
                setPadding(0, 0, 0, 0)
                setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(blueColor)
                )
                setOnClickListener {
                    showForm(delivery, finished)
                }
            }

            titleRow.addView(
                editButton,
                LinearLayout.LayoutParams(dp(48), dp(44))
            )

            card.addView(titleRow)

            addText(
                card,
                delivery.source.uppercase(Locale.getDefault()),
                14,
                sourceColor,
                true
            )

            if (delivery.tracker.isNotEmpty()) {
                addText(
                    card,
                    "Localizador: ${delivery.tracker}",
                    14,
                    Color.WHITE
                )
            }

            addText(
                card,
                "Endereço: ${delivery.address}",
                15,
                Color.WHITE
            )

            val money = NumberFormat.getCurrencyInstance(
                Locale("pt", "BR")
            ).format(delivery.amount)

            addText(
                card,
                "A cobrar: $money",
                16,
                Color.WHITE,
                true
            )

            if (delivery.hasDrink) {
                addText(
                    card,
                    "🥤 TEM BEBIDA",
                    15,
                    orangeColor,
                    true
                )
            }

            if (!finished) {
                addSpace(card, 8)
                addButton(card, "MARCAR COMO CONCLUÍDO", greenColor) {
                    db.finish(delivery.id)
                    toast("Entrega concluída!")
                    showList(false)
                }
            }

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = dp(12)
            content.addView(card, params)
        }

        addSpace(content, 8)

        addButton(content, "＋  ADICIONAR PEDIDO", blueColor) {
            showForm()
        }

        addButton(content, "VOLTAR AO INÍCIO", cardColor) {
            showHome()
        }

        showContent()
    }

    private fun editField(hintText: String): EditText {
        return EditText(this).apply {
            hint = hintText
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(cardColor)
            setSingleLine(hintText != "Endereço completo")

            if (hintText == "Endereço completo") {
                inputType = InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                    InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            }
        }
    }

    private fun fieldParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(55)
        ).apply {
            bottomMargin = dp(12)
        }
    }

    private fun addText(
        parent: LinearLayout,
        value: String,
        size: Int,
        color: Int,
        bold: Boolean = false
    ) {
        val text = TextView(this).apply {
            this.text = value
            textSize = size.toFloat()
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(4), dp(5), dp(4), dp(5))
        }

        parent.addView(
            text,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
    }

    private fun addButton(
        parent: LinearLayout,
        label: String,
        color: Int,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(color)
            )
            isAllCaps = false
            setOnClickListener { action() }
        }

        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(56)
        )
        params.bottomMargin = dp(10)
        parent.addView(button, params)
    }

    private fun addSpace(parent: LinearLayout, height: Int) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun showContent() {
        (content.parent as? ViewGroup)?.removeView(content)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(backgroundColor)
            addView(content)
        }

        setContentView(scroll)
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }
}
