package cz.haamos.floating;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppearanceTest {
    @Test public void opacityIncludesBothEndpoints(){
        assertEquals(0,Appearance.alpha(0));
        assertEquals(128,Appearance.alpha(50));
        assertEquals(255,Appearance.alpha(100));
        assertEquals(0,Appearance.alpha(-10));
        assertEquals(255,Appearance.alpha(120));
    }
    @Test public void opacityIsMonotonic(){
        for(int p=1;p<=100;p++) assertTrue(Appearance.alpha(p)>Appearance.alpha(p-1));
    }
    @Test public void sizesAreIndependentAndBounded(){
        assertEquals(24,Appearance.button(0));
        assertEquals(80,Appearance.button(100));
        assertEquals(32,Appearance.icon(0));
        assertEquals(96,Appearance.icon(100));
        assertEquals(48,Appearance.DEFAULT_SIZE);
        for(int i=24;i<=80;i++) assertEquals(i,Appearance.button(i));
        for(int i=32;i<=96;i++) assertEquals(i,Appearance.icon(i));
    }
    @Test public void variableMenuSizesFitAndAvoidButton(){
        for(int w:new int[]{320,600,1024,1920})
            for(int button=24;button<=80;button++)
                for(int icon=32;icon<=96;icon++)
                    for(int x=0;x<=w-button;x++){
                        int m=Placement.menuLeft(x,button,w,icon,8);
                        assertTrue(m>=0 && m+icon<=w);
                        assertTrue(m+icon<=x || m>=x+button);
                    }
    }
    @Test public void menuHeightClampsWithSixIcons(){
        for(int screen:new int[]{240,360,600,1080})
            for(int icon=32;icon<=96;icon++)
                for(int count=1;count<=6;count++){
                    int h=Math.min(screen,count*(icon+6));
                    for(int y=0;y<screen;y++){
                        int top=Placement.limit(y+40-h/2,screen,h);
                        assertTrue(top>=0 && top+h<=screen);
                    }
                }
    }
}
