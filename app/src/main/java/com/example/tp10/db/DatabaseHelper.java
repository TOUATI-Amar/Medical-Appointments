package com.example.tp10.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.tp10.model.Appointment;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "medical_appointments.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD_HASH = "password_hash";

    public static final String TABLE_APPOINTMENTS = "appointments";
    public static final String COLUMN_APT_ID = "id";
    public static final String COLUMN_APT_LAST_NAME = "last_name";
    public static final String COLUMN_APT_FIRST_NAME = "first_name";
    public static final String COLUMN_APT_EMAIL = "email";
    public static final String COLUMN_APT_PHONE = "phone";
    public static final String COLUMN_APT_AGE = "age";
    public static final String COLUMN_APT_SEX = "sex";
    public static final String COLUMN_APT_DATE = "date";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USERNAME + " TEXT UNIQUE,"
                + COLUMN_PASSWORD_HASH + " TEXT" + ")";

        String CREATE_APPOINTMENTS_TABLE = "CREATE TABLE " + TABLE_APPOINTMENTS + "("
                + COLUMN_APT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_APT_LAST_NAME + " TEXT,"
                + COLUMN_APT_FIRST_NAME + " TEXT,"
                + COLUMN_APT_EMAIL + " TEXT,"
                + COLUMN_APT_PHONE + " TEXT,"
                + COLUMN_APT_AGE + " INTEGER,"
                + COLUMN_APT_SEX + " TEXT,"
                + COLUMN_APT_DATE + " TEXT" + ")";

        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_APPOINTMENTS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_APPOINTMENTS);
        onCreate(db);
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return password;
        }
    }

    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD_HASH, hashPassword(password));
        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    public boolean checkLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hashedPassword = hashPassword(password);
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER_ID},
                COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD_HASH + " = ?",
                new String[]{username, hashedPassword},
                null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public boolean addAppointment(String lastName, String firstName, String email, String phone, int age, String sex, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_APT_LAST_NAME, lastName);
        values.put(COLUMN_APT_FIRST_NAME, firstName);
        values.put(COLUMN_APT_EMAIL, email);
        values.put(COLUMN_APT_PHONE, phone);
        values.put(COLUMN_APT_AGE, age);
        values.put(COLUMN_APT_SEX, sex);
        values.put(COLUMN_APT_DATE, date);
        long result = db.insert(TABLE_APPOINTMENTS, null, values);
        db.close();
        return result != -1;
    }

    public List<Appointment> getAllAppointments() {
        List<Appointment> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_APPOINTMENTS, null);
        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_APT_ID));
                String lastName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APT_LAST_NAME));
                String firstName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APT_FIRST_NAME));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APT_EMAIL));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APT_PHONE));
                int age = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_APT_AGE));
                String sex = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APT_SEX));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_APT_DATE));

                list.add(new Appointment(id, lastName, firstName, email, phone, age, sex, date));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public void deleteAppointment(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_APPOINTMENTS, COLUMN_APT_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public int getTotalAppointments() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_APPOINTMENTS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    public double getAverageAge() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT AVG(" + COLUMN_APT_AGE + ") FROM " + TABLE_APPOINTMENTS, null);
        double avg = 0.0;
        if (cursor.moveToFirst()) {
            avg = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return avg;
    }

    public int getMaleCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_APPOINTMENTS + " WHERE " + COLUMN_APT_SEX + " = 'Male'", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    public int getFemaleCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_APPOINTMENTS + " WHERE " + COLUMN_APT_SEX + " = 'Female'", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }
}
