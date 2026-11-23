package com.quickdrop.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** QuickDrop drop mark with large, thin, continuously expanding ripple outlines. */
public class LogoDropView extends View {
    private final Bitmap logo;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private ValueAnimator animator;
    private float phase = 0f;
    private boolean running = false;

    public LogoDropView(Context context) {
        super(context);
        Bitmap source = BitmapFactory.decodeResource(context.getResources(), R.drawable.quickdrop_animation);
        logo = Bitmap.createBitmap(source, 184, 112, 144, 180);
        setBackgroundColor(android.graphics.Color.TRANSPARENT);
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(getResources().getDisplayMetrics().density * 1.35f);
        ringPaint.setColor(0xFF2796E8);
    }

    public void setAnimating(boolean animate) {
        if (animate == running) return;
        running = animate;
        if (animate) {
            if (animator == null) {
                animator = ValueAnimator.ofFloat(0f, 1f);
                animator.setDuration(2400);
                animator.setRepeatCount(ValueAnimator.INFINITE);
                animator.setInterpolator(new LinearInterpolator());
                animator.addUpdateListener(a -> { phase = (float) a.getAnimatedValue(); invalidate(); });
            }
            animator.start();
        } else { if (animator != null) animator.cancel(); phase = 0f; invalidate(); }
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w=getWidth(), h=getHeight(); if (w<=0 || h<=0) return;
        float cx=w/2f, cy=h*.55f;
        float maxRadius=Math.min(w,h)*.43f;
        // Three thin rings travel outward at staggered phases and fade smoothly.
        for (int i=0;i<3;i++) {
            float t=(phase + i/3f)%1f;
            float radius=maxRadius*(.16f + .84f*t);
            ringPaint.setAlpha((int)(185f*(1f-t)));
            canvas.drawCircle(cx,cy,radius,ringPaint);
        }
        paint.setAlpha(255);
        float dropW=w*.34f, dropH=h*.43f;
        Rect src=new Rect(0,0,logo.getWidth(),logo.getHeight());
        RectF dst=new RectF(cx-dropW/2f, cy-dropH*.83f, cx+dropW/2f, cy+dropH*.17f);
        canvas.drawBitmap(logo,src,dst,paint);
    }

    @Override protected void onDetachedFromWindow() { if (animator!=null) animator.cancel(); super.onDetachedFromWindow(); }
}
