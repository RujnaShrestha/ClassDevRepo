package com.example.classdev.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import com.example.classdev.Calculator

class CalculatorActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculatorActivityBody()
        }
    }
}

@Composable
fun CalculatorActivityBody() {
    var num1 by remember { mutableStateOf("") }
    var num2 by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    Scaffold { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            item {
                OutlinedTextField(
                    modifier = Modifier.testTag("num1"),
                    value = num1,
                    onValueChange = { num1 = it }
                )

                OutlinedTextField(
                    modifier = Modifier.testTag("num2"),
                    value = num2,
                    onValueChange = { num2 = it }
                )

                ElevatedButton(
                    onClick = {
                        val n1 = num1.toIntOrNull() ?: 0
                        val n2 = num2.toIntOrNull() ?: 0
                        val calculator = Calculator()
                        val sum = calculator.add(n1, n2)
                        result = "sum is $sum"
                    },
                    modifier = Modifier.testTag("ADD"),
                ) {
                    Text("Add")
                }

                if (result.isNotEmpty()) {
                    Text(
                        text = result,
                        modifier = Modifier.testTag("result"),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorPreview() {
    CalculatorActivityBody()
}
