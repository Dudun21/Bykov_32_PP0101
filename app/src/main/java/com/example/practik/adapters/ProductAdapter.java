package com.example.practik.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.example.practik.R;
import com.example.practik.models.Product;
import java.util.List;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class ProductAdapter extends ArrayAdapter<Product> {
    private Context ctx;
    private List<Product> list;
    private DecimalFormat df;

    public ProductAdapter(Context ctx, List<Product> list) {
        super(ctx, R.layout.product_item, list);
        this.ctx = ctx;
        this.list = list;
        DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.getDefault());
        sym.setDecimalSeparator('.');
        df = new DecimalFormat("#0.00", sym);
    }

    @Override
    public View getView(int pos, View v, ViewGroup parent) {
        if (v == null) {
            v = LayoutInflater.from(ctx).inflate(R.layout.product_item, parent, false);
        }
        Product p = list.get(pos);
        TextView tvName = v.findViewById(R.id.tvTitle);
        TextView tvBar = v.findViewById(R.id.tvBarcode);
        TextView tvDate = v.findViewById(R.id.tvExpiration);
        TextView tvStatus = v.findViewById(R.id.tvStatus);
        TextView tvCat = v.findViewById(R.id.tvCategory);
        TextView tvPrice = v.findViewById(R.id.tvPrice);
        tvName.setText(p.getName());
        tvBar.setText("Штрихкод: " + p.getBarcode());
        tvDate.setText("Произведено: " + p.getProductionDate() + " | Годен до: " + p.getExpireDate());
        tvCat.setText("Категория: " + p.getCategory());
        tvPrice.setText("Цена: " + df.format(p.getPrice()) + " ₽");
        tvStatus.setText("Статус: " + p.getStatus());
        if (p.getStatus().equals("expiring")) {
            tvStatus.setTextColor(0xFFF44336);
        } else if (p.getStatus().equals("written_off")) {
            tvStatus.setTextColor(0xFF9E9E9E);
        } else {
            tvStatus.setTextColor(0xFF4CAF50);
        }
        return v;
    }
}