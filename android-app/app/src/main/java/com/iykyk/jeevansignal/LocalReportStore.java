package com.iykyk.jeevansignal;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Local-only report storage. The sensitive report body is encrypted with an Android Keystore key. */
final class LocalReportStore extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "jeevansignal-reports.db";
    private static final int DATABASE_VERSION = 1;
    private static final String KEY_ALIAS = "jeevansignal.report-payload.v1";
    private static final String TABLE = "reports";

    LocalReportStore(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "id TEXT PRIMARY KEY NOT NULL, "
                + "created_at INTEGER NOT NULL, "
                + "sealed_payload BLOB NOT NULL"
                + ")");
        db.execSQL("CREATE INDEX reports_created_at ON " + TABLE + "(created_at DESC)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Schema migrations must preserve encrypted reports. Never drop user reports automatically.
        throw new IllegalStateException("A report database migration is required.");
    }

    void save(EmergencyReport report) throws Exception {
        byte[] sealed = encrypt(report.toJson().toString());
        ContentValues values = new ContentValues();
        values.put("id", report.id);
        values.put("created_at", report.createdAt);
        values.put("sealed_payload", sealed);
        getWritableDatabase().insertOrThrow(TABLE, null, values);
    }

    List<EmergencyReport> getAll() {
        List<EmergencyReport> reports = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(
                TABLE,
                new String[]{"id", "created_at", "sealed_payload"},
                null, null, null, null,
                "created_at DESC")) {
            while (cursor.moveToNext()) {
                String id = cursor.getString(0);
                long createdAt = cursor.getLong(1);
                String payload = decrypt(cursor.getBlob(2));
                reports.add(EmergencyReport.fromJson(id, createdAt, new JSONObject(payload)));
            }
            return reports;
        } catch (Exception error) {
            throw new IllegalStateException("Saved reports could not be opened securely.", error);
        }
    }

    private byte[] encrypt(String plainText) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
        byte[] iv = cipher.getIV();
        byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        byte[] sealed = Arrays.copyOf(iv, iv.length + encrypted.length);
        System.arraycopy(encrypted, 0, sealed, iv.length, encrypted.length);
        return sealed;
    }

    private String decrypt(byte[] sealed) throws GeneralSecurityException {
        if (sealed == null || sealed.length <= 12) {
            throw new GeneralSecurityException("Encrypted report payload is incomplete.");
        }
        byte[] iv = Arrays.copyOfRange(sealed, 0, 12);
        byte[] encrypted = Arrays.copyOfRange(sealed, 12, sealed.length);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), new GCMParameterSpec(128, iv));
        return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
    }

    private SecretKey getOrCreateKey() throws GeneralSecurityException {
        try {
            KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
            keyStore.load(null);
            java.security.Key stored = keyStore.getKey(KEY_ALIAS, null);
            if (stored instanceof SecretKey) return (SecretKey) stored;

            KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            generator.init(new KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setRandomizedEncryptionRequired(true)
                    .build());
            return generator.generateKey();
        } catch (java.io.IOException | java.security.cert.CertificateException error) {
            throw new GeneralSecurityException("Android Keystore is unavailable.", error);
        }
    }
}
