package com.example.guia6.ejercicio08

import android.os.Bundle
import android.view.*
import android.widget.*
import android.graphics.*
import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.*

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val salida = findViewById<TextView>(R.id.salida)
        val zona = findViewById<View>(R.id.zona)
        zona.setOnTouchListener { vista, evento ->
            salida.text = "X: %.1f px\nY: %.1f px".format(evento.x, evento.y)
            if (evento.actionMasked == MotionEvent.ACTION_UP) vista.performClick()
            true
        }
    }

}
