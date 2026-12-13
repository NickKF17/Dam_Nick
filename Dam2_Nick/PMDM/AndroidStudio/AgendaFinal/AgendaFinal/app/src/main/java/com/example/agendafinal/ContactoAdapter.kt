package com.example.agendafinal

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.agendafinal.databinding.ItemContactoBinding

/*
 * ============================================================
 *  ADAPTADOR DEL RECYCLERVIEW
 * ============================================================
 * Un RecyclerView es una lista eficiente: solo crea las filas que se ven en
 * pantalla y las "recicla" al hacer scroll.
 *
 * El ADAPTADOR es quien le dice al RecyclerView:
 *   - cuántos elementos hay            -> getItemCount()
 *   - cómo es el dibujo de cada fila   -> onCreateViewHolder()
 *   - qué datos poner en cada fila     -> onBindViewHolder()
 *
 * "onClick" es una función que nos pasa la Activity: se ejecuta al pulsar una fila.
 */
class ContactoAdapter(
    private val onClick: (ContactoCompleto) -> Unit
) : RecyclerView.Adapter<ContactoAdapter.ContactoViewHolder>() {

    // La lista que se está mostrando ahora mismo. Empieza vacía.
    private var lista: List<ContactoCompleto> = emptyList()

    // Un ViewHolder "sujeta" las vistas de UNA fila (item_contacto.xml).
    // Gracias a ViewBinding accedemos a ellas por su nombre (binding.tvNombre...)
    // sin tener que usar findViewById.
    class ContactoViewHolder(val binding: ItemContactoBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Se llama cuando el RecyclerView necesita CREAR una fila nueva.
    // "inflate" convierte el archivo XML en una vista real.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactoViewHolder {
        val binding = ItemContactoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ContactoViewHolder(binding)
    }

    // Se llama para RELLENAR una fila con los datos del contacto que está en "position".
    override fun onBindViewHolder(holder: ContactoViewHolder, position: Int) {
        val completo = lista[position]

        // Nombre + apellidos (trim() quita espacios sobrantes si no hay apellidos)
        holder.binding.tvNombre.text =
            "${completo.contacto.nombre} ${completo.contacto.apellidos}".trim()

        // Mostramos el primer teléfono si tiene alguno; si no, lo ocultamos.
        val primero = completo.telefonos.firstOrNull()
        if (primero != null) {
            holder.binding.tvTelefono.text = "${primero.numero} (${primero.etiqueta})"
            holder.binding.tvTelefono.visibility = android.view.View.VISIBLE
        } else {
            holder.binding.tvTelefono.visibility = android.view.View.GONE
        }

        // Al pulsar toda la fila, avisamos a la Activity.
        holder.binding.root.setOnClickListener { onClick(completo) }
    }

    // Cuántas filas hay en total.
    override fun getItemCount(): Int = lista.size

    // La Activity llama a esta función cuando llega una lista nueva.
    // notifyDataSetChanged() le dice al RecyclerView: "redibuja todo".
    // (Es lo más simple. Para listas enormes se usaría DiffUtil, que es más fino.)
    fun actualizarLista(nueva: List<ContactoCompleto>) {
        lista = nueva
        notifyDataSetChanged()
    }
}
