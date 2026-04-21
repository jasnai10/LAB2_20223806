package com.example.lab2_20223806;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.lab2_20223806.databinding.ActivityEquipoFormBinding;

import java.util.Arrays;
import java.util.List;

public class EquipoFormActivity extends AppCompatActivity {

    private ActivityEquipoFormBinding binding;
    private String modo;
    private List<String> tipos = Arrays.asList(
            "Multímetro", "OTDR", "Medidor de potencia",
            "Analizador de espectro", "Pinza amperimétrica"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEquipoFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Toolbar
        setSupportActionBar(binding.toolbarForm);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Spinner tipos
        ArrayAdapter<String> adapterTipo = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, tipos);
        adapterTipo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerTipo.setAdapter(adapterTipo);

        // Obtener modo
        modo = getIntent().getStringExtra("modo");

        if ("editar".equals(modo)) {
            // Cambiar título
            binding.toolbarForm.setTitle("Actualizar equipo");

            // Cargar datos
            binding.etCodigo.setText(getIntent().getStringExtra("codigo"));
            binding.etNombreEquipo.setText(getIntent().getStringExtra("nombre"));
            binding.etObservaciones.setText(getIntent().getStringExtra("observaciones"));

            // Seleccionar tipo en spinner
            String tipo = getIntent().getStringExtra("tipo");
            int tipoIndex = tipos.indexOf(tipo);
            if (tipoIndex >= 0) binding.spinnerTipo.setSelection(tipoIndex);

            // Seleccionar estado en RadioGroup
            String estado = getIntent().getStringExtra("estado");
            if ("Operativo".equals(estado)) binding.rbOperativo.setChecked(true);
            else if ("En mantenimiento".equals(estado)) binding.rbMantenimiento.setChecked(true);
            else if ("Fuera de servicio".equals(estado)) binding.rbFueraServicio.setChecked(true);

            // Deshabilitar campos no editables
            binding.etCodigo.setEnabled(false);
            binding.etCodigo.setAlpha(0.5f);
            binding.spinnerTipo.setEnabled(false);
            binding.spinnerTipo.setAlpha(0.5f);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_form, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        } else if (item.getItemId() == R.id.action_guardar) {
            guardarEquipo();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void guardarEquipo() {
        String codigo = binding.etCodigo.getText().toString().trim();
        String nombre = binding.etNombreEquipo.getText().toString().trim();
        String tipo = binding.spinnerTipo.getSelectedItem().toString();
        String observaciones = binding.etObservaciones.getText().toString().trim();

        // Validaciones
        if (TextUtils.isEmpty(codigo)) {
            Toast.makeText(this, "Ingresa el código del equipo", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(nombre)) {
            Toast.makeText(this, "Ingresa el nombre del equipo", Toast.LENGTH_SHORT).show();
            return;
        }

        // Estado seleccionado
        String estado;
        int radioId = binding.radioGroupEstado.getCheckedRadioButtonId();
        if (radioId == R.id.rbOperativo) estado = "Operativo";
        else if (radioId == R.id.rbMantenimiento) estado = "En mantenimiento";
        else estado = "Fuera de servicio";

        String mensaje = "editar".equals(modo)
                ? "¿Está seguro que desea actualizar este equipo?"
                : "¿Está seguro que desea registrar este equipo?";

        new AlertDialog.Builder(this)
                .setMessage(mensaje)
                .setPositiveButton("ACEPTAR", (dialog, which) -> {
                    Intent result = new Intent();
                    result.putExtra("codigo", codigo);
                    result.putExtra("nombre", nombre);
                    result.putExtra("tipo", tipo);
                    result.putExtra("estado", estado);
                    result.putExtra("observaciones", observaciones);
                    setResult(RESULT_OK, result);
                    finish();
                })
                .setNegativeButton("CANCELAR", null)
                .show();
    }
}