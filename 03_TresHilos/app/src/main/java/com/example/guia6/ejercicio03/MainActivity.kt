package com.example.guia6.ejercicio03

import android.os.Bundle
import android.view.*
import android.widget.*
import android.graphics.*
import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.*

class MainActivity : AppCompatActivity() {
    private val hilos = mutableListOf<Thread>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val boton = findViewById<Button>(R.id.iniciar)
        val salida = findViewById<TextView>(R.id.salida)
        boton.setOnClickListener {
            boton.isEnabled = false
            salida.text = ""
            val pendientes = java.util.concurrent.atomic.AtomicInteger(3)
            fun crearHilo(nombre: String, valores: List<String>, espera: Long): Thread = Thread {
                try {
                    for (valor in valores) {
                        Thread.sleep(espera)
                        android.util.Log.d("TresHilos", "$nombre: $valor")
                        runOnUiThread { if (!isDestroyed) salida.append("$nombre: $valor\n") }
                    }
                } catch (_: InterruptedException) { }
                finally {
                    if (pendientes.decrementAndGet() == 0) runOnUiThread { if (!isDestroyed) boton.isEnabled = true }
                }
            }
            hilos.clear()
            hilos.add(crearHilo("Par", (2..20 step 2).map { it.toString() }, 220))
            hilos.add(crearHilo("Impar", (1..19 step 2).map { it.toString() }, 270))
            hilos.add(crearHilo("Letra", ('A'..'Z').map { it.toString() }, 150))
            hilos.forEach { it.start() }
        }
    }
    override fun onDestroy() { hilos.forEach { it.interrupt() }; super.onDestroy() }
}
