package com.example.recycleviewer;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class MainActivity2 extends AppCompatActivity {

    private ImageView ivImagePicker;
    private EditText etFirstname, etLastname, etId;
    private Spinner spinnerCourse, spinnerLevel;
    private Button btnSave, btnCancel;
    private String imageBase64 = "";
    private boolean isEditMode = false;
    private int editPosition = -1;
    private String originalId = ""; // Store original ID for reference

    private static final int PICK_IMAGE_GALLERY = 1;
    private static final int PICK_IMAGE_CAMERA = 2;
    private static final int CAMERA_PERMISSION_CODE = 100;
    private static final String TAG = "MainActivity2";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        ivImagePicker = findViewById(R.id.ivImagePicker);
        etFirstname = findViewById(R.id.etFirstname);
        etLastname = findViewById(R.id.etLastname);
        etId = findViewById(R.id.etId);
        spinnerCourse = findViewById(R.id.spinnerCourse);
        spinnerLevel = findViewById(R.id.spinnerLevel);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        setupSpinners();
        loadStudentData();

        ivImagePicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showImagePickerDialog();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveStudent();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void loadStudentData() {
        Intent intent = getIntent();
        isEditMode = intent.getBooleanExtra("edit_mode", false);

        if (isEditMode) {
            editPosition = intent.getIntExtra("position", -1);

            String firstname = intent.getStringExtra("firstname");
            String lastname = intent.getStringExtra("lastname");
            String id = intent.getStringExtra("id");
            String course = intent.getStringExtra("course");
            String level = intent.getStringExtra("level");
            imageBase64 = intent.getStringExtra("imageUrl");

            // Store original ID
            originalId = id;

            // Set all fields
            etFirstname.setText(firstname);
            etLastname.setText(lastname);
            etId.setText(id);

            setSpinnerValue(spinnerCourse, course);
            setSpinnerValue(spinnerLevel, level);

            // Load existing image
            if (imageBase64 != null && !imageBase64.isEmpty()) {
                try {
                    byte[] decodedString = Base64.decode(imageBase64, Base64.DEFAULT);
                    Bitmap decodedBitmap = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    ivImagePicker.setImageBitmap(decodedBitmap);
                    Log.d(TAG, "Loaded existing image for student: " + id);
                } catch (Exception e) {
                    Log.e(TAG, "Error loading existing image: " + e.getMessage());
                    e.printStackTrace();
                }
            }

            Log.d(TAG, "Edit mode - Loaded student: " + firstname + " " + lastname);
        }
    }

    private void setSpinnerValue(Spinner spinner, String value) {
        if (value == null) return;

        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void setupSpinners() {
        String[] courses = {"BSCS", "BSIT", "BSIS", "BSCpE"};
        ArrayAdapter<String> courseAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, courses);
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCourse.setAdapter(courseAdapter);

        String[] levels = {"1", "2", "3", "4"};
        ArrayAdapter<String> levelAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, levels);
        levelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLevel.setAdapter(levelAdapter);
    }

    private void showImagePickerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose Image Source");

        String[] options = {"Gallery", "Camera"};

        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                openGallery();
            } else {
                checkCameraPermission();
            }
        });

        builder.show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_GALLERY);
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        } else {
            openCamera();
        }
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, PICK_IMAGE_CAMERA);
        } else {
            Toast.makeText(this, "No camera app found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            try {
                if (requestCode == PICK_IMAGE_GALLERY) {
                    Uri imageUri = data.getData();
                    InputStream inputStream = getContentResolver().openInputStream(imageUri);
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                    ivImagePicker.setImageBitmap(bitmap);
                    imageBase64 = convertBitmapToBase64(bitmap);
                    Log.d(TAG, "New image selected from gallery");

                } else if (requestCode == PICK_IMAGE_CAMERA) {
                    Bitmap bitmap = (Bitmap) data.getExtras().get("data");
                    ivImagePicker.setImageBitmap(bitmap);
                    imageBase64 = convertBitmapToBase64(bitmap);
                    Log.d(TAG, "New image captured from camera");
                }
            } catch (Exception e) {
                Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Error loading image: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private String convertBitmapToBase64(Bitmap bitmap) {
        // Resize bitmap if it's too large
        int maxWidth = 800;
        int maxHeight = 800;

        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        if (width > maxWidth || height > maxHeight) {
            float ratio = Math.min((float) maxWidth / width, (float) maxHeight / height);
            int newWidth = Math.round(width * ratio);
            int newHeight = Math.round(height * ratio);
            bitmap = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
        }

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        // Compress more aggressively to reduce size
        bitmap.compress(Bitmap.CompressFormat.JPEG, 50, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream.toByteArray();

        // Check if still too large (over 500KB)
        if (byteArray.length > 500000) {
            byteArrayOutputStream.reset();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 30, byteArrayOutputStream);
            byteArray = byteArrayOutputStream.toByteArray();
        }

        return Base64.encodeToString(byteArray, Base64.DEFAULT);
    }

    private void saveStudent() {
        String firstname = etFirstname.getText().toString().trim();
        String lastname = etLastname.getText().toString().trim();
        String id = etId.getText().toString().trim();
        String course = spinnerCourse.getSelectedItem().toString();
        String level = spinnerLevel.getSelectedItem().toString();

        // Validate required fields
        if (firstname.isEmpty() || lastname.isEmpty() || id.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // For new students, require an image
        if (!isEditMode && imageBase64.isEmpty()) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_LONG).show();
            return;
        }

        // For edit mode, if no new image was selected, keep the existing one
        // imageBase64 already contains the existing image from loadStudentData()

        String name = firstname + " " + lastname;

        Intent resultIntent = new Intent();
        resultIntent.putExtra("id", id);
        resultIntent.putExtra("name", name);
        resultIntent.putExtra("lastname", lastname);
        resultIntent.putExtra("firstname", firstname);
        resultIntent.putExtra("course", course);
        resultIntent.putExtra("level", level);
        resultIntent.putExtra("imageUrl", imageBase64); // This will have either existing or new image

        if (isEditMode) {
            resultIntent.putExtra("position", editPosition);
            resultIntent.putExtra("originalId", originalId); // Send original ID for database update
            Log.d(TAG, "Updating student - Original ID: " + originalId + ", New ID: " + id +
                    ", Name: " + name + ", Course: " + course + ", Level: " + level +
                    ", Has Image: " + !imageBase64.isEmpty());
        } else {
            Log.d(TAG, "Adding new student - ID: " + id + ", Name: " + name);
        }

        setResult(RESULT_OK, resultIntent);
        Toast.makeText(this, isEditMode ? "Student updated successfully!" : "Student saved successfully!",
                Toast.LENGTH_SHORT).show();
        finish();
    }
}