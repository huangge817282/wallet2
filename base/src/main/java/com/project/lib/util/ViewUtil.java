package com.project.lib.util;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ViewUtil {
    public static void getTextBound(String content, Rect rect, Paint paint) {
        paint.getTextBounds(content, 0, content.length(), rect);
    }

    public static float getTextBaseLine(int height, Paint.FontMetrics fm) {
        return (height >> 1) + (fm.bottom - fm.top) / 2 - fm.bottom;
    }

    public static boolean contains(ViewGroup parent, View target) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child == target) {
                return true;
            }
            if (child instanceof ViewGroup) {
                boolean result = contains((ViewGroup) child, target);
                if (result) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 点击事件是否在view范围内
     *
     * @param event
     * @param target
     * @return
     */
    public static boolean isMotionOverlap(MotionEvent event, View target) {
        if (event == null || target == null) {
            return false;
        }
        int[] l = {0, 0};
        target.getLocationInWindow(l);
        int left = l[0], top = l[1], bottom = top + target.getHeight(), right = left + target.getWidth();
        return event.getX() > left && event.getX() < right && event.getY() > top && event.getY() < bottom;
    }

    public static int calItemTotalHeight(RecyclerView recyclerView, LinearLayoutManager layoutManager) {
        return calItemTotalHeight(recyclerView, layoutManager, layoutManager.findFirstCompletelyVisibleItemPosition(), layoutManager.findLastCompletelyVisibleItemPosition());
    }

    public static int calItemTotalHeight(RecyclerView recyclerView, LinearLayoutManager layoutManager, int from, int to) {
        SimpleLog.d("measure height layoutManager: " + layoutManager.getHeight());

        int itemCount = recyclerView.getAdapter() == null ? 0 : recyclerView.getAdapter().getItemCount();
        if (itemCount <= 0 || from > to || from < 0 || to > itemCount) {
            return 0;
        }
        if (from == to || layoutManager.getOrientation() == LinearLayoutManager.HORIZONTAL) {
            return calItemHeight(recyclerView, from);
        }
        int totalHeight = 0;
        for (int i = from; i <= to; i++) {
//            totalHeight += calItemHeight(recyclerView, i);
            SimpleLog.d("item"+ i + " measure height : " + layoutManager.findViewByPosition(i).getMeasuredHeight());
            totalHeight += layoutManager.findViewByPosition(i).getMeasuredHeight();
        }
        SimpleLog.d("measure height total: " + totalHeight);
        return totalHeight;
    }

    public static int calItemHeight(RecyclerView recyclerView, int position) {
        RecyclerView.Adapter<RecyclerView.ViewHolder> adapter = recyclerView.getAdapter();
        RecyclerView.ViewHolder holder = adapter.createViewHolder(recyclerView, adapter.getItemViewType(0));
        adapter.onBindViewHolder(holder, position);
        holder.itemView.measure(
                View.MeasureSpec.makeMeasureSpec(recyclerView.getWidth(), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        holder.itemView.layout(0, 0, holder.itemView.getMeasuredWidth(),
                holder.itemView.getMeasuredHeight());
        holder.itemView.setDrawingCacheEnabled(true);
        holder.itemView.buildDrawingCache();

        return holder.itemView.getMeasuredHeight();
    }

    /**
     * 获取状态栏高度
     * @param context
     * @return
     */
    public static int getStatusBarHeight(Context context) {
        Resources resources = context.getResources();
        int resourceId = resources.getIdentifier("status_bar_height", "dimen", "android");
        int height = resources.getDimensionPixelSize(resourceId);
        return height;
    }
}
