package cz.haamos.floating;

final class Placement {
    static int limit(int coordinate, int space, int size) {
        return Math.max(0, Math.min(coordinate, space - size));
    }

    static int menuLeft(int buttonLeft, int buttonWidth, int width, int menuWidth, int gap) {
        int left = buttonLeft - menuWidth - gap;
        return limit(left >= 0 ? left : buttonLeft + buttonWidth + gap, width, menuWidth);
    }
}
