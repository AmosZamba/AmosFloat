package cz.haamos.floating;
import android.content.*;import android.provider.Settings;
public class BootReceiver extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){
  if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()) && Settings.canDrawOverlays(c)&&c.getSharedPreferences("launcher",0).getBoolean("autostart",false))
   try{c.startForegroundService(new Intent(c,FloatingService.class));}
   catch(IllegalStateException|SecurityException denied){android.util.Log.w("Launcher","Start after boot denied");}
 }
}