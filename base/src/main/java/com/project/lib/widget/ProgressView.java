package com.project.lib.widget;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import com.project.lib.R;
import com.project.lib.util.DensityUtil;


public class ProgressView extends View {
    public ProgressView(Context context) {
        super(context);
    }

    /**
     * 默认的背景颜色
     */
    private int RecBgCorlor = getContext().getResources().getColor(R.color.color_DEE0E6);
    /**
     * 100%的渐变色
     */
    private int[] comfimBgCorlor = {getContext().getResources().getColor(R.color.color_b5b9ce), getContext().getResources().getColor(R.color.color_8e95a5)};
    /**
     * 不满100%的渐变色
     */
    private int[] selectRecBgCorlor = {getContext().getResources().getColor(R.color.color_ffa935), getContext().getResources().getColor(R.color.color_ff6415)};
    /**
     * 进度条最大值
     */
    private float maxCount = 100;
    /**
     * 进度条当前值
     */
    private float currentCount = 0;
    /**
     * 画笔
     */
    private Paint mPaint;
    private int mWidth, mHeight;//设置宽度和高度
    private boolean flag = true;   //控制是否使用进度条100%的渐变色

    public ProgressView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public ProgressView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @SuppressLint("ResourceAsColor")
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        mPaint = new Paint();
        mPaint.setAntiAlias(true);
        int round = mHeight / 2;
        mPaint.setColor(RecBgCorlor);
//      先绘制一个默认的背景
        RectF rectBg = new RectF(0, 0, mWidth, mHeight);
        canvas.drawRoundRect(rectBg, round, round, mPaint);

        float section = currentCount / maxCount;
        if (section == 0) {
            return;
        }
        //线性渲染
        if (flag) {
            if (section > 0 && section < 1) {
                RectF rectProgressBg = new RectF(0, 0, (mWidth) * section * mCirclePercent, mHeight);
                LinearGradient shader = new LinearGradient(0, mHeight, (mWidth) * section, mHeight, selectRecBgCorlor[0], selectRecBgCorlor[1], Shader.TileMode.MIRROR);
                mPaint.setShader(shader);
                canvas.drawRoundRect(rectProgressBg, round, round, mPaint);
            } else if (section == 1) {
                RectF rectProgressBg = new RectF(0, 0, (mWidth) * section, mHeight);
                LinearGradient shader = new LinearGradient(0, mHeight, (mWidth) * section, mHeight, comfimBgCorlor[0], comfimBgCorlor[1], Shader.TileMode.MIRROR);
                mPaint.setShader(shader);
                canvas.drawRoundRect(rectProgressBg, round, round, mPaint);
            }
        } else {
            RectF rectProgressBg = new RectF(0, 0, (mWidth) * section * mCirclePercent, mHeight);
            LinearGradient shader = new LinearGradient(0, mHeight, (mWidth) * section, mHeight, selectRecBgCorlor[0], selectRecBgCorlor[1], Shader.TileMode.MIRROR);
            mPaint.setShader(shader);
            canvas.drawRoundRect(rectProgressBg, round, round, mPaint);
        }
    }

    /***
     * 设置最大的进度值
     * @param maxCount
     */
    public void setMaxCount(float maxCount) {
        this.maxCount = maxCount;
    }

    /***
     * 设置当前的进度值
     * @param currentCount
     */
    public void setCurrentCount(float currentCount) {
        setCurrentCount(currentCount, true);
    }

    public void setCurrentCount(float currentCount, boolean isOpenAnimation) {
        this.currentCount = currentCount > maxCount ? maxCount : currentCount;
        if (isOpenAnimation) {
            set_rect_to_angle_animation();
        } else {
            //不要动画
            mCirclePercent = 1f;
            invalidate();
        }
    }

    /**
     * UNSPECIFIED 父容器没有对当前View有任何限制，当前View可以任意取尺寸
     * EXACTLY 当前的尺寸就是当前View应该取的尺寸
     * AT_MOST 当前尺寸是当前View能取的最大尺寸
     *
     * @param widthMeasureSpec
     * @param heightMeasureSpec
     */
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int widthSpecMode = MeasureSpec.getMode(widthMeasureSpec);
        int widthSpecSize = MeasureSpec.getSize(widthMeasureSpec);
        int heightSpecMode = MeasureSpec.getMode(heightMeasureSpec);
        int heightSpecSize = MeasureSpec.getSize(heightMeasureSpec);
        if (widthSpecMode == MeasureSpec.EXACTLY || widthSpecMode == MeasureSpec.AT_MOST) {
            mWidth = widthSpecSize;
        } else {
            mWidth = 0;
        }
        if (heightSpecMode == MeasureSpec.AT_MOST || heightSpecMode == View.MeasureSpec.UNSPECIFIED) {
            mHeight = DensityUtil.dp2px(25);
        } else {
            mHeight = heightSpecSize;
        }
        setMeasuredDimension(mWidth, mHeight);
    }

    /**
     * 设置矩形过度圆角矩形的动画
     */
    ValueAnimator animator_rect_to_angle;
    private float mCirclePercent;

    private void set_rect_to_angle_animation() {
        animator_rect_to_angle = ValueAnimator.ofFloat(0, 1f);
        animator_rect_to_angle.setDuration(2000);
        animator_rect_to_angle.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                mCirclePercent = (float) animation.getAnimatedValue();
                invalidate();
            }
        });
        animator_rect_to_angle.start();
    }

    /**
     * @param flag              控制是否使用进度条100%的渐变色
     * @param RecBgCorlor       背景颜色
     * @param selectRecBgCorlor 进度条渐变色
     */
    public void setColors(int RecBgCorlor, int[] selectRecBgCorlor, boolean flag) {
        this.RecBgCorlor = RecBgCorlor;
        this.selectRecBgCorlor = selectRecBgCorlor;
        this.flag = flag;
    }
}
