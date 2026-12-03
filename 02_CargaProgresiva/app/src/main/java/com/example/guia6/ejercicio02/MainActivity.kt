package com.example.guia6.ejercicio02

import android.os.Bundle
import android.view.*
import android.widget.*
import android.graphics.*
import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.*

class MainActivity : AppCompatActivity() {
    private var trabajador: Thread? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val boton = findViewById<Button>(R.id.iniciar)
        val barra = findViewById<ProgressBar>(R.id.progreso)
        val salida = findViewById<TextView>(R.id.salida)
        boton.setOnClickListener {
            boton.isEnabled = false
            trabajador = Thread {
                try {
                    for (i in 0..100) {
                        if (i > 0) Thread.sleep(100)
                        runOnUiThread {
                            if (!isDestroyed) {
                                barra.progress = i
                                salida.text = "$i%"
                                if (i == 100) boton.isEnabled = true
                            }
                        }
                    }
                } catch (_: InterruptedException) { }
            }.also { it.start() }
        }
    }
    override fun onDestroy() { trabajador?.interrupt(); super.onDestroy() }
}
