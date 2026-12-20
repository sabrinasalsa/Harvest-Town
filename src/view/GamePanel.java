package view;

import controller.GameManager;
import model.Decor;
import model.GameMap;
import model.GameMapFarm;
import model.LandPlot;
import model.NPC;
import model.Player;
import model.Portal;
import model.Resource;
import model.Tanaman;
import util.Assets;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Panel utama game: menggambar peta, tanaman, NPC, pemain, dan menangani keyboard.
 * WASD / panah = jalan, E = aksi, 1/2/3 = pilih benih, N = hari berikutnya.
 */
public class GamePanel extends JPanel implements KeyListener {
    private static final int T = GameMap.TILE;

    private final GameManager gm;
    private final List<Integer> pressed = new ArrayList<>();   // tombol yang sedang ditahan
    private int animTick = 0;   // penghitung untuk animasi jalan

    public GamePanel(GameManager gm) {
        this.gm = gm;
        setPreferredSize(new Dimension(16 * T, 12 * T));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
    }

    // ===================== UPDATE (dipanggil game loop di EDT) =====================

    public void update() {
        animTick++;
        Player p = gm.getPlayer();
        if (p.isMoving()) {
            if (p.stepAnimation(4.0)) saatSampai(p);
            return;
        }

        int dx = 0, dy = 0;
        if (isDown(KeyEvent.VK_W, KeyEvent.VK_UP)) dy = -1;
        else if (isDown(KeyEvent.VK_S, KeyEvent.VK_DOWN)) dy = 1;
        else if (isDown(KeyEvent.VK_A, KeyEvent.VK_LEFT)) dx = -1;
        else if (isDown(KeyEvent.VK_D, KeyEvent.VK_RIGHT)) dx = 1;
        if (dx == 0 && dy == 0) return;

        p.face(dx, dy);
        GameMap map = gm.getMapManager().getCurrentMap();
        if (map.isWalkable(p.getTileX() + dx, p.getTileY() + dy)) p.startMove(dx, dy);
    }

    private boolean isDown(int k1, int k2) { return pressed.contains(k1) || pressed.contains(k2); }

    /** Dicek saat pemain selesai melangkah: apakah menginjak portal? */
    private void saatSampai(Player p) {
        GameMap map = gm.getMapManager().getCurrentMap();
        Portal portal = map.getPortalAt(p.getTileX(), p.getTileY());
        if (portal == null) return;

        boolean ok = gm.getMapManager().changeMap(portal.getTarget(), portal.getTargetX(), portal.getTargetY());
        if (!ok) {
            // gagal pindah: mundur satu petak
            p.snapTo(p.getTileX() - p.getFacingX(), p.getTileY() - p.getFacingY());
        }
        gm.setMessage(gm.getMapManager().getLastMessage());
    }

    // ===================== KEYBOARD =====================

    @Override
    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (pressed.contains(k)) return;   // abaikan auto-repeat
        pressed.add(k);

        switch (k) {
            case KeyEvent.VK_E: aksi(); break;
            case KeyEvent.VK_1: gm.selectCrop("PADI"); break;
            case KeyEvent.VK_2: gm.selectCrop("JAGUNG"); break;
            case KeyEvent.VK_3: gm.selectCrop("TOMAT"); break;
            case KeyEvent.VK_N: gm.advanceDay(); break;
            case KeyEvent.VK_F5: gm.saveGame(); break;
            case KeyEvent.VK_I: InventoryPanel.showDialog(this, gm); pressed.clear(); break;
            case KeyEvent.VK_Q: QuestPanel.showDialog(this, gm); pressed.clear(); break;
            default: break;
        }
    }

    @Override public void keyReleased(KeyEvent e) { pressed.remove(Integer.valueOf(e.getKeyCode())); }
    @Override public void keyTyped(KeyEvent e) { }

    private void aksi() {
        NPC npc = gm.getNpcInFront();
        if (npc != null) {
            String teks = gm.talkTo(npc);
            Runnable bukaToko = npc.isShopkeeper() ? () -> ShopPanel.showDialog(this, gm) : null;
            DialoguePanel.show(this, npc, teks, bukaToko);
            pressed.clear();   // key release hilang saat dialog tampil
        } else if (gm.getMapManager().getCurrentMap() instanceof model.GameMapVillage
                && gm.frontX() >= 10 && gm.frontX() <= 12 && gm.frontY() == 3) {
            ShopPanel.showDialog(this, gm);
            pressed.clear();
        } else {
            gm.actOnFrontTile();
        }
    }

    // ===================== GAMBAR =====================

    /** Benda yang digambar dari belakang ke depan menurut posisi kakinya (agar ada kesan kedalaman). */
    private static class Ent {
        final int sortY;
        final Runnable draw;
        Ent(int sortY, Runnable draw) { this.sortY = sortY; this.draw = draw; }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        GameMap map = gm.getMapManager().getCurrentMap();
        List<LandPlot> lahan = map instanceof GameMapFarm ? gm.getFarming().snapshot() : new ArrayList<>();

        // lapisan tanah (paling bawah)
        gambarTile(g, map);
        gambarTanahBasah(g, lahan);
        gambarSorotan(g);

        // semua benda berdiri: bangunan, pohon, tanaman, NPC, pemain (urut dari belakang)
        List<Ent> benda = new ArrayList<>();
        for (Decor d : map.getDecors())      benda.add(new Ent(d.getSortY(), () -> gambarDecor(g, d)));
        for (Resource r : map.getResources()) benda.add(new Ent((r.getTileY() + 1) * T, () -> gambarResource(g, r)));
        for (NPC n : map.getNpcs())          benda.add(new Ent((n.getTileY() + 1) * T, () -> gambarNpc(g, n)));
        for (LandPlot p : lahan) {
            if (!p.isEmpty()) benda.add(new Ent((p.getY() + 1) * T - 1, () -> gambarTanaman(g, p)));
        }
        Player pemain = gm.getPlayer();
        benda.add(new Ent((int) pemain.getRenderY() + T, () -> gambarPemain(g)));
        benda.sort(Comparator.comparingInt(e -> e.sortY));
        for (Ent e : benda) e.draw.run();

        // suasana map (mis. hutan lebih teduh)
        Color suasana = map.getAmbientColor();
        if (suasana != null) {
            g.setColor(suasana);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
        gambarPetunjuk(g);
    }

    private void gambarTile(Graphics2D g, GameMap map) {
        for (int y = 0; y < map.getRows(); y++) {
            for (int x = 0; x < map.getCols(); x++) {
                int type = map.getTile(x, y);
                BufferedImage img;
                switch (type) {
                    case GameMap.PATH:
                        img = Assets.get("path_" + map.edgeMask(x, y, GameMap.PATH, GameMap.PORTAL)); break;
                    case GameMap.WATER:
                        img = Assets.get("water_" + map.edgeMask(x, y, GameMap.WATER, GameMap.WATER)); break;
                    case GameMap.SOIL:   img = Assets.get("tile_1"); break;
                    case GameMap.PORTAL: img = Assets.get("tile_4"); break;
                    case GameMap.TREE:   img = Assets.get("tile_3"); break;
                    default:             img = Assets.get("grass_" + map.getVariant(x, y)); break;
                }
                if (img != null) {
                    g.drawImage(img, x * T, y * T, T, T, null);
                } else {                                   // tanpa gambar: kotak warna
                    g.setColor(map.getTileColor(type));
                    g.fillRect(x * T, y * T, T, T);
                    g.setColor(new Color(0, 0, 0, 25));
                    g.drawRect(x * T, y * T, T, T);
                }
            }
        }
    }

    /** Tanah yang tanamannya sudah disiram tampil basah. */
    private void gambarTanahBasah(Graphics2D g, List<LandPlot> lahan) {
        for (LandPlot p : lahan) {
            if (p.isEmpty() || !p.getCrop().isWatered()) continue;
            BufferedImage basah = Assets.get("tile_1_wet");
            if (basah != null) {
                g.drawImage(basah, p.getX() * T, p.getY() * T, T, T, null);
            } else {
                g.setColor(new Color(60, 40, 25, 140));
                g.fillRect(p.getX() * T, p.getY() * T, T, T);
            }
        }
    }

    /** Gambar ditaruh di tengah-bawah areanya, ukuran asli gambar. */
    private void gambarDecor(Graphics2D g, Decor d) {
        BufferedImage img = Assets.get(d.getSprite());
        int tengah = (int) ((d.getFx() + d.getFw() / 2.0) * T);
        int bawah = (d.getFy() + d.getFh()) * T;
        if (img != null) {
            g.drawImage(img, tengah - img.getWidth() / 2, bawah - img.getHeight(), null);
        } else if (d.isBlocking()) {                       // tanpa gambar: tandai area dengan kotak hijau gelap
            g.setColor(d.getColor());
            g.fillRect(d.getFx() * T + 4, d.getFy() * T + 4, d.getFw() * T - 8, d.getFh() * T - 8);
        }
    }

    private void gambarTanaman(Graphics2D g, LandPlot plot) {
        Tanaman t = plot.getCrop();
        int x = plot.getX() * T, y = plot.getY() * T;
        BufferedImage img = Assets.get("crop_" + t.getType().toLowerCase() + "_" + t.getStage());
        if (img != null) { g.drawImage(img, x, y, T, T, null); return; }

        int stage = t.getStage();
        int size = stage == 0 ? 10 : stage == 1 ? 22 : 34;
        g.setColor(t.getColor());
        g.fillOval(x + (T - size) / 2, y + (T - size) / 2, size, size);
        if (stage == 2) {                                  // tanda siap panen
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2f));
            g.drawOval(x + (T - size) / 2, y + (T - size) / 2, size, size);
        }
    }

    private void gambarNpc(Graphics2D g, NPC n) {
        int x = n.getTileX() * T, y = n.getTileY() * T;
        BufferedImage img = Assets.get("npc_" + n.getName().toLowerCase());
        if (img != null) {
            g.drawImage(img, x, y - 6, T, T, null);
        } else {
            g.setColor(new Color(60, 110, 220));
            g.fillRoundRect(x + 8, y + 6, T - 16, T - 10, 12, 12);
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.drawString(n.getName(), x + 6, y - 2);
    }

    /** Pohon dan bunga di hutan; saat habis pohon jadi tunggul, bunga hilang sementara. */
    private void gambarResource(Graphics2D g, Resource r) {
        String nama = r.isAvailable() ? r.getSpriteName() : r.getDepletedSpriteName();
        if (nama == null) return;                          // habis dan tanpa gambar: kosong
        BufferedImage img = Assets.get(nama);
        int tengah = r.getTileX() * T + T / 2;
        int bawah = (r.getTileY() + 1) * T;
        if (img != null) {
            g.drawImage(img, tengah - img.getWidth() / 2, bawah - img.getHeight(), null);
        } else if (r.isAvailable()) {
            g.setColor(r.getColor());
            g.fillOval(r.getTileX() * T + 8, r.getTileY() * T + 8, T - 16, T - 16);
        }
    }

    /** Kotak hijau di petak depan pemain (target aksi). */
    private void gambarSorotan(Graphics2D g) {
        Player p = gm.getPlayer();
        if (p.isMoving()) return;
        int x = gm.frontX() * T, y = gm.frontY() * T;
        g.setColor(new Color(120, 255, 120, 110));
        g.fillRoundRect(x + 3, y + 3, T - 6, T - 6, 14, 14);
        g.setColor(new Color(60, 200, 60));
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(x + 3, y + 3, T - 6, T - 6, 14, 14);
    }

    private void gambarPemain(Graphics2D g) {
        Player p = gm.getPlayer();
        int x = (int) p.getRenderX(), y = (int) p.getRenderY();

        // arah hadap -> nama sprite (down/up/left/right), 4 frame jalan
        String arah = p.getFacingY() > 0 ? "down" : p.getFacingY() < 0 ? "up"
                    : p.getFacingX() < 0 ? "left" : "right";
        int frame = p.isMoving() ? (animTick / 4) % 4 : 0;
        BufferedImage img = Assets.get("player_" + arah + "_" + frame);
        if (img == null) img = Assets.get("player");
        if (img != null) { g.drawImage(img, x, y - 6, T, T, null); return; }

        g.setColor(new Color(255, 140, 40));
        g.fillOval(x + 6, y + 4, T - 12, T - 8);
        g.setColor(Color.WHITE);                       // titik arah hadap
        g.fillOval(x + T / 2 - 4 + p.getFacingX() * 12, y + T / 2 - 4 + p.getFacingY() * 12, 8, 8);
    }

    private void gambarPetunjuk(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRoundRect(6, 6, 470, 22, 10, 10);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.drawString("WASD: jalan | E: aksi | I: inventori | Q: quest | F5: simpan | N: hari", 14, 22);
    }
}
