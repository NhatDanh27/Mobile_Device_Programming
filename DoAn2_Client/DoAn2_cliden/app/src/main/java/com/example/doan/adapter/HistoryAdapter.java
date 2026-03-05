package com.example.doan.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.example.doan.R;
import com.example.doan.model.History;
import java.util.ArrayList;

public class HistoryAdapter extends BaseAdapter {

    private final Context context;
    private final ArrayList<History> historyList;

    public HistoryAdapter(Context context, ArrayList<History> historyList) {
        this.context = context;
        this.historyList = historyList;
    }

    @Override
    public int getCount() {
        return historyList != null ? historyList.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        return historyList.get(position);
    }

    // ⚠️ Firebase không dùng ID dạng số — nên return position để tránh lỗi kiểu dữ liệu
    @Override
    public long getItemId(int position) {
        return position;
    }

    // 🔑 Nếu cần lấy id Firebase (String)
    public String getItemKey(int position) {
        return historyList.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_history, parent, false);
            holder = new ViewHolder();
            holder.tvNamePhone = convertView.findViewById(R.id.tvNamePhone);
            holder.tvMessage = convertView.findViewById(R.id.tvMessage);
            holder.tvDate = convertView.findViewById(R.id.tvDate);
            holder.tvSmsStatus = convertView.findViewById(R.id.tvSmsStatus);
            holder.tvCallStatus = convertView.findViewById(R.id.tvCallStatus);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        History h = historyList.get(position);
        holder.tvNamePhone.setText(h.getName() + " (" + h.getPhone() + ")");
        holder.tvMessage.setText(h.getMessage());
        holder.tvDate.setText(h.getDate());
        holder.tvSmsStatus.setText(h.isSmsStatus() ? "SMS: Đã gửi" : "SMS: Chưa gửi");
        holder.tvCallStatus.setText(h.isCallStatus() ? "Call: Đã gọi" : "Call: Chưa gọi");

        return convertView;
    }

    static class ViewHolder {
        TextView tvNamePhone, tvMessage, tvDate, tvSmsStatus, tvCallStatus;
    }
}
