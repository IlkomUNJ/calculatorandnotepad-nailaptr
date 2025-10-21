package com.example.superapp_new.calculator

data class CalculatorState(
    val number1: String = "",
    val number2: String = "",
    val operation: CalculatorOperation? = null,
    val mode: CalculatorMode = CalculatorMode.Normal
    )
