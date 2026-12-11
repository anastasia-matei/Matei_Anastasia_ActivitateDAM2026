package com.example.laborator4task;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FavoriteActivity extends AppCompatActivity {

    private ListView lvFavorite;
    private List<MasinaAuto> listaFavorite = new ArrayList<>();
    private MasinaAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_favorite);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        lvFavorite = findViewById(R.id.lv_favorite);

        incarcaFavoriteDinSharedPreferences();

        adapter = new MasinaAdapter(listaFavorite, getApplicationContext(), R.layout.item_masina);
        lvFavorite.setAdapter(adapter);
    }

    private void incarcaFavoriteDinSharedPreferences(){


        listaFavorite.clear();
        SharedPreferences sp = getSharedPreferences("FavoriteMasiniPrefs", MODE_PRIVATE);



        // iau toate perechile cheie-valoare salvate in fisier
        Map<String, ?> toateIntrari = sp.getAll();


        for (Object valoare : toateIntrari.values()) {
            if (valoare instanceof String) {
                String[] parts = ((String) valoare).split(";");
                if (parts.length == 12) {
                    int id = Integer.parseInt(parts[0]);
                    String marca = parts[1];
                    String model = parts[2];
                    double pret = Double.parseDouble(parts[3]);
                    int an = Integer.parseInt(parts[4]);
                    int putere = Integer.parseInt(parts[5]);
                    String combustibil = parts[6];
                    boolean esteElectrica = Boolean.parseBoolean(parts[7]);
                    boolean areGarantie = Boolean.parseBoolean(parts[8]);
                    String culoare = parts[9];
                    String dataITP = parts[10];
                    float rating = Float.parseFloat(parts[11]);

                    MasinaAuto m = new MasinaAuto(model, pret, areGarantie, combustibil,
                            marca, rating, esteElectrica, putere, dataITP, culoare, an);
                    m.setId(id);
                    listaFavorite.add(m);
                }
            }
        }
        if (listaFavorite.isEmpty()) {
            Toast.makeText(this, "Nu ai nicio masina salvata la favorite!", Toast.LENGTH_SHORT).show();
        }
    }
    }
