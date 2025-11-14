package com.example.week_4_3_filedb;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MyRecyclerViewAdapter extends RecyclerView.Adapter<MyRecyclerViewAdapter.MyViewHolder> {

    private ArrayList<String> itemList = new ArrayList<String>();

    @NonNull
    @Override
    public MyRecyclerViewAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_list, parent, false);
        MyViewHolder viewHolder = new MyViewHolder(view);
        return viewHolder;
        //return new ViewHolder(view);  // 위의 두 문장을 하나로 줄이면...
    }

    @Override
    public void onBindViewHolder(@NonNull MyRecyclerViewAdapter.MyViewHolder holder, int position) {
        // 화면에 item이 추가될 때마다 동작
        holder.tvNo.setText(itemList.get(position).split(":")[0]);
        holder.tvName.setText(itemList.get(position).split(":")[1]);
        holder.tvEmail.setText(itemList.get(position).split(":")[2]);
        //notifyItemInserted(itemList.size() - 1);
    }

    @Override
    public int getItemCount() {
        Log.i("MyCheck", "getItemCount 호출됨: " + itemList.size());
        return itemList.size();
    }
    public void setItemList(String item) {
        itemList.add(item);
        notifyItemInserted(itemList.size() - 1);
        Log.i("MyCheck", "setItemList 호출됨: " + item );
    }

    // inner class : RecyclerView 내부에 하나의 항목을 나타내는 클래스 구조
    public class MyViewHolder extends RecyclerView.ViewHolder {

        private TextView tvNo;
        private TextView tvName;
        private TextView tvEmail;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            this.tvNo = (TextView) itemView.findViewById(R.id.tvNo);
            this.tvName = (TextView) itemView.findViewById(R.id.tvName);
            this.tvEmail = (TextView) itemView.findViewById(R.id.tvEmail);
        }
    }


}
