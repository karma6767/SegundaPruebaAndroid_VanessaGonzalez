package com.example.segundapruebaandroid_vanessagonzalez;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Map;

public class AgregarActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private EditText edtNombre;
    private EditText edtDescripcion;
    private Button btnGuardar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar);

        db = FirebaseFirestore.getInstance();
        edtNombre = findViewById(R.id.edtNombre);
        edtDescripcion = findViewById(R.id.edtDescripcion);
        btnGuardar = findViewById(R.id.btnGuardar);

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String nombre = edtNombre.getText().toString().trim();
                String descripcion = edtDescripcion.getText().toString().trim();

                if (nombre.isEmpty() || descripcion.isEmpty()) {
                    Toast.makeText(AgregarActivity.this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                } else {
                    agregarEstudianteFirestore(nombre, descripcion);
                }
            }
        });
    }

    private void agregarEstudianteFirestore(String nombre, String descripcion) {
        Map<String, Object> estudiante = new HashMap<>();
        estudiante.put("nombre", nombre);
        estudiante.put("descripcion", descripcion);

        db.collection("estudiantes")
                .add(estudiante)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(AgregarActivity.this, "Estudiante agregado", Toast.LENGTH_SHORT).show();
                    edtNombre.setText("");
                    edtDescripcion.setText("");
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AgregarActivity.this, "Error al agregar estudiante: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
