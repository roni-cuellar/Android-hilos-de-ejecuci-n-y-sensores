# Guía 6 — Hilos de ejecución, eventos táctiles y sensores

Entrega de los 28 ejercicios prácticos (páginas 81–108) de la guía del instructor Raúl Gómez, SENA. Las páginas 1–80 son teoría y ejemplos de referencia; no se duplicaron como proyectos extra. Cada carpeta es un proyecto Android independiente, con Kotlin, XML, Gradle Kotlin DSL y comentarios en español.

## Abrir en Android Studio (Windows)

1. Descomprimir el ZIP en una ruta corta (por ejemplo `C:\SENA\Guia6`).
2. Instalar Android SDK Platform 35 en SDK Manager y usar JDK 17 (puedes usar el JDK de Android Studio si es compatible con Gradle 8.9).
3. Cada ejercicio ya incluye el Gradle Wrapper 8.9. Configurar JDK 17 o 21 en Android Studio.
4. En Android Studio, File → Open → elegir una carpeta numerada (no la carpeta general). Esperar Gradle Sync; seleccionar un emulador o dispositivo y Run.
5. Para los sensores: usar un teléfono real o el emulador (Extended controls → Virtual sensors, según disponibilidad). Los pasos pueden requerir dispositivo real y permiso de actividad física. Los proyectos 24 y 28 muestran aviso si faltan los sensores de pasos compatibles.

## Alcance y decisiones

- API mínima 24, target 34, compile 35. AGP 8.7.3, Kotlin 2.0.21, Gradle 8.9. Corrutinas en 05 y 06; RecyclerView en 28.
- Los ejercicios usan los mecanismos de la guía: Thread, runOnUiThread, lifecycleScope, MotionEvent, GestureDetector, ScaleGestureDetector, SensorManager y SensorEventListener.
- Umbrales de ejemplo: proximidad menor que 5 cm o el máximo del sensor (el menor de ambos); luz 50 lux para ejercicio 25; sacudida 20 m/s²; posición 7 m/s². Se pueden ajustar según hardware.
- Ejercicio 28: el giroscopio se integra para estimar orientación relativa (deriva posible), la aceleración mide movimiento respecto de la gravedad y se registra un promedio por intervalo; los pasos son acumulados desde la apertura. Lista en memoria, sin base de datos. El enunciado no exige persistencia ni norte absoluto.
- Consulta `../REVISION_FINAL.md` para el estado de compilación y pruebas de cada ejercicio.

## Índice y prueba manual

| Ejercicio | Carpeta | Objetivo | Prueba manual |
|---|---|---|---|
| 01 | 01_ContadorThread | Cuenta del 1 al 10, un número por segundo. | Pulsar iniciar y comprobar los diez números, sin bloquear la pantalla. |
| 02 | 02_CargaProgresiva | Actualiza un ProgressBar y un TextView del 0 al 100 cada 100 ms. | La barra llega al 100% en unos 10 segundos. |
| 03 | 03_TresHilos | Imprime pares, impares y letras de forma intercalada. | Ver resultados intercalados en pantalla y Logcat (TresHilos). |
| 04 | 04_MiTarea | MiTarea calcula la suma de los primeros N números. | N=10 debe dar 55; N=0 debe dar 0. |
| 05 | 05_CorrutinaMensajes | Escribe cinco mensajes en Logcat, uno por segundo. | Abrir Logcat, filtrar Corrutina y verificar los cinco mensajes. |
| 06 | 06_SensorSimulado | Genera valores aleatorios cada 500 ms hasta detener la corrutina. | Iniciar, observar cambios cada medio segundo, detener y verificar que no cambian. |
| 07 | 07_EventosTactiles | Muestra el estado de la pulsación. | Tocar, arrastrar y soltar para ver los tres mensajes. |
| 08 | 08_Coordenadas | Muestra X e Y en píxeles relativos a la zona táctil. | Tocar distintas posiciones y verificar X e Y. |
| 09 | 09_CambiarColor | Cada toque cambia el fondo de una View personalizada. | Tocar varias veces la vista y observar diferentes colores. |
| 10 | 10_ArrastrarPelota | Mueve una ImageView con el dedo dentro de la zona. | Arrastrar la pelota a distintos puntos sin salir de la zona. |
| 11 | 11_Dibujo | Almacena los trazos y los redibuja en onDraw(). | Dibujar varios trazos y comprobar que permanecen; pulsar limpiar.  |
| 12 | 12_ReconocerGestos | Detecta tap, long press y fling mediante GestureDetector. | Probar toque corto, mantener pulsado y deslizar rápidamente. |
| 13 | 13_Multitouch | Detecta los punteros activos y muestra sus coordenadas. | Usar dos dedos; al soltar uno, el contador disminuye. |
| 14 | 14_DibujoMultitouch | Dibuja trazos que permanecen al repintar; cada dedo tiene su color. | Dibujar varios trazos y comprobar que permanecen; pulsar limpiar. Probar dos dedos simultáneos. |
| 15 | 15_ZoomImagen | Acerca o aleja una ImageView con ScaleGestureDetector. | Separar y juntar dos dedos para cambiar la escala. |
| 16 | 16_RotarVista | Calcula el ángulo entre dos punteros y gira la vista. | Usar dos dedos para girar.  |
| 17 | 17_PuntosMultitouch | Cada dedo deja un punto de color que desaparece al soltarlo. | Tocar con varios dedos, arrastrarlos y soltarlos. |
| 18 | 18_TransformarImagen | Controla la misma imagen con arrastre, pinch y rotación. | Usar dos dedos para girar. También arrastrar con uno y pellizcar con dos. |
| 19 | 19_Proximidad | Cerca: rojo. Lejos: verde. | Acercar la mano al sensor y retirarla: rojo y verde. |
| 20 | 20_LuzAmbiental | Muestra la intensidad en lux y adapta el color del fondo. | Cambiar la luz ambiente o el valor Light del emulador. |
| 21 | 21_Orientacion | Calcula azimut, pitch y roll con acelerómetro y magnetómetro. | Rotar e inclinar el teléfono; los tres ángulos cambian. |
| 22 | 22_Brujula | La aguja gira en sentido contrario al azimut. | Girar el teléfono horizontalmente; la punta roja señala el norte magnético. Calibrar el sensor si es necesario. |
| 23 | 23_PelotaAcelerometro | Mueve un círculo usando los ejes X e Y del acelerómetro. | Inclinar el dispositivo en cuatro direcciones; el círculo permanece dentro del área. |
| 24 | 24_ContadorPasos | Cuenta pasos mediante TYPE_STEP_DETECTOR. | Conceder permiso, caminar con el móvil y observar el conteo. Si no hay sensor, se informa. |
| 25 | 25_LuzYProximidad | Oscuro y cerca: negro. Claro y lejos: blanco. | Probar menos de 50 lux con proximidad cerca y 50 lux o más con proximidad lejos. |
| 26 | 26_DetectarSacudida | Calcula la magnitud de aceleración y muestra ¡Agitado!. | Mover el teléfono con cuidado o variar el acelerómetro virtual hasta superar 20 m/s². |
| 27 | 27_PosicionDispositivo | Detecta boca arriba, boca abajo o posición vertical. | Colocar el teléfono en reposo sobre sus caras y luego vertical. |
| 28 | 28_RegistroActividad | Registra pasos, nivel de movimiento y orientación relativa promedio. | Conceder permiso, mover y caminar con el teléfono; guardar varias mediciones y revisar el RecyclerView. La orientación es relativa al inicio y puede acumular deriva; no es una brújula. La lista se conserva en memoria durante la actividad. |
# Android-hilos-de-ejecuci-n-y-sensores
