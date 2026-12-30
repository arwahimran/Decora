package com.example.decora;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {

    public static HomeFragment newInstance(String name) {
        HomeFragment f = new HomeFragment();
        Bundle b = new Bundle();
        b.putString("name", name);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home, container, false);

        String name = getArguments() != null ? getArguments().getString("name", "User") : "User";
        ((TextView) v.findViewById(R.id.tvGreeting)).setText(getString(R.string.greeting, name));

        DashboardActivity host = (DashboardActivity) requireActivity();

        View.OnClickListener createClick = x -> host.openSection(R.id.nav_create);
        v.findViewById(R.id.cardCapture).setOnClickListener(createClick);
        v.findViewById(R.id.cardUpload).setOnClickListener(createClick);
        v.findViewById(R.id.cardPrompt).setOnClickListener(createClick);

        v.findViewById(R.id.cardDesigns).setOnClickListener(x -> host.openSection(R.id.nav_designs));
        v.findViewById(R.id.cardInspiration).setOnClickListener(x -> host.openSection(R.id.nav_inspiration));
        v.findViewById(R.id.cardProfile).setOnClickListener(x -> host.openProfile());
        return v;
    }
}