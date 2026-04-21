package com.example.lab2_20223806;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab2_20223806.databinding.ItemEquipoBinding;

import java.util.List;

public class EquipoAdapter extends RecyclerView.Adapter<EquipoAdapter.EquipoViewHolder> {

    public interface OnItemLongClickListener {
        void onItemLongClick(int position);
    }

    private List<Equipo> equipos;
    private Context context;
    private OnItemLongClickListener longClickListener;

    public EquipoAdapter(Context context, List<Equipo> equipos, OnItemLongClickListener longClickListener) {
        this.context = context;
        this.equipos = equipos;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public EquipoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEquipoBinding binding = ItemEquipoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new EquipoViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull EquipoViewHolder holder, int position) {
        Equipo equipo = equipos.get(position);
        holder.binding.tvCodigo.setText("Código: " + equipo.getCodigo());
        holder.binding.tvNombre.setText("Nombre del equipo: " + equipo.getNombre());
        holder.binding.tvTipo.setText("Tipo de equipo: " + equipo.getTipo());
        holder.binding.tvEstado.setText("Estado: " + equipo.getEstado());

        // Color según estado
        switch (equipo.getEstado()) {
            case "Operativo":
                holder.binding.tvEstado.setTextColor(Color.parseColor("#4CAF50")); // verde
                break;
            case "En mantenimiento":
                holder.binding.tvEstado.setTextColor(Color.parseColor("#FFC107")); // amarillo
                break;
            case "Fuera de servicio":
                holder.binding.tvEstado.setTextColor(Color.parseColor("#F44336")); // rojo
                break;
        }

        // Long press
        holder.itemView.setOnLongClickListener(v -> {
            longClickListener.onItemLongClick(holder.getAdapterPosition());
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return equipos.size();
    }

    public static class EquipoViewHolder extends RecyclerView.ViewHolder {
        ItemEquipoBinding binding;

        public EquipoViewHolder(ItemEquipoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}