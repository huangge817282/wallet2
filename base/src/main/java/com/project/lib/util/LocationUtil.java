package com.project.lib.util;


import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Criteria;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import java.util.List;

/**
 * https://blog.csdn.net/u010368726/article/details/107179878/?utm_term=android%E8%8E%B7%E5%8F%96%E7%BB%8F%E7%BA%AC%E5%BA%A6%E5%B7%A5%E5%85%B7%E7%B1%BB&utm_medium=distribute.pc_aggpage_search_result.none-task-blog-2~all~sobaiduweb~default-3-107179878&spm=3001.4430
 * 粘过来的
 */
public class LocationUtil {

    public static void getCurrentLocation(@NonNull Context context, boolean reqLastKnown, @NonNull LocationCallBack locationCallBack) {
        //如果系统版本号在23及其以上则检查权限
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && (ContextCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)) {
            locationCallBack.onFail(LocationCallBack.PERMISSION_NOT_GRANTED);
            return;
        }

        LocationManager locationM = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        if (locationM.getProviders(true).size() > 0) {
            //配置Criteria耗电低
            Criteria cri = new Criteria();
            cri.setPowerRequirement(Criteria.POWER_LOW);
            cri.setAccuracy(Criteria.ACCURACY_COARSE);
            // 获取可用的provider,第二个参数标识 provider是否可用.
            String bestProvider = locationM.getBestProvider(cri, true);
            locationM.requestLocationUpdates(bestProvider, 0, 0, new LocationListenerImpl(locationM, locationCallBack));
            if (reqLastKnown) {
                Location lastKnown = locationM.getLastKnownLocation(bestProvider);
                if (lastKnown != null) {
                    locationCallBack.onSuccess(lastKnown);
                }
            }
        } else {
            locationCallBack.onFail(LocationCallBack.NO_LOCATION_PROVIDER);
        }
    }

    /**
     * LocationListener 的实现类
     */
    private static class LocationListenerImpl implements LocationListener {
        private final LocationManager locationManager;
        private final LocationCallBack mLocationCallBack;

        public LocationListenerImpl(LocationManager locationManager, LocationCallBack locationCallBack) {
            this.locationManager = locationManager;
            this.mLocationCallBack = locationCallBack;
        }

        @Override
        public void onLocationChanged(Location location) {
            if (mLocationCallBack != null) {
                if (location != null) {
                    mLocationCallBack.onSuccess(location);
                } else {
                    mLocationCallBack.onFail(LocationCallBack.NO_RESULT);
                }
            }
            if (locationManager != null) {
                locationManager.removeUpdates(this);
            }
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {

        }

        @Override
        public void onProviderEnabled(String provider) {

        }

        @Override
        public void onProviderDisabled(String provider) {

        }
    }

    /**
     * 定位结果回调
     */
    public interface LocationCallBack {
        int PERMISSION_NOT_GRANTED = 1;
        int NO_LOCATION_PROVIDER = 0;
        int NO_RESULT = -1;

        /**
         * 定位成功
         *
         * @param location
         */
        void onSuccess(@NonNull Location location);

        /**
         * 定位失败
         */
        void onFail(int code);
    }


    public static String getAddress(Context context, double lng, double lat) {
        Geocoder geocoder = new Geocoder(context);
//        boolean falg = Geocoder.isPresent();
        StringBuilder stringBuilder = new StringBuilder();
        try {

            //根据经纬度获取地理位置信息---这里会获取最近的几组地址信息，具体几组由最后一个参数决定
            List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);

            if (addresses.size() > 0) {
                Address address = addresses.get(0);
                for (int i = 0; i < address.getMaxAddressLineIndex(); i++) {
                    //每一组地址里面还会有许多地址。这里我取的前2个地址。xxx街道-xxx位置
                    if (i == 0) {
                        stringBuilder.append(address.getAddressLine(i)).append("-");
                    }

                    if (i == 1) {
                        stringBuilder.append(address.getAddressLine(i));
                        break;
                    }
                }
                stringBuilder.append(address.getCountryName()).append("_");//国家
                stringBuilder.append(address.getFeatureName()).append("_");//周边地址
                stringBuilder.append(address.getLocality()).append("_");//市
//                stringBuilder.append(address.getPostalCode()).append("_");
//                stringBuilder.append(address.getCountryCode()).append("_");//国家编码
//                stringBuilder.append(address.getAdminArea()).append("_");//省份
//                stringBuilder.append(address.getSubAdminArea()).append("_");
//                stringBuilder.append(address.getThoroughfare()).append("_");//道路
//                stringBuilder.append(address.getSubLocality()).append("_");//香洲区
//                stringBuilder.append(address.getLatitude()).append("_");//经度
//                stringBuilder.append(address.getLongitude());//维度
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stringBuilder.toString();

    }

    /**
     * 检测GPS是否打开
     *
     * @return
     */
    public static boolean isGPSProviderOpen(Context context) {
        return ((LocationManager) context.getSystemService(Context.LOCATION_SERVICE)).isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

    /**
     * 检测网络定位是否打开
     *
     * @return
     */
    public static boolean isNetProviderOpen(Context context) {
        return ((LocationManager) context.getSystemService(Context.LOCATION_SERVICE)).isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    }
}
