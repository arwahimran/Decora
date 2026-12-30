package com.example.decora;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import android.view.ContextMenu;

public class DesignAdapter extends RecyclerView.Adapter<DesignAdapter.VH> {

    public interface Listener {
        void onClick(Design design);
        void onFavoriteToggle(Design design, int position);
        void onMore(View anchor, Design design, int position);
        void onCreateContextMenu(ContextMenu menu, Design design, int position);
    }

    private final List<Design> items = new ArrayList<>();
    private final Listener listener;

    public DesignAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Design> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    public Design getItem(int position) { return items.get(position); }

    public void removeAt(int position) {
        items.remove(position);
        notifyItemRemoved(position);
    }

    public void changedAt(int position) { notifyItemChanged(position); }

    @Override
    public int getItemCount() { return items.size(); }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_design, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Design d = items.get(position);

        h.tvTitle.setText(d.title);
        String date = DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(d.createdAt));
        h.tvMeta.setText(d.style + "  •  " + date);
        h.tvPrompt.setText(d.prompt);
        h.btnFav.setImageResource(d.favorite ? R.drawable.ic_star : R.drawable.ic_star_border);

        Bitmap bmp = ImageUtils.loadThumbnail(d.resultUri, 300);
        if (bmp != null) {
            h.imgThumb.setPadding(0, 0, 0, 0);
            h.imgThumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            h.imgThumb.setBackgroundColor(Color.TRANSPARENT);
            h.imgThumb.clearColorFilter();
            h.imgThumb.setImageBitmap(bmp);
        } else {
            // Sample design: coloured block with an icon
            int pad = (int) (28 * h.itemView.getResources().getDisplayMetrics().density);
            h.imgThumb.setPadding(pad, pad, pad, pad);
            h.imgThumb.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            h.imgThumb.setBackgroundColor(StyleUtils.colorFor(d.style));
            h.imgThumb.setImageResource(R.drawable.ic_designs);
            h.imgThumb.setColorFilter(Color.WHITE);
        }

        h.itemView.setOnClickListener(v -> listener.onClick(d));
        h.btnFav.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onFavoriteToggle(items.get(pos), pos);
        });
        h.btnMore.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onMore(v, items.get(pos), pos);
        });
        h.itemView.setOnCreateContextMenuListener((menu, v, info) -> {
            int pos = h.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onCreateContextMenu(menu, items.get(pos), pos);
        });
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView imgThumb, btnFav, btnMore;
        final TextView tvTitle, tvMeta, tvPrompt;

        VH(@NonNull View v) {
            super(v);
            imgThumb = v.findViewById(R.id.imgThumb);
            btnFav = v.findViewById(R.id.btnFav);
            btnMore = v.findViewById(R.id.btnMore);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvMeta = v.findViewById(R.id.tvMeta);
            tvPrompt = v.findViewById(R.id.tvPrompt);
        }
    }
}