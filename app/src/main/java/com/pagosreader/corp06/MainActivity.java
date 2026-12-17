package com.pagosreader.corp06;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.pagosreader.corp06.fragments.DestinosFragment;
import com.pagosreader.corp06.fragments.DetectoresFragment;
import com.pagosreader.corp06.fragments.InicioFragment;
import com.pagosreader.corp06.fragments.PagosFragment;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView nav = findViewById(R.id.bottom_nav);
        nav.setOnItemSelectedListener(item -> {
            Fragment f;
            int id = item.getItemId();
            if (id == R.id.nav_inicio) f = new InicioFragment();
            else if (id == R.id.nav_detectores) f = new DetectoresFragment();
            else if (id == R.id.nav_pagos) f = new PagosFragment();
            else f = new DestinosFragment();

            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, f).commit();
            return true;
        });

        if (savedInstanceState == null) {
            nav.setSelectedItemId(R.id.nav_inicio);
        }
    }
}