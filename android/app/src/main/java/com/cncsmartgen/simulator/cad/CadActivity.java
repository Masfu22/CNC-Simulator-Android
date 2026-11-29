package com.cncsmartgen.simulator.cad;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/** Integrated native CAD editor with offline drawing and optional FastAPI connection. */
public class CadActivity extends Activity {
    private static final int SAVE_DXF_REQUEST = 7314;
    private CadDrawingView drawing;
    private TextView status;
    private EditText backendUrl;
    private String pendingDxf = "";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF101820);
        getWindow().setNavigationBarColor(0xFF101820);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(8), dp(8), dp(8), dp(8));
        root.setBackgroundColor(0xFFF5F7FA);

        TextView title = new TextView(this);
        title.setText("CAD 2D • satuan mm");
        title.setTextSize(18);
        title.setTextColor(0xFF172033);
        title.setPadding(dp(4), dp(4), dp(4), dp(8));
        root.addView(title);

        LinearLayout tools = new LinearLayout(this);
        tools.setOrientation(LinearLayout.HORIZONTAL);
        addTool(tools, "Garis", v -> showEntityDialog("Garis", new String[]{"X awal", "Y awal", "X akhir", "Y akhir"},
                new double[]{0, 0, 40, 0}, values -> drawing.addEntity(CadDrawingView.Entity.line(values[0], values[1], values[2], values[3]))));
        addTool(tools, "Lingkaran", v -> showEntityDialog("Lingkaran", new String[]{"X pusat", "Y pusat", "Radius"},
                new double[]{0, 0, 10}, values -> drawing.addEntity(CadDrawingView.Entity.circle(values[0], values[1], values[2]))));
        addTool(tools, "Kotak", v -> showEntityDialog("Persegi panjang", new String[]{"X", "Y", "Lebar", "Tinggi"},
                new double[]{0, 0, 30, 20}, values -> drawing.addEntity(CadDrawingView.Entity.rectangle(values[0], values[1], values[2], values[3]))));
        addTool(tools, "Hapus", v -> { drawing.clearEntities(); updateCount(); });
        root.addView(tools);

        drawing = new CadDrawingView(this);
        root.addView(drawing, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        status = new TextView(this);
        status.setText("Objek: 0 • Geser untuk pan, cubit untuk zoom");
        status.setTextColor(0xFF344054);
        status.setPadding(dp(4), dp(6), dp(4), dp(4));
        root.addView(status);

        backendUrl = new EditText(this);
        backendUrl.setSingleLine(true);
        backendUrl.setTextSize(13);
        backendUrl.setHint("URL backend HTTPS (opsional), contoh https://cad-api.up.railway.app");
        backendUrl.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        root.addView(backendUrl);

        LinearLayout apiButtons = new LinearLayout(this);
        apiButtons.setOrientation(LinearLayout.HORIZONTAL);
        addTool(apiButtons, "Cek API", v -> callBackend(false));
        addTool(apiButtons, "Validasi dokumen", v -> callBackend(true));
        addTool(apiButtons, "Ekspor DXF", v -> beginDxfExport());
        root.addView(apiButtons);

        Button back = new Button(this);
        back.setText("Kembali ke CNC Simulator");
        back.setOnClickListener(v -> finish());
        root.addView(back);

        ScrollView wrapper = new ScrollView(this);
        wrapper.setFillViewport(true);
        wrapper.addView(root);
        setContentView(wrapper);
    }

    private void addTool(LinearLayout row, String label, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(11);
        button.setPadding(dp(2), 0, dp(2), 0);
        button.setOnClickListener(listener);
        row.addView(button, new LinearLayout.LayoutParams(0, dp(48), 1f));
    }

    private void showEntityDialog(String title, String[] labels, double[] defaults, Consumer<double[]> action) {
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(dp(18), dp(8), dp(18), dp(4));
        EditText[] inputs = new EditText[labels.length];
        for (int i = 0; i < labels.length; i++) {
            TextView label = new TextView(this);
            label.setText(labels[i] + " (mm)");
            fields.addView(label);
            EditText input = new EditText(this);
            input.setSingleLine(true);
            input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
            input.setText(Double.toString(defaults[i]));
            fields.addView(input);
            inputs[i] = input;
        }
        new AlertDialog.Builder(this).setTitle(title).setView(fields)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Tambah", (dialog, which) -> {
                    try {
                        double[] values = new double[inputs.length];
                        for (int i = 0; i < inputs.length; i++) values[i] = Double.parseDouble(inputs[i].getText().toString().trim());
                        if ((title.equals("Lingkaran") && values[2] <= 0) ||
                                (title.equals("Persegi panjang") && (values[2] <= 0 || values[3] <= 0)) ||
                                (title.equals("Garis") && values[0] == values[2] && values[1] == values[3])) {
                            throw new IllegalArgumentException("Radius/dimensi harus positif dan garis tidak boleh nol.");
                        }
                        action.accept(values);
                        updateCount();
                    } catch (Exception ex) {
                        Toast.makeText(this, "Input tidak valid: " + ex.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }).show();
    }

    private void updateCount() {
        status.setText("Objek: " + drawing.getEntityCount() + " • Geser untuk pan, cubit untuk zoom");
    }

    private JSONObject buildDocument() throws Exception {
        JSONObject document = new JSONObject();
        document.put("name", "CADAL-Drawing");
        document.put("units", "mm");
        JSONArray entities = new JSONArray();
        for (CadDrawingView.Entity e : drawing.getEntities()) {
            JSONObject item = new JSONObject();
            item.put("type", e.type);
            if ("line".equals(e.type)) {
                item.put("start", new JSONObject().put("x", e.a).put("y", e.b));
                item.put("end", new JSONObject().put("x", e.c).put("y", e.d));
            } else if ("circle".equals(e.type)) {
                item.put("center", new JSONObject().put("x", e.a).put("y", e.b));
                item.put("radius", e.c);
            } else {
                item.put("origin", new JSONObject().put("x", e.a).put("y", e.b));
                item.put("width", e.c); item.put("height", e.d);
            }
            entities.put(item);
        }
        document.put("entities", entities);
        return document;
    }

    private void callBackend(boolean validateDocument) {
        String base = backendUrl.getText().toString().trim().replaceAll("/+$", "");
        if (base.isEmpty() || !(base.startsWith("https://") || base.startsWith("http://10.0.2.2"))) {
            Toast.makeText(this, "Masukkan URL backend HTTPS terlebih dahulu.", Toast.LENGTH_LONG).show();
            return;
        }
        status.setText("Menghubungkan ke backend…");
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                String endpoint = base + (validateDocument ? "/api/cad/validate" : "/health");
                connection = (HttpURLConnection) new URL(endpoint).openConnection();
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(12000);
                connection.setRequestMethod(validateDocument ? "POST" : "GET");
                if (validateDocument) {
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                    byte[] body = buildDocument().toString().getBytes(StandardCharsets.UTF_8);
                    try (OutputStream out = connection.getOutputStream()) { out.write(body); }
                }
                int code = connection.getResponseCode();
                InputStream stream = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
                String response = readStream(stream);
                final String message = "HTTP " + code + ": " + response;
                runOnUiThread(() -> {
                    status.setText(message.length() > 220 ? message.substring(0, 220) : message);
                    Toast.makeText(this, code >= 200 && code < 300 ? "Backend tersambung" : "Backend merespons error", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception ex) {
                runOnUiThread(() -> status.setText("Backend gagal dihubungi: " + ex.getMessage()));
            } finally {
                if (connection != null) connection.disconnect();
            }
        }).start();
    }

    private String readStream(InputStream stream) throws Exception {
        if (stream == null) return "";
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line; while ((line = reader.readLine()) != null) text.append(line);
        }
        return text.toString();
    }

    private void beginDxfExport() {
        try {
            pendingDxf = buildDxf();
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/dxf");
            intent.putExtra(Intent.EXTRA_TITLE, "cadal-drawing.dxf");
            startActivityForResult(intent, SAVE_DXF_REQUEST);
        } catch (Exception ex) {
            Toast.makeText(this, "DXF gagal dibuat: " + ex.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private String buildDxf() {
        StringBuilder dxf = new StringBuilder("0\nSECTION\n2\nHEADER\n9\n$INSUNITS\n70\n4\n0\nENDSEC\n0\nSECTION\n2\nENTITIES\n");
        for (CadDrawingView.Entity e : drawing.getEntities()) {
            if ("line".equals(e.type)) {
                dxf.append("0\nLINE\n8\n0\n10\n").append(e.a).append("\n20\n").append(e.b)
                    .append("\n30\n0\n11\n").append(e.c).append("\n21\n").append(e.d).append("\n31\n0\n");
            } else if ("circle".equals(e.type)) {
                dxf.append("0\nCIRCLE\n8\n0\n10\n").append(e.a).append("\n20\n").append(e.b)
                    .append("\n30\n0\n40\n").append(e.c).append("\n");
            } else {
                dxf.append("0\nLWPOLYLINE\n8\n0\n90\n4\n70\n1\n");
                dxf.append("10\n").append(e.a).append("\n20\n").append(e.b).append("\n");
                dxf.append("10\n").append(e.a + e.c).append("\n20\n").append(e.b).append("\n");
                dxf.append("10\n").append(e.a + e.c).append("\n20\n").append(e.b + e.d).append("\n");
                dxf.append("10\n").append(e.a).append("\n20\n").append(e.b + e.d).append("\n");
            }
        }
        dxf.append("0\nENDSEC\n0\nEOF\n");
        return dxf.toString();
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SAVE_DXF_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                if (out == null) throw new IllegalStateException("File tidak dapat dibuka");
                out.write(pendingDxf.getBytes(StandardCharsets.UTF_8));
                Toast.makeText(this, "DXF berhasil disimpan", Toast.LENGTH_LONG).show();
            } catch (Exception ex) {
                Toast.makeText(this, "Gagal menyimpan DXF: " + ex.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
}
