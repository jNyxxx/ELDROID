package com.example.recycleviewer;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private StudentAdapter adapter;
    private ArrayList<Student> studentList;
    private ArrayList<Student> filteredList;
    private ImageButton btnAdd, btnClearSearch;
    private EditText etSearch;
    private DBHelper dbHelper;

    private static final String TAG = "MainActivity";

    // Activity Result Launchers
    private ActivityResultLauncher<Intent> addStudentLauncher;
    private ActivityResultLauncher<Intent> editStudentLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        btnAdd = findViewById(R.id.btnAdd);
        etSearch = findViewById(R.id.etSearch);
        btnClearSearch = findViewById(R.id.btnClearSearch);

        // Initialize database helper
        dbHelper = new DBHelper(this);

        studentList = new ArrayList<>();
        filteredList = new ArrayList<>();

        // Load data from database
        loadStudentsFromDatabase();

        adapter = new StudentAdapter(this, filteredList);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        setupSwipeToDelete();
        setupDragAndDrop();
        setupMenuListener();

        // Initialize result launchers
        setupActivityResultLaunchers();

        btnAdd.setOnClickListener(v -> {
            Log.d(TAG, "Add button clicked");
            Intent intent = new Intent(MainActivity.this, MainActivity2.class);
            addStudentLauncher.launch(intent);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterStudents(s.toString());
                btnClearSearch.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
            }

            @Override public void afterTextChanged(Editable s) {}
        });

        btnClearSearch.setOnClickListener(v -> {
            etSearch.setText("");
            btnClearSearch.setVisibility(View.GONE);
        });
    }

    // Load students from database
    private void loadStudentsFromDatabase() {
        studentList.clear();
        filteredList.clear();

        ArrayList<Student> dbStudents = dbHelper.getAll();
        studentList.addAll(dbStudents);
        filteredList.addAll(dbStudents);

        Log.d(TAG, "Loaded " + studentList.size() + " students from database");
    }

    // Register Activity Result callbacks
    private void setupActivityResultLaunchers() {
        addStudentLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                           Intent data = result.getData();
                        String id = data.getStringExtra("id");
                        String name = data.getStringExtra("name");
                        String lastname = data.getStringExtra("lastname");
                        String firstname = data.getStringExtra("firstname");
                        String course = data.getStringExtra("course");
                        String level = data.getStringExtra("level");
                        String imageUrl = data.getStringExtra("imageUrl");

                        Student newStudent = new Student(id, name, lastname, firstname, course, level, imageUrl);

                        // Save to database
                        long resultDb = dbHelper.addStudent(newStudent);

                        if (resultDb > 0) {
                            studentList.add(newStudent);
                            filteredList.add(newStudent);

                            adapter.notifyDataSetChanged();
                            recyclerView.scrollToPosition(filteredList.size() - 1);

                            Toast.makeText(this, "Student added: " + name, Toast.LENGTH_SHORT).show();
                            Log.d(TAG, "Student saved to database with id: " + id);
                        } else {
                            Toast.makeText(this, "Error saving student to database", Toast.LENGTH_SHORT).show();
                            Log.e(TAG, "Failed to save student to database");
                        }
                    }
                });

        editStudentLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        int position = data.getIntExtra("position", -1);
                        String originalId = data.getStringExtra("originalId"); // Get the original ID

                        String id = data.getStringExtra("id");
                        String name = data.getStringExtra("name");
                        String lastname = data.getStringExtra("lastname");
                        String firstname = data.getStringExtra("firstname");
                        String course = data.getStringExtra("course");
                        String level = data.getStringExtra("level");
                        String imageUrl = data.getStringExtra("imageUrl");

                        if (position != -1 && position < studentList.size()) {
                            Student oldStudent = studentList.get(position);
                            Student updatedStudent = new Student(id, name, lastname, firstname, course, level, imageUrl);

                            // Update in database using original ID
                            long resultDb = dbHelper.updateStudent(updatedStudent, originalId);

                            if (resultDb > 0 || resultDb == 1) {
                                studentList.set(position, updatedStudent);

                                int filteredPosition = filteredList.indexOf(oldStudent);
                                if (filteredPosition != -1) {
                                    filteredList.set(filteredPosition, updatedStudent);
                                }

                                adapter.notifyDataSetChanged();
                                Toast.makeText(this, "Student updated: " + name, Toast.LENGTH_SHORT).show();
                                Log.d(TAG, "Student updated in database. Old ID: " + originalId + ", New ID: " + id);
                            } else {
                                Toast.makeText(this, "Error updating student in database", Toast.LENGTH_SHORT).show();
                                Log.e(TAG, "Failed to update student in database");
                            }
                        }
                    }
                });
    }

    // Edit/Delete listener
    private void setupMenuListener() {
        adapter.setOnItemClickListener(new StudentAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(int position) {
                Student student = filteredList.get(position);
                int mainPosition = studentList.indexOf(student);

                Log.d(TAG, "Edit clicked for: " + student.getName());

                Intent intent = new Intent(MainActivity.this, MainActivity2.class);
                intent.putExtra("edit_mode", true);
                intent.putExtra("position", mainPosition);
                intent.putExtra("id", student.getId());
                intent.putExtra("firstname", student.getFirstname());
                intent.putExtra("lastname", student.getLastname());
                intent.putExtra("course", student.getCourse());
                intent.putExtra("level", student.getLevel());
                intent.putExtra("imageUrl", student.getImageUrl());

                editStudentLauncher.launch(intent);
            }

            @Override
            public void onDeleteClick(int position) {
                deleteStudentWithUndo(position);
            }
        });
    }

    // Search filter
    private void filterStudents(String query) {
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(studentList);
        } else {
            String lower = query.toLowerCase();
            for (Student s : studentList) {
                if (s.getName().toLowerCase().contains(lower) ||
                        s.getFirstname().toLowerCase().contains(lower) ||
                        s.getLastname().toLowerCase().contains(lower) ||
                        s.getCourse().toLowerCase().contains(lower)) {
                    filteredList.add(s);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    // Swipe to delete (uses android built-in drawable and guards against null)
    private void setupSwipeToDelete() {
        ItemTouchHelper.SimpleCallback simpleItemTouchCallback =
                new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
                    private final ColorDrawable background = new ColorDrawable(Color.RED);

                    @Override
                    public boolean onMove(@NonNull RecyclerView recyclerView,
                                          @NonNull RecyclerView.ViewHolder viewHolder,
                                          @NonNull RecyclerView.ViewHolder target) {
                        return false;
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                        int position = viewHolder.getAdapterPosition();
                        deleteStudentWithUndo(position);
                    }

                    @Override
                    public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView,
                                            @NonNull RecyclerView.ViewHolder viewHolder,
                                            float dX, float dY, int actionState, boolean isCurrentlyActive) {
                        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);

                        View itemView = viewHolder.itemView;
                        int backgroundCornerOffset = 20;

                        // use built-in delete icon to avoid missing resource
                        Drawable icon = ContextCompat.getDrawable(MainActivity.this, android.R.drawable.ic_menu_delete);

                        if (dX > 0) {
                            // swiping to the right
                            background.setBounds(itemView.getLeft(), itemView.getTop(),
                                    itemView.getLeft() + ((int) dX) + backgroundCornerOffset,
                                    itemView.getBottom());

                            if (icon != null) {
                                int iconMargin = (itemView.getHeight() - icon.getIntrinsicHeight()) / 2;
                                int iconTop = itemView.getTop() + iconMargin;
                                int iconBottom = iconTop + icon.getIntrinsicHeight();

                                int iconLeft = itemView.getLeft() + iconMargin;
                                int iconRight = iconLeft + icon.getIntrinsicWidth();
                                icon.setBounds(iconLeft, iconTop, iconRight, iconBottom);
                            }
                        } else if (dX < 0) {
                            // swiping to the left
                            background.setBounds(
                                    itemView.getRight() + ((int) dX) - backgroundCornerOffset,
                                    itemView.getTop(),
                                    itemView.getRight(),
                                    itemView.getBottom()
                            );

                            if (icon != null) {
                                int iconMargin = (itemView.getHeight() - icon.getIntrinsicHeight()) / 2;
                                int iconTop = itemView.getTop() + iconMargin;
                                int iconBottom = iconTop + icon.getIntrinsicHeight();

                                int iconRight = itemView.getRight() - iconMargin;
                                int iconLeft = iconRight - icon.getIntrinsicWidth();
                                icon.setBounds(iconLeft, iconTop, iconRight, iconBottom);
                            }
                        } else {
                            background.setBounds(0, 0, 0, 0);
                        }

                        background.draw(c);
                        if (icon != null) {
                            icon.draw(c);
                        }
                    }
                };

        new ItemTouchHelper(simpleItemTouchCallback).attachToRecyclerView(recyclerView);
    }

    // Drag and drop
    private void setupDragAndDrop() {
        ItemTouchHelper.SimpleCallback dragCallback =
                new ItemTouchHelper.SimpleCallback(ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0) {
                    @Override
                    public boolean onMove(@NonNull RecyclerView recyclerView,
                                          @NonNull RecyclerView.ViewHolder viewHolder,
                                          @NonNull RecyclerView.ViewHolder target) {
                        int fromPosition = viewHolder.getAdapterPosition();
                        int toPosition = target.getAdapterPosition();

                        Student movedStudent = filteredList.remove(fromPosition);
                        filteredList.add(toPosition, movedStudent);

                        adapter.notifyItemMoved(fromPosition, toPosition);
                        return true;
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {}
                };

        new ItemTouchHelper(dragCallback).attachToRecyclerView(recyclerView);
    }

    // Delete with undo
    private void deleteStudentWithUndo(int position) {
        Student removedStudent = filteredList.get(position);
        int mainPosition = studentList.indexOf(removedStudent);

        filteredList.remove(position);
        if (mainPosition >= 0 && mainPosition < studentList.size()) {
            studentList.remove(mainPosition);
        }
        adapter.notifyItemRemoved(position);

        Snackbar.make(recyclerView, "Student deleted", Snackbar.LENGTH_LONG)
                .setAction("UNDO", v -> {
                    if (mainPosition >= 0 && mainPosition <= studentList.size()) {
                        studentList.add(mainPosition, removedStudent);
                        filteredList.add(position, removedStudent);
                        adapter.notifyItemInserted(position);

                        // Re-add to database
                        dbHelper.addStudent(removedStudent);
                        Log.d(TAG, "Student restored to database: " + removedStudent.getId());
                    } else {
                        studentList.add(removedStudent);
                        filteredList.add(removedStudent);
                        adapter.notifyItemInserted(filteredList.size() - 1);

                        // Re-add to database
                        dbHelper.addStudent(removedStudent);
                        Log.d(TAG, "Student restored to database: " + removedStudent.getId());
                    }
                })
                .addCallback(new Snackbar.Callback() {
                    @Override
                    public void onDismissed(Snackbar snackbar, int event) {
                        // If snackbar dismissed without UNDO, delete from database permanently
                        if (event != DISMISS_EVENT_ACTION) {
                            int result = dbHelper.deleteStudent(removedStudent.getId());
                            if (result > 0) {
                                Log.d(TAG, "Student permanently deleted from database: " + removedStudent.getId());
                            } else {
                                Log.e(TAG, "Failed to delete student from database: " + removedStudent.getId());
                            }
                        }
                    }
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Close database connection
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}