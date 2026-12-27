package cz.haamos.floating;
import android.app.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
public class FloatingService extends Service implements SharedPreferences.OnSharedPreferenceChangeListener {
  static boolean running;
  static Runnable observer;
  private void report(boolean state){
    running=state;
    if(observer!=null)observer.run();
  }
  private void fail(){
    report(false);stopSelf();
  }
  private void updateBubble(){
    try{wm.updateViewLayout(bubble,bubbleParams);}
    catch(IllegalArgumentException|SecurityException|WindowManager.BadTokenException e){fail();}
  }
  private void detach(View view){
    if(view!=null && wm!=null)try{wm.removeView(view);}
    catch(IllegalArgumentException|SecurityException ignored){}
  }
  private final android.util.LruCache<String,android.graphics.drawable.Drawable.ConstantState> icons=new android.util.LruCache<>(6);
  private WindowManager wm;
  private Orb bubble;
  private FrameLayout panel;
  private boolean cancelled;
  private int width(){return getResources().getDisplayMetrics().widthPixels;}
  private int height(){return getResources().getDisplayMetrics().heightPixels;}
  private int buttonDp(){return Appearance.button(prefs().getInt("buttonSize",48));}
  private int iconDp(){return Appearance.icon(prefs().getInt("iconSize",48));}
  private void resizeBubble(){
    bubbleParams.width=bubbleParams.height=dp(buttonDp());
    constrain();
    updateBubble();
  }
  @Override public void onSharedPreferenceChanged(SharedPreferences p,String key){
    if(bubble==null)return;
    if("buttonSize".equals(key)){closeMenu();resizeBubble();}
    else if(("iconSize".equals(key)||"tile".equals(key)||"tileOpacity".equals(key)||"accent".equals(key)) && expanded){closeMenu();toggle();}
  }
  private void constrain(){
    bubbleParams.x=Placement.limit(bubbleParams.x,width(),bubbleParams.width);
    bubbleParams.y=Placement.limit(bubbleParams.y,height(),bubbleParams.height);
  }
  @Override public void onConfigurationChanged(android.content.res.Configuration config){
    super.onConfigurationChanged(config);icons.evictAll();
    closeMenu();
    if(bubble!=null){resizeBubble();}
  }
  private WindowManager.LayoutParams bubbleParams, panelParams;
  private Handler handler=new Handler(Looper.getMainLooper());
  private boolean expanded=false, dragging=false, longPressed=false;
  private float downX,downY;
  private int initialX,initialY;
  private Runnable longPress;
  private int dp(int value){return (int)(value*getResources().getDisplayMetrics().density);}
  private android.content.SharedPreferences prefs(){return getSharedPreferences("launcher",MODE_PRIVATE);}
  private GradientDrawable background(int color,int radius){
    GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));g.setStroke(dp(1),(Appearance.alpha(prefs().getInt("tileOpacity",90))<<24)|(prefs().getInt("accent",Orb.DEFAULT)&0xffffff));return g;
  }
  @Override public void onCreate(){
    super.onCreate();
    if(!android.provider.Settings.canDrawOverlays(this)){stopSelf();return;}
    NotificationManager nm=getSystemService(NotificationManager.class);
    nm.createNotificationChannel(new NotificationChannel("floating",getString(R.string.notification_channel),NotificationManager.IMPORTANCE_LOW));
    Notification notification=new Notification.Builder(this,"floating").setContentTitle("AmosFloat").setContentText(getString(R.string.notification_active)).setSmallIcon(android.R.drawable.ic_menu_view).build();
    try{startForeground(1,notification);}catch(SecurityException|IllegalStateException ex){fail();return;}
    wm=(WindowManager)getSystemService(WINDOW_SERVICE);
    int flags=WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
    bubbleParams=new WindowManager.LayoutParams(dp(buttonDp()),dp(buttonDp()),WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,flags,PixelFormat.TRANSLUCENT);
    bubbleParams.gravity=Gravity.TOP|Gravity.RIGHT;
    bubbleParams.x=Math.max(0,prefs().getInt("x",0));
    bubbleParams.y=Math.max(0,prefs().getInt("y",dp(250)));
    bubble=new Orb(this);
    constrain();
    bubble.setContentDescription(getString(R.string.apps));
    try{wm.addView(bubble,bubbleParams);}
    catch(WindowManager.BadTokenException|WindowManager.InvalidDisplayException|SecurityException ex){fail();return;}
    report(true);
    prefs().registerOnSharedPreferenceChangeListener(this);
    bubble.setOnTouchListener((v,e)->{
      switch(e.getActionMasked()){
        case MotionEvent.ACTION_DOWN:
          downX=e.getRawX();downY=e.getRawY();initialX=bubbleParams.x;initialY=bubbleParams.y;
          cancelled=false;dragging=false;longPressed=false;
          longPress=()->{longPressed=true;bubble.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);};
          handler.postDelayed(longPress,ViewConfiguration.getLongPressTimeout());
          return true;
        case MotionEvent.ACTION_MOVE:
          float dx=e.getRawX()-downX,dy=e.getRawY()-downY;
          if(!longPressed && (Math.abs(dx)>dp(12)||Math.abs(dy)>dp(12))){cancelled=true;handler.removeCallbacks(longPress);}
          if(longPressed){
            dragging=true;
            bubbleParams.x=Math.max(0,initialX-(int)dx);
            bubbleParams.y=Math.max(0,initialY+(int)dy);
            constrain();
            updateBubble();

          }
          return true;
        case MotionEvent.ACTION_UP:
          handler.removeCallbacks(longPress);
          if(dragging){prefs().edit().putInt("x",bubbleParams.x).putInt("y",bubbleParams.y).apply();}
          else if(!longPressed && !cancelled)toggle();
          return true;
        case MotionEvent.ACTION_CANCEL:
          handler.removeCallbacks(longPress);
          bubbleParams.x=initialX; bubbleParams.y=initialY;
          updateBubble();
          return true;
      }
      return false;
    });
  }
  private void closeMenu(){
    if(panel!=null){detach(panel);panel=null;}
    expanded=false;
  }

  private void toggle(){
    if(expanded){closeMenu();return;}
    if(!android.provider.Settings.canDrawOverlays(this)){fail();return;}
    LinearLayout list=new LinearLayout(this);
    list.setOrientation(LinearLayout.VERTICAL);
    final int size=iconDp(), iconPx=dp(size);
    for(int i=0;i<6;i++){
      String pkg=prefs().getString("slot"+i,"");
      if(pkg.isEmpty()) continue;
      Intent launch=getPackageManager().getLaunchIntentForPackage(pkg);
      if(launch==null) continue;
      ImageView icon=new ImageView(this);
      try{
        android.content.pm.ApplicationInfo info=getPackageManager().getApplicationInfo(pkg,0);
        String cacheKey=pkg+"@"+info.sourceDir;
        android.graphics.drawable.Drawable.ConstantState cached=icons.get(cacheKey);
        android.graphics.drawable.Drawable drawable=cached==null?info.loadIcon(getPackageManager()):cached.newDrawable(getResources());
        if(cached==null && drawable!=null && drawable.getConstantState()!=null)icons.put(cacheKey,drawable.getConstantState());
        icon.setImageDrawable(drawable);
        icon.setContentDescription(info.loadLabel(getPackageManager()));
      }catch(android.content.pm.PackageManager.NameNotFoundException missing){continue;}
      icon.setBackground(background((Appearance.alpha(prefs().getInt("tileOpacity",90))<<24)|(prefs().getInt("tile",0xff17292c)&0xffffff),size/2));
      int pad=dp(Math.round(size/6f));icon.setPadding(pad,pad,pad,pad);
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(iconPx,iconPx);
      lp.setMargins(0,dp(3),0,dp(3));
      list.addView(icon,lp);
      icon.setOnClickListener(v->{
        closeMenu();
        try{startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}
        catch(ActivityNotFoundException|SecurityException ex){
          Toast.makeText(this,getString(R.string.launch_failed),Toast.LENGTH_SHORT).show();
        }
      });
    }
    TextView settings=new TextView(this);
    settings.setText("⚙");settings.setTextSize(20);settings.setGravity(Gravity.CENTER);
    settings.setTextColor(0xffffffff);settings.setContentDescription(getString(R.string.app_settings));
    settings.setBackground(background((Appearance.alpha(prefs().getInt("tileOpacity",90))<<24)|(prefs().getInt("tile",0xff17292c)&0xffffff),20));
    int settingsHeight=dp(48);
    LinearLayout.LayoutParams settingsParams=new LinearLayout.LayoutParams(iconPx,settingsHeight);
    settingsParams.setMargins(0,0,0,dp(3));
    list.addView(settings,0,settingsParams);
    settings.setOnClickListener(v->{
      closeMenu();
      try{startActivity(new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP));}
      catch(ActivityNotFoundException|SecurityException ex){Toast.makeText(this,getString(R.string.open_settings_failed),Toast.LENGTH_SHORT).show();}
    });
    // Consume the dismissing tap so it cannot activate a dashboard control.
    panel=new FrameLayout(this);
    panel.setOnClickListener(v->closeMenu());
    ScrollView scroll=new ScrollView(this);
    scroll.setVerticalScrollBarEnabled(false);
    scroll.addView(list);
    int h=(list.getChildCount()-1)*(iconPx+2*dp(3))+settingsHeight+dp(3);
    FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(iconPx,h,Gravity.TOP|Gravity.LEFT);
    panel.addView(scroll,lp);
    panel.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
      if(r==or && b==ob && l==ol && t==ot) return;
      int[] xy=new int[2], origin=new int[2];
      bubble.getLocationOnScreen(xy);
      v.getLocationOnScreen(origin);
      lp.height=Math.min(h,b-t);
      lp.leftMargin=Placement.menuLeft(xy[0]-origin[0],bubbleParams.width,r-l,iconPx,dp(8));
      lp.topMargin=Placement.limit(xy[1]-origin[1]+bubbleParams.height/2-lp.height/2,b-t,lp.height);
      scroll.setLayoutParams(lp);
    });
    panelParams=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
    try{wm.addView(panel,panelParams);}
    catch(WindowManager.BadTokenException|WindowManager.InvalidDisplayException|SecurityException ex){panel=null;fail();return;}
    expanded=true;
  }
  @Override public int onStartCommand(Intent intent,int flags,int startId){return running?START_STICKY:START_NOT_STICKY;}
  @Override public IBinder onBind(Intent intent){return null;}
  @Override public void onDestroy(){report(false);prefs().unregisterOnSharedPreferenceChangeListener(this);handler.removeCallbacksAndMessages(null);if(panel!=null)detach(panel);if(bubble!=null)detach(bubble);super.onDestroy();}
}