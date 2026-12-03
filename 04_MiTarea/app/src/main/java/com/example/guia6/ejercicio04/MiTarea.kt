package com.example.guia6.ejercicio04

// Clase independiente: ejecuta el cálculo fuera del hilo de la interfaz.
class MiTarea(private val n: Int, private val alTerminar: (Long) -> Unit) : Thread() {
    override fun run() {
        var suma = 0L
        for (i in 1..n) {
            if (isInterrupted) return
            suma += i
        }
        if (!isInterrupted) alTerminar(suma)
    }
}
