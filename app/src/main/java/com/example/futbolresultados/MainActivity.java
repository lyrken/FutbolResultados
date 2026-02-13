package com.example.futbolresultados;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;


import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;



public class MainActivity extends AppCompatActivity {
    EditText etEquipoA, etGolesA, etEquipoB, etGolesB;
    Button btnGrabar;
    TextView tvResultadosBD;
    DatabaseReference mDatabase;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. Vincular
        etEquipoA = findViewById(R.id.etEquipoA);
        etGolesA = findViewById(R.id.etGolesA);
        etEquipoB = findViewById(R.id.etEquipoB);
        etGolesB = findViewById(R.id.etGolesB);
        btnGrabar = findViewById(R.id.btnGrabar);
        tvResultadosBD = findViewById(R.id.tvResultadosBD);

        // 2. Firebase
        mDatabase = FirebaseDatabase.getInstance().getReference("ResultadosFutbol");

        // 3. Botón Grabar
        btnGrabar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calcularYGuardar();
            }
        });

        // 4. Leer de la BD
        leerResultados();
    }

    private void calcularYGuardar() {
        String equipoA = etEquipoA.getText().toString().trim();
        String golesATxt = etGolesA.getText().toString().trim();
        String equipoB = etEquipoB.getText().toString().trim();
        String golesBTxt = etGolesB.getText().toString().trim();

        if (!equipoA.isEmpty() && !golesATxt.isEmpty() && !equipoB.isEmpty() && !golesBTxt.isEmpty()) {
            int golesA = Integer.parseInt(golesATxt);
            int golesB = Integer.parseInt(golesBTxt);
            String resultadoParaGuardar = "";

            // --- LÓGICA DE COMPARACIÓN ---
            if (golesA > golesB) {
                resultadoParaGuardar = "Ganador: " + equipoA;
            } else if (golesB > golesA) {
                resultadoParaGuardar = "Ganador: " + equipoB;
            } else {
                resultadoParaGuardar = "Empate (" + equipoA + " vs " + equipoB + ")";
            }

            // Guardar en Firebase
            String id = mDatabase.push().getKey();
            Partido partido = new Partido(id, resultadoParaGuardar);
            mDatabase.child(id).setValue(partido);

            Toast.makeText(this, "Guardado!", Toast.LENGTH_SHORT).show();

            // Limpiar campos
            etEquipoA.setText(""); etGolesA.setText("");
            etEquipoB.setText(""); etGolesB.setText("");
        } else {
            Toast.makeText(this, "Complete todos los datos", Toast.LENGTH_SHORT).show();
        }
    }

    private void leerResultados() {
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                StringBuilder lista = new StringBuilder();
                if (snapshot.exists()) {
                    for (DataSnapshot obj : snapshot.getChildren()) {
                        Partido p = obj.getValue(Partido.class);
                        lista.append("• ").append(p.resultadoTexto).append("\n\n");
                    }
                    tvResultadosBD.setText(lista.toString());
                } else {
                    tvResultadosBD.setText("No hay resultados registrados.");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }
}