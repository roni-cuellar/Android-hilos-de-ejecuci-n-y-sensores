package com.example.guia6.ejercicio01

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
        val salida = findViewById<TextView>(R.id.salida)
        boton.setOnClickListener {
            boton.isEnabled = false
            salida.text = ""
            // El hilo secundario espera; el principal actualiza la interfaz.
            trabajador = Thread {
                try {
                    for (i in 1..10) {
                        Thread.sleep(1000)
                        runOnUiThread { if (!isDestroyed) salida.append("$i\n") }
                    }
                    runOnUiThread { if (!isDestroyed) boton.isEnabled = true }
                } catch (_: InterruptedException) { /* La actividad se cerró. */ }
            }.also { it.start() }
        }
    }
    override fun onDestroy() { trabajador?.interrupt(); super.onDestroy() }
}
