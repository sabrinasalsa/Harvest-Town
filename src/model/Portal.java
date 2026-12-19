package model;

public class Portal {
    private final int tileX, tileY;
    private final String target;
    private final int targetX, targetY;

    public Portal(int tileX, int tileY, String target, int targetX, int targetY) {
        this.tileX = tileX; this.tileY = tileY;
        this.target = target; this.targetX = targetX; this.targetY = targetY;
    }
    public int getTileX() { return tileX; }
    public int getTileY() { return tileY; }
    public String getTarget() { return target; }
    public int getTargetX() { return targetX; }
    public int getTargetY() { return targetY; }
}
