package com.example.segundapruebaandroid_vanessagonzalez;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ListarActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private ListView listView;
    private Button btnAgregar;
    private List<Estudiante> listaEstudiantes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listar);

        db = FirebaseFirestore.getInstance();
        listView = findViewById(R.id.listViewEstudiantes);
        btnAgregar = findViewById(R.id.btnAgregar);

        listaEstudiantes = new ArrayList<>();

        btnAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ListarActivity.this, AgregarActivity.class);
                startActivity(intent);
            }
        });

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                Estudiante est = listaEstudiantes.get(position);
                Intent intent = new Intent(ListarActivity.this, VerActivity.class);
                intent.putExtra("ID_ESTUDIANTE", est.getId());
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarEstudiantes();
    }

    private void cargarEstudiantes() {
        db.collection("estudiantes")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    listaEstudiantes.clear();
                    ArrayList<String> nombres = new ArrayList<>();

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String id = document.getId();
                        String nombre = document.getString("nombre");
                        String descripcion = document.getString("descripcion");

                        Estudiante estudiante = new Estudiante(id, nombre, descripcion);
                        listaEstudiantes.add(estudiante);
                        nombres.add(nombre);
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_list_item_1,
                            nombres
                    );

                    listView.setAdapter(adapter);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al cargar estudiantes: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
