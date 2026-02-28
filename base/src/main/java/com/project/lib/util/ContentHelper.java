package com.project.lib.util;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.webkit.MimeTypeMap;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;

import com.blankj.utilcode.util.FileUtils;
import com.project.lib.R;
import com.project.lib.base.BaseApplication;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Created by dong 2020/05/25
 * <p>
 * App's File Operation class. (Adapted {@link Build.VERSION_CODES#Q})
 */
public class ContentHelper {
    private final static String APP_NAME = BaseApplication.instance.getPackageName();
    public final static String PATH_ROOT =
            Environment.getExternalStorageDirectory().getAbsolutePath() + File.separator + BaseApplication.instance.getFileFolderName() + File.separator + APP_NAME;

    private final static String TYPE_IMG = "img";
    private final static String TYPE_PHOTO = "photo";
    private final static String TYPE_VIDEO = "video";
    private final static String TYPE_AUDIO = "audio";
    private final static String TYPE_DOWNLOAD = "download";
    private final static String TYPE_UPLOAD = "upload";

    public final static String PATH_IMG;
    public final static String PATH_PHOTO;
    public final static String PATH_VIDEO;
    public final static String PATH_AUDIO;
    public final static String PATH_DOWNLOAD;
    public final static String PATH_UPLOAD;

    static {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Context context = BaseApplication.instance;
            PATH_IMG = context.getExternalFilesDir(TYPE_IMG).getAbsolutePath();
            PATH_PHOTO = context.getExternalFilesDir(TYPE_PHOTO).getAbsolutePath();
            PATH_VIDEO = context.getExternalFilesDir(TYPE_VIDEO).getAbsolutePath();
            PATH_AUDIO = context.getExternalFilesDir(TYPE_AUDIO).getAbsolutePath();
            PATH_DOWNLOAD = context.getExternalFilesDir(TYPE_DOWNLOAD).getAbsolutePath();
            PATH_UPLOAD = context.getExternalFilesDir(TYPE_UPLOAD).getAbsolutePath();
        } else {
            PATH_IMG = PATH_ROOT + File.separator + TYPE_IMG + File.separator;
            PATH_PHOTO = PATH_ROOT + File.separator + TYPE_PHOTO + File.separator;
            PATH_VIDEO = PATH_ROOT + File.separator + TYPE_VIDEO + File.separator;
            PATH_AUDIO = PATH_ROOT + File.separator + TYPE_AUDIO + File.separator;
            PATH_DOWNLOAD = PATH_ROOT + File.separator + TYPE_DOWNLOAD + File.separator;
            PATH_UPLOAD = PATH_ROOT + File.separator + TYPE_UPLOAD + File.separator;
        }
    }

    public static File createFile(String folderPath, String fileName) {
        if (!FileUtils.createOrExistsDir(folderPath)) {
            return null;
        }
        File file = new File(folderPath, fileName);
        if (!FileUtils.createOrExistsFile(file)) {
            return null;
        }
        return file;
    }

    public static boolean writeFileByRange(File file, @NonNull InputStream inputStream, long total, ProgressListener listener) {
        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(file))) {
            byte[] fileReader = new byte[2048];
            long writtenSize = 0;
            int read;
            while ((read = inputStream.read(fileReader)) != -1) {
                bos.write(fileReader, 0, read);
                writtenSize += read;
                if (listener != null) {
                    listener.onProgress((float) (writtenSize * 100 / total));
                }
            }
            bos.flush();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                inputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void saveToGallery(File file) {
        saveToGallery(file, false);
    }

    //保存到相册
    public static void saveToGallery(File file, boolean toast) {
        String mimeType = MimeUtils.getMimeType(file.getPath());
//        String mimeType = new MimetypesFileTypeMap().getContentType(file);
/*        String mimeType = null;
        try {
            mimeType = Magic.getMagicMatch(file, true, false).getMimeType();
        } catch (MagicParseException | MagicMatchNotFoundException | MagicException e) {
            e.printStackTrace();
            return;
        }*/
        ContentResolver contentResolver = BaseApplication.instance.getContentResolver();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            String fileName = file.getName();
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DCIM);
            Uri uri = contentResolver.insert(mimeType.contains("video") ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI : MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) {
                if (toast) {
                    ToastUtilsEx.showShort(BaseApplication.instance.getString(R.string.picture_save_error), ToastUtilsEx.ToastAttitude.NEGATIVE);
                }
                return;
            }
            try {
                OutputStream out = contentResolver.openOutputStream(uri);
                FileInputStream fis = new FileInputStream(file);
                com.project.lib.util.FileUtils.copyStream(fis, out);
                fis.close();
                out.close();
                if (toast) {
                    ToastUtilsEx.showShort(BaseApplication.instance.getString(R.string.picture_save_success) + BaseApplication.instance.getString(R.string.album), ToastUtilsEx.ToastAttitude.POSITIVE);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            //VIVO系统能执行成功但会报错，必须try catch
            try {
                MediaStore.Images.Media.insertImage(contentResolver, file.getAbsolutePath(), file.getName(), "");
            } catch (Exception e) {
                e.printStackTrace();
            }
            MediaScannerConnection.scanFile(BaseApplication.instance, new String[]{file.getPath()}, new String[]{mimeType}, (path, uri) -> {
                if (toast) {
                    ToastUtilsEx.showShort(BaseApplication.instance.getString(R.string.picture_save_success) + path, ToastUtilsEx.ToastAttitude.POSITIVE);
                }
            });
            BaseApplication.instance.sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE,
                    Uri.fromFile(file)));
        }
    }

    public static void notifyGalleryScan(Context context, String filePath, String mimeType) {
        // 扫描本地指定媒体类型文件并添加到本地视频库
        MediaScannerConnection mMediaScanner = new MediaScannerConnection(context, null);
        mMediaScanner.connect();
        if (mMediaScanner.isConnected()) {
            mMediaScanner.scanFile(filePath, mimeType);
        }
    }

    public static Uri getFileUri(File file, String authority) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.N ? FileProvider.getUriForFile(BaseApplication.instance, authority, file) :
                Uri.fromFile(file);
    }

//    /**
//     * 保存视频
//     *
//     * @param context
//     * @param file
//     */
//    @RequiresApi(api = Build.VERSION_CODES.Q)
//    public static void saveVideoToGallery(Context context, File file) {
//        ContentResolver localContentResolver = context.getContentResolver();
//        ContentValues contentValues = new ContentValues();
//        long time = System.currentTimeMillis();
//        contentValues.put(MediaStore.MediaColumns.DURATION, com.molecule.lib.util.FileUtils.getMediaDuration(file));
//        contentValues.put(MediaStore.MediaColumns.DATE_TAKEN, time);
//        contentValues.put(MediaStore.MediaColumns.TITLE, file.getName());
//        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, file.getName());
//        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4");
//        contentValues.put(MediaStore.MediaColumns.DATE_MODIFIED, time);
//        contentValues.put(MediaStore.MediaColumns.DATE_ADDED, time);
//        contentValues.put(MediaStore.MediaColumns.DATA, file.getAbsolutePath());
//        contentValues.put(MediaStore.MediaColumns.SIZE, file.length());
//        Uri localUri = localContentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues);
//        context.sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, localUri));
//    }


    public static File uriToFileApiQ(Uri uri, Context context) {
        File file = null;
        if (uri == null) return null;
        //android10以上转换
        if (uri.getScheme().equals(ContentResolver.SCHEME_FILE)) {
            file = new File(uri.getPath());
        } else if (uri.getScheme().equals(ContentResolver.SCHEME_CONTENT)) {
            //把文件复制到沙盒目录
            ContentResolver contentResolver = context.getContentResolver();
            String displayName = System.currentTimeMillis() + Math.round((Math.random() + 1) * 1000)
                    + "." + MimeTypeMap.getSingleton().getExtensionFromMimeType(contentResolver.getType(uri));

            try {
                InputStream is = contentResolver.openInputStream(uri);
                File cache = new File(context.getCacheDir().getAbsolutePath(), displayName);
                FileOutputStream fos = new FileOutputStream(cache);
                com.project.lib.util.FileUtils.copyStream(is, fos);
                file = cache;
                fos.close();
                is.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return file;
    }

    public interface ProgressListener {
        void onProgress(float progress);
    }
}
