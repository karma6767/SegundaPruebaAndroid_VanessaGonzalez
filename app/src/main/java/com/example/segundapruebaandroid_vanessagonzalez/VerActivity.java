package com.example.segundapruebaandroid_vanessagonzalez;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class VerActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String idEstudiante;

    private TextView txtCodigo;
    private TextView txtNombre;
    private TextView txtDescripcion;
    private Button btnEditar;
    private Button btnEliminar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver);

        db = FirebaseFirestore.getInstance();

        txtCodigo = findViewById(R.id.txtCodigo);
        txtNombre = findViewById(R.id.txtNombre);
        txtDescripcion = findViewById(R.id.txtDescripcion);
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);

        idEstudiante = getIntent().getStringExtra("ID_ESTUDIANTE");

        if (idEstudiante == null || idEstudiante.isEmpty()) {
            Toast.makeText(this, "Error: ID inválido", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        cargarEstudiante();

        btnEditar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(VerActivity.this, EditarActivity.class);
                intent.putExtra("ID_ESTUDIANTE", idEstudiante);
                startActivity(intent);
            }
        });

        btnEliminar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                eliminarEstudiante();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarEstudiante();
    }

    private void cargarEstudiante() {
        db.collection("estudiantes").document(idEstudiante)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String nombre = documentSnapshot.getString("nombre");
                        String descripcion = documentSnapshot.getString("descripcion");

                        txtCodigo.setText("ID: " + idEstudiante);
                        txtNombre.setText("Nombre: " + nombre);
                        txtDescripcion.setText("Descripción: " + descripcion);
                    } else {
                        Toast.makeText(this, "Estudiante no encontrado", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al cargar estudiante: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    private void eliminarEstudiante() {
        db.collection("estudiantes").document(idEstudiante)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(VerActivity.this, "Estudiante eliminado", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(VerActivity.this, ListarActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(VerActivity.this, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
