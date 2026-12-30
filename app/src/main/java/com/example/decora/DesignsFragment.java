package com.example.decora;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class DesignsFragment extends Fragment {

    public static DesignsFragment newInstance(int startTab) {
        DesignsFragment f = new DesignsFragment();
        Bundle b = new Bundle();
        b.putInt("startTab", startTab);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_designs, container, false);

        TabLayout tabLayout = v.findViewById(R.id.tabLayout);
        ViewPager2 pager = v.findViewById(R.id.viewPager);

        pager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                switch (position) {
                    case 0:  return DesignListFragment.newInstance(false);
                    case 1:  return DesignListFragment.newInstance(true);
                    default: return new StyleGalleryFragment();
                }
            }

            @Override
            public int getItemCount() { return 3; }
        });

        String[] titles = {
                getString(R.string.tab_all),
                getString(R.string.tab_favorites),
                getString(R.string.tab_inspiration)};
        new TabLayoutMediator(tabLayout, pager, (tab, pos) -> tab.setText(titles[pos])).attach();

        int start = getArguments() != null ? getArguments().getInt("startTab", 0) : 0;
        pager.setCurrentItem(start, false);
        return v;
    }
}