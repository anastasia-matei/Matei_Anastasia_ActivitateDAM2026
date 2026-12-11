package com.example.laborator4task;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class AfisareArrayListMasini extends AppCompatActivity {
    private List<MasinaAuto> masiniSterseBackup = new ArrayList<>();

    private ListView lvMasini;
    private ArrayList<MasinaAuto> listaMasini;

    //pt seminar 6 - adapter personalizat:
    private int idModificat = -1;
    private MasinaAdapter adapterPersonalizat = null;
    private static final int REQUEST_CODE_EDITARE = 101;

    //pt cerinta 4
    private ArrayAdapter<MasinaAuto> adapterC4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_afisare_array_list_masini);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button btnFiltreaza = findViewById(R.id.btn_filtreaza_marca);
        btnFiltreaza.setOnClickListener(v -> {
            // Cerinta 3: selectie din baza de date pe baza unui criteriu (marca = "Audi")
            List<MasinaAuto> masiniFiltrate = MasinaDatabase.getInstance(this)
                    .getMasinaDao()
                    .getMasiniDupaMarca("Audi");

            listaMasini.clear();
            listaMasini.addAll(masiniFiltrate);
            adapterPersonalizat.notifyDataSetChanged();

            Toast.makeText(this, "Gasite in DB: " + masiniFiltrate.size() + " masini Audi", Toast.LENGTH_SHORT).show();
        });

        Button btnToate = findViewById(R.id.btn_toate_masinile);
        btnToate.setOnClickListener(v -> {
            // Reincarca toate masinile din DB
            List<MasinaAuto> toateMasinile = MasinaDatabase.getInstance(this)
                    .getMasinaDao()
                    .getAllMasini();

            listaMasini.clear();
            listaMasini.addAll(toateMasinile);
            adapterPersonalizat.notifyDataSetChanged();
        });

        Button btnStergeIeftine = findViewById(R.id.btn_sterge_ieftine);
        btnStergeIeftine.setOnClickListener(v -> {
            // 1. save in backup masinile sub 5000 inainte de stergere
            masiniSterseBackup.clear();
            List<MasinaAuto> toateInainte = MasinaDatabase.getInstance(this).getMasinaDao().getAllMasini();
            for (MasinaAuto m : toateInainte) {
                if (m.getPret() < 5000) {
                    masiniSterseBackup.add(m);
                }
            }

            // 2. sterg din DB
            MasinaDatabase.getInstance(this).getMasinaDao().deleteMasiniSubPret(5000);

            // 3. se reincarca lista pe ecran
            List<MasinaAuto> masiniRamase = MasinaDatabase.getInstance(this).getMasinaDao().getAllMasini();
            listaMasini.clear();
            listaMasini.addAll(masiniRamase);
            adapterPersonalizat.notifyDataSetChanged();

            Toast.makeText(this, "Am sters " + masiniSterseBackup.size() + " masini sub 5000 EUR!", Toast.LENGTH_SHORT).show();
        });

        Button btnUndo = findViewById(R.id.btn_undo_stergere);
        btnUndo.setOnClickListener(v -> {
            if (masiniSterseBackup.isEmpty()) {
                Toast.makeText(this, "Nu exista masini sterse de recuperat!", Toast.LENGTH_SHORT).show();
                return;
            }

            // reinsereaza in BD
            for (MasinaAuto m : masiniSterseBackup) {
                MasinaDatabase.getInstance(this).getMasinaDao().insertMasina(m);
            }
            masiniSterseBackup.clear();

            // reincarca lista pe ecran
            List<MasinaAuto> toateMasinile = MasinaDatabase.getInstance(this).getMasinaDao().getAllMasini();
            listaMasini.clear();
            listaMasini.addAll(toateMasinile);
            adapterPersonalizat.notifyDataSetChanged();

            Toast.makeText(this, "Masinile au fost aduse inapoi in DB!", Toast.LENGTH_SHORT).show();
        });


        //fac legatura cu elementul vizual listview din xml
        lvMasini = findViewById(R.id.lv_masini);


        //extrag bundleul din intent
        Bundle bundle = getIntent().getExtras();
        if(bundle !=null){
            //listaMasini=(ArrayList<MasinaAuto>) bundle.getSerializable("cheieListaMasini");
            listaMasini = bundle.getParcelableArrayList("cheieListaMasini");
        }
        if(listaMasini==null){
            listaMasini=new ArrayList<>();
        }

        List<MasinaAuto> masiniDinDB = MasinaDatabase.getInstance(this).getMasinaDao().getAllMasini();
        listaMasini.clear();//evita sa mi dubleze in fereastra cu afisare masinile din main+din bd
        listaMasini.addAll(masiniDinDB);

        //array adapter apeleaza toString pe fiecare masina din lista ca sa o afis cum am vrut eu
//        ArrayAdapter<MasinaAuto> adapter = new ArrayAdapter<>(
//                                        getApplicationContext(),
//                                        android.R.layout.simple_list_item_1,
//                                        listaMasini
//                                );
//
//        lvMasini.setAdapter(adapter);
        //am comentat mai sus ca sa pot implementa custom adapterul in seminar 6
        adapterPersonalizat = new MasinaAdapter(listaMasini, getApplicationContext(), R.layout.item_masina);
        lvMasini.setAdapter(adapterPersonalizat);


        lvMasini.setOnItemClickListener((parent, view, position, id) -> {
            idModificat = position; // Retinem pozitia masinii selectate pt editare

            Intent intentModifica = new Intent(getApplicationContext(), FormularMasina.class);
            // Trimitem obiectul selectat prin Parcelable
            intentModifica.putExtra("masina_editata", listaMasini.get(position));

            startActivityForResult(intentModifica, REQUEST_CODE_EDITARE);
        });


        //cerinta 3 - lab5
        //click scurt pe un element din ListView => afisez elem in Toast
//        lvMasini.setOnItemClickListener((parent, view, position, id) -> {
//            // 1. Extragem obiectul apăsat din listă după poziția sa (index)
//            MasinaAuto masinaSelectata = listaMasini.get(position);
//
//            // 2. Afișăm detaliile prin Toast (apelează tot toString())
//            Toast.makeText(AfisareArrayListMasini.this, masinaSelectata.toString(), Toast.LENGTH_LONG).show();
//        });



        //cerinta4 - la long click
//        lvMasini.setOnItemLongClickListener((parent,view,position, id)->{
//            MasinaAuto masinaStearsa = listaMasini.remove(position);
//            adapterPersonalizat.notifyDataSetChanged();
//
//            Toast.makeText(getApplicationContext(), "Am sters: " + masinaStearsa.getMarca(), Toast.LENGTH_SHORT).show();
//            return true;
//        });

        lvMasini.setOnItemLongClickListener((parent, view, position, id) -> {
//            MasinaAuto masinaStearsa = listaMasini.remove(position);
//            adapterPersonalizat.notifyDataSetChanged();
//
//            // Stergere din baza de date Room:
//            MasinaDatabase.getInstance(this).getMasinaDao().deleteMasina(masinaStearsa);
//
//            Toast.makeText(getApplicationContext(), "Am sters din DB: " + masinaStearsa.getMarca(), Toast.LENGTH_SHORT).show();
//            return true;


            MasinaAuto masinaSelectata = listaMasini.get(position);

            SharedPreferences sp = getSharedPreferences("FavoriteMasiniPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = sp.edit();

            // Cheie unica per masina ca sa nu se suprascrie intre ele
            String cheieUnica = "masina_" + masinaSelectata.getId();



            // Serializam campurile masinii separate prin
            String dateMasina = masinaSelectata.getId() + ";" +
                    masinaSelectata.getMarca() + ";" +
                    masinaSelectata.getModel() + ";" +
                    masinaSelectata.getPret() + ";" +
                    masinaSelectata.getAn() + ";" +
                    masinaSelectata.getPutere() + ";" +
                    masinaSelectata.getTipCombustibil() + ";" +
                    masinaSelectata.isEsteElectrica() + ";" +
                    masinaSelectata.isAreGarantie() + ";" +
                    masinaSelectata.getCuloare() + ";" +
                    masinaSelectata.getDataITP() + ";" +
                    masinaSelectata.getRating();


            editor.putString(cheieUnica, dateMasina);
            editor.apply();

            Toast.makeText(getApplicationContext(), "Adaugata la favorite: " + masinaSelectata.getMarca(), Toast.LENGTH_SHORT).show();
            return true;
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);


        if (requestCode == REQUEST_CODE_EDITARE && resultCode == RESULT_OK && data != null) {
            Bundle bundle = data.getExtras();

            if (bundle != null) {
                MasinaAuto masinaModificata = (MasinaAuto) bundle.getParcelable("masinaAdaugata");

                if (masinaModificata != null && idModificat != -1) {
                    // inlocuiesc  obiectul vechi cu ala modificat
                    listaMasini.set(idModificat, masinaModificata);

                    MasinaDatabase.getInstance(this).getMasinaDao().updateMasina(masinaModificata);

                    //notific adapterul ca s-a schimbat sursa de date
                    //mi se actualizeaza ce apare pe ecran, lista cu noile valori ale masinii, dupa editare
                    adapterPersonalizat.notifyDataSetChanged();

                    Toast.makeText(this, "Masina a fost modificata cu succes!", Toast.LENGTH_SHORT).show();
                }
            }

        }
    }
}