package com.example.lab2_20223806;

import android.content.Intent;
import android.os.Bundle;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.lab2_20223806.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CREAR = 1;
    private static final int REQUEST_EDITAR = 2;

    private ActivityMainBinding binding;
    private List<Equipo> listaEquipos = new ArrayList<>();
    private List<Equipo> listaFiltrada = new ArrayList<>();
    private EquipoAdapter adapter;
    private ActionMode actionMode;
    private int posicionSeleccionada = -1;

    // Filtros seleccionados
    private String filtroTipo = "Todos";
    private String filtroEstado = "Todos";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Toolbar
        setSupportActionBar(binding.toolbar);

        // RecyclerView
        adapter = new EquipoAdapter(this, listaFiltrada, position -> {
            posicionSeleccionada = position;
            if (actionMode == null) {
                actionMode = startActionMode(actionModeCallback);
            }
        });
        binding.recyclerViewEquipos.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewEquipos.setAdapter(adapter);

        // FAB
        binding.fabAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(this, EquipoFormActivity.class);
            intent.putExtra("modo", "crear");
            startActivityForResult(intent, REQUEST_CREAR);
        });

        // Spinners de filtro
        configurarSpinnersFiltro();

        // Actualizar vista
        actualizarVista();
    }

    private void configurarSpinnersFiltro() {
        // Tipos
        List<String> tipos = new ArrayList<>();
        tipos.add("Todos");
        tipos.add("Multímetro");
        tipos.add("OTDR");
        tipos.add("Medidor de potencia");
        tipos.add("Analizador de espectro");
        tipos.add("Pinza amperimétrica");

        ArrayAdapter<String> adapterTipo = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, tipos);
        adapterTipo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerFiltroTipo.setAdapter(adapterTipo);

        // Estados
        List<String> estados = new ArrayList<>();
        estados.add("Todos");
        estados.add("Operativo");
        estados.add("En mantenimiento");
        estados.add("Fuera de servicio");

        ArrayAdapter<String> adapterEstado = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, estados);
        adapterEstado.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerFiltroEstado.setAdapter(adapterEstado);

        // Listeners
        binding.spinnerFiltroTipo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filtroTipo = tipos.get(position);
                aplicarFiltros();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        binding.spinnerFiltroEstado.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filtroEstado = estados.get(position);
                aplicarFiltros();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void aplicarFiltros() {
        listaFiltrada.clear();
        for (Equipo e : listaEquipos) {
            boolean coincideTipo = filtroTipo.equals("Todos") || e.getTipo().equals(filtroTipo);
            boolean coincideEstado = filtroEstado.equals("Todos") || e.getEstado().equals(filtroEstado);
            if (coincideTipo && coincideEstado) {
                listaFiltrada.add(e);
            }
        }
        adapter.notifyDataSetChanged();
        actualizarVista();
    }

    private void actualizarVista() {
        if (listaFiltrada.isEmpty()) {
            binding.tvSinRegistros.setVisibility(View.VISIBLE);
            binding.recyclerViewEquipos.setVisibility(View.GONE);
        } else {
            binding.tvSinRegistros.setVisibility(View.GONE);
            binding.recyclerViewEquipos.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_refresh) {
            // Resetear filtros
            filtroTipo = "Todos";
            filtroEstado = "Todos";
            binding.spinnerFiltroTipo.setSelection(0);
            binding.spinnerFiltroEstado.setSelection(0);
            aplicarFiltros();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Context Action Bar
    private ActionMode.Callback actionModeCallback = new ActionMode.Callback() {
        @Override
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            MenuInflater inflater = mode.getMenuInflater();
            inflater.inflate(R.menu.menu_context, menu);
            return true;
        }

        @Override
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            return false;
        }

        @Override
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            if (posicionSeleccionada < 0 || posicionSeleccionada >= listaFiltrada.size()) return false;
            Equipo equipoSeleccionado = listaFiltrada.get(posicionSeleccionada);

            if (item.getItemId() == R.id.action_editar) {
                mode.finish();
                Intent intent = new Intent(MainActivity.this, EquipoFormActivity.class);
                intent.putExtra("modo", "editar");
                intent.putExtra("codigo", equipoSeleccionado.getCodigo());
                intent.putExtra("nombre", equipoSeleccionado.getNombre());
                intent.putExtra("tipo", equipoSeleccionado.getTipo());
                intent.putExtra("estado", equipoSeleccionado.getEstado());
                intent.putExtra("observaciones", equipoSeleccionado.getObservaciones());
                startActivityForResult(intent, REQUEST_EDITAR);
                return true;

            } else if (item.getItemId() == R.id.action_eliminar) {
                mode.finish();
                new AlertDialog.Builder(MainActivity.this)
                        .setMessage("¿Está seguro que desea eliminar este equipo?")
                        .setPositiveButton("ACEPTAR", (dialog, which) -> {
                            // Buscar en lista original por código y eliminar
                            listaEquipos.removeIf(e -> e.getCodigo().equals(equipoSeleccionado.getCodigo()));
                            aplicarFiltros();
                            Toast.makeText(MainActivity.this, "Equipo eliminado", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("CANCELAR", null)
                        .show();
                return true;
            }
            return false;
        }

        @Override
        public void onDestroyActionMode(ActionMode mode) {
            actionMode = null;
            posicionSeleccionada = -1;
        }
    };

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            String codigo = data.getStringExtra("codigo");
            String nombre = data.getStringExtra("nombre");
            String tipo = data.getStringExtra("tipo");
            String estado = data.getStringExtra("estado");
            String observaciones = data.getStringExtra("observaciones");

            Equipo equipo = new Equipo(codigo, nombre, tipo, estado, observaciones);

            if (requestCode == REQUEST_CREAR) {
                listaEquipos.add(equipo);
            } else if (requestCode == REQUEST_EDITAR) {
                // Buscar por código y reemplazar
                for (int i = 0; i < listaEquipos.size(); i++) {
                    if (listaEquipos.get(i).getCodigo().equals(codigo)) {
                        listaEquipos.set(i, equipo);
                        break;
                    }
                }
            }
            aplicarFiltros();
        }
    }
}