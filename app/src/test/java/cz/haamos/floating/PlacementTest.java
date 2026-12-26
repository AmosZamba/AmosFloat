package cz.haamos.floating;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlacementTest {
    @Test public void menuFlipsAtLeft() {
        assertEquals(52, Placement.menuLeft(0,48,800,60,4));
        assertEquals(688, Placement.menuLeft(752,48,800,60,4));
    }
    @Test public void allTabletPositionsFit() {
        for(int w : new int[]{320,600,1024,1920})
            for(int x=0;x<=w-48;x++){
                int m=Placement.menuLeft(x,48,w,60,4);
                assertTrue(m>=0 && m+60<=w);
                assertTrue(m+60<=x || m>=x+48);
            }
    }
    @Test public void clampVertical() {
        assertEquals(0, Placement.limit(-20,600,300));
        assertEquals(300, Placement.limit(500,600,300));
        assertEquals(0, Placement.limit(10,250,300));
    }
}
