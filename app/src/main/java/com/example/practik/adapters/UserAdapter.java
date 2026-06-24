package com.example.practik.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.example.practik.R;
import com.example.practik.models.User;
import java.util.List;

public class UserAdapter extends ArrayAdapter<User> {
    private Context ctx;
    private List<User> list;

    public UserAdapter(Context ctx, List<User> list) {
        super(ctx, R.layout.user_item, list);
        this.ctx = ctx;
        this.list = list;
    }

    @Override
    public View getView(int pos, View v, ViewGroup parent) {
        if (v == null) {
            v = LayoutInflater.from(ctx).inflate(R.layout.user_item, parent, false);
        }
        User u = list.get(pos);
        TextView tvName = v.findViewById(R.id.tvName);
        TextView tvEmail = v.findViewById(R.id.tvEmail);
        TextView tvRole = v.findViewById(R.id.tvRole);
        TextView tvId = v.findViewById(R.id.tvUserId);
        tvName.setText(u.getDisplayName());
        tvEmail.setText(u.getEmail());
        tvId.setText(u.getId());
        tvId.setVisibility(View.GONE);
        String role = u.getRole();
        if ("Admin".equals(role)) {
            tvRole.setBackgroundColor(0xFFEF4444);
            tvRole.setText("Admin");
        } else if ("Manager".equals(role)) {
            tvRole.setBackgroundColor(0xFFF59E0B);
            tvRole.setText("Manager");
        } else {
            tvRole.setBackgroundColor(0xFF3B82F6);
            tvRole.setText("User");
        }
        return v;
    }
}