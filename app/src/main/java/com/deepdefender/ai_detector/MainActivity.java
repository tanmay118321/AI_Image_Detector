package com.deepdefender.ai_detector;
import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.deepdefender.ai_detector.ListFiles.HistoryModel;
import com.deepdefender.ai_detector.ListFiles.HistoryStorage;

import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Date;

public class MainActivity extends AppCompatActivity {

    // ================= MODEL CONFIG =================
    private static final int IMAGE_SIZE = 224;
    private static final float AI_THRESHOLD = 0.62f;

    // ================= UI =================
    private ImageView imagePreview, historyIcon;
    private TextView resultText;
    private Button btnGallery, btnCamera;

    // ================= IMAGE =================
    private Uri lastImageUri;
    private Uri cameraImageUri;

    // ================= ML =================
    private Interpreter tflite;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imagePreview = findViewById(R.id.imagePreview);
        resultText = findViewById(R.id.resultText);
        btnGallery = findViewById(R.id.btnGallery);
        btnCamera = findViewById(R.id.btnCamera);
        historyIcon = findViewById(R.id.icnhistory);

        historyIcon.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        requestCameraPermission();
        loadModel();

        btnGallery.setOnClickListener(v -> openGallery());
        btnCamera.setOnClickListener(v -> openCamera());
    }

    // ================= MODEL LOAD =================
    private void loadModel() {
        try {
            tflite = new Interpreter(loadModelFile("ai_vs_real.tflite"));
        } catch (Exception e) {
            Toast.makeText(this, "❌ Model load failed", Toast.LENGTH_LONG).show();
        }
    }

    private MappedByteBuffer loadModelFile(String modelName) throws IOException {
        FileInputStream fis =
                new FileInputStream(getAssets().openFd(modelName).getFileDescriptor());
        FileChannel channel = fis.getChannel();
        long startOffset = getAssets().openFd(modelName).getStartOffset();
        long declaredLength = getAssets().openFd(modelName).getDeclaredLength();
        return channel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    // ================= IMAGE INPUT =================
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private void openCamera() {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "scan_image");
        cameraImageUri = getContentResolver()
                .insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri);
        cameraLauncher.launch(intent);
    }

    private final ActivityResultLauncher<Intent> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            try {
                                lastImageUri = result.getData().getData();
                                InputStream is = getContentResolver()
                                        .openInputStream(lastImageUri);
                                Bitmap bitmap = BitmapFactory.decodeStream(is);
                                runInference(bitmap);
                            } catch (Exception ignored) {}
                        }
                    });

    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            try {
                                lastImageUri = cameraImageUri;
                                Bitmap bitmap = MediaStore.Images.Media
                                        .getBitmap(getContentResolver(), cameraImageUri);
                                runInference(bitmap);
                            } catch (Exception ignored) {}
                        }
                    });

    // ================= INFERENCE =================
    private void runInference(Bitmap bitmap) {

        Bitmap cropped = centerCrop(bitmap);
        Bitmap resized = Bitmap.createScaledBitmap(
                cropped, IMAGE_SIZE, IMAGE_SIZE, true);

        imagePreview.setImageBitmap(resized);

        ByteBuffer input = preprocessImage(resized);

        float[][] output = new float[1][1];
        tflite.run(input, output);

        showResult(output[0][0]);
    }

    // ================= PREPROCESS =================
    private ByteBuffer preprocessImage(Bitmap bitmap) {

        ByteBuffer buffer =
                ByteBuffer.allocateDirect(4 * IMAGE_SIZE * IMAGE_SIZE * 3);
        buffer.order(ByteOrder.nativeOrder());

        int[] pixels = new int[IMAGE_SIZE * IMAGE_SIZE];
        bitmap.getPixels(pixels, 0, IMAGE_SIZE, 0, 0,
                IMAGE_SIZE, IMAGE_SIZE);

        int index = 0;
        for (int i = 0; i < IMAGE_SIZE; i++) {
            for (int j = 0; j < IMAGE_SIZE; j++) {
                int pixel = pixels[index++];

                float r = ((pixel >> 16) & 0xFF);
                float g = ((pixel >> 8) & 0xFF);
                float b = (pixel & 0xFF);

                buffer.putFloat((r - 127.5f) / 127.5f);
                buffer.putFloat((g - 127.5f) / 127.5f);
                buffer.putFloat((b - 127.5f) / 127.5f);
            }
        }
        buffer.rewind();
        return buffer;
    }

    // ================= RESULT =================
    private void showResult(float aiProb) {

        boolean isAI = aiProb >= AI_THRESHOLD;
        float confidence =
                Math.abs(aiProb - 0.5f) * 2f * 100f;

        resultText.setText(
                (isAI ? "❌ AI Generated" : "✅ Real Image")
                        + "\nConfidence: "
                        + String.format("%.1f", confidence) + "%"
        );

        HistoryStorage.add(
                new HistoryModel(
                        isAI,
                        aiProb,
                        isAI
                                ? "GAN-based synthetic artifacts detected."
                                : "Natural camera sensor patterns detected.",
                        java.text.DateFormat.getDateTimeInstance().format(new Date()),
                        lastImageUri.toString()
                )
        );

        Intent intent = new Intent(this, ResultDetailActivity.class);
        intent.putExtra("isAI", isAI);
        intent.putExtra("prob", aiProb);
        intent.putExtra("desc",
                isAI ? "GAN-based synthetic artifacts detected."
                        : "Natural camera sensor patterns detected.");
        intent.putExtra("time",
                java.text.DateFormat.getDateTimeInstance().format(new Date()));
        intent.putExtra("img", lastImageUri.toString());

        startActivity(intent);
    }

    // ================= UTILS =================
    private Bitmap centerCrop(Bitmap bitmap) {
        int size = Math.min(bitmap.getWidth(), bitmap.getHeight());
        int x = (bitmap.getWidth() - size) / 2;
        int y = (bitmap.getHeight() - size) / 2;
        return Bitmap.createBitmap(bitmap, x, y, size, size);
    }

    private void requestCameraPermission() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    101
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }
}
