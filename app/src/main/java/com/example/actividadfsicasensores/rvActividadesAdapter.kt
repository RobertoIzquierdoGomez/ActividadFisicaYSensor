package com.example.actividadfsicasensores
// Paquete donde vive este adapter dentro del proyecto.

// ---------------------------------------------------------------------------
// IMPORTACIONES NECESARIAS PARA EL ADAPTER
// ---------------------------------------------------------------------------
import android.view.LayoutInflater   // Para inflar (convertir) el XML en una View real
import android.view.View             // Clase base para cualquier elemento visual
import android.view.ViewGroup        // Contenedor Padre de las vistas
import android.widget.TextView       // Para mostrar texto
import androidx.recyclerview.widget.RecyclerView // RecyclerView + ViewHolder
import com.example.actividadfsicasensores.model.Actividades

/**
 *  ADAPTER DEL RECYCLERVIEW
 *      - items es una lista mutable que contiene las predicciones meteorológicas.
 *      - RecyclerView.Adapter requiere indicar qué ViewHolder utiliza (VH).
 */
class rvActividadesAdapter(
    // Lista que almacena los datos a mostrar. Comienza vacía.
    // Se puede modificar con add(), clear(), etc.
    private val items: MutableList<Actividades> = mutableListOf()
) : RecyclerView.Adapter<rvActividadesAdapter.VH>(){

    /**
     *  La clase hereda de RecyclerView.Adapter y usa el ViewHolder "VH".
     *  -----------------------------------------------------------------------
     *  VIEWHOLDER (VH)
     *     - Representa una FILA del RecyclerView.
     *     - Guarda las referencias a las vistas del layout del ítem (item_hour.xml) para NO llamar a findViewById repetidamente → mejora el rendimiento.
     * -----------------------------------------------------------------------
     */
    class VH(itemView: View) : RecyclerView.ViewHolder(itemView){
        // Accedemos a las vistas del layout item_hour.xml usando sus IDs
        val tvRvActividad: TextView = itemView.findViewById(R.id.tvRvActividad)
        val tvRvTiempo: TextView = itemView.findViewById(R.id.tvRvTiempo)
    }


    /**
     * -----------------------------------------------------------------------
     *  onCreateViewHolder
     *      - Se llama SOLO cuando el RecyclerView necesita crear una vista nueva.
     *      - Infla (convierte) item_hour.xml en una View real.
     *      - Crea un ViewHolder (VH) que guardará las vistas internas.
     * -----------------------------------------------------------------------
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) : VH {
        // LayoutInflater: convierte un XML en un objeto View.
        val view = LayoutInflater
            .from(parent.context) // Usamos el contexto del RecyclerView
            .inflate(
                R.layout.layout_rv_actividades, // El layout XML que define UNA FILA
                parent, // El padre donde vivirá esta vista (RecyclerView)
                false // false → NO añadir al padre todavía (lo hace RecyclerView)
            )

        // Devolvemos un ViewHolder con la vista ya inflada.
        return VH(view)
    }


    /** -----------------------------------------------------------------------
     *  onBindViewHolder
     *      - Se llama cada vez que una fila debe "dibujarse" con datos reales.
     *      - Aquí "pintamos" el modelo Actividades en la vista.
     *      - holder → contiene las vistas (TextViews)
     *      - position → índice del elemento en la lista
     *  -----------------------------------------------------------------------
     */
    override fun onBindViewHolder(holder: VH, position: Int){
        // Obtenemos el objeto Actividades de esa posición
        val item = items[position]

        //Actualizamos la fila con los datos
        holder.tvRvActividad.text = "${item.actividad}:"
        holder.tvRvTiempo.text = "${item.duracion} min"
    }

    /**
     * Indica al RecyclerView cuántos elementos tiene que mostrar
     * El RecyclerView llama a este metodo automáticamente para saber cuántas filas debe pintar
     */
    override fun getItemCount(): Int = items.size

    /**
     * Metodo para actualizar la lista de datos del RecyclerView
     * Se suele llamar cuando llegan datos nuevos
     */
    fun submitList(newItems: List<Actividades>) {
        // Vacía la lista actual que usa el Adapter
        // Esto elimina los datos antiguos
        items.clear()

        // Añade todos los elementos nuevos a la lista
        items.addAll(newItems)

        // Notifica al RecyclerView que los datos han cambiado
        // Obliga a redibujar la lista completa
        notifyDataSetChanged()
    }

}























