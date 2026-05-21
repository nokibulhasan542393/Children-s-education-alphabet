package com.example.myapplication;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

class WavyLineView extends View {
    private Paint paint;
    private Path path;

    public WavyLineView(Context context) {
        super(context);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setColor(Color.BLACK); // সুতোর রং কালো
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(4); // সুতোর পুরুত্ব
        paint.setAntiAlias(true);
        path = new Path();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        path.reset();
        path.moveTo(getWidth() / 2, 0);
        // আঁকাবাঁকা ইফেক্ট তৈরির জন্য কিউবিক বেজিয়ার কার্ভ
        path.cubicTo(getWidth() / 2 - 20, getHeight() / 3,
                getWidth() / 2 + 20, 2 * getHeight() / 3,
                getWidth() / 2, getHeight());
        canvas.drawPath(path, paint);
    }
}
