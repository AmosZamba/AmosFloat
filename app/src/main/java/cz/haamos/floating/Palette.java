package cz.haamos.floating;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.function.IntConsumer;

final class Palette extends View {
 final float[] hsv={0,1,1};
 final Paint paint=new Paint(1);
 final int[] spectrum={Color.RED,Color.YELLOW,Color.GREEN,Color.CYAN,Color.BLUE,Color.MAGENTA,Color.RED};
 Runnable change;
 float x,y,r;
 Shader rainbow,fade;
 Palette(Context c){super(c);setContentDescription(c.getString(R.string.custom_color));}
 protected void onSizeChanged(int w,int h,int ow,int oh){
   x=w/2f;y=h/2f;r=Math.max(1,Math.min(x,y)*.91f);
   rainbow=new SweepGradient(x,y,spectrum,null);
   fade=new RadialGradient(x,y,r,Color.WHITE,0x00ffffff,Shader.TileMode.CLAMP);
 }
 protected void onDraw(Canvas c){
   paint.setAlpha(255);paint.setStyle(Paint.Style.FILL);paint.setShader(rainbow);c.drawCircle(x,y,r,paint);
   paint.setShader(fade);c.drawCircle(x,y,r,paint);paint.setShader(null);
   if(change==null)return;
   paint.setColor(Color.argb(Math.round(255*(1-hsv[2])),0,0,0));c.drawCircle(x,y,r,paint);
   double a=Math.toRadians(hsv[0]);
   float u=x+r*hsv[1]*(float)Math.cos(a),v=y+r*hsv[1]*(float)Math.sin(a);
   paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(r*.045f);
   paint.setColor(Color.BLACK);c.drawCircle(u,v,r*.068f,paint);
   paint.setColor(Color.WHITE);paint.setStrokeWidth(r*.023f);c.drawCircle(u,v,r*.068f,paint);
 }
 public boolean onTouchEvent(MotionEvent e){
   if(change==null)return super.onTouchEvent(e);
   int action=e.getActionMasked();
   if(action==0||action==2){
     getParent().requestDisallowInterceptTouchEvent(true);
     float dx=e.getX()-x,dy=e.getY()-y;
     hsv[0]=Colors.angle(dx,dy);hsv[1]=Math.min(1,(float)Math.hypot(dx,dy)/r);
     if(hsv[2]==0)hsv[2]=1;
     change.run();
   }else getParent().requestDisallowInterceptTouchEvent(false);
   return true;
 }
 static void open(MainActivity a,String title,String key,int original,IntConsumer save){
   ScrollView scroll=new ScrollView(a);
   LinearLayout box=new LinearLayout(a);box.setOrientation(1);box.setPadding(a.dp(20),0,a.dp(20),0);scroll.addView(box);
   Palette wheel=new Palette(a);Color.colorToHSV(original,wheel.hsv);
   box.addView(wheel,-1,a.dp(216));
   LinearLayout line=new LinearLayout(a);line.setGravity(Gravity.CENTER_VERTICAL);box.addView(line);
   Orb orb=new Orb(a);ImageView icon=new ImageView(a);
   icon.setImageDrawable(a.iconPreview.getDrawable().getConstantState()!=null?a.iconPreview.getDrawable().getConstantState().newDrawable():a.iconPreview.getDrawable());
   line.addView(key.equals("tile")?icon:orb,a.dp(54),a.dp(54));
   EditText code=new EditText(a);code.setSingleLine();code.setHint(R.string.picker_hint);code.setContentDescription(a.getString(R.string.palette_hex));
   line.addView(code,new LinearLayout.LayoutParams(0,-2,1));
   boolean[] syncing={false};
   IntConsumer render=color->{
     if(key.equals("tile"))a.styleIconPreview(icon,54,color);
     else {orb.overrideKey=key;orb.overrideColor=color;orb.invalidate();}
     wheel.invalidate();
   };
   wheel.change=()->{
     int color=Color.HSVToColor(wheel.hsv);
     syncing[0]=true;code.setText(Colors.hex(color));syncing[0]=false;code.setError(null);render.accept(color);
   };
   code.addTextChangedListener(new android.text.TextWatcher(){
     public void beforeTextChanged(CharSequence s,int i,int n,int f){}
     public void afterTextChanged(android.text.Editable e){}
     public void onTextChanged(CharSequence s,int i,int n,int f){
       if(syncing[0])return;
       Integer c=Colors.parse(s.toString());
       if(c!=null){Color.colorToHSV(c,wheel.hsv);render.accept(c);}
     }
   });
   code.setText(Colors.hex(original));
   AlertDialog d=new AlertDialog.Builder(a).setTitle(title).setView(scroll).setNegativeButton(a.getString(R.string.cancel),null).setPositiveButton(a.getString(R.string.apply),null).create();
   d.show();d.getButton(-1).setOnClickListener(v->{
     Integer c=Colors.parse(code.getText().toString());
     if(c==null){code.setError(a.getString(R.string.hex_error));return;}
     save.accept(c);d.dismiss();
   });
 }
}
