package com.alejandrolopez.listilla

import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {
    class Record(var intents: Int, var nom: String)
    var records: ArrayList<Record> = ArrayList<Record>()

    lateinit var adapter: ArrayAdapter<Record>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Afegim alguns exemples
        records.add(Record(33, "Manolo"))
        records.add(Record(12, "Pepe"))
        records.add(Record(42, "Laura"))

        records.sortBy { it.intents }

        // Inicialitzem l'ArrayAdapter amb el layout pertinent
        adapter = object : ArrayAdapter<Record>(this,R.layout.fragment_list_item,records)
        {
            override fun getView(pos: Int, convertView: View?, container: ViewGroup): View {
                // getView ens construeix el layout i hi "pinta" els valors de l'element en la posició pos
                var convertView = convertView
                if (convertView == null) {
                    // inicialitzem l'element la View amb el seu layout
                    convertView = getLayoutInflater().inflate(R.layout.fragment_list_item, container, false)
                }

                // pintem imatge
                val bitmap = BitmapFactory.decodeStream( assets.open("github.png") )
                convertView.findViewById<ImageView>(R.id.imageView).setImageBitmap( bitmap )


                // "Pintem" valors (quan es refresca)
                convertView.findViewById<TextView>(R.id.nom).text = getItem(pos)?.nom
                convertView.findViewById<TextView>(R.id.intents).text = getItem(pos)?.intents.toString()
                return convertView
            }
        }

        val lv = findViewById<ListView>(R.id.recordsView)
        lv.setAdapter(adapter)

        val btn = findViewById<Button>(R.id.button)
        btn.setOnClickListener {
            showDialog()
        }
    }

    fun showDialog() {
        val builder: AlertDialog.Builder = AlertDialog.Builder(this)
        val view = getLayoutInflater().inflate(R.layout.fragment_add_record, null)

        builder
            .setTitle("Listilla - Afegir un nou récord")
            .setPositiveButton("Desa récord") { dialog, which ->

                val name = view.findViewById<TextInputEditText>(R.id.newRecordName)
                val intents = view.findViewById<TextInputEditText>(R.id.newRecordIntents)
                    if (name.text.toString().isNotBlank() && intents.text.toString().isNotBlank()) {
                        records.add(Record(intents.text.toString().toInt(), name.text.toString()))
                        Toast.makeText(this, "Record desat correctament", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        records.sortBy { it.intents }
                        adapter.notifyDataSetChanged()
                    }
                    Toast.makeText(this, "Record no serà desat", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
            }
            .setNegativeButton("No desar") { dialog, which -> dialog.dismiss()}
            .setMessage("Introdueix un nou récord")
            .setView(view)

        val alert: AlertDialog = builder.create()
        alert.show()
    }
}