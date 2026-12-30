package com.example.decora;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class ImageUtils {

    private static final int MAX_SIZE = 1024;

    /** Decodes a gallery/camera image, scales it down and fixes its rotation. */
    public static Bitmap decodeUri(Context ctx, Uri uri) throws IOException {
        ContentResolver cr = ctx.getContentResolver();

        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = cr.openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, bounds);
        }
        int sample = 1;
        while (bounds.outWidth / sample > MAX_SIZE * 2 || bounds.outHeight / sample > MAX_SIZE * 2) {
            sample *= 2;
        }

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        Bitmap bmp;
        try (InputStream in = cr.openInputStream(uri)) {
            bmp = BitmapFactory.decodeStream(in, null, opts);
        }
        if (bmp == null) throw new IOException("Could not decode image");

        int rotation = 0;
        try (InputStream in = cr.openInputStream(uri)) {
            ExifInterface exif = new ExifInterface(in);
            int o = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL);
            if (o == ExifInterface.ORIENTATION_ROTATE_90) rotation = 90;
            else if (o == ExifInterface.ORIENTATION_ROTATE_180) rotation = 180;
            else if (o == ExifInterface.ORIENTATION_ROTATE_270) rotation = 270;
        } catch (Exception ignored) { }

        float scale = Math.min(1f, (float) MAX_SIZE / Math.max(bmp.getWidth(), bmp.getHeight()));
        Matrix m = new Matrix();
        if (scale < 1f) m.postScale(scale, scale);
        if (rotation != 0) m.postRotate(rotation);
        if (!m.isIdentity()) {
            bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
        }
        return bmp;
    }

    /** Saves a bitmap in the app's private storage and returns its file path. */
    public static String saveToAppStorage(Context ctx, Bitmap bmp, String prefix) throws IOException {
        File dir = new File(ctx.getFilesDir(), "designs");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, prefix + "_" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream out = new FileOutputStream(file)) {
            bmp.compress(Bitmap.CompressFormat.JPEG, 90, out);
        }
        return file.getAbsolutePath();
    }

    public static Bitmap loadFromPath(String path) {
        return path == null ? null : BitmapFactory.decodeFile(path);
    }

    /** Loads a small, memory-friendly version of a saved image. */
    public static Bitmap loadThumbnail(String path, int reqSize) {
        if (path == null) return null;
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, o);
        int sample = 1;
        while (o.outWidth / (sample * 2) >= reqSize && o.outHeight / (sample * 2) >= reqSize) {
            sample *= 2;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        return BitmapFactory.decodeFile(path, opts);
    }

    public static void deleteFile(String path) {
        if (path == null) return;
        File f = new File(path);
        if (f.exists()) f.delete();
    }
    /** Saves a bitmap to the phone's gallery. Returns a readable location. */
    public static String saveToGallery(Context ctx, Bitmap bmp) throws IOException {
        String name = "Decora_" + System.currentTimeMillis() + ".jpg";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Decora");
            values.put(MediaStore.Images.Media.IS_PENDING, 1);

            ContentResolver cr = ctx.getContentResolver();
            Uri uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new IOException("Could not create gallery entry");
            try (OutputStream out = cr.openOutputStream(uri)) {
                bmp.compress(Bitmap.CompressFormat.JPEG, 95, out);
            }
            values.clear();
            values.put(MediaStore.Images.Media.IS_PENDING, 0);
            cr.update(uri, values, null, null);
            return "Pictures/Decora";
        } else {
            // Older phones: app-specific pictures folder (no permission needed)
            File dir = ctx.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            File file = new File(dir, name);
            try (FileOutputStream out = new FileOutputStream(file)) {
                bmp.compress(Bitmap.CompressFormat.JPEG, 95, out);
            }
            return file.getAbsolutePath();
        }
    }
}