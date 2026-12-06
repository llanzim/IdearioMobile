package br.edu.uemg.ideariomobile.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.media.MediaMetadataRetriever;
import android.net.Uri;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class MediaFileHelper {

    public static final String TYPE_PHOTO = "PHOTO";
    public static final String TYPE_VIDEO = "VIDEO";
    public static final String TYPE_AUDIO = "AUDIO";
    public static final String TYPE_SKETCH = "SKETCH";

    private static final String MEDIA_SUBDIR = "media";

    private MediaFileHelper() {
    }

    public static File getMediaDir(Context context) {
        File base = context.getExternalFilesDir(null);
        File dir = new File(base, MEDIA_SUBDIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static File createPhotoFile(Context context) throws IOException {
        return createTimestampedFile(context, "PHOTO_", ".jpg");
    }

    public static File createVideoFile(Context context) throws IOException {
        return createTimestampedFile(context, "VIDEO_", ".mp4");
    }

    public static File createAudioFile(Context context) throws IOException {
        return createTimestampedFile(context, "AUDIO_", ".m4a");
    }

    public static File createSketchFile(Context context) throws IOException {
        return createTimestampedFile(context, "SKETCH_", ".png");
    }

    private static File createTimestampedFile(Context context, String prefix, String extension) throws IOException {
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File dir = getMediaDir(context);
        File file = new File(dir, prefix + stamp + extension);
        if (!file.exists()) {
            file.createNewFile();
        }
        return file;
    }

    public static File copyUriToMediaFile(Context context, Uri sourceUri, String mediaType) {
        if (context == null || sourceUri == null) {
            return null;
        }
        File targetFile = null;
        try {
            targetFile = TYPE_VIDEO.equals(mediaType)
                    ? createVideoFile(context)
                    : createPhotoFile(context);

            try (InputStream in = context.getContentResolver().openInputStream(sourceUri);
                 OutputStream out = new FileOutputStream(targetFile)) {
                if (in == null) {
                    deleteFileSafely(targetFile.getAbsolutePath());
                    return null;
                }
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
                out.flush();
            }

            if (isValidFile(targetFile.getAbsolutePath())) {
                return targetFile;
            }
            deleteFileSafely(targetFile.getAbsolutePath());
            return null;
        } catch (IOException | RuntimeException e) {
            if (targetFile != null) {
                deleteFileSafely(targetFile.getAbsolutePath());
            }
            return null;
        }
    }

    public static Uri getUriForFile(Context context, File file) {
        return FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                file
        );
    }

    public static boolean isValidFile(String path) {
        if (path == null || path.trim().isEmpty()) {
            return false;
        }
        File file = new File(path);
        return file.exists() && file.length() > 0;
    }

    public static void deleteIfEmpty(String path) {
        if (path == null || path.trim().isEmpty()) {
            return;
        }
        File file = new File(path);
        if (file.exists() && file.length() == 0) {
            file.delete();
        }
    }

    public static void deleteFileSafely(String path) {
        if (path == null || path.trim().isEmpty()) {
            return;
        }
        File file = new File(path);
        if (file.exists()) {
            file.delete();
        }
    }

    public static List<File> listMediaFiles(Context context, String mediaType) {
        List<File> result = new ArrayList<>();
        File dir = getMediaDir(context);
        File[] files = dir.listFiles();
        if (files == null) {
            return result;
        }

        for (File file : files) {
            if (!file.isFile() || file.length() <= 0) {
                continue;
            }
            String name = file.getName();
            boolean isPhoto = name.startsWith("PHOTO_") && name.endsWith(".jpg");
            boolean isVideo = name.startsWith("VIDEO_") && name.endsWith(".mp4");

            if (TYPE_PHOTO.equals(mediaType) && isPhoto) {
                result.add(file);
            } else if (TYPE_VIDEO.equals(mediaType) && isVideo) {
                result.add(file);
            } else if ((mediaType == null || mediaType.isEmpty()) && (isPhoto || isVideo)) {
                result.add(file);
            }
        }

        Collections.sort(result, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        return result;
    }

    public static Bitmap decodeSampledBitmap(String path, int reqWidth, int reqHeight) {
        if (!isValidFile(path)) {
            return null;
        }
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, options);
            if (options.outWidth <= 0 || options.outHeight <= 0) {
                return null;
            }

            int inSampleSize = 1;
            while ((options.outHeight / inSampleSize) > reqHeight
                    || (options.outWidth / inSampleSize) > reqWidth) {
                inSampleSize *= 2;
            }

            options.inJustDecodeBounds = false;
            options.inSampleSize = inSampleSize;
            Bitmap bitmap = BitmapFactory.decodeFile(path, options);
            if (bitmap == null) {
                return null;
            }

            return applyExifOrientation(path, bitmap);
        } catch (OutOfMemoryError e) {
            return null;
        }
    }

    private static Bitmap applyExifOrientation(String path, Bitmap bitmap) {
        try {
            ExifInterface exif = new ExifInterface(path);
            int orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
            );
            int degrees = 0;
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) {
                degrees = 90;
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) {
                degrees = 180;
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) {
                degrees = 270;
            }

            if (degrees == 0) {
                return bitmap;
            }

            Matrix matrix = new Matrix();
            matrix.postRotate(degrees);
            Bitmap rotated = Bitmap.createBitmap(
                    bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true
            );
            if (rotated != bitmap) {
                bitmap.recycle();
            }
            return rotated;
        } catch (IOException | OutOfMemoryError e) {
            return bitmap;
        }
    }

    public static Bitmap decodeVideoThumbnail(String path, int maxSize) {
        if (!isValidFile(path)) {
            return null;
        }
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(path);
            Bitmap frame = retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
            if (frame == null) {
                return null;
            }
            int width = frame.getWidth();
            int height = frame.getHeight();
            if (width <= maxSize && height <= maxSize) {
                return frame;
            }
            float ratio = Math.min((float) maxSize / width, (float) maxSize / height);
            int targetW = Math.max(1, Math.round(width * ratio));
            int targetH = Math.max(1, Math.round(height * ratio));
            Bitmap scaled = Bitmap.createScaledBitmap(frame, targetW, targetH, true);
            if (scaled != frame) {
                frame.recycle();
            }
            return scaled;
        } catch (RuntimeException | OutOfMemoryError e) {
            return null;
        } finally {
            try {
                retriever.release();
            } catch (IOException | RuntimeException ignored) {
            }
        }
    }

    public static String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        double kb = bytes / 1024.0;
        if (kb < 1024.0) {
            return String.format(new Locale("pt", "BR"), "%.0f KB", kb);
        }
        double mb = kb / 1024.0;
        return String.format(new Locale("pt", "BR"), "%.1f MB", mb);
    }

    public static String formatModifiedDate(long millis) {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("pt", "BR"))
                .format(new Date(millis));
    }
}