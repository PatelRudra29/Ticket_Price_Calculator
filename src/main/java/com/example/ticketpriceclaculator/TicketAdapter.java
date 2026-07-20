package com.example.ticketpriceclaculator;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TicketAdapter extends RecyclerView.Adapter<TicketAdapter.TicketViewHolder> {
    private List<TicketRecord> records = new ArrayList<>();

    @NonNull
    @Override
    public TicketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ticket_record, parent, false);
        return new TicketViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TicketViewHolder holder, int position) {
        TicketRecord record = records.get(position);
        holder.tvName.setText(record.getPassengerName());
        holder.tvPrice.setText(String.format(Locale.getDefault(), "₹%.2f", record.getPrice()));
        holder.tvRoute.setText(String.format("%s -> %s", record.getFromDest(), record.getToDest()));
        holder.tvDetails.setText(String.format(Locale.getDefault(), "%s | %s | Age: %d", 
                record.getTransportMode(), record.getTicketType(), record.getAge()));
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    public void setRecords(List<TicketRecord> records) {
        this.records = records;
        notifyDataSetChanged();
    }

    static class TicketViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvRoute, tvDetails;

        public TicketViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvPrice = itemView.findViewById(R.id.tvItemPrice);
            tvRoute = itemView.findViewById(R.id.tvItemRoute);
            tvDetails = itemView.findViewById(R.id.tvItemDetails);
        }
    }
}
