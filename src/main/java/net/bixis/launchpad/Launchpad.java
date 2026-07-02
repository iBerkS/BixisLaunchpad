package net.bixis.launchpad;

public class Launchpad {

    private int id;
    private String world;
    private int x;
    private int y;
    private int z;
    private double horizontal;
    private double vertical;

    // Required by Gson
    public Launchpad() {}

    public Launchpad(int id, String world, int x, int y, int z, double horizontal, double vertical) {
        this.id = id;
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.horizontal = horizontal;
        this.vertical = vertical;
    }

    public int getId() { return id; }
    public String getWorld() { return world; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getZ() { return z; }
    public double getHorizontal() { return horizontal; }
    public double getVertical() { return vertical; }

    public String getKey() {
        return world + ":" + x + ":" + y + ":" + z;
    }
}
