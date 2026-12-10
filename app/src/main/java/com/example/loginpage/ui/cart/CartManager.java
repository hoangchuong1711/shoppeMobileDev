package com.example.loginpage.ui.cart;

import android.content.Context;
import android.content.Intent;

import com.example.loginpage.model.Product;
import java.util.ArrayList;

public final class CartManager {
    public static final String ACTION_CART_CHANGED = "com.example.loginpage.CART_CHANGED";
    private static final ArrayList<Product> PRODUCTS = new ArrayList<>();
    private CartManager() {}
    public static ArrayList<Product> getCartList() { return PRODUCTS; }
    public static void addToCart(Product product, String size) {
        for (Product item : PRODUCTS) {
            if (item.getId().equals(product.getId()) && item.getSize().equals(size)) {
                item.increaseQuantity();
                return;
            }
        }
        Product item = new Product(product.getId(), product.getName(), product.getPrice(),
                product.getDescription(), product.getImageResId(), product.getCategory(), product.getImageUrl());
        item.setSize(size);
        PRODUCTS.add(item);
    }
    public static void removeFromCart(Product product) { PRODUCTS.remove(product); }
    public static int getTotalQuantity() {
        int total = 0;
        for (Product product : PRODUCTS) total += product.getQuantity();
        return total;
    }
    public static void notifyCartChanged(Context context) {
        context.sendBroadcast(new Intent(ACTION_CART_CHANGED).setPackage(context.getPackageName()));
    }
    public static long getSelectedTotal() {
        long total = 0;
        for (Product product : PRODUCTS) {
            if (product.isChecked()) {
                total += product.getPriceValue() * product.getQuantity();
            }
        }
        return total;
    }
    public static boolean hasSelection() {
        for (Product product : PRODUCTS) {
            if (product.isChecked()) return true;
        }
        return false;
    }
    public static void removeSelected() {
        PRODUCTS.removeIf(Product::isChecked);
    }

    public static void clear() {
        PRODUCTS.clear();
    }
}
