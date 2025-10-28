package com.example.calc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorApp()
        }
    }
}

@Composable
fun CalculatorApp(viewModel: CalculatorViewModel = viewModel()) {
    var expression by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(viewModel.expression, viewModel.result) {
        expression = viewModel.expression
        result = viewModel.result
    }

    val buttons = listOf(
        listOf("C", "(", ")", "/"),
        listOf("7", "8", "9", "*"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("%", "0", ".", "=")
    )

    MaterialTheme {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val maxH = maxHeight
            val maxW = maxWidth

            // Высота одной кнопки — примерно 1/8 экрана
            val buttonHeight = maxH / 8

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Область выражения и результата
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = expression,
                        fontSize = (maxW.value / 20).sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = result,
                        fontSize = (maxW.value / 10).sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Кнопки калькулятора
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    buttons.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            row.forEach { symbol ->
                                // Каждая кнопка в BoxWithConstraints для адаптивного шрифта
                                BoxWithConstraints(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(buttonHeight)
                                ) {
                                    val adaptiveFontSize = maxHeight * 0.5f  // шрифт = половина высоты кнопки

                                    Button(
                                        onClick = {
                                            when (symbol) {
                                                "=" -> viewModel.calculate()
                                                "C" -> viewModel.clear()
                                                else -> viewModel.append(symbol)
                                            }
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Text(
                                            symbol,
                                            fontSize = adaptiveFontSize.value.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
