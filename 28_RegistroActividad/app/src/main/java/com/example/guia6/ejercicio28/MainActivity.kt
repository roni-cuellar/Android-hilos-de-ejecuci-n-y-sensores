package com.example.guia6.ejercicio28

import android.os.Bundle
import android.view.*
import android.widget.*
import android.graphics.*
import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.*
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.content.pm.PackageManager
import android.Manifest

import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager

class MainActivity : AppCompatActivity(), SensorEventListener {
    private lateinit var sm: SensorManager
    private lateinit var estado: TextView
    private val tipos = intArrayOf(Sensor.TYPE_STEP_DETECTOR, Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_GYROSCOPE)
    private lateinit var salida: TextView
    private lateinit var adaptador: AdaptadorRegistros
    private val registros = mutableListOf<Registro>()
    private var pasos = 0
    private var sumaMovimiento = 0.0
    private var muestrasMovimiento = 0
    private var ultimoTiempo = 0L
    // Matriz de orientación relativa, inicializada con la identidad.
    private var rotacion = floatArrayOf(1f,0f,0f, 0f,1f,0f, 0f,0f,1f)
    private val sumaSenos = DoubleArray(3)
    private val sumaCosenos = DoubleArray(3)
    private var muestrasOrientacion = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        sm = getSystemService(SENSOR_SERVICE) as SensorManager
        estado = findViewById(R.id.estado)
        salida = findViewById(R.id.salida)
        adaptador = AdaptadorRegistros(registros)
        findViewById<RecyclerView>(R.id.lista).apply { layoutManager = LinearLayoutManager(this@MainActivity); adapter = adaptador }
        findViewById<Button>(R.id.permiso).setOnClickListener { solicitarPermiso() }
        findViewById<Button>(R.id.registrar).setOnClickListener {
            if (estado.text != "Sensores activos") {
                Toast.makeText(this,"Activa todos los sensores y el permiso de pasos",Toast.LENGTH_SHORT).show(); return@setOnClickListener
            }
            if (muestrasMovimiento == 0 || muestrasOrientacion == 0) {
                Toast.makeText(this,"Faltan lecturas de acelerómetro o giroscopio",Toast.LENGTH_SHORT).show(); return@setOnClickListener
            }
            val promedio = DoubleArray(3) { i -> Math.toDegrees(atan2(sumaSenos[i],sumaCosenos[i])) }
            registros.add(0, Registro(pasos, sumaMovimiento/muestrasMovimiento, promedio[0],promedio[1],promedio[2]))
            adaptador.notifyItemInserted(0)
            findViewById<RecyclerView>(R.id.lista).scrollToPosition(0)
            // Cada fila resume el intervalo desde el registro anterior (pasos acumulados).
            sumaMovimiento = 0.0; muestrasMovimiento = 0
            sumaSenos.fill(0.0); sumaCosenos.fill(0.0); muestrasOrientacion = 0
        }
    }
    override fun onResume() {
        super.onResume()
        registrar()
    }
    private fun registrar() {
        sm.unregisterListener(this)
        val faltantes = mutableListOf<String>()
        for (tipo in tipos) {
            val sensor = sm.getDefaultSensor(tipo)
            if (sensor == null) { faltantes.add(nombreSensor(tipo)); continue }
            if (tipo == Sensor.TYPE_STEP_DETECTOR || tipo == Sensor.TYPE_STEP_COUNTER) {
                if (Build.VERSION.SDK_INT >= 29 && checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
                    faltantes.add("Permiso de actividad física"); continue
                }
            }
            if (!sm.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)) faltantes.add(nombreSensor(tipo))
        }
        estado.text = if (faltantes.isEmpty()) "Sensores activos" else "No disponibles: " + faltantes.joinToString(", ")
    }
    private fun nombreSensor(tipo: Int): String = when (tipo) {
        Sensor.TYPE_ACCELEROMETER -> "acelerómetro"
        Sensor.TYPE_MAGNETIC_FIELD -> "magnetómetro"
        Sensor.TYPE_GYROSCOPE -> "giroscopio"
        Sensor.TYPE_LIGHT -> "luz"
        Sensor.TYPE_PROXIMITY -> "proximidad"
        Sensor.TYPE_STEP_DETECTOR, Sensor.TYPE_STEP_COUNTER -> "contador de pasos"
        else -> "sensor $tipo"
    }
    override fun onPause() {
        sm.unregisterListener(this)
        ultimoTiempo = 0L
        super.onPause()
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { }
    override fun onSensorChanged(event: SensorEvent) {
        when(event.sensor.type) {
            Sensor.TYPE_STEP_DETECTOR -> pasos += event.values[0].toInt()
            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0]; val y = event.values[1]; val z = event.values[2]
                sumaMovimiento += abs(sqrt(x*x+y*y+z*z) - SensorManager.GRAVITY_EARTH).toDouble()
                muestrasMovimiento++
            }
            Sensor.TYPE_GYROSCOPE -> {
                if (ultimoTiempo != 0L) {
                    val dt = (event.timestamp-ultimoTiempo)*1e-9
                    val x = event.values[0].toDouble(); val y = event.values[1].toDouble(); val z = event.values[2].toDouble()
                    val velocidad = sqrt(x*x+y*y+z*z)
                    if (velocidad > 1e-6 && dt in 0.0..0.5) {
                        val mitad = velocidad * dt / 2
                        val factor = sin(mitad)/velocidad
                        val delta = FloatArray(9)
                        SensorManager.getRotationMatrixFromVector(delta, floatArrayOf((x*factor).toFloat(),(y*factor).toFloat(),(z*factor).toFloat(),cos(mitad).toFloat()))
                        val producto = FloatArray(9)
                        for (f in 0..2) for (c in 0..2) for (k in 0..2) producto[f*3+c] += rotacion[f*3+k]*delta[k*3+c]
                        rotacion = producto
                    }
                    val angulos = SensorManager.getOrientation(rotacion,FloatArray(3))
                    // Promedio circular: evita saltos al pasar de +180° a -180°.
                    for (i in 0..2) { sumaSenos[i] += sin(angulos[i].toDouble()); sumaCosenos[i] += cos(angulos[i].toDouble()) }
                    muestrasOrientacion++
                }
                ultimoTiempo = event.timestamp
            }
        }
        val movimiento = if(muestrasMovimiento == 0) 0.0 else sumaMovimiento/muestrasMovimiento
        salida.text = "Pasos: $pasos | Movimiento: %.2f m/s²".format(movimiento)
    }

    private fun solicitarPermiso() {
        if (Build.VERSION.SDK_INT >= 29 && checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.ACTIVITY_RECOGNITION), 10)
        } else registrar()
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 10) registrar()
    }

}
