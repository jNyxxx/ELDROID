package com.example.recycleviewer;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {
    static String DATABASE = "school.db";
    static String STUDENTS = "students";
    private static final String TAG = "DBHelper";

    public DBHelper(Context context) {
        super(context, DATABASE, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        String sql = "CREATE TABLE " + STUDENTS + " (" +
                "id TEXT PRIMARY KEY, " +
                "name TEXT, " +
                "lastname TEXT, " +
                "firstname TEXT, " +
                "course TEXT, " +
                "level TEXT, " +
                "imageUrl TEXT)";
        sqLiteDatabase.execSQL(sql);
        Log.d(TAG, "Database table created");
    }

    // Update student - takes old ID to find the record, updates with new data
    public long updateStudent(Student student, String oldId) {
        long result = -1;
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();

            // If ID changed, we need to delete old record and insert new one
            // because ID is PRIMARY KEY and can't be updated directly
            if (!student.getId().equals(oldId)) {
                Log.d(TAG, "ID changed from " + oldId + " to " + student.getId());

                // Delete old record
                db.delete(STUDENTS, "id=?", new String[]{oldId});

                // Insert with new ID
                ContentValues cv = new ContentValues();
                cv.put("id", student.getId());
                cv.put("name", student.getName());
                cv.put("lastname", student.getLastname());
                cv.put("firstname", student.getFirstname());
                cv.put("course", student.getCourse());
                cv.put("level", student.getLevel());
                cv.put("imageUrl", student.getImageUrl());

                result = db.insert(STUDENTS, null, cv);
            } else {
                // ID didn't change, just update normally
                ContentValues cv = new ContentValues();
                cv.put("name", student.getName());
                cv.put("lastname", student.getLastname());
                cv.put("firstname", student.getFirstname());
                cv.put("course", student.getCourse());
                cv.put("level", student.getLevel());
                cv.put("imageUrl", student.getImageUrl());

                result = db.update(STUDENTS, cv, "id=?", new String[]{oldId});
            }

            if (result > 0 || result == 1) {
                Log.d(TAG, "Updated student successfully");
            } else {
                Log.e(TAG, "Failed to update student");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating student: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (db != null) {
                db.close();
            }
        }
        return result;
    }

    public int deleteStudent(String id) {
        SQLiteDatabase db = null;
        int result = 0;
        try {
            db = this.getWritableDatabase();
            result = db.delete(STUDENTS, "id=?", new String[]{id});

            if (result > 0) {
                Log.d(TAG, "Deleted student: " + id);
            } else {
                Log.e(TAG, "Failed to delete student: " + id);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error deleting student: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (db != null) {
                db.close();
            }
        }
        return result;
    }

    public ArrayList<Student> getAll() {
        ArrayList<Student> list = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();
            cursor = db.query(STUDENTS, null, null, null, null, null, "name");

            if (cursor != null && cursor.moveToFirst()) {
                while (!cursor.isAfterLast()) {
                    String id = cursor.getString(0);
                    String name = cursor.getString(1);
                    String lastname = cursor.getString(2);
                    String firstname = cursor.getString(3);
                    String course = cursor.getString(4);
                    String level = cursor.getString(5);
                    String imageUrl = cursor.getString(6);

                    Student student = new Student(id, name, lastname, firstname, course, level, imageUrl);
                    list.add(student);
                    cursor.moveToNext();
                }
                Log.d(TAG, "Retrieved " + list.size() + " students from database");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error retrieving students: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }
        return list;
    }

    public long addStudent(Student student) {
        long result = -1;
        SQLiteDatabase db = null;

        try {
            db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("id", student.getId());
            cv.put("name", student.getName());
            cv.put("lastname", student.getLastname());
            cv.put("firstname", student.getFirstname());
            cv.put("course", student.getCourse());
            cv.put("level", student.getLevel());
            cv.put("imageUrl", student.getImageUrl());

            result = db.insert(STUDENTS, null, cv);

            if (result > 0) {
                Log.d(TAG, "Added student: " + student.getId());
            } else {
                Log.e(TAG, "Failed to add student: " + student.getId());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error adding student: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (db != null) {
                db.close();
            }
        }
        return result;
    }

    public boolean studentExists(String id) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        boolean exists = false;

        try {
            db = this.getReadableDatabase();
            cursor = db.query(STUDENTS, new String[]{"id"}, "id=?",
                    new String[]{id}, null, null, null);
            exists = (cursor != null && cursor.getCount() > 0);
        } catch (Exception e) {
            Log.e(TAG, "Error checking if student exists: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }
        return exists;
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldVersion, int newVersion) {
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + STUDENTS);
        onCreate(sqLiteDatabase);
        Log.d(TAG, "Database upgraded from version " + oldVersion + " to " + newVersion);
    }
}