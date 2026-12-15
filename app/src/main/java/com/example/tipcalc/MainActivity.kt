
package com.example.tipcalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                TipCalculatorScreen()
            }
        }
    }
}

@Composable
fun TipCalculatorScreen() {
    var orderAmount by remember { mutableStateOf("") }
    var dishCount by remember { mutableStateOf("") }
    var tipPercent by remember { mutableFloatStateOf(0f) }
    var discountPercent by remember { mutableIntStateOf(3) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Калькулятор чаевых",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(text = "Сумма заказа:")

        OutlinedTextField(
            value = orderAmount,
            onValueChange = { orderAmount = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "Количество блюд:")

        OutlinedTextField(
            value = dishCount,
            onValueChange = { dishCount = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )
        )
        Spacer(modifier = Modifier.height(28.dp))

        Text(text = "Чаевые:")

        Slider(
            value = tipPercent,
            onValueChange = { tipPercent = it },
            valueRange = 0f..25f,
            steps = 24
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "0%")
            Text(text = "${tipPercent.toInt()}%")
            Text(text = "25%")
        }
        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Скидка:")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val discounts = listOf(3, 5, 7, 10, 15)

            discounts.forEach { discount ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RadioButton(
                        selected = discountPercent == discount,
                        onClick = null
                    )

                    Text(text = "$discount%")
                }
            }
        }

        val count = dishCount.toIntOrNull()

        discountPercent = when {
            count == null || count <= 2 -> 3
            count <= 5 -> 5
            count <= 10 -> 7
            count <= 14 -> 10
            else -> 15
        }

        Spacer(modifier = Modifier.height(28.dp))

        var result by remember {
            mutableStateOf<TipCalculation?>(null)
        }

        Button(
            onClick = {
                val amount = orderAmount
                    .replace(',', '.')
                    .toDoubleOrNull()

                if (amount != null && amount > 0 && count != null && count > 0) {
                    result = calculateTip(
                        amount = amount,
                        discountPercent = discountPercent,
                        tipPercent = tipPercent
                    )
                } else {
                    result = null
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Рассчитать")
        }

        result?.let { calculation ->
            Spacer(modifier = Modifier.height(20.dp))

            Text(text = "Результат расчёта:")

            Text(
                text = "Скидка: %.2f".format(calculation.discountAmount)
            )

            Text(
                text = "Сумма со скидкой: %.2f".format(
                    calculation.discountedAmount
                )
            )

            Text(
                text = "Чаевые: %.2f".format(calculation.tipAmount)
            )

            Text(
                text = "Итого к оплате: %.2f".format(
                    calculation.finalAmount
                ),
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}

data class TipCalculation(
    val discountAmount: Double,
    val discountedAmount: Double,
    val tipAmount: Double,
    val finalAmount: Double
)

fun calculateTip(
    amount: Double,
    discountPercent: Int,
    tipPercent: Float
): TipCalculation {

    val discount = amount * discountPercent / 100.0

    val discountedAmount = amount - discount

    val tip = discountedAmount * tipPercent / 100.0

    val total = discountedAmount + tip

    return TipCalculation(
        discountAmount = discount,
        discountedAmount = discountedAmount,
        tipAmount = tip,
        finalAmount = total
    )
}
