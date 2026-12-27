// Hand-written to LWJGL 2's org.lwjgl.util.Point (1.12.2 shipped LWJGL 2; Tinkers' tool station layout uses it).
package legacybridge.v1122.org.lwjgl.util;

public class Point implements java.io.Serializable {
    private int x, y;
    public Point() {}
    public Point(int x, int y) { this.x = x; this.y = y; }
    public Point(Point p) { this(p.x, p.y); }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public void setLocation(int x, int y) { this.x = x; this.y = y; }
    public void translate(int dx, int dy) { x += dx; y += dy; }
    @Override public boolean equals(Object o) { return o instanceof Point p && p.x == x && p.y == y; }
    @Override public int hashCode() { return 31 * x + y; }
    @Override public String toString() { return getClass().getName() + "[x=" + x + ",y=" + y + "]"; }
}
