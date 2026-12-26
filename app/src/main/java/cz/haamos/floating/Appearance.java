package cz.haamos.floating;

final class Appearance {
    static final int BUTTON_MIN=24, BUTTON_MAX=80, ICON_MIN=32, ICON_MAX=96, DEFAULT_SIZE=48;
    static int clamp(int value,int min,int max){return Math.max(min,Math.min(max,value));}
    static int button(int value){return clamp(value,BUTTON_MIN,BUTTON_MAX);}
    static int icon(int value){return clamp(value,ICON_MIN,ICON_MAX);}
    static int alpha(int opacity){return Math.round(clamp(opacity,0,100)*255f/100);}
}
