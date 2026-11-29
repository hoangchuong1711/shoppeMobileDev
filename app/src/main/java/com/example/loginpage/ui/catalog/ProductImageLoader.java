package com.example.loginpage.ui.catalog;

import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.example.loginpage.model.Product;

public final class ProductImageLoader {
    private ProductImageLoader() {}

    public static void load(ImageView imageView, Product product) {
        load(imageView, product.getImageUrl());
    }

    public static void load(ImageView imageView, String url) {
        Glide.with(imageView)
                .load(url)
                .error(android.R.drawable.stat_notify_error)
                .into(imageView);
    }
}
