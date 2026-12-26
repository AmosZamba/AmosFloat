package cz.haamos.floating;
import org.junit.Test;
import static org.junit.Assert.*;
public class ColorsTest {
 @Test public void acceptsHex(){assertEquals(Integer.valueOf(0xff09aabb),Colors.parse(" #09aAbB "));}
 @Test public void rejectsInvalid(){for(String s:new String[]{"","#","abc","12G456","12345678","##abcdef"})assertNull(Colors.parse(s));}
 @Test public void roundTrip(){for(int i=0;i<0x1000000;i+=997)assertEquals(i|0xff000000,Colors.parse(Colors.hex(i)).intValue());}
 @Test public void directions(){assertEquals(0,Colors.angle(1,0),.01);assertEquals(90,Colors.angle(0,1),.01);assertEquals(180,Colors.angle(-1,0),.01);assertEquals(270,Colors.angle(0,-1),.01);}
}
