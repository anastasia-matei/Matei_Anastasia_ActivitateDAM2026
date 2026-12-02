package com.example.worldexplorer;

import android.graphics.Bitmap;

public class Tara {
    //info preluate prin API despre tara introdusa in edittext
    private String descriere;
    //steagul poza preluat prin API -||-
    private Bitmap steag;
    //pt webview, linkul de wikipedia construit de mn care deschide pagina wikipedia pt tara pusa in edittext
    private String linkwiki;

    public Tara(String descriere, Bitmap steag, String linkwiki) {
        this.descriere = descriere;
        this.steag = steag;
        this.linkwiki = linkwiki;
    }

    public String getDescriere() {
        return descriere;
    }

    public Bitmap getSteag() {
        return steag;
    }

    public String getLinkwiki() {
        return linkwiki;
    }
}
