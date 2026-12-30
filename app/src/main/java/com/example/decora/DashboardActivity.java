package com.example.decora;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;

import android.view.Menu;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;import android.view.Menu;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class DashboardActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navView;
    private MaterialToolbar toolbar;
    private String name, email;
    private ActionBarDrawerToggle toggle;
    private int currentSectionId = R.id.nav_home;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        name = getIntent().getStringExtra("name");
        email = getIntent().getStringExtra("email");
        if (name == null) name = "User";
        if (email == null) email = "";

        // Data source: create the database and add sample designs once per user
        DesignDbHelper.getInstance(this).seedSamplesIfNeeded(email);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        navView = findViewById(R.id.navView);

         toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        toggle.setToolbarNavigationClickListener(v -> openSection(R.id.nav_home));

        navView.setNavigationItemSelectedListener(this);

        View header = navView.getHeaderView(0);
        ((TextView) header.findViewById(R.id.tvNavName)).setText(name);
        ((TextView) header.findViewById(R.id.tvNavEmail)).setText(email);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (currentSectionId != R.id.nav_home) {
                    openSection(R.id.nav_home);       // go back to Home first
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();   // exit the app
                }
            }
        });

        if (savedInstanceState == null) {
            openSection(R.id.nav_home);
        }
    }

    // Called by the drawer and by the Home cards
    public void openSection(int menuId) {
        navView.setCheckedItem(menuId);
        loadSection(menuId);
    }

    private void updateToolbarIcon(int sectionId) {
        currentSectionId = sectionId;
        // true = hamburger icon (Home), false = back arrow (other pages)
        toggle.setDrawerIndicatorEnabled(sectionId == R.id.nav_home);
    }

    // ---------- OPTIONS MENU (toolbar) ----------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }


    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_new_design) {
            openSection(R.id.nav_create);
            return true;
        } else if (id == R.id.action_about) {
            showAbout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAbout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.menu_about)
                .setMessage(R.string.about_message)
                .setPositiveButton(R.string.btn_close, null)
                .show();
    }

    public void openCreateWithStyle(String style) {
        navView.setCheckedItem(R.id.nav_create);
        toolbar.setTitle(R.string.nav_create);
        updateToolbarIcon(R.id.nav_create);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, CreateDesignFragment.newInstance(style))
                .commit();
        Toast.makeText(this, getString(R.string.msg_style_selected, style), Toast.LENGTH_SHORT).show();
    }

    private void loadSection(int id) {
        Fragment fragment;
        String title;
        if (id == R.id.nav_home) {
            fragment = HomeFragment.newInstance(name);
            title = getString(R.string.nav_home);
        } else if (id == R.id.nav_create) {
            title = getString(R.string.nav_create);
            fragment = CreateDesignFragment.newInstance(null);
        } else if (id == R.id.nav_designs) {
            title = getString(R.string.module_designs);
            fragment = DesignsFragment.newInstance(0);
        } else {
            title = getString(R.string.module_inspiration);
            fragment = DesignsFragment.newInstance(2);
        }
        toolbar.setTitle(title);
        updateToolbarIcon(id);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    public void openProfile() {
        Intent intent = new Intent(this, ProfileActivity.class);
        intent.putExtra("name", name);
        intent.putExtra("email", email);
        startActivity(intent);
    }

    private void logout() {
        new SessionManager(this).logout();
        Toast.makeText(this, R.string.msg_logged_out, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        boolean keepChecked = true;

        if (id == R.id.nav_profile) {
            openProfile();
            keepChecked = false;
        } else if (id == R.id.nav_logout) {
            logout();
            keepChecked = false;
        } else {
            loadSection(id);
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return keepChecked;
    }
}