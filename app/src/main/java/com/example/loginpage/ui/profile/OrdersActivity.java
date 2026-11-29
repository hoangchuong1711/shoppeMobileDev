package com.example.loginpage.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.loginpage.R;
import com.example.loginpage.ui.catalog.ProductImageLoader;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class OrdersActivity extends AppCompatActivity {
    private OnBackPressedCallback detailBackCallback;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_orders);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // Back của điện thoại: từ chi tiết trở về danh sách.
        detailBackCallback = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                showOrders();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, detailBackCallback);
        showOrders();
    }

    private void showOrders() {
        try {
            detailBackCallback.setEnabled(false);
            TextView backButton = findViewById(R.id.back);
            backButton.setText("‹  Đơn hàng của tôi");
            backButton.setOnClickListener(view -> finish());

            findViewById(R.id.orderDetail).setVisibility(View.GONE);
            LinearLayout orderList = findViewById(R.id.ordersContainer);
            orderList.setVisibility(View.VISIBLE);
            orderList.removeAllViews();

            JSONArray orders = ProfileStore.orders(this);
            View emptyMessage = findViewById(R.id.ordersEmpty);
            emptyMessage.setVisibility(orders.length() == 0 ? View.VISIBLE : View.GONE);

            for (int i = 0; i < orders.length(); i++) {
                JSONObject order = orders.getJSONObject(i);

                View card = LayoutInflater.from(this)
                        .inflate(R.layout.item_order, orderList, false);
                TextView preview = card.findViewById(R.id.orderPreview);
                ImageView image = card.findViewById(R.id.orderImage);

                JSONArray products = order.getJSONArray("products");
                JSONObject first = products.getJSONObject(0);
                ProductImageLoader.load(image, first.getString("image_url"));
                String text = first.getString("name");
                if (products.length() > 1) {
                    text += "\n+" + (products.length() - 1) + " sản phẩm khác";
                }
                preview.setText(text);

                card.setOnClickListener(view -> showOrderDetail(order));
                orderList.addView(card);
            }
        } catch (JSONException exception) {
            Toast.makeText(this, "Dữ liệu đơn hàng bị lỗi: " + exception.getMessage(),
                    Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void showOrderDetail(JSONObject order) {
        try {
            detailBackCallback.setEnabled(true);
            findViewById(R.id.ordersContainer).setVisibility(View.GONE);
            View detail = findViewById(R.id.orderDetail);
            detail.setVisibility(View.VISIBLE);

            TextView backButton = findViewById(R.id.back);
            backButton.setText("‹  Chi tiết đơn hàng");
            backButton.setOnClickListener(view -> showOrders());

            TextView title = detail.findViewById(R.id.detailTitle);
            TextView date = detail.findViewById(R.id.detailDate);
            TextView delivery = detail.findViewById(R.id.detailDelivery);
            TextView total = detail.findViewById(R.id.detailTotal);

            title.setText("Đơn #" + order.getString("id"));
            date.setText("Đã đặt  ·  " + order.getString("date"));
            delivery.setText(order.getString("name") + "  ·  " + order.getString("phone")
                    + "\n" + order.getString("address"));
            total.setText("Tổng cộng  " + order.getString("total") + " ₫");

            LinearLayout productList = detail.findViewById(R.id.detailProducts);
            productList.removeAllViews();
            JSONArray products = order.getJSONArray("products");
            if (products.length() == 0) throw new JSONException("Đơn hàng không có sản phẩm");

            for (int i = 0; i < products.length(); i++) {
                JSONObject product = products.getJSONObject(i);

                View row = LayoutInflater.from(this)
                        .inflate(R.layout.item_order_product, productList, false);
                ImageView image = row.findViewById(R.id.productImage);
                TextView info = row.findViewById(R.id.productInfo);

                ProductImageLoader.load(image, product.getString("image_url"));
                info.setText(product.getString("name")
                        + "\nSize " + product.getString("size")
                        + "  ·  SL " + product.getInt("quantity"));
                productList.addView(row);
            }
        } catch (JSONException exception) {
            Toast.makeText(this, "Dữ liệu đơn hàng bị lỗi: " + exception.getMessage(),
                    Toast.LENGTH_LONG).show();
            finish();
        }
    }

}
