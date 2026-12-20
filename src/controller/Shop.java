package controller;

import dao.TransactionDAO;
import model.Item;
import model.ItemCatalog;
import model.Player;
import model.Sellable;
import model.Transaction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class Shop {
    private final TransactionDAO dao;
    private final List<Transaction> history = Collections.synchronizedList(new ArrayList<>());

    public Shop(TransactionDAO dao) { this.dao = dao; }

    public List<Item> getBuyList() { return ItemCatalog.buyable(); }

    public String buy(Player p, Item item, int qty) {
        if (qty <= 0) return "Jumlah tidak valid.";
        if (item.getBuyPrice() <= 0) return item.getName() + " tidak dijual.";
        int total = item.getBuyPrice() * qty;

        synchronized (p) {
            if (p.getMoney() < total) return "Uang tidak cukup (butuh Rp " + total + ").";
            p.addMoney(-total);
            p.getInventory().addItem(item, qty);
        }
        catat(p, item.getName(), Transaction.Type.BUY, qty, total);
        return "Membeli " + qty + " " + item.getName() + " (-Rp " + total + ")";
    }

    /** Menjual apa pun yang Sellable (interface). */
    public String sell(Player p, Sellable barang, int qty) {
        if (qty <= 0) return "Jumlah tidak valid.";
        if (barang.getSellPrice() <= 0) return barang.getName() + " tidak bisa dijual.";
        int total = barang.getSellPrice() * qty;

        synchronized (p) {
            if (!p.getInventory().removeItem(new Item(barang.getName()), qty)) {
                return "Jumlah " + barang.getName() + " tidak cukup.";
            }
            p.addMoney(total);
        }
        catat(p, barang.getName(), Transaction.Type.SELL, qty, total);
        return "Menjual " + qty + " " + barang.getName() + " (+Rp " + total + ")";
    }

    public List<Transaction> getHistory() {
        synchronized (history) { return new ArrayList<>(history); }
    }

    private void catat(Player p, String nama, Transaction.Type tipe, int qty, int total) {
        Transaction t = new Transaction(p.getId(), nama, tipe, qty, total, p.getDay());
        history.add(t);
        if (p.getId() > 0) {                       // simpan ke database hanya jika pemain punya ID
            try {
                dao.add(t);
            } catch (RuntimeException e) {
                System.err.println("Transaksi tidak tersimpan ke DB: " + e.getMessage());
            }
        }
    }
}
