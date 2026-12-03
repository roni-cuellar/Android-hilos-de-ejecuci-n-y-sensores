package com.example.guia6.ejercicio04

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
        val entrada = findViewById<EditText>(R.id.entrada)
        val salida = findViewById<TextView>(R.id.salida)
        val boton = findViewById<Button>(R.id.iniciar)
        boton.setOnClickListener {
            val n = entrada.text.toString().toIntOrNull()
            if (n == null || n !in 0..1000000) { entrada.error = "Ingrese un N válido"; return@setOnClickListener }
            boton.isEnabled = false
            trabajador = MiTarea(n) { resultado ->
                runOnUiThread { if (!isDestroyed) { salida.text = "Suma de 1 a $n = $resultado"; boton.isEnabled = true } }
            }.also { it.start() }
        }
    }
    override fun onDestroy() { trabajador?.interrupt(); super.onDestroy() }
}
