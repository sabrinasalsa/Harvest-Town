package model;

public class Player {
    private volatile int id;                
    private final String name;
    private volatile int money = 100;
    private volatile int day = 1;
    private volatile int hour = 6;
    private volatile String currentMap = "Farm";
    private volatile String selectedCrop = "PADI";
    private final Inventory inventory = new Inventory();

    private int tileX, tileY;              
    private double renderX, renderY;        
    private int facingX = 0, facingY = 1;   
    private boolean moving;

    public Player(String name) { this.name = name; }

    public void snapTo(int x, int y) {
        tileX = x; tileY = y;
        renderX = x * GameMap.TILE;
        renderY = y * GameMap.TILE;
        moving = false;
    }
    public void face(int dx, int dy) { facingX = dx; facingY = dy; }
    public void startMove(int dx, int dy) {
        face(dx, dy);
        tileX += dx; tileY += dy;
        moving = true;
    }
    public boolean stepAnimation(double speed) {
        double tx = tileX * GameMap.TILE, ty = tileY * GameMap.TILE;
        renderX = approach(renderX, tx, speed);
        renderY = approach(renderY, ty, speed);
        if (renderX == tx && renderY == ty) { moving = false; return true; }
        return false;
    }
    private double approach(double now, double target, double step) {
        if (Math.abs(target - now) <= step) return target;
        return now + Math.signum(target - now) * step;
    }

    public synchronized void addMoney(int amount) { money += amount; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public int getMoney() { return money; }
    public void setMoney(int m) { money = m; }
    public int getDay() { return day; }
    public void setDay(int d) { day = d; }
    public int getHour() { return hour; }
    public void setHour(int h) { hour = h; }
    public String getCurrentMap() { return currentMap; }
    public void setCurrentMap(String m) { currentMap = m; }
    public String getSelectedCrop() { return selectedCrop; }
    public void setSelectedCrop(String c) { selectedCrop = c; }
    public Inventory getInventory() { return inventory; }
    public int getTileX() { return tileX; }
    public int getTileY() { return tileY; }
    public double getRenderX() { return renderX; }
    public double getRenderY() { return renderY; }
    public int getFacingX() { return facingX; }
    public int getFacingY() { return facingY; }
    public boolean isMoving() { return moving; }
}
