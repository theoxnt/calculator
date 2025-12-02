package com.example.calculatorwithstaticlayouts
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.calculatorwithstaticlayouts.databinding.LayoutCalculatorBinding
import com.google.android.material.snackbar.Snackbar
import kotlin.text.append

class MainActivity : AppCompatActivity() {
    private lateinit var binding: LayoutCalculatorBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = LayoutCalculatorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val gridView = binding.myGrid
        val list = populateTheGrid()
        var canAddDecimal: Boolean = true
        var canAddOperation: Boolean = false
        val adapter = GridViewAdapter(this, list) {
                value ->
            when (value) {
                "C" -> binding.result.text = ""
                "=" -> {val result = calculate()
                    binding.result.text = if (result != "null"){
                        result
                    } else {
                        ""
                    }
                    }
                "." -> if (canAddDecimal) {
                    binding.result.append(value)
                    canAddDecimal = false
                }
                in "0".."9" -> {
                    canAddOperation = true
                    binding.result.append(value)
                }
                else -> if (canAddOperation){
                    binding.result.append(value)
                    canAddOperation = false
                    canAddDecimal = true
                }
            }
        }
        gridView.adapter = adapter
    }

    private fun parseCalculation(calculation: String): MutableList<Any> {
        val calculationList: MutableList<Any> = mutableListOf<Any>()
        var currentDigit: String = ""
        for (character in calculation) {
            if (character.isDigit() || character == '.') {
                currentDigit += character
            } else {
                if (currentDigit != "") {
                    calculationList.add(currentDigit.toDouble())
                    currentDigit = ""
                    calculationList.add(character)
                }
            }
        }
        if (currentDigit != "") {
            calculationList.add(currentDigit.toDouble())
        }
        return calculationList
    }

    private fun populateTheGrid(): ArrayList<String> {
        val list = ArrayList<String>()
        list.addAll(0,
            listOf("1", "2", "3", "+", "4", "5", "6", "-", "7", "8", "9", "*", "C", "0", ".", "=", "/"))
        return list
    }

    private fun calculate(): String {
        val calculation: String = binding.result.text.toString()
        val calculationList: MutableList<Any> = parseCalculation(calculation)
        val result = calculateRec(calculationList)
        return result.toString()
    }



    private fun calculateRec(calculationList: MutableList<Any>): Double? {
        var result: Double? = 0.0
        if (calculationList.size == 1) {
            result = calculationList[0] as Double
        } else {
            for (i in calculationList.indices) {
                when (calculationList[i]) {
                    '*' -> {
                        val v1 = calculateRec(calculationList.subList(0, i))
                        val v2 = calculateRec(calculationList.subList(i + 1, calculationList.size))
                        result = if (v1 != null && v2 != null) {
                            v1 * v2
                        } else {
                            null
                        }
                    }
                    '/' -> {
                        val v1 = calculateRec(calculationList.subList(0, i))
                        val v2 = calculateRec(calculationList.subList(i + 1, calculationList.size))
                        if (v2 == 0.0) {
                            Snackbar.make(binding.result, "Division by zero", Snackbar.LENGTH_SHORT)
                                .setBackgroundTint(Color.RED)
                                .setTextColor(Color.WHITE)
                                .show()
                            result = null
                        }
                        else {
                            result = if (v1 != null && v2 != null) {
                                v1 / v2
                            } else {
                                null
                            }
                        }
                    }
                }
            }

            for (i in calculationList.indices) {
                when (calculationList[i]) {
                    '+' -> {
                        val v1 = calculateRec(calculationList.subList(0, i))
                        val v2 = calculateRec(calculationList.subList(i + 1, calculationList.size))
                        result = if (v1 != null && v2 != null) {
                            v1 + v2
                        } else {
                            null
                        }
                    }
                    '-' -> {
                        val v1 = calculateRec(calculationList.subList(0, i))
                        val v2 = calculateRec(calculationList.subList(i + 1, calculationList.size))
                        result = if (v1 != null && v2 != null) {
                            v1 - v2
                        } else {
                            null
                        }
                    }
                }
            }
        }
        return result
    }
}
