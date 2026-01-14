package com.example.examencoche;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;

public class Detalles extends AppCompatActivity {


    RecyclerView recycler;
    ArrayList<String> modelo = new ArrayList<>();
    ArrayList<String> codigos = new ArrayList<>();
    String coche;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalles);


        coche = getIntent().getStringExtra("coche");
        recycler = findViewById(R.id.recyclerEquipos);
        recycler.setLayoutManager(new LinearLayoutManager(this));


        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        String baseUrl = prefs.getString("url_base",
                "https://www.vidalibarraquer.net/android/EXAMEN/COTXES/");

        String url = baseUrl + coche + ".json";
        new DescargarJSON().execute(url);

    }

    class DescargarJSON extends AsyncTask<String, Void, String> {


        protected String doInBackground(String... urls) {
            try {
                BufferedReader br = new BufferedReader(new InputStreamReader(new URL(urls[0]).openStream()));
                StringBuilder sb = new StringBuilder();
                String linea;
                while ((linea = br.readLine()) != null) sb.append(linea);
                return sb.toString();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }


        protected void onPostExecute(String json) {
            try {
                JSONObject root = new JSONObject(json);
                JSONArray array = root.getJSONArray("COTXES");

                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    modelo.add(obj.getString("Model"));
                    codigos.add(obj.getString("Code"));
                }

                recycler.setAdapter(
                        new Adapter(modelo, codigos, coche, Detalles.this)
                );

            } catch (Exception e) {
                if (json == null || json.isEmpty()) {
                    Toast.makeText(Detalles.this, "Error descargando JSON", Toast.LENGTH_LONG).show();
                    return;
                }
                Toast.makeText(Detalles.this,
                        "Error leyendo JSON", Toast.LENGTH_LONG).show();
            }
        }

    }
}