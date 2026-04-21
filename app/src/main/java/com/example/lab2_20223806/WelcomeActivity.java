package com.example.lab2_20223806;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab2_20223806.databinding.ActivityWelcomeBinding;

public class WelcomeActivity extends AppCompatActivity {

    private ActivityWelcomeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWelcomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnIngresar.setOnClickListener(v -> {
            String codigo = binding.etCodigoPUCP.getText().toString().trim();
            String nombre = binding.etNombre.getText().toString().trim();

            // Validar que ambos campos estén llenos
            if (TextUtils.isEmpty(codigo)) {
                Toast.makeText(this, "Ingresa tu código PUCP", Toast.LENGTH_SHORT).show();
                return;
            }

            if (TextUtils.isEmpty(nombre)) {
                Toast.makeText(this, "Ingresa tu nombre y apellidos", Toast.LENGTH_SHORT).show();
                return;
            }

            // Verificar conexión a Internet
            if (hayConexionInternet()) {
                // Pasar los datos a MainActivity
                Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
                intent.putExtra("codigo", codigo);
                intent.putExtra("nombre", nombre);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this,
                        "Sin conexión a Internet.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private boolean hayConexionInternet() {
        ConnectivityManager cm = (ConnectivityManager)
                getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        android.net.Network network = cm.getActiveNetwork();
        if (network == null) return false;
        NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
        return capabilities != null && (
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        );
    }
}