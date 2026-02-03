package com.deepdefender.ai_detector;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.deepdefender.ai_detector.ListFiles.HeatmapUtils;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.io.InputStream;

public class ResultDetailActivity extends AppCompatActivity {

    private ImageView imgPreview;
    private Switch switchHeatmap;
    private CircularProgressIndicator progress;
    private TextView txtPercent, txtResultTitle;

    private Bitmap originalBitmap;
    private Bitmap heatmapBitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result_detail);

        imgPreview = findViewById(R.id.imgPreview);
        switchHeatmap = findViewById(R.id.switchHeatmap);
        progress = findViewById(R.id.circularProgress);
        txtPercent = findViewById(R.id.txtPercent);
        txtResultTitle = findViewById(R.id.txtResultTitle);

        loadFromIntent();

        switchHeatmap.setOnCheckedChangeListener((b, on) -> {
            if (heatmapBitmap == null || originalBitmap == null) return;
            imgPreview.setImageBitmap(on ? heatmapBitmap : originalBitmap);
        });
    }

    private void loadFromIntent() {

        Intent i = getIntent();

        boolean isAI = i.getBooleanExtra("isAI", false);
        float prob = i.getFloatExtra("prob", 0f);
        String imgUriStr = i.getStringExtra("img");

        if (imgUriStr == null) {
            Toast.makeText(this, "Image URI missing", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri imgUri = Uri.parse(imgUriStr);

        int percent = Math.round(prob * 100);
        txtPercent.setText(percent + "%");
        txtResultTitle.setText(isAI ? "AI Generated" : "Real Image");
        progress.setProgress(percent);

        try {
            InputStream is = getContentResolver().openInputStream(imgUri);
            originalBitmap = BitmapFactory.decodeStream(is);
            heatmapBitmap = HeatmapUtils.generateHeatmap(originalBitmap);
            imgPreview.setImageBitmap(originalBitmap);
        } catch (Exception e) {
            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
        }
    }
}
