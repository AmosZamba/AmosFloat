package cz.haamos.floating;
final class Colors {
 static Integer parse(String s){
   s=s.trim();
   if(!s.matches("#?[0-9a-fA-F]{6}"))return null;
   return 0xff000000|Integer.parseInt(s.substring(s.length()-6),16);
 }
 static String hex(int c){return String.format(java.util.Locale.ROOT,"#%06X",c&0xffffff);}
 static float angle(float x,float y){return (float)((Math.toDegrees(Math.atan2(y,x))+360)%360);}
}
