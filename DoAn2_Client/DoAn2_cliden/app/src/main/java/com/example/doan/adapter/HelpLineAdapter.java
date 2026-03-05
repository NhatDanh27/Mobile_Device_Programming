package com.example.doan.adapter;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doan.R;
import com.example.doan.model.HelpLine;

import java.util.List;

public class HelpLineAdapter extends RecyclerView.Adapter<HelpLineAdapter.ViewHolder> {
    private final List<HelpLine> helpLines;
    private final Context context;

    public HelpLineAdapter(Context context, List<HelpLine> helpLines) {
        this.context = context;
        this.helpLines = helpLines;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_help_line, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HelpLine hl = helpLines.get(position);
        holder.tvName.setText(hl.getName());
        holder.tvPhone.setText("☎ " + hl.getPhone());
        holder.tvWebsite.setText(hl.getWebsite());
        holder.imgLogo.setImageResource(hl.getImageResId());

        // ✅ Bấm số điện thoại -> gọi
        View.OnClickListener callAction = v -> {
            Intent callIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + hl.getPhone()));
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE)
                    == PackageManager.PERMISSION_GRANTED) {
                context.startActivity(callIntent);
            } else {
                Toast.makeText(context, "Bạn chưa cấp quyền gọi điện!", Toast.LENGTH_SHORT).show();
            }
        };

        holder.tvPhone.setOnClickListener(callAction);
        holder.btnCall.setOnClickListener(callAction); // ✅ Bấm nút gọi cũng gọi luôn

        // ✅ Mở website
        holder.tvWebsite.setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(hl.getWebsite()));
            context.startActivity(browserIntent);
        });
    }

    @Override
    public int getItemCount() {
        return helpLines.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPhone, tvWebsite;
        ImageView imgLogo;
        ImageButton btnCall;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvWebsite = itemView.findViewById(R.id.tvWebsite);
            imgLogo = itemView.findViewById(R.id.imgLogo);
            btnCall = itemView.findViewById(R.id.btnCall); // ✅ ánh xạ nút gọi
        }
    }
}
