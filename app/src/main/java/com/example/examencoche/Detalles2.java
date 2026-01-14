package com.example.examencoche;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;

public class Detalles2 extends AppCompatActivity {

    TextView txtClass, txtBody, txtLayout, txtProduction, txtAssembly, txtPower, txtModelo;
    ImageView imgCoche;
    ImageButton btnEmail;

    String codigo, nombreCoche, modelo;
    String assembly;
    Bitmap bitmapCoche;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalles2);

        modelo = getIntent().getStringExtra("modelo");

        imgCoche = findViewById(R.id.imgCoche);
        txtClass = findViewById(R.id.txtClass);
        txtBody = findViewById(R.id.txtBody);
        txtLayout = findViewById(R.id.txtLayout);
        txtProduction = findViewById(R.id.txtProduction);
        txtAssembly = findViewById(R.id.txtAssembly);
        txtPower = findViewById(R.id.txtPower);
        btnEmail = findViewById(R.id.btnEmail);
        txtModelo = findViewById(R.id.txtModelo);


        modelo = getIntent().getStringExtra("modelo");
        nombreCoche = getIntent().getStringExtra("modeloCompleto");
        codigo = getIntent().getStringExtra("codigo");

        String baseUrl = PreferenceManager.getDefaultSharedPreferences(this)
                .getString("url_base", "https://www.vidalibarraquer.net/android/EXAMEN/COTXES/");

        String url = baseUrl + modelo + "/" + codigo + ".json";

        new DescargarDetalle().execute(url);
        cargarImagen(modelo);

        imgCoche.setOnClickListener(v -> {
            if (assembly != null && !assembly.isEmpty()) {
                Uri uri = Uri.parse("geo:0,0?q=" + Uri.encode(assembly));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, uri);
                mapIntent.setPackage("com.google.android.apps.maps");
                startActivity(mapIntent);
            }
        });

        btnEmail.setOnClickListener(v -> enviarEmail());
    }

    private void cargarImagen(String modelo) {
        String urlImg = "https://www.vidalibarraquer.net/android/EXAMEN/COTXES/"
                + modelo + "/" + nombreCoche.replace(" ", "") + ".jpg";

        new Thread(() -> {
            try {
                InputStream is = new URL(urlImg).openStream();
                bitmapCoche = BitmapFactory.decodeStream(is);
                runOnUiThread(() -> imgCoche.setImageBitmap(bitmapCoche));
            } catch (Exception ignored) {}
        }).start();
    }

    private void enviarEmail() {
        try {
            File file = new File(getCacheDir(), "coche.jpg");
            FileOutputStream fos = new FileOutputStream(file);
            bitmapCoche.compress(Bitmap.CompressFormat.JPEG, 100, fos);
            fos.close();

            Uri uriImagen = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".provider",
                    file
            );

            String mensaje =
                            txtClass.getText() + "\n" +
                            txtBody.getText() + "\n" +
                            txtLayout.getText() + "\n" +
                            txtProduction.getText() + "\n" +
                            txtAssembly.getText() + "\n" +
                            txtPower.getText();

            Intent emailIntent = new Intent(Intent.ACTION_SEND);
            emailIntent.setType("message/rfc822");
            emailIntent.putExtra(Intent.EXTRA_EMAIL,
                    new String[]{"izch471@vidalibarraquer.net"});
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, nombreCoche);
            emailIntent.putExtra(Intent.EXTRA_TEXT, mensaje);
            emailIntent.putExtra(Intent.EXTRA_STREAM, uriImagen);
            emailIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(emailIntent, "Enviar correu"));

        } catch (Exception ignored) {}
    }

    class DescargarDetalle extends AsyncTask<String, Void, String> {

        protected String doInBackground(String... urls) {
            try {
                BufferedReader br = new BufferedReader(
                        new InputStreamReader(new URL(urls[0]).openStream()));
                String l, t = "";
                while ((l = br.readLine()) != null) t += l;
                return t;
            } catch (Exception e) {
                return "";
            }
        }

        protected void onPostExecute(String json) {
            try {
                JSONObject root = new JSONObject(json);
                JSONArray data = root.getJSONArray(codigo);
                JSONObject obj = data.getJSONObject(0);

                txtModelo.setText(nombreCoche);
                txtClass.setText(obj.getString("Class"));
                txtBody.setText(obj.getString("Body"));
                txtLayout.setText(obj.getString("Layout"));
                txtProduction.setText(obj.getString("Production"));
                assembly = obj.getString("Assembly");
                txtAssembly.setText(assembly);
                txtPower.setText(obj.getString("Power"));


            } catch (Exception ignored) {}
        }
    }
}
