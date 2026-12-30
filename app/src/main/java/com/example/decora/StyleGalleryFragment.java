package com.example.decora;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class StyleGalleryFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        GridView grid = (GridView) inflater.inflate(R.layout.fragment_style_gallery, container, false);

        // Internal data source: string-array resources
        String[] names = getResources().getStringArray(R.array.design_styles);
        String[] descriptions = getResources().getStringArray(R.array.style_descriptions);

        grid.setAdapter(new StyleAdapter(names, descriptions));
        grid.setOnItemClickListener((parent, view, position, id) ->
                ((DashboardActivity) requireActivity()).openCreateWithStyle(names[position]));
        return grid;
    }

    private static class StyleAdapter extends BaseAdapter {
        private final String[] names, descriptions;

        StyleAdapter(String[] names, String[] descriptions) {
            this.names = names;
            this.descriptions = descriptions;
        }

        @Override public int getCount() { return names.length; }
        @Override public Object getItem(int position) { return names[position]; }
        @Override public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView;
            if (v == null) {
                v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_style, parent, false);
            }
            v.findViewById(R.id.viewColor).setBackgroundColor(StyleUtils.colorFor(names[position]));
            ((TextView) v.findViewById(R.id.tvStyleName)).setText(names[position]);
            ((TextView) v.findViewById(R.id.tvStyleDesc)).setText(descriptions[position]);
            return v;
        }
    }
}