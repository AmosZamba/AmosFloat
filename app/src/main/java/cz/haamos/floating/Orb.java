package cz.haamos.floating;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.view.View;

final class Orb extends View implements SharedPreferences.OnSharedPreferenceChangeListener {
    String overrideKey; int overrideColor;
    static final int DEFAULT = 0xffedf4ff;
    private final Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final SharedPreferences settings;

    Orb(Context context) {
        super(context);
        settings = context.getSharedPreferences("launcher", Context.MODE_PRIVATE);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        settings.registerOnSharedPreferenceChangeListener(this);
    }

    @Override protected void onDetachedFromWindow() {
        settings.unregisterOnSharedPreferenceChangeListener(this);
        super.onDetachedFromWindow();
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences p, String key) {
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        int color = "accent".equals(overrideKey)?overrideColor:settings.getInt("accent", DEFAULT);
        int alpha = Appearance.alpha(settings.getInt("opacity", 85));
        canvas.save();
        canvas.translate(getWidth()/2f, getHeight()/2f);
        float scale = Math.min(getWidth(), getHeight()) / 48f;
        canvas.scale(scale, scale);
        brush.setStyle(Paint.Style.FILL);
        brush.setColor("surface".equals(overrideKey)?overrideColor:settings.getInt("surface",0xff101920));
        brush.setAlpha(alpha);
        canvas.drawCircle(0, 0, 23, brush);
        brush.setColor(color);
        brush.setStyle(Paint.Style.STROKE);
        brush.setStrokeWidth(1.2f);
        brush.setAlpha(alpha);
        canvas.drawCircle(0, 0, 23, brush);
        brush.setStyle(Paint.Style.FILL);
        brush.setAlpha(255);
        for (int i=0; i<4; i++) {
            float x = i%2==0 ? -10 : 1.5f;
            float y = i<2 ? -10 : 1.5f;
            if (i==1) canvas.drawCircle(x+4.25f, y+4.25f, 4.25f, brush);
            else canvas.drawRoundRect(x,y,x+8.5f,y+8.5f,2.4f,2.4f,brush);
        }
        canvas.restore();
    }
}
