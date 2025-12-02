package com.example.calculatorwithstaticlayouts

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.ArrayAdapter
import com.example.calculatorwithstaticlayouts.databinding.CardItemBinding
import com.example.calculatorwithstaticlayouts.databinding.LayoutCalculatorBinding

class GridViewAdapter(
    context: Context,
    list: ArrayList<String>,
    private val itemListener: (String) -> Unit
) : ArrayAdapter<String?>(context, 0, list as List<String?>) {

    private lateinit var binding: CardItemBinding
    override fun getView(position: Int, recycleView: View?, parent: ViewGroup): View {
        var view: View?
        if (recycleView == null) {
            val inflater = LayoutInflater.from(context)
            binding = CardItemBinding.inflate(inflater, parent, false)
            view = binding.root
            view.tag = binding
        } else {
            binding = recycleView.tag as CardItemBinding
            view = recycleView
        }
        val value: String? = getItem(position)
        binding.btnCalculator.text = value

        val size = parent.width/4
        view.layoutParams = AbsListView.LayoutParams(size, size)

        binding.btnCalculator.setOnClickListener {
            if (value != null) {
                itemListener(value)
            }
        }
        return view
    }
}