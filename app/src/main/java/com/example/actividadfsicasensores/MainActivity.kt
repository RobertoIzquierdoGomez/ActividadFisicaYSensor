package com.example.actividadfsicasensores

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.actividadfsicasensores.model.Actividades


class MainActivity : AppCompatActivity() {

    //Ciclo de vida / UI
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //Vincula esta activity con su layout XML
        setContentView(R.layout.layout_main)

        //Referencia a los elementos de la interfaz
        val etNombreActividad = findViewById<EditText>(R.id.etNombreActividad)
        val etTiempo = findViewById<EditText>(R.id.etTiempo)
        val btnGuardarActividad = findViewById<Button>(R.id.btnGuardarActividad)
        val rv = findViewById<RecyclerView>(R.id.rvActividades)
        val lista_actividades = arrayListOf<Actividades>() //Creamos lista para almacenar las actividades
        val btnIrSegunda = findViewById<Button>(R.id.btnSesionTiempoReal)

        //Gestión del RecylcerVie
        val adapter = rvActividadesAdapter()
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        // ------- Se crean los eventos para los botones -------
        btnGuardarActividad.setOnClickListener {
            val textoActividad = etNombreActividad.text.toString().trim() //Extraemos texto del campo de la actividad y quitamos espacios por delante y por detrás.
            val numeroTiempo = etTiempo.text.toString().toIntOrNull() //Extraemos texto y transformamos a numero. En caso de no ser numero devuelve null
            //Condicional que comprueba que no se deje en blanco los minutos o la actividad.
            if(numeroTiempo != null && textoActividad.isNotEmpty()){
                lista_actividades.add(Actividades(textoActividad, numeroTiempo)) //Añadimos la actividad
                adapter.submitList(lista_actividades) //Mostramos la lista con el RecylcerView
                //Limpiamos campo de actividad y minutos.
                etNombreActividad.text.clear()
                etTiempo.text.clear()
            } else {
                //Alerta de que hay un campo en blanco
                Toast.makeText(this, "Tienes que introducir una actividad y tiempo", Toast.LENGTH_SHORT).show()
            }
        }

        //Boton para ir a la segunda actividad
        btnIrSegunda.setOnClickListener {
            // Creamos el Intent explícito hacia SecondActivity
            val intent = Intent(this, SecondActivity::class.java)
            //Iniciamos la actividad
            startActivity(intent)
        }


    }
}
