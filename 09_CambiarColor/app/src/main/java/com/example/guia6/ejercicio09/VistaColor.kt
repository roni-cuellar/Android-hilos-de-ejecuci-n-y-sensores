package com.example.guia6.ejercicio09

import android.os.Bundle
import android.view.*
import android.widget.*
import android.graphics.*
import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.*
class VistaColor(context: Context, attrs: AttributeSet?) : View(context, attrs) {
    private val colores = intArrayOf(Color.BLUE, Color.GREEN, Color.MAGENTA, Color.CYAN, Color.RED)
    private var indice = -1
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            indice = (indice + 1) % colores.size
            setBackgroundColor(colores[indice])
        }
        if (event.actionMasked == MotionEvent.ACTION_UP) performClick()
        return true
    }
    override fun performClick(): Boolean { super.performClick(); return true }
}
