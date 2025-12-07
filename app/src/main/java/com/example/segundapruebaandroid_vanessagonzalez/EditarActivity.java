package com.example.segundapruebaandroid_vanessagonzalez;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditarActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private EditText edtNombre;
    private EditText edtDescripcion;
    private Button btnGuardarCambios;
    private String idEstudiante;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar);

        db = FirebaseFirestore.getInstance();
        edtNombre = findViewById(R.id.edtNombreEditar);
        edtDescripcion = findViewById(R.id.edtDescripcionEditar);
        btnGuardarCambios = findViewById(R.id.btnGuardarCambios);

        idEstudiante = getIntent().getStringExtra("ID_ESTUDIANTE");

        if (idEstudiante == null || idEstudiante.isEmpty()) {
            Toast.makeText(this, "ID inválido", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        cargarEstudiante();

        btnGuardarCambios.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String nuevoNombre = edtNombre.getText().toString().trim();
                String nuevaDescripcion = edtDescripcion.getText().toString().trim();

                if (nuevoNombre.isEmpty() || nuevaDescripcion.isEmpty()) {
                    Toast.makeText(EditarActivity.this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                } else {
                    actualizarEstudiante(nuevoNombre, nuevaDescripcion);
                }
            }
        });
    }

    private void cargarEstudiante() {
        db.collection("estudiantes").document(idEstudiante)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String nombre = documentSnapshot.getString("nombre");
                        String descripcion = documentSnapshot.getString("descripcion");

                        edtNombre.setText(nombre);
                        edtDescripcion.setText(descripcion);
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

    private void actualizarEstudiante(String nuevoNombre, String nuevaDescripcion) {
        Map<String, Object> datosActualizados = new HashMap<>();
        datosActualizados.put("nombre", nuevoNombre);
        datosActualizados.put("descripcion", nuevaDescripcion);

        db.collection("estudiantes").document(idEstudiante)
                .update(datosActualizados)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(EditarActivity.this, "Estudiante actualizado", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(EditarActivity.this, "Error al actualizar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
