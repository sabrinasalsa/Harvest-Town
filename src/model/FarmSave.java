package model;

import java.util.List;

/** Pembungkus data lahan milik satu pemain, dipakai LandPlotDAO. */
public class FarmSave {
    private final int playerId;
    private final List<LandPlot> plots;

    public FarmSave(int playerId, List<LandPlot> plots) {
        this.playerId = playerId;
        this.plots = plots;
    }
    public int getPlayerId() { return playerId; }
    public List<LandPlot> getPlots() { return plots; }
}
