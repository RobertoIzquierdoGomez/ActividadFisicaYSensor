package com.example.actividadfsicasensores

import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.abs
import kotlin.math.sqrt
import androidx.core.graphics.toColorInt

/** ---------------------------------------------------------------------
 *  SecondActivity
 *      - Es una Activity (pantalla) que además implementa SensorEventListener.
 *      - SensorEventListener obliga a implementar métodos como onSensorChanged.
 *      - El objetivo principal es:
 *          * Leer los datos del acelerómetro.
 *          * Calcular cuánta "agitación" tiene el móvil.
 *          * Mostrar esa intensidad y un texto descriptivo en pantalla.
 *
 *  ---------------------------------------------------------------------
 */

class SecondActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var layoutSecondActivity : LinearLayout
    private lateinit var btnFinalizarSesion : Button

    // SensorManager es el "jefe" de los sensores del dispositivo.
    // A través de él accedemos al acelerómetro, giroscopio, etc.
    private lateinit var sensorManager : SensorManager

    // Referencia al propio sensor de acelerómetro.
    // Puede ser null en caso de que el dispositivo no tenga ese sensor.
    private var accelerometer: Sensor? = null

    /** -----------------------------------------------------------------
     *          Variables para calcular intensidad de agitación
     *  -----------------------------------------------------------------
     */
    // lastAcceleration: valor de la aceleración en la lectura anterior.
    private var lastAcceleration = 0f

    // currentAcceleration: valor de la aceleración en la lectura actual.
    private var currentAcceleration = 0f

    // shakeIntensity: medida de cuánto ha cambiado la aceleración entre una lectura y la siguiente. Esa "diferencia" la usamos como indicador de la fuerza de agitación.
    private var shakeIntensity = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        // Metodo del ciclo de vida que se ejecuta cuando la Activity se crea por primera vez
        super.onCreate(savedInstanceState)

        // Vincula esta Activity con su layout XML (layout_second.xml). A partir de aquí Android puede "dibujar" la interfaz
        setContentView(R.layout.layout_second)

        // Obtenemos una referencia al LinearLayout principal del layout. Esto nos permite modificarlo desde código (por ejemplo, cambiar el fondo)
        layoutSecondActivity = findViewById<LinearLayout>(R.id.layout_second)

        // Obtenemos el servicio del sistema encargado de gestionar sensores
        // SENSOR_SERVICE es un servicio global de Android
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager

        // Obtenemos el sensor de aceleración del dispositivo (acelerómetro)
        // TYPE_ACCELEROMETER mide cambios de aceleración en los ejes X, Y y Z
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // Inicializamos la aceleración actual con la gravedad de la Tierra. Esto evita valores incorrectos al empezar (reposo ≈ 9.8 m/s²)
        currentAcceleration = SensorManager.GRAVITY_EARTH

        // Guardamos también la última aceleración con el mismo valor inicial. Servirá para comparar cambios entre mediciones
        lastAcceleration = SensorManager.GRAVITY_EARTH

        //Botón para finalizar la SecondActivity y volver al main
        btnFinalizarSesion = findViewById<Button>(R.id.btnFinalizarSesion)
        btnFinalizarSesion.setOnClickListener {
            finish()
        }

    }

    /** -----------------------------------------------------------------
     *   onSensorChanged
     *      Se ejecuta AUTOMÁTICAMENTE cada vez que un sensor registrado (en este caso el acelerómetro) tiene nuevos datos.
     *
     *      - 'evento' contiene toda la información de la lectura del sensor:
     *          * tipo de sensor (acelerómetro, etc.)
     *          * valores en los ejes X, Y, Z
     *  -----------------------------------------------------------------
     */
    override fun onSensorChanged(evento: SensorEvent) {
        // Comprobamos que el evento proviene del acelerómetro. (Podríamos tener varios sensores activos a la vez.)
        if(evento.sensor.type == Sensor.TYPE_ACCELEROMETER){
            /** ---------------------------------------------------------
             *    1) Leemos los valores del acelerómetro en los 3 ejes.
             *  ---------------------------------------------------------
             *      El acelerómetro devuelve la aceleración en cada eje X, Y, Z.
             *      Normalmente incluye la gravedad (~9.8 m/s²) en alguno de ellos.
             */

            val x = evento.values[0]
            val y = evento.values[1]
            val z = evento.values[2]

            /** ---------------------------------------------------------
             *   2) Calculamos el módulo de la aceleración total.
             *  ---------------------------------------------------------
             *      Fórmula del módulo de un vector 3D: |a| = sqrt(x^2 + y^2 + z^2)
             *      Esto nos da una única cifra de “cuánta aceleración hay” combinando los 3 ejes.
             */
            val acceleration = sqrt( (x * x) + (y * y) + (z * z) )

            /** ---------------------------------------------------------
             *   3) Guardamos la lectura anterior y la nueva
             *  ---------------------------------------------------------
             *  Lo que nos interesa no es solo la aceleración en sí, sino cuánto HA CAMBIADO respecto a la lectura anterior.
             */
            lastAcceleration = currentAcceleration
            currentAcceleration = acceleration

            /** ---------------------------------------------------------
             *   4) Calculamos la diferencia entre aceleración actual y anterior
             *  ---------------------------------------------------------
             */
            val delta = currentAcceleration - lastAcceleration

            //Usamos el valor absoluto, porque nos interesa la magnitud del cambio, no si ha subido o bajado.
            shakeIntensity = abs(delta)

            /** ---------------------------------------------------------
             *   6) Interpretamos la intensidad cambiando el color de fondo
             *  ---------------------------------------------------------
             *  Usamos una expresión 'when' (similar a un switch) para clasificar el nivel según el valor de shakeIntensity.
             */

            val colorBackground = when {
                // Menos de 1 → casi sin movimiento.
                shakeIntensity < 1f -> "#d9d4e7"

                // Entre 1 y 2 → se mueve un poco. Color verde.
                shakeIntensity < 2f -> "#49DA6F"

                // Entre 2 y 4 → agitación media. Color naranja
                shakeIntensity < 4f -> "#FFCA56"

                // Más de 5 → estamos diciendo que es un movimiento muy fuerte. Color rojo.
                else -> "#FF0101"

            }

            //Cambiamos el color de fondo del Layout del SecondActivity
            layoutSecondActivity.setBackgroundColor(colorBackground.toColorInt())
        }
    }

    override fun onAccuracyChanged(p0: Sensor?, p1: Int) {
        // Este metodo se llama cuando cambia la precisión del sensor (por ejemplo, por calibración o interferencias).
        // En el acelerómetro normalmente no se usa, por eso se deja vacío
    }

    override fun onResume() {
        // Metodo del ciclo de vida que se ejecuta cuando la Activity pasa a primer plano (la app vuelve a estar visible)
        super.onResume()

        // Comprobamos que el acelerómetro existe 'also' nos permite usar el sensor dentro del bloque
        accelerometer?.also { sensor ->
            // Registramos esta Activity como oyente del sensor
            // A partir de aquí empezaremos a recibir datos del acelerómetro
            sensorManager.registerListener(
                this,                                   // Listener (la propia Activity)
                sensor,                                          // Sensor que queremos escuchar
                SensorManager.SENSOR_DELAY_UI // Frecuencia de actualización
            )
        }
    }

    override fun onPause() {
        // Metodo del ciclo de vida que se ejecuta cuando la Activity deja de estar en primer plano
        super.onPause()

        // Dejamos de escuchar el acelerómetro. Esto ahorra batería y evita cálculos innecesarios
        sensorManager.unregisterListener(this)
    }




}















