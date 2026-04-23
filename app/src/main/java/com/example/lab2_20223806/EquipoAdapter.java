package com.example.lab2_20223806;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

public class EquipoAdapter extends BaseAdapter {

    private Context context;
    private List<Equipo> equipos;

    public EquipoAdapter(Context context, List<Equipo> equipos) {
        this.context = context;
        this.equipos = equipos;
    }

    @Override
    public int getCount() {
        return equipos.size();
    }

    @Override
    public Object getItem(int position) {
        return equipos.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_equipo, parent, false);
        }

        Equipo equipo = equipos.get(position);

        TextView tvCodigo = convertView.findViewById(R.id.tvCodigo);
        TextView tvNombre = convertView.findViewById(R.id.tvNombre);
        TextView tvTipo = convertView.findViewById(R.id.tvTipo);
        TextView tvEstado = convertView.findViewById(R.id.tvEstado);

        tvCodigo.setText("Código: " + equipo.getCodigo());
        tvNombre.setText("Nombre del equipo: " + equipo.getNombre());
        tvTipo.setText("Tipo de equipo: " + equipo.getTipo());
        tvEstado.setText("Estado: " + equipo.getEstado());

        // Color según estado
        switch (equipo.getEstado()) {
            case "Operativo":
                tvEstado.setTextColor(Color.parseColor("#4CAF50")); // verde
                break;
            case "En mantenimiento":
                tvEstado.setTextColor(Color.parseColor("#FFC107")); // amarillo
                break;
            case "Fuera de servicio":
                tvEstado.setTextColor(Color.parseColor("#F44336")); // rojo
                break;
        }

        return convertView;
    }
}