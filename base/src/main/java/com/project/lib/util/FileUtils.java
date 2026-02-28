package com.project.lib.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Patterns;
import android.webkit.URLUtil;

import androidx.annotation.NonNull;


import com.project.lib.base.BaseApplication;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.text.DecimalFormat;

import okhttp3.ResponseBody;

/**
 * 文件读取工具
 * --------------------------
 * 以字节流、字符流读取文件
 * --------------------------
 *
 * @author dlong
 * created at 2019/4/11 10:49 AM
 */
public class FileUtils {

    /**
     * 以字节流读取文件
     *
     * @param path 文件路径
     * @return 字节数组
     */
    public static byte[] getByteStream(String path) {
        // 拿到文件
        File file = null;
        if (Patterns.WEB_URL.matcher(path).matches() || URLUtil.isValidUrl(path)) {
            //通过Uri获取File
            file = new File(getFilePathFromURI(BaseApplication.instance, Uri.parse(path)));
        } else {
            //通过url获取File
            file = new File(path);
        }
        return getByteStream(file);
    }

    /**
     * 以字节流读取文件
     *
     * @param file 文件
     * @return 字节数组
     */
    public static byte[] getByteStream(File file) {
        try {
            // 拿到输入流
            FileInputStream input = new FileInputStream(file);
            // 建立存储器
            byte[] buf = new byte[input.available()];
            // 读取到存储器
            input.read(buf);
            // 关闭输入流
            input.close();
            // 返回数据
            return buf;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 以字符流读取文件
     *
     * @param path 文件路径
     * @return 字符数组
     */
    public static String getCharacterStream(String path) {
        try {
            // 创建字符流对象
            FileReader reader = new FileReader(path);
            // 创建字符串拼接
            StringBuilder builder = new StringBuilder();
            // 读取一个字符
            int read = reader.read();
            // 能读取到字符
            while (read != -1) {
                // 拼接字符串
                builder.append((char) read);
                // 读取下一个字符
                read = reader.read();
            }
            // 关闭字符流
            reader.close();
            return builder.toString();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String getFilePathFromURI(Context context, Uri contentUri) {
        File rootDataDir = context.getExternalFilesDir(null);
        String fileName = getFileName(contentUri);
        if (!TextUtils.isEmpty(fileName)) {
            File copyFile = new File(rootDataDir + File.separator + fileName);
            copyFile(context, contentUri, copyFile);
            return copyFile.getAbsolutePath();
        }
        return null;
    }

    public static String getFileName(Uri uri) {
        if (uri == null) return null;
        String fileName = null;
        String path = uri.getPath();
        int cut = path.lastIndexOf('/');
        if (cut != -1) {
            fileName = path.substring(cut + 1);
        }
        return fileName;
    }

    public static void copyFile(Context context, Uri srcUri, File dstFile) {
        try {
            InputStream inputStream = context.getContentResolver().openInputStream(srcUri);
            if (inputStream == null) return;
            OutputStream outputStream = new FileOutputStream(dstFile);
            copyStream(inputStream, outputStream);
            inputStream.close();
            outputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static int copyStream(InputStream input, OutputStream output) throws Exception, IOException {
        final int BUFFER_SIZE = 1024 * 2;
        byte[] buffer = new byte[BUFFER_SIZE];
        BufferedInputStream in = new BufferedInputStream(input, BUFFER_SIZE);
        BufferedOutputStream out = new BufferedOutputStream(output, BUFFER_SIZE);
        int count = 0, n = 0;
        try {
            while ((n = in.read(buffer, 0, BUFFER_SIZE)) != -1) {
                out.write(buffer, 0, n);
                count += n;
            }
            out.flush();
        } finally {
            try {
                out.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            try {
                in.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return count;
    }

    public static boolean writeFile(File file, InputStream inputStream, long total) {
        return writeFile(file, inputStream, total, null);
    }

    public static boolean writeFile(File file, @NonNull InputStream inputStream, long total, ContentHelper.ProgressListener listener) {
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

    public static boolean writeFileByRange(String filePath, @NonNull InputStream inputStream, long startPos) {
        return writeFileByRange(new File(filePath), inputStream, startPos);
    }

    public static boolean writeFileByRange(File file, @NonNull InputStream inputStream, long startPos) {
        if (!com.blankj.utilcode.util.FileUtils.isFileExists(file)) {
            return false;
        }
        RandomAccessFile rafWrite = null;
        try {
            rafWrite = new RandomAccessFile(file, "rw");
            rafWrite.seek(startPos);
            byte[] fileReader = new byte[2048];
//            long writtenSize = 0;
            int read;
            while ((read = inputStream.read(fileReader)) != -1) {
                rafWrite.write(fileReader, 0, read);
//                writtenSize += read;
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (rafWrite != null) rafWrite.close();
                inputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 写入
     *
     * @param body
     * @return
     */
    public static File writeResponseBodyToDisk(ResponseBody body, String folderPath, String fileName, ContentHelper.ProgressListener listener) {
        File file = ContentHelper.createFile(folderPath, fileName);
        try {
            writeFile(file, body.byteStream(), body.contentLength(), listener);
        } finally {
            body.close();
        }
        return file;
    }

    public static File genTempFile(String dir, String fileName, long length) {
        if (TextUtils.isEmpty(dir) && TextUtils.isEmpty(fileName) && length <= 0L) {
            return null;
        }
        File file = new File(dir, fileName);
        if (com.blankj.utilcode.util.FileUtils.createOrExistsFile(file)) {
            try {
                RandomAccessFile randomAccessFile = new RandomAccessFile(file, "rw");
                randomAccessFile.setLength(length);
                randomAccessFile.close();
                return file;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    /**
     * 根据文件大小转换为B、KB、MB、GB单位字符串显示
     *
     * @param filesize 文件的大小（long型）
     * @return 返回 转换后带有单位的字符串
     */
    public static String GetLength(long filesize) {

        String strFileSize = null;
        if (filesize < 1024) {
            strFileSize = filesize + "B";
            return strFileSize;
        }

        DecimalFormat df = new DecimalFormat("######0.00");

        if ((filesize >= 1024) && (filesize < 1024 * 1024)) {//KB
            strFileSize = df.format(((double) filesize) / 1024) + "KB";
        } else if ((filesize >= 1024 * 1024) && (filesize < 1024 * 1024 * 1024)) {//MB
            strFileSize = df.format(((double) filesize) / (1024 * 1024)) + "MB";
        } else {//GB
            strFileSize = df.format(((double) filesize) / (1024 * 1024 * 1024)) + "GB";
        }
        return strFileSize;
    }

    public static String getJson(File file) {
        StringBuilder stringBuilder = new StringBuilder();
        try {
            BufferedReader bf = new BufferedReader(new InputStreamReader(new FileInputStream(file)));
            String line;
            while ((line = bf.readLine()) != null) {
                stringBuilder.append(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return stringBuilder.toString();
    }

    public static String getJson(InputStream stream) {
        StringBuilder stringBuilder = new StringBuilder();
        try {
            BufferedReader bf = new BufferedReader(new InputStreamReader(stream));
            String line;
            while ((line = bf.readLine()) != null) {
                stringBuilder.append(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return stringBuilder.toString();
    }

    public static long getMediaDuration(File file) {
        long mediaPlayerDuration = 0L;
        if (file == null || !file.exists()) {
            return 0L;
        }
        MediaPlayer mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(file.getAbsolutePath());
            mediaPlayer.prepare();
            mediaPlayerDuration = mediaPlayer.getDuration();
        } catch (IOException e) {
            e.printStackTrace();
        }
        mediaPlayer.stop();
        mediaPlayer.reset();
        mediaPlayer.release();
        return mediaPlayerDuration;
    }

    /**
     * 获取视频文件截图
     *
     * @param path 视频文件的路径
     * @return Bitmap 返回获取的Bitmap
     */

    private static Bitmap getVideoFirstFrame(String path) {
        MediaMetadataRetriever media = new MediaMetadataRetriever();
        media.setDataSource(path);
        return media.getFrameAtTime();
    }

    public static String genVideoThumb(String videoPath) {
        return saveBitmap(getVideoFirstFrame(videoPath), ContentHelper.PATH_IMG);
    }

    public static String saveBitmap(Bitmap bm, String dir) {
        String path = "";
        File f = new File(dir, "molecule_" + SystemClock.currentThreadTimeMillis() + ".png");
        if (!com.blankj.utilcode.util.FileUtils.createOrExistsFile(f)) {
            SimpleLog.d("create file failed");
            return null;
        }
        try {
            FileOutputStream out = new FileOutputStream(f);
            bm.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.flush();
            out.close();
            path = f.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return path;
    }

    public static void fileToGallery(File file) {
        if (file == null) {
            return;
        }
        String mimeType = MimeUtils.getMimeType(file.getAbsolutePath());
        if (mimeType.contains("video") || mimeType.contains("image")) {
            ContentHelper.saveToGallery(file, false);
        }
    }
}