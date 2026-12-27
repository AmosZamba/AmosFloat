package cz.haamos.floating;
import android.app.*;import android.os.*;import android.content.*;import android.provider.Settings;import android.net.Uri;import android.graphics.Color;import android.view.*;import android.widget.*;import java.util.*;
public class MainActivity extends Activity {
 LinearLayout root;
 TextView help;
 Button info;
 Switch active;
 ImageView iconPreview;
 boolean updating;
 final Runnable refresh=this::refreshPermission;
 @Override protected void onStart(){super.onStart();FloatingService.observer=refresh;}
 @Override protected void onStop(){if(FloatingService.observer==refresh)FloatingService.observer=null;super.onStop();}
 boolean pending,returned;

 boolean openSystem(String action){
   Intent intent=new Intent(action,Uri.parse("package:"+getPackageName()));
   try{startActivity(intent);return true;}
   catch(ActivityNotFoundException|SecurityException ex){
     try{startActivity(new Intent(action));return true;}
     catch(ActivityNotFoundException|SecurityException ignored){
       Toast.makeText(this,getString(R.string.overlay_settings_fallback),Toast.LENGTH_LONG).show();
       return false;
     }
   }
 }
 void refreshPermission(){
   boolean ok=Settings.canDrawOverlays(this);
   updating=true;
   active.setChecked(ok && FloatingService.running);
   updating=false;
   info.setVisibility(ok?View.GONE:View.VISIBLE);
   help.setText(ok?getString(R.string.overlay_granted):
     getString(R.string.overlay_instructions)+
     (returned?getString(R.string.overlay_restricted):""));
 }
 void launchBubble(){
   try{startForegroundService(new Intent(this,FloatingService.class));}
   catch(IllegalStateException|SecurityException e){
     Toast.makeText(this,getString(R.string.start_denied),Toast.LENGTH_LONG).show();
   }
 }
 @Override protected void onSaveInstanceState(Bundle state){
   state.putBoolean("pending",pending);state.putBoolean("returned",returned);
   super.onSaveInstanceState(state);
 }
 @Override protected void onResume(){
   super.onResume();
   boolean requested=pending;
   pending=false;
   returned|=requested;
   refreshPermission();
   if(requested && Settings.canDrawOverlays(this))launchBubble();
 }
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density);}
 android.content.SharedPreferences prefs(){return getSharedPreferences("launcher",MODE_PRIVATE);}
 public void onCreate(Bundle b){super.onCreate(b);if(b!=null){pending=b.getBoolean("pending");returned=b.getBoolean("returned");}draw();}
 void heading(String name){
   TextView t=new TextView(this);
   t.setText(name);
   t.setTextSize(18);
   t.setTextColor(0xffecf3f7);
   t.setPadding(0,dp(20),0,dp(10));
   root.addView(t);
 }

 void style(Button b){
   b.setAllCaps(false);
   b.setTextColor(0xffebf2fa);
   b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff23313d));
 }

 void tone(String title,String key,int fallback){
   heading(title);
   TextView current=(TextView)root.getChildAt(root.getChildCount()-1);
   LinearLayout row=new LinearLayout(this);
   java.util.function.IntConsumer update=c->{
     current.setText(title);
     for(int i=0;i<row.getChildCount();i++){
       View child=row.getChildAt(i);
       if(child instanceof TextView)((TextView)child).setText(Integer.valueOf(c).equals(child.getTag())?"✓":"");
     }
   };
   java.util.function.IntConsumer save=c->{
     prefs().edit().putInt(key,c).apply();update.accept(c);
     styleIconPreview(iconPreview,Appearance.icon(prefs().getInt("iconSize",48)));
   };
   for(int shade:new int[]{0,32,64,96,128,192,255}){
     int c=Color.rgb(shade,shade,shade);
     TextView chip=new TextView(this);
     chip.setGravity(Gravity.CENTER);
     chip.setTextColor(shade<128?Color.WHITE:Color.BLACK);
     android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();
     bg.setColor(c);bg.setCornerRadius(dp(20));bg.setStroke(dp(1),0xff777777);
     chip.setBackground(bg);
     LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(40),1);lp.setMargins(dp(2),0,dp(2),0);
     row.addView(chip,lp);
     chip.setTag(c);chip.setContentDescription(getString(R.string.color_chip,Colors.hex(c)));chip.setOnClickListener(v->save.accept(c));
     if(prefs().getInt(key,fallback)==c)chip.setText("✓");
   }
   Palette custom=new Palette(this);
   row.addView(custom,new LinearLayout.LayoutParams(0,dp(40),1));
   custom.setOnClickListener(v->Palette.open(this,title,key,prefs().getInt(key,fallback),save));
   root.addView(row);
   update.accept(prefs().getInt(key,fallback));
 }
 void appearance(){
   LinearLayout card=new LinearLayout(this);
   card.setGravity(Gravity.CENTER_VERTICAL);
   card.setOrientation(LinearLayout.VERTICAL);
   card.setPadding(dp(16),dp(14),dp(16),dp(14));
   android.graphics.drawable.GradientDrawable surface=new android.graphics.drawable.GradientDrawable();
   surface.setColor(0xff1d2833);
   surface.setCornerRadius(dp(20));
   card.setBackground(surface);
   TextView name=new TextView(this);
   name.setText(getString(R.string.floating_button));
   name.setTextSize(21);
   name.setTextColor(Color.WHITE);
   LinearLayout cardHeader=new LinearLayout(this);
   cardHeader.setGravity(Gravity.CENTER_VERTICAL);
   cardHeader.addView(name,new LinearLayout.LayoutParams(0,-2,1));
   Orb preview=new Orb(this);
   int buttonSize=Appearance.button(prefs().getInt("buttonSize",48));
   cardHeader.addView(preview,dp(buttonSize),dp(buttonSize));
   card.addView(cardHeader,new LinearLayout.LayoutParams(-1,-2));
   root.addView(card);
   LinearLayout originalRoot=root;
   root=card;
   slider(getString(R.string.button_size),"buttonSize",24,80,48," dp",n->{
     ViewGroup.LayoutParams lp=preview.getLayoutParams();
     lp.width=lp.height=dp(n);
     preview.setLayoutParams(lp);
   });
   slider(getString(R.string.background_opacity),"opacity",0,100,85," %",n->preview.invalidate());
   root=originalRoot;
   tone(getString(R.string.symbol_color), "accent", Orb.DEFAULT);
   tone(getString(R.string.background_color), "surface", 0xff101920);
   LinearLayout iconCard=new LinearLayout(this);
   iconCard.setGravity(Gravity.CENTER_VERTICAL);
   iconCard.setOrientation(LinearLayout.VERTICAL);
   iconCard.setPadding(dp(16),dp(12),dp(16),dp(12));
   android.graphics.drawable.GradientDrawable iconSurface=new android.graphics.drawable.GradientDrawable();
   iconSurface.setColor(0xff1d2833);iconSurface.setCornerRadius(dp(20));iconCard.setBackground(iconSurface);
   TextView iconName=new TextView(this);
   iconName.setText(getString(R.string.icon_preview));iconName.setTextSize(18);iconName.setTextColor(Color.WHITE);
   LinearLayout iconHeader=new LinearLayout(this);
   iconHeader.setGravity(Gravity.CENTER_VERTICAL);
   iconHeader.addView(iconName,new LinearLayout.LayoutParams(0,-2,1));
   iconPreview=new ImageView(this);
   iconPreview.setImageResource(android.R.drawable.ic_menu_view);
   for(int i=0;i<6;i++){
     String pkg=prefs().getString("slot"+i,"");
     if(pkg.isEmpty()) continue;
     try {iconPreview.setImageDrawable(getPackageManager().getApplicationIcon(pkg));break;}
     catch(android.content.pm.PackageManager.NameNotFoundException ignored){}
   }
   int iconSize=Appearance.icon(prefs().getInt("iconSize",48));
   styleIconPreview(iconPreview,iconSize);
   iconHeader.addView(iconPreview,dp(iconSize),dp(iconSize));
   iconCard.addView(iconHeader,new LinearLayout.LayoutParams(-1,-2));
   root.addView(iconCard);
   root=iconCard;
   slider(getString(R.string.app_icon_size),"iconSize",32,96,48," dp",n->{
     ViewGroup.LayoutParams lp=iconPreview.getLayoutParams();
     lp.width=lp.height=dp(n);iconPreview.setLayoutParams(lp);styleIconPreview(iconPreview,n);
   });
   slider(getString(R.string.icon_background_opacity),"tileOpacity",0,100,90," %",n->styleIconPreview(iconPreview,Appearance.icon(prefs().getInt("iconSize",48))));
   root=originalRoot;
   tone(getString(R.string.app_icon_background),"tile",0xff17292c);
 }

 void styleIconPreview(ImageView icon,int size){
   styleIconPreview(icon,size,prefs().getInt("tile",0xff17292c));
 }
 void styleIconPreview(ImageView icon,int size,int tint){
   android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();
   bg.setColor((Appearance.alpha(prefs().getInt("tileOpacity",90))<<24)|(tint&0xffffff));bg.setCornerRadius(dp(size/2));
   bg.setStroke(dp(1),(Appearance.alpha(prefs().getInt("tileOpacity",90))<<24)|(prefs().getInt("accent",Orb.DEFAULT)&0xffffff));
   icon.setBackground(bg);
   int pad=dp(Math.round(size/6f));icon.setPadding(pad,pad,pad,pad);
 }
 void slider(String title,String key,int min,int max,int fallback,String unit,java.util.function.IntConsumer preview){
   TextView value=new TextView(this);
   int initial=Appearance.clamp(prefs().getInt(key,fallback),min,max);
   value.setText(getString(R.string.button_scale,title,initial,unit));
   value.setPadding(0,dp(12),0,0);root.addView(value);
   SeekBar bar=new SeekBar(this);
   bar.setMax(max-min);bar.setProgress(initial-min);bar.setMinimumHeight(dp(48));bar.setContentDescription(title);
   bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
     public void onStartTrackingTouch(SeekBar s){}
     public void onStopTrackingTouch(SeekBar s){}
     public void onProgressChanged(SeekBar s,int progress,boolean user){
       int n=progress+min;
       value.setText(getString(R.string.button_scale,title,n,unit));
       if(user){prefs().edit().putInt(key,n).apply();preview.accept(n);}
     }
   });
   root.addView(bar);
 }

 void draw(){
 root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(28),dp(20),dp(20));root.setBackgroundColor(0xff101820);ScrollView sc=new ScrollView(this);sc.setBackgroundColor(0xff101820);sc.addView(root);
 if(Build.VERSION.SDK_INT>=35) sc.setOnApplyWindowInsetsListener((view,insets)->{
   android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
   view.setPadding(bars.left,bars.top,bars.right,bars.bottom);
   return insets;
 });
 setContentView(sc);
 LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.RIGHT);root.addView(top);
 TextView exit=new TextView(this);exit.setText("×");exit.setTextSize(28);exit.setTextColor(0xffffffff);exit.setGravity(Gravity.CENTER);
 exit.setContentDescription(getString(R.string.close_settings));top.addView(exit,new LinearLayout.LayoutParams(dp(48),dp(48)));
 exit.setOnClickListener(v->{pending=false;finishAndRemoveTask();});
 heading(getString(R.string.startup));
 active=new Switch(this);active.setText(getString(R.string.floating_button));active.setMinHeight(dp(52));root.addView(active);
 Switch boot=new Switch(this);
 boot.setText(getString(R.string.start_on_boot));boot.setMinHeight(dp(52));
 boot.setChecked(prefs().getBoolean("autostart",false));
 boot.setOnCheckedChangeListener((v,on)->prefs().edit().putBoolean("autostart",on).apply());
 root.addView(boot);
 help=new TextView(this);
 help.setPadding(0,dp(16),0,dp(8));
 root.addView(help);
 active.setOnCheckedChangeListener((v,on)->{
   if(updating)return;
   if(!on){pending=false;stopService(new Intent(this,FloatingService.class));return;}
   refreshPermission();
   if(Settings.canDrawOverlays(this)){launchBubble();return;}
   pending=true;
   if(!openSystem(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)){
     pending=false;returned=true;refreshPermission();
   }
 });
 info=new Button(this);style(info);root.addView(info);
 info.setText(getString(R.string.app_info));
 info.setOnClickListener(v->openSystem(Settings.ACTION_APPLICATION_DETAILS_SETTINGS));


 refreshPermission();
 heading(getString(R.string.my_apps));
 TextView dragHelp=new TextView(this);dragHelp.setText(getString(R.string.drag_help));dragHelp.setTextColor(0xffaebdc8);dragHelp.setPadding(0,0,0,dp(8));root.addView(dragHelp);
 for(int r=0;r<2;r++){
   LinearLayout row=new LinearLayout(this);root.addView(row);
   for(int k=0;k<3;k++){
     final int index=r*3+k;
     String pkg=prefs().getString("slot"+index,"");
     Button tile=new Button(this);style(tile);tile.setTextSize(13);tile.setMaxLines(2);
     tile.setEllipsize(android.text.TextUtils.TruncateAt.END);
     tile.setText(pkg.isEmpty()?getString(R.string.add):label(pkg));
     android.graphics.drawable.Drawable image=getDrawable(android.R.drawable.ic_input_add);
     if(!pkg.isEmpty())try{image=getPackageManager().getApplicationIcon(pkg);}
     catch(android.content.pm.PackageManager.NameNotFoundException missing){tile.setText(getString(R.string.unavailable));}
     if(image!=null){image.setBounds(0,0,dp(38),dp(38));tile.setCompoundDrawables(null,image,null,null);}
     tile.setCompoundDrawablePadding(dp(6));tile.setPadding(dp(3),dp(12),dp(3),dp(8));
     row.addView(tile,new LinearLayout.LayoutParams(0,dp(104),1));tile.setOnClickListener(v->choose(index));
     tile.setOnLongClickListener(v->{
       if(prefs().getString("slot"+index,"").isEmpty())return false;
       android.content.ClipData clip=android.content.ClipData.newPlainText("launcher-slot",Integer.toString(index));
       return v.startDragAndDrop(clip,new View.DragShadowBuilder(v),index,0);
     });
     tile.setOnDragListener((v,event)->{
       switch(event.getAction()){
         case android.view.DragEvent.ACTION_DRAG_STARTED:return event.getLocalState() instanceof Integer;
         case android.view.DragEvent.ACTION_DRAG_ENTERED:v.setAlpha(.55f);return true;
         case android.view.DragEvent.ACTION_DRAG_EXITED:v.setAlpha(1f);return true;
         case android.view.DragEvent.ACTION_DROP:
           v.setAlpha(1f);
           int from=(Integer)event.getLocalState();
           if(from!=index){moveSlot(from,index);draw();}
           return true;
         case android.view.DragEvent.ACTION_DRAG_ENDED:v.setAlpha(1f);return true;
       }
       return true;
     });
   }
 }
 heading(getString(R.string.appearance));appearance();
 Button reset=new Button(this);style(reset);reset.setText(getString(R.string.reset_appearance));
 reset.setOnClickListener(v->confirmReset());root.addView(reset);
 }
 void moveSlot(int from,int to){
   if(from<0||from>=6||to<0||to>=6||from==to)return;
   String[] slots=new String[6];for(int i=0;i<6;i++)slots[i]=prefs().getString("slot"+i,"");
   String moving=slots[from];
   if(from<to)System.arraycopy(slots,from+1,slots,from,to-from);
   else System.arraycopy(slots,to,slots,to+1,from-to);
   slots[to]=moving;
   android.content.SharedPreferences.Editor edit=prefs().edit();
   for(int i=0;i<6;i++)edit.putString("slot"+i,slots[i]);edit.apply();
 }
 void confirmReset(){
   new AlertDialog.Builder(this).setTitle(getString(R.string.reset_title))
     .setMessage(getString(R.string.reset_details))
     .setNegativeButton(getString(R.string.cancel),null)
     .setPositiveButton(getString(R.string.reset),(dialog,which)->{
       android.content.SharedPreferences.Editor edit=prefs().edit();
       for(String key:new String[]{"buttonSize","iconSize","opacity","tileOpacity","accent","surface","tile"})edit.remove(key);
       edit.apply();draw();
     }).show();
 }
 String label(String pkg){if(pkg.isEmpty())return getString(R.string.select_app);try{return getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg,0)).toString();}catch(Exception e){return pkg;}}
 void choose(int index){
   Intent q=new Intent(Intent.ACTION_MAIN);q.addCategory(Intent.CATEGORY_LAUNCHER);
   java.util.List<android.content.pm.ResolveInfo> all=getPackageManager().queryIntentActivities(q,0);
   HashSet<String> seen=new HashSet<>();
   all=new ArrayList<>(all);
   all.removeIf(entry->!seen.add(entry.activityInfo.packageName));
   final java.util.List<android.content.pm.ResolveInfo> choices=all;
   all.sort((a,b)->a.loadLabel(getPackageManager()).toString().compareToIgnoreCase(b.loadLabel(getPackageManager()).toString()));
   LinearLayout body=new LinearLayout(this);body.setOrientation(1);body.setPadding(dp(16),dp(8),dp(16),dp(8));
   EditText search=new EditText(this);search.setSingleLine(true);search.setHint(getString(R.string.search_app));body.addView(search);
   ListView list=new ListView(this);list.setDivider(null);body.addView(list,new LinearLayout.LayoutParams(-1,dp(360)));
   java.util.ArrayList<android.content.pm.ResolveInfo> filtered=new java.util.ArrayList<>(all);
   BaseAdapter adapter=new BaseAdapter(){
     public int getCount(){return filtered.size();}
     public Object getItem(int i){return filtered.get(i);}
     public long getItemId(int i){return i;}
     public View getView(int i,View old,ViewGroup parent){
       android.content.pm.ResolveInfo app=filtered.get(i);
       LinearLayout row=new LinearLayout(MainActivity.this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(8),dp(8),dp(8),dp(8));
       ImageView icon=new ImageView(MainActivity.this);icon.setImageDrawable(app.loadIcon(getPackageManager()));row.addView(icon,dp(40),dp(40));
       TextView name=new TextView(MainActivity.this);name.setText(app.loadLabel(getPackageManager()));name.setTextSize(17);name.setTextColor(Color.WHITE);name.setPadding(dp(16),0,0,0);row.addView(name,new LinearLayout.LayoutParams(0,-2,1));return row;
     }
   };
   list.setAdapter(adapter);
   AlertDialog dialog=new AlertDialog.Builder(this).setTitle(getString(R.string.choose_app_number,index+1)).setView(body).setNeutralButton(getString(R.string.remove),(d,w)->{prefs().edit().remove("slot"+index).apply();draw();}).setNegativeButton(getString(R.string.cancel),null).create();
   list.setOnItemClickListener((parent,v,i,id)->{prefs().edit().putString("slot"+index,filtered.get(i).activityInfo.packageName).apply();dialog.dismiss();draw();});
   search.addTextChangedListener(new android.text.TextWatcher(){
     public void beforeTextChanged(CharSequence s,int a,int c,int f){}
     public void onTextChanged(CharSequence s,int a,int b,int c){filtered.clear();String term=s.toString().toLowerCase(java.util.Locale.ROOT);for(android.content.pm.ResolveInfo app:choices)if(app.loadLabel(getPackageManager()).toString().toLowerCase(java.util.Locale.ROOT).contains(term))filtered.add(app);adapter.notifyDataSetChanged();}
     public void afterTextChanged(android.text.Editable e){}
   });
   dialog.show();
   android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(0xff202124);bg.setCornerRadius(dp(24));dialog.getWindow().setBackgroundDrawable(bg);
 }
}
