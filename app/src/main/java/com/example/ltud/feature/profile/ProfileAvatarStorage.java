package com.example.ltud.feature.profile;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;

import com.example.ltud.core.components.AppHeaderView;
import com.example.ltud.core.preferences.AppPreferences;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Stages, commits, and asynchronously binds downscaled avatar images in internal storage. */
public final class ProfileAvatarStorage {
    private static final String AVATAR_DIR = "profile";
    private static final String STAGING_PREFIX = "avatar_staging_";
    private static final String COMMITTED_PREFIX = "avatar_";
    private static final String FILE_EXTENSION = ".jpg";
    private static final int MAX_AVATAR_DIMENSION_PX = 512;
    private static final int JPEG_QUALITY = 88;
    private static final int IO_BUFFER_SIZE = 8192;

    private static final ExecutorService DISK_EXECUTOR = Executors.newSingleThreadExecutor();

    private static final class MainHandlerHolder {
        private static final Handler INSTANCE = new Handler(Looper.getMainLooper());
    }

    private static Handler mainHandler() {
        return MainHandlerHolder.INSTANCE;
    }

    public interface Callback {
        void onSuccess(@NonNull String savedPath);

        void onError();
    }

    private ProfileAvatarStorage() {
    }

    /**
     * Binds the persisted user avatar into {@code header} whenever {@code owner} resumes,
     * keeping the header synchronized without duplicate {@code onResume()} overrides.
     */
    public static void bindHeaderOnResume(
            @NonNull LifecycleOwner owner,
            @NonNull AppHeaderView header
    ) {
        owner.getLifecycle().addObserver(new DefaultLifecycleObserver() {
            @Override
            public void onResume(@NonNull LifecycleOwner lifecycleOwner) {
                header.bindAvatar((avatarView, fallbackResId) -> bindAvatarAsync(
                        avatarView,
                        new AppPreferences(avatarView.getContext()).getProfileAvatarPath(),
                        fallbackResId
                ));
            }

            @Override
            public void onDestroy(@NonNull LifecycleOwner lifecycleOwner) {
                lifecycleOwner.getLifecycle().removeObserver(this);
            }
        });
    }

    public static void bindAvatarAsync(
            @NonNull ImageView imageView,
            @Nullable String avatarPath,
            @DrawableRes int fallbackResId
    ) {
        if (avatarPath == null || avatarPath.trim().isEmpty()) {
            imageView.setTag(null);
            imageView.setImageResource(fallbackResId);
            return;
        }
        if (avatarPath.equals(imageView.getTag())) {
            return;
        }
        imageView.setTag(avatarPath);

        DISK_EXECUTOR.execute(() -> {
            Bitmap bitmap = decodeAvatarFile(avatarPath);
            mainHandler().post(() -> {
                if (!avatarPath.equals(imageView.getTag())) {
                    if (bitmap != null) {
                        bitmap.recycle();
                    }
                    return;
                }
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                } else {
                    imageView.setImageResource(fallbackResId);
                }
            });
        });
    }

    public static void stageAvatarAsync(
            @NonNull Context context,
            @NonNull Uri sourceUri,
            @NonNull Callback callback
    ) {
        Context appContext = context.getApplicationContext();
        DISK_EXECUTOR.execute(() -> {
            String stagedPath = copyAndDownscaleToStaging(appContext, sourceUri);
            mainHandler().post(() -> {
                if (stagedPath != null) {
                    callback.onSuccess(stagedPath);
                } else {
                    callback.onError();
                }
            });
        });
    }

    public static void commitStagedAvatarAsync(
            @NonNull Context context,
            @NonNull String stagedPath,
            @Nullable String previousCommittedPath,
            @NonNull Callback callback
    ) {
        Context appContext = context.getApplicationContext();
        DISK_EXECUTOR.execute(() -> {
            String committedPath = promoteStagingToCommitted(
                    appContext, stagedPath, previousCommittedPath);
            mainHandler().post(() -> {
                if (committedPath != null) {
                    callback.onSuccess(committedPath);
                } else {
                    callback.onError();
                }
            });
        });
    }

    public static void discardStagingFileAsync(@Nullable String stagedPath) {
        if (stagedPath == null || stagedPath.trim().isEmpty()) {
            return;
        }
        DISK_EXECUTOR.execute(() -> deleteIfExists(new File(stagedPath)));
    }

    @Nullable
    private static Bitmap decodeAvatarFile(@NonNull String avatarPath) {
        File file = new File(avatarPath);
        if (!file.exists() || !file.isFile()) {
            return null;
        }
        return BitmapFactory.decodeFile(file.getAbsolutePath());
    }

    @Nullable
    private static String copyAndDownscaleToStaging(
            @NonNull Context context,
            @NonNull Uri sourceUri
    ) {
        BitmapFactory.Options bounds = decodeImageBounds(context, sourceUri);
        if (bounds == null) {
            return null;
        }
        int sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight);
        Bitmap decoded = decodeDownsampledBitmap(context, sourceUri, sampleSize);
        if (decoded == null) {
            return null;
        }
        try {
            return writeStagingJpeg(context, decoded);
        } finally {
            decoded.recycle();
        }
    }

    @Nullable
    private static BitmapFactory.Options decodeImageBounds(
            @NonNull Context context,
            @NonNull Uri sourceUri
    ) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream boundsStream = context.getContentResolver().openInputStream(sourceUri)) {
            if (boundsStream == null) {
                return null;
            }
            BitmapFactory.decodeStream(boundsStream, null, bounds);
        } catch (IOException | SecurityException e) {
            return null;
        }
        return (bounds.outWidth > 0 && bounds.outHeight > 0) ? bounds : null;
    }

    @Nullable
    private static Bitmap decodeDownsampledBitmap(
            @NonNull Context context,
            @NonNull Uri sourceUri,
            int inSampleSize
    ) {
        BitmapFactory.Options decodeOptions = new BitmapFactory.Options();
        decodeOptions.inSampleSize = inSampleSize;
        try (InputStream imageStream = context.getContentResolver().openInputStream(sourceUri)) {
            if (imageStream == null) {
                return null;
            }
            return BitmapFactory.decodeStream(imageStream, null, decodeOptions);
        } catch (IOException | SecurityException e) {
            return null;
        }
    }

    @Nullable
    private static String writeStagingJpeg(@NonNull Context context, @NonNull Bitmap bitmap) {
        File stagingDir = new File(context.getCacheDir(), AVATAR_DIR);
        if (!stagingDir.exists() && !stagingDir.mkdirs()) {
            return null;
        }
        File stagingFile = new File(
                stagingDir, STAGING_PREFIX + System.currentTimeMillis() + FILE_EXTENSION);
        try (FileOutputStream outputStream = new FileOutputStream(stagingFile)) {
            boolean compressed = bitmap.compress(
                    Bitmap.CompressFormat.JPEG, JPEG_QUALITY, outputStream);
            outputStream.flush();
            if (!compressed) {
                deleteIfExists(stagingFile);
                return null;
            }
            return stagingFile.getAbsolutePath();
        } catch (IOException e) {
            deleteIfExists(stagingFile);
            return null;
        }
    }

    @Nullable
    private static String promoteStagingToCommitted(
            @NonNull Context context,
            @NonNull String stagedPath,
            @Nullable String previousCommittedPath
    ) {
        File stagedFile = new File(stagedPath);
        if (!stagedFile.exists() || !stagedFile.isFile()) {
            return null;
        }

        File profileDir = new File(context.getFilesDir(), AVATAR_DIR);
        if (!profileDir.exists() && !profileDir.mkdirs()) {
            return null;
        }

        File committedFile = new File(
                profileDir, COMMITTED_PREFIX + System.currentTimeMillis() + FILE_EXTENSION);
        if (!copyFile(stagedFile, committedFile)) {
            deleteIfExists(committedFile);
            return null;
        }

        deleteIfExists(stagedFile);
        if (previousCommittedPath != null && !previousCommittedPath.equals(committedFile.getAbsolutePath())) {
            deleteIfExists(new File(previousCommittedPath));
        }
        return committedFile.getAbsolutePath();
    }

    private static boolean copyFile(@NonNull File source, @NonNull File destination) {
        byte[] buffer = new byte[IO_BUFFER_SIZE];
        try (InputStream in = new FileInputStream(source);
             FileOutputStream out = new FileOutputStream(destination)) {
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            out.flush();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static void deleteIfExists(@NonNull File file) {
        if (file.exists()) {
            // Best-effort cleanup of stale avatar files; failure does not affect active state.
            file.delete();
        }
    }

    static int calculateInSampleSize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return 1;
        }
        int inSampleSize = 1;
        int maxEdge = Math.max(width, height);
        while (maxEdge / inSampleSize > MAX_AVATAR_DIMENSION_PX) {
            inSampleSize *= 2;
        }
        return inSampleSize;
    }
}
