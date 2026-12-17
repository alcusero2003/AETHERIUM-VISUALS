package com.aetherium.visuals.client.market;

import java.util.List;

public final class MarketClientState {
    public record Item(String key, long stock, long unitPriceAc) { }
    public record Catalog(String shopId, String merchantName, List<Item> items) {
        public Catalog { items = List.copyOf(items); }
    }

    private static volatile Catalog catalog;
    private static volatile String status = "";
    private static volatile boolean lastPurchaseSuccess;

    private MarketClientState() { }
    public static Catalog catalog() { return catalog; }
    public static void setCatalog(Catalog value) { catalog = value; }
    public static String status() { return status; }
    public static boolean lastPurchaseSuccess() { return lastPurchaseSuccess; }
    public static void setResult(boolean success, String message) {
        lastPurchaseSuccess = success;
        status = message == null ? "" : message;
    }
    public static void clear() { catalog = null; status = ""; lastPurchaseSuccess = false; }
}
