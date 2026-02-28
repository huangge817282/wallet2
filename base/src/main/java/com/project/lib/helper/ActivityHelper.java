package com.project.lib.helper;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.ContactsContract;
import android.provider.Settings;
import android.view.View;

import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.util.Pair;
import androidx.fragment.app.Fragment;
import com.project.lib.base.BaseApplication;
import com.project.lib.constants.Extra;
import com.project.lib.util.AppUtil;
import com.project.lib.util.ContentHelper;
import com.project.lib.util.MimeUtils;
import com.project.lib.util.SimpleLog;

import java.io.File;

public class ActivityHelper {

    private final static String TAG = "ActivityHelper";
    public final static int REQUEST_CODE_INVALIDATE = -0x1;
    public final static int REQUEST_CODE_CAMERA = 0x1;

    public static Intent getIntent(String action) {
        Intent intent = new Intent();
        intent.setAction(getFullAction(action));
        intent.addCategory(Intent.CATEGORY_DEFAULT);
        return intent;
    }

    public static String getFullAction(String action) {
        return BaseApplication.instance.getPackageName() + "." + action;
    }

    public static void startActivity(Object context, Intent intent) {
        startActivityForResult(context, intent, REQUEST_CODE_INVALIDATE, AnimType.RIGHT_IN_LEFT_OUT);
    }

    public static void startActivity(Object context, Intent intent, AnimType animType) {
        startActivityForResult(context, intent, REQUEST_CODE_INVALIDATE, animType);
    }

    public static void startActivityForResult(Object context, Intent intent, int requestCode) {
        startActivityForResult(context, intent, requestCode, AnimType.RIGHT_IN_LEFT_OUT);
    }

    public static void startActivityForResult(Object context, Intent intent, int requestCode, AnimType animType) {
        try {
            if (context == null) {
                return;
            }

//            int enterAnim, exitAnim;
//            switch (animType) {
//                case RIGHT_IN_LEFT_OUT:
//                    enterAnim = R.anim.in_from_right;
//                    exitAnim = R.anim.out_to_left;
//                    break;
//                case FADE_IN_FADE_OUT:
//                    enterAnim = android.R.anim.fade_in;
//                    exitAnim = android.R.anim.fade_out;
//                    break;
//                case BOTTOM_IN_BOTTOM_OUT:
//                    enterAnim = R.anim.in_from_bottom;
//                    exitAnim = R.anim.out_to_bottom;
//                    break;
////                    case SLIDE_IN_SLIDE_OUT:
////                        enterAnim = R.anim.slide_in_from_right;
////                        exitAnim = R.anim.slide_out_to_right;
////                        break;
//                default:
//                    enterAnim = R.anim.in_from_right;
//                    exitAnim = R.anim.out_to_left;
//                    break;
//            }
            if (context instanceof Activity) {
                Activity ac = (Activity) context;
                if (requestCode != REQUEST_CODE_INVALIDATE) {
                    ac.startActivityForResult(intent, requestCode);
                } else {
                    ac.startActivity(intent);
                }
//                ac.overridePendingTransition(enterAnim, exitAnim);
            } else if (context instanceof Fragment) {
                if (requestCode != REQUEST_CODE_INVALIDATE) {
                    ((Fragment) context).startActivityForResult(intent, requestCode);
                } else {
                    ((Fragment) context).startActivity(intent);
                }
//                ((Fragment) context).getActivity().overridePendingTransition(enterAnim, exitAnim);
            } else if (context instanceof Context) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ((Context) context).startActivity(intent);
            } else {
                throw new IllegalArgumentException("context must be case of Context or Activity or Fragment");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            SimpleLog.e(TAG, ex.getMessage());
        }
    }

    public static void finishAnimationActivity(Activity ac) {
        finishAnimationActivity(ac, AnimType.LEFT_IN_RIGHT_OUT);
    }

    public static void finishAnimationActivity(Activity ac, AnimType animType) {
//        int enterAnim, exitAnim;
//        switch (animType) {
//            case LEFT_IN_RIGHT_OUT:
//                enterAnim = R.anim.in_from_left;
//                exitAnim = R.anim.out_to_right;
//                break;
//            default:
//                enterAnim = R.anim.in_from_left;
//                exitAnim = R.anim.out_to_right;
//                break;
//        }
        ac.finish();
//        ac.overridePendingTransition(enterAnim, exitAnim);
    }

    public enum AnimType {
        LEFT_IN_RIGHT_OUT,
        RIGHT_IN_LEFT_OUT,
        FADE_IN_FADE_OUT,
        BOTTOM_IN_BOTTOM_OUT,
        SLIDE_IN_SLIDE_OUT
    }


    public static void openFile(final Context context, String authority, final String filePath) {
        String type = MimeUtils.getMimeType(filePath);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Uri fileUri = ContentHelper.getFileUri(new File(filePath), authority);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        intent.setDataAndType(fileUri, type);
        startActivity(context, intent);
    }


    public static void openContact(final Context context, int requestCode) {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setData(ContactsContract.Contacts.CONTENT_URI);
        startActivityForResult(context, intent, requestCode);
    }

    public static void launchWeChat(Context context) {
        Intent intent = new Intent();
        ComponentName cmp = new ComponentName("com.tencent.mm", "com.tencent.mm.ui.LauncherUI");
        intent.setAction(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setComponent(cmp);
        startActivity(context, intent);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public static void unknownSource(Activity context, int requestCode) {
        Uri packageURI = Uri.parse("package:" + context.getPackageName());
        Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, packageURI);
        context.startActivityForResult(intent, requestCode);
    }

    /**
     * 跳转到视频播放
     *
     * @param activity
     * @param view
     */
    public static void startActivityByTransition(Activity activity, Intent intent, View view) {
//        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
        Pair<View, String> pair = new Pair<>(view, Extra.TRANSITION);
        ActivityOptionsCompat activityOptions = ActivityOptionsCompat.makeSceneTransitionAnimation(activity, pair);
        ActivityCompat.startActivity(activity, intent, activityOptions.toBundle());
//        } else {
//            activity.startActivity(intent);
//            activity.overridePendingTransition(R.anim.abc_fade_in, R.anim.abc_fade_out);
//        }
    }

    public static boolean googleMap(Context context, String lat, String lng, String address) {
        String packName = "com.google.android.apps.maps";
        boolean result = AppUtil.isAppAvailable(context, packName);
        if (result) {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:" + lat + "," + lng + "?q=" + address)).setPackage("com.google" +
                    ".android" +
                    ".apps.maps"));
        }
        return result;
    }
}
