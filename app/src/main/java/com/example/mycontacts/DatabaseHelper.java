package com.example.mycontacts;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "contacts.db";
    private static final int DATABASE_VERSION = 5; // Updated version
    private static final String TABLE_CONTACTS = "contacts";
    private static final String TABLE_HIDDEN_CALL_LOGS = "hidden_call_logs";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_SURNAME = "surname";
    private static final String COLUMN_PHONE = "phone";
    private static final String COLUMN_COMPANY = "company";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_ADDRESS = "address";
    private static final String COLUMN_BIRTHDAY = "birthday";
    private static final String COLUMN_NOTE = "note";
    private static final String COLUMN_IMAGE = "image";
    private static final String COLUMN_SAVE_DATE = "save_date";
    private static final String COLUMN_EMOJI = "emoji";
    private static final String COLUMN_IS_FAVORITE = "is_favorite";
    private static final String COLUMN_COUNTRY_CODE = "country_code";
    private static final String COLUMN_CALL_NUMBER = "call_number";
    private static final String COLUMN_CALL_TYPE = "call_type";
    private static final String COLUMN_DATE_KEY = "date_key";
    private static final String TABLE_DELETED_CONTACTS = "deleted_contacts";
    private static final String COLUMN_DELETED_DATE = "deleted_date";
    private static final String COLUMN_EXPIRY_DATE = "expiry_date";


    private Context context;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    private static String escapeCsv(String input) {
        if (input == null) return "";
        String escaped = input.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create main contacts table
        String createContactsTable = "CREATE TABLE " + TABLE_CONTACTS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAME + " TEXT, " +
                COLUMN_SURNAME + " TEXT, " +
                COLUMN_PHONE + " TEXT, " +
                COLUMN_COMPANY + " TEXT, " +
                COLUMN_EMAIL + " TEXT, " +
                COLUMN_ADDRESS + " TEXT, " +
                COLUMN_BIRTHDAY + " TEXT, " +
                COLUMN_NOTE + " TEXT, " +
                COLUMN_IMAGE + " TEXT, " +
                COLUMN_SAVE_DATE + " TEXT, " +
                COLUMN_EMOJI + " TEXT, " +
                COLUMN_IS_FAVORITE + " INTEGER DEFAULT 0, " +
                COLUMN_COUNTRY_CODE + " TEXT, " +
                "country_name TEXT, " +
                "clean_phone TEXT)";
        db.execSQL(createContactsTable);

        String createDeletedContactsTable = "CREATE TABLE " + TABLE_DELETED_CONTACTS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAME + " TEXT, " +
                COLUMN_SURNAME + " TEXT, " +
                COLUMN_PHONE + " TEXT, " +
                COLUMN_COMPANY + " TEXT, " +
                COLUMN_EMAIL + " TEXT, " +
                COLUMN_ADDRESS + " TEXT, " +
                COLUMN_BIRTHDAY + " TEXT, " +
                COLUMN_NOTE + " TEXT, " +
                COLUMN_IMAGE + " TEXT, " +
                COLUMN_SAVE_DATE + " TEXT, " +
                COLUMN_EMOJI + " TEXT, " +
                COLUMN_IS_FAVORITE + " INTEGER DEFAULT 0, " +
                COLUMN_COUNTRY_CODE + " TEXT, " +
                "country_name TEXT, " +
                COLUMN_DELETED_DATE + " TEXT, " +
                COLUMN_EXPIRY_DATE + " TEXT)";
        db.execSQL(createDeletedContactsTable);

        String createHiddenCallLogsTable = "CREATE TABLE " + TABLE_HIDDEN_CALL_LOGS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_CALL_NUMBER + " TEXT, " +
                COLUMN_CALL_TYPE + " INTEGER, " +
                COLUMN_DATE_KEY + " TEXT)";
        db.execSQL(createHiddenCallLogsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_CONTACTS + " ADD COLUMN country_name TEXT");
        }
        if (oldVersion < 3) {
            String createHiddenCallLogsTable = "CREATE TABLE " + TABLE_HIDDEN_CALL_LOGS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_CALL_NUMBER + " TEXT, " +
                    COLUMN_CALL_TYPE + " INTEGER, " +
                    COLUMN_DATE_KEY + " TEXT)";
            db.execSQL(createHiddenCallLogsTable);
        }
        if (oldVersion < 4) {
            // Add deleted_contacts table for version 4
            String createDeletedContactsTable = "CREATE TABLE " + TABLE_DELETED_CONTACTS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT, " +
                    COLUMN_SURNAME + " TEXT, " +
                    COLUMN_PHONE + " TEXT, " +
                    COLUMN_COMPANY + " TEXT, " +
                    COLUMN_EMAIL + " TEXT, " +
                    COLUMN_ADDRESS + " TEXT, " +
                    COLUMN_BIRTHDAY + " TEXT, " +
                    COLUMN_NOTE + " TEXT, " +
                    COLUMN_IMAGE + " TEXT, " +
                    COLUMN_SAVE_DATE + " TEXT, " +
                    COLUMN_EMOJI + " TEXT, " +
                    COLUMN_IS_FAVORITE + " INTEGER DEFAULT 0, " +
                    COLUMN_COUNTRY_CODE + " TEXT, " +
                    "country_name TEXT, " +
                    COLUMN_DELETED_DATE + " TEXT, " +
                    COLUMN_EXPIRY_DATE + " TEXT)";
            db.execSQL(createDeletedContactsTable);
        }
    }

    // Add these methods to DatabaseHelper class
    public long addToDeletedContacts(Contact contact) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        // Copy all contact data
        values.put(COLUMN_NAME, contact.getName());
        values.put(COLUMN_SURNAME, contact.getSurname());
        values.put(COLUMN_PHONE, contact.getPhoneNumber());
        values.put(COLUMN_COMPANY, contact.getCompany());
        values.put(COLUMN_EMAIL, contact.getEmail());
        values.put(COLUMN_ADDRESS, contact.getAddress());
        values.put(COLUMN_BIRTHDAY, contact.getBirthday());
        values.put(COLUMN_NOTE, contact.getNote());
        values.put(COLUMN_IMAGE, contact.getImagePath());
        values.put(COLUMN_SAVE_DATE, contact.getSaveDate());
        values.put(COLUMN_EMOJI, contact.getEmoji());
        values.put(COLUMN_IS_FAVORITE, contact.isFavorite() ? 1 : 0);
        values.put(COLUMN_COUNTRY_CODE, contact.getCountryCode());
        values.put("country_name", contact.getCountryName());

        // Add deletion date and expiry (15 days from now)
        long currentTime = System.currentTimeMillis();
        long expiryTime = currentTime + (15L * 24 * 60 * 60 * 1000); // 15 days in milliseconds

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        values.put(COLUMN_DELETED_DATE, sdf.format(new Date(currentTime)));
        values.put(COLUMN_EXPIRY_DATE, sdf.format(new Date(expiryTime)));

        long result = db.insert(TABLE_DELETED_CONTACTS, null, values);
        db.close();
        Log.d("DatabaseHelper", "Added to deleted contacts: " + contact.getFullName() + ", ID: " + result);
        return result;
    }

    public List<Contact> getDeletedContacts() {
        List<Contact> deletedContacts = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_DELETED_CONTACTS +
                " ORDER BY " + COLUMN_DELETED_DATE + " DESC", null);

        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    do {
                        Contact contact = createDeletedContactFromCursor(cursor);
                        deletedContacts.add(contact);
                    } while (cursor.moveToNext());
                }
            } catch (Exception e) {
                Log.e("DatabaseHelper", "Error reading deleted contacts: " + e.getMessage());
            } finally {
                cursor.close();
            }
        }
        db.close();
        return deletedContacts;
    }

    public boolean restoreContact(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(TABLE_DELETED_CONTACTS, null,
                COLUMN_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            try {
                Contact contact = createDeletedContactFromCursor(cursor);

                // Insert back to main contacts table
                ContentValues values = new ContentValues();
                values.put(COLUMN_NAME, contact.getName());
                values.put(COLUMN_SURNAME, contact.getSurname());
                values.put(COLUMN_PHONE, contact.getPhoneNumber());
                values.put(COLUMN_COMPANY, contact.getCompany());
                values.put(COLUMN_EMAIL, contact.getEmail());
                values.put(COLUMN_ADDRESS, contact.getAddress());
                values.put(COLUMN_BIRTHDAY, contact.getBirthday());
                values.put(COLUMN_NOTE, contact.getNote());
                values.put(COLUMN_IMAGE, contact.getImagePath());
                values.put(COLUMN_SAVE_DATE, contact.getSaveDate());
                values.put(COLUMN_EMOJI, contact.getEmoji());
                values.put(COLUMN_IS_FAVORITE, contact.isFavorite() ? 1 : 0);
                values.put(COLUMN_COUNTRY_CODE, contact.getCountryCode());
                values.put("country_name", contact.getCountryName());

                long insertId = db.insertWithOnConflict(TABLE_CONTACTS, null, values,
                        SQLiteDatabase.CONFLICT_IGNORE);

                // If successfully restored, remove from deleted contacts
                if (insertId != -1) {
                    db.delete(TABLE_DELETED_CONTACTS, COLUMN_ID + "=?",
                            new String[]{String.valueOf(id)});
                    cursor.close();
                    db.close();
                    return true;
                }
            } catch (Exception e) {
                Log.e("DatabaseHelper", "Error restoring contact: " + e.getMessage());
            } finally {
                cursor.close();
            }
        }
        db.close();
        return false;
    }

    public boolean permanentlyDeleteContact(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Get the contact first to delete image file if exists
        Cursor cursor = db.query(TABLE_DELETED_CONTACTS, new String[]{COLUMN_IMAGE},
                COLUMN_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            String imagePath = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE));
            if (imagePath != null && !imagePath.isEmpty()) {
                File imageFile = new File(imagePath);
                if (imageFile.exists()) {
                    imageFile.delete();
                    Log.d("DatabaseHelper", "Deleted image file: " + imagePath);
                }
            }
            cursor.close();
        }

        int result = db.delete(TABLE_DELETED_CONTACTS, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public void cleanupExpiredContacts() {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            String currentTime = sdf.format(new Date());

            // Check if table exists before deleting
            Cursor cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='" +
                    TABLE_DELETED_CONTACTS + "'", null);
            boolean tableExists = cursor != null && cursor.getCount() > 0;
            if (cursor != null) {
                cursor.close();
            }

            if (tableExists) {
                db.delete(TABLE_DELETED_CONTACTS, COLUMN_EXPIRY_DATE + " <= ?",
                        new String[]{currentTime});
                Log.d("DatabaseHelper", "Cleaned up expired deleted contacts");
            } else {
                Log.d("DatabaseHelper", "Deleted contacts table doesn't exist yet");
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error cleaning up expired contacts: " + e.getMessage());
        } finally {
            db.close();
        }
    }

    public String getDaysRemaining(String expiryDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date expiry = sdf.parse(expiryDate);
            Date now = new Date();

            long diff = expiry.getTime() - now.getTime();
            long days = diff / (1000 * 60 * 60 * 24);

            if (days <= 0) {
                return "Expired";
            } else {
                return days + " days";
            }
        } catch (Exception e) {
            return "Unknown";
        }
    }

    private Contact createDeletedContactFromCursor(Cursor cursor) {
        return new Contact(
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SURNAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMPANY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ADDRESS)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BIRTHDAY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SAVE_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMOJI)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_FAVORITE)) == 1,
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COUNTRY_CODE)),
                cursor.getString(cursor.getColumnIndexOrThrow("country_name"))
        );
    }

    public String getDeletedDate(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DELETED_CONTACTS, new String[]{COLUMN_DELETED_DATE},
                COLUMN_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);
        String deletedDate = "";
        if (cursor != null && cursor.moveToFirst()) {
            deletedDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DELETED_DATE));
            cursor.close();
        }
        db.close();
        return deletedDate;
    }

    public String getExpiryDate(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DELETED_CONTACTS, new String[]{COLUMN_EXPIRY_DATE},
                COLUMN_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);
        String expiryDate = "";
        if (cursor != null && cursor.moveToFirst()) {
            expiryDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPIRY_DATE));
            cursor.close();
        }
        db.close();
        return expiryDate;
    }

    public boolean toggleFavorite(int id, boolean isFavorite) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_IS_FAVORITE, isFavorite ? 1 : 0);
        int result = db.update(TABLE_CONTACTS, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        Log.d("DatabaseHelper", "Toggled favorite for ID: " + id + ", isFavorite: " + isFavorite + ", Result: " + (result > 0));
        return result > 0;
    }

    public List<Contact> getAllContacts() {
        List<Contact> contacts = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CONTACTS + " ORDER BY " + COLUMN_NAME, null);
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    do {
                        contacts.add(createContactFromCursor(cursor));
                    } while (cursor.moveToNext());
                }
            } catch (Exception e) {
                Log.e("DatabaseHelper", "Error reading contacts: " + e.getMessage());
            } finally {
                cursor.close();
            }
        }
        db.close();
        Log.d("DatabaseHelper", "Retrieved " + contacts.size() + " contacts");
        return contacts;
    }

    public Contact getContactById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CONTACTS, null, COLUMN_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        Contact contact = null;
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    contact = createContactFromCursor(cursor);
                }
            } catch (Exception e) {
                Log.e("DatabaseHelper", "Error reading contact by ID: " + e.getMessage());
            } finally {
                cursor.close();
            }
        }
        db.close();
        Log.d("DatabaseHelper", "Queried contact ID: " + id + ", Found: " + (contact != null ? contact.getFullName() : "null"));
        return contact;
    }

    public Contact getContactByPhone(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            Log.d("DatabaseHelper", "Empty or null phone number");
            return null;
        }
        String cleanNumber = phoneNumber.replaceAll("[^0-9]", "");
        if (cleanNumber.length() < 7) {
            Log.d("DatabaseHelper", "Invalid phone number: " + cleanNumber);
            return null;
        }
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CONTACTS, null, "clean_phone = ?", new String[]{cleanNumber}, null, null, null);
        Contact contact = null;
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    contact = createContactFromCursor(cursor);
                }
            } catch (Exception e) {
                Log.e("DatabaseHelper", "Error reading contact by phone: " + e.getMessage());
            } finally {
                cursor.close();
            }
        }
        db.close();
        Log.d("DatabaseHelper", "Queried phone: " + cleanNumber + ", Found: " + (contact != null ? contact.getFullName() : "null"));
        return contact;
    }

    public List<Contact> getFavoriteContacts() {
        List<Contact> contacts = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CONTACTS, null, COLUMN_IS_FAVORITE + "=?", new String[]{"1"}, null, null, COLUMN_NAME);
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    do {
                        contacts.add(createContactFromCursor(cursor));
                    } while (cursor.moveToNext());
                }
            } catch (Exception e) {
                Log.e("DatabaseHelper", "Error reading favorite contacts: " + e.getMessage());
            } finally {
                cursor.close();
            }
        }
        db.close();
        Log.d("DatabaseHelper", "Retrieved " + contacts.size() + " favorite contacts");
        return contacts;
    }

    public long addContact(Contact contact) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, contact.getName());
        values.put(COLUMN_SURNAME, contact.getSurname());
        values.put(COLUMN_PHONE, contact.getPhoneNumber());
        values.put(COLUMN_COMPANY, contact.getCompany());
        values.put(COLUMN_EMAIL, contact.getEmail());
        values.put(COLUMN_ADDRESS, contact.getAddress());
        values.put(COLUMN_BIRTHDAY, contact.getBirthday());
        values.put(COLUMN_NOTE, contact.getNote());
        values.put(COLUMN_IMAGE, contact.getImagePath());
        values.put(COLUMN_SAVE_DATE, contact.getSaveDate());
        values.put(COLUMN_EMOJI, contact.getEmoji());
        values.put(COLUMN_COUNTRY_CODE, contact.getCountryCode());
        values.put("country_name", contact.getCountryName());
        values.put(COLUMN_IS_FAVORITE, contact.isFavorite() ? 1 : 0);
        String cleanNumber = contact.getPhoneNumber().replaceAll("[^0-9]", "");
        values.put("clean_phone", cleanNumber.length() >= 7 ? cleanNumber : null);
        long result = db.insertWithOnConflict(TABLE_CONTACTS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        db.close();
        Log.d("DatabaseHelper", "Added contact: " + contact.getFullName() + ", ID: " + result);
        return result;
    }

    public boolean updateContact(Contact contact) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, contact.getName());
        values.put(COLUMN_SURNAME, contact.getSurname());
        values.put(COLUMN_PHONE, contact.getPhoneNumber());
        values.put(COLUMN_COMPANY, contact.getCompany());
        values.put(COLUMN_EMAIL, contact.getEmail());
        values.put(COLUMN_ADDRESS, contact.getAddress());
        values.put(COLUMN_BIRTHDAY, contact.getBirthday());
        values.put(COLUMN_NOTE, contact.getNote());
        values.put(COLUMN_IMAGE, contact.getImagePath());
        values.put(COLUMN_EMOJI, contact.getEmoji());
        values.put("country_name", contact.getCountryName());
        values.put(COLUMN_COUNTRY_CODE, contact.getCountryCode());
        values.put(COLUMN_IS_FAVORITE, contact.isFavorite() ? 1 : 0);
        int result = db.update(TABLE_CONTACTS, values, COLUMN_ID + "=?", new String[]{String.valueOf(contact.getId())});
        db.close();
        Log.d("DatabaseHelper", "Updated contact: " + contact.getFullName() + ", Result: " + (result > 0));
        return result > 0;
    }

    public List<Contact> getContactsByPhonePrefix(String prefix) {
        List<Contact> contacts = new ArrayList<>();
        if (prefix == null || prefix.isEmpty()) {
            Log.d("DatabaseHelper", "Empty or null prefix, returning empty list");
            return contacts;
        }
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CONTACTS, null, COLUMN_PHONE + " LIKE ?", new String[]{"%" + prefix + "%"}, null, null, null);
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    do {
                        contacts.add(createContactFromCursor(cursor));
                    } while (cursor.moveToNext());
                }
            } catch (Exception e) {
                Log.e("DatabaseHelper", "Error reading contacts by prefix: " + e.getMessage());
            } finally {
                cursor.close();
            }
        }
        db.close();
        Log.d("DatabaseHelper", "Queried prefix: " + prefix + ", Found: " + contacts.size() + " contacts");
        return contacts;
    }

    public boolean deleteContact(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_CONTACTS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        Log.d("DatabaseHelper", "Deleted contact ID: " + id + ", Result: " + (result > 0));
        return result > 0;
    }

    public void addHiddenCallLog(String number, int callType, String dateKey) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        String cleanNumber = number.replaceAll("[^0-9]", "");
        if (cleanNumber.startsWith("91")) {
            cleanNumber = cleanNumber.substring(2);
        } else if (cleanNumber.startsWith("+91")) {
            cleanNumber = cleanNumber.substring(3);
        }
        values.put(COLUMN_CALL_NUMBER, cleanNumber);
        values.put(COLUMN_CALL_TYPE, callType);
        values.put(COLUMN_DATE_KEY, dateKey);
        long result = db.insert(TABLE_HIDDEN_CALL_LOGS, null, values);
        db.close();
        Log.d("DatabaseHelper", "Added hidden call log: number=" + cleanNumber + ", type=" + callType + ", date=" + dateKey + ", Result: " + (result != -1));
    }

    // Update isCallLogHidden for consistency
    public boolean isCallLogHidden(String number, int callType, String dateKey) {
        String cleanNumber = number.replaceAll("[^0-9]", "");
        if (cleanNumber.startsWith("91")) {
            cleanNumber = cleanNumber.substring(2);
        } else if (cleanNumber.startsWith("+91")) {
            cleanNumber = cleanNumber.substring(3);
        }
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_HIDDEN_CALL_LOGS, null,
                COLUMN_CALL_NUMBER + " = ? AND " + COLUMN_CALL_TYPE + " = ? AND " + COLUMN_DATE_KEY + " = ?",
                new String[]{cleanNumber, String.valueOf(callType), dateKey}, null, null, null);
        boolean isHidden = cursor != null && cursor.getCount() > 0;
        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return isHidden;
    }

    // New method to get hidden call log keys
    public Set<String> getHiddenCallLogKeys() {
        Set<String> hiddenKeys = new HashSet<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_HIDDEN_CALL_LOGS, new String[]{COLUMN_CALL_NUMBER, COLUMN_CALL_TYPE, COLUMN_DATE_KEY},
                null, null, null, null, null);
        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    String number = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CALL_NUMBER));
                    int callType = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CALL_TYPE));
                    String dateKey = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_KEY));
                    String key = number + "_" + callType + "_" + dateKey;
                    hiddenKeys.add(key);
                }
            } catch (Exception e) {
                Log.e("DatabaseHelper", "Error fetching hidden call logs: " + e.getMessage());
            } finally {
                cursor.close();
            }
        }
        db.close();
        return hiddenKeys;
    }
    public void writeAllContactsToCsv() {
        SharedPreferences prefs = context.getSharedPreferences("MyContactsPrefs", Context.MODE_PRIVATE);
        String backupFilePath = prefs.getString("current_backup_file", null);
        if (backupFilePath == null) return;

        File backupFile = new File(backupFilePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(backupFile))) {
            writer.write("id,name,surname,phone,company,email,address,birthday,note,save_date,emoji\n");
            List<Contact> contacts = getAllContacts();
            Collections.sort(contacts, Comparator.comparing(Contact::getFullName, String.CASE_INSENSITIVE_ORDER));
            int csvId = 1;
            for (Contact contact : contacts) {
                writer.write(String.format(Locale.getDefault(),
                        "%d,%s,%s,\"%s\",%s,%s,%s,%s,%s,%s,%s\n",
                        csvId++,
                        escapeCsv(contact.getName()),
                        escapeCsv(contact.getSurname()),
                        escapeCsv(contact.getPhoneNumber()),
                        escapeCsv(contact.getCompany()),
                        escapeCsv(contact.getEmail()),
                        escapeCsv(contact.getAddress()),
                        escapeCsv(contact.getBirthday()),
                        escapeCsv(contact.getNote()),
                        escapeCsv(contact.getSaveDate()),
                        escapeCsv(contact.getEmoji())
                ));
            }
            Log.d("DatabaseHelper", "Exported contacts to CSV: " + backupFilePath);
        } catch (IOException e) {
            Log.e("DatabaseHelper", "Error exporting to CSV: " + e.getMessage());
        }
    }

    public void appendContactToCsv(Contact contact) {
        SharedPreferences prefs = context.getSharedPreferences("MyContactsPrefs", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("csv_enabled", false)) return;
        String backupFilePath = prefs.getString("current_backup_file", null);
        if (backupFilePath == null) return;

        File backupFile = new File(backupFilePath);
        if (!backupFile.exists()) {
            prefs.edit().remove("current_backup_file").apply();
            return;
        }
        writeAllContactsToCsv();
    }

    public void updateContactInCsv(Contact contact) {
        SharedPreferences prefs = context.getSharedPreferences("MyContactsPrefs", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("csv_enabled", false)) return;
        String backupFilePath = prefs.getString("current_backup_file", null);
        if (backupFilePath == null) return;

        File backupFile = new File(backupFilePath);
        if (!backupFile.exists()) {
            prefs.edit().remove("current_backup_file").apply();
            return;
        }
        writeAllContactsToCsv();
    }

    private Contact createContactFromCursor(Cursor cursor) {
        return new Contact(
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SURNAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMPANY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ADDRESS)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BIRTHDAY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SAVE_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMOJI)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_FAVORITE)) == 1,
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COUNTRY_CODE)),
                cursor.getString(cursor.getColumnIndexOrThrow("country_name"))
        );
    }
}