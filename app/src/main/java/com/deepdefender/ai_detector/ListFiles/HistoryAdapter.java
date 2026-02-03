package com.deepdefender.ai_detector.ListFiles;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.deepdefender.ai_detector.R;
import com.deepdefender.ai_detector.ResultDetailActivity;

import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private final List<HistoryModel> historyList;

    public HistoryAdapter(List<HistoryModel> historyList) {
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new HistoryViewHolder(
                LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.item_detection_history, parent, false)
        );
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {

        HistoryModel model = historyList.get(position);

        holder.imgThumb.setImageURI(Uri.parse(model.getImageUri()));
        holder.txtDescription.setText(model.getDescription());
        holder.txtTime.setText(model.getTime());

        float confidence =
                Math.abs(model.getAiProbability() - 0.5f) * 2f * 100f;

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ResultDetailActivity.class);
            intent.putExtra("isAI", model.isAiGenerated());
            intent.putExtra("prob", model.getAiProbability());
            intent.putExtra("desc", model.getDescription());
            intent.putExtra("time", model.getTime());
            intent.putExtra("img", model.getImageUri());
            v.getContext().startActivity(intent);
        });

        if (model.isAiGenerated()) {
            holder.txtResult.setText(
                    "AI GENERATED • " + String.format("%.1f", confidence) + "%");
            holder.imgStatus.setImageResource(R.drawable.ic_warning);
        } else {
            holder.txtResult.setText(
                    "REAL IMAGE • " + String.format("%.1f", confidence) + "%");
            holder.imgStatus.setImageResource(R.drawable.ic_check);
        }
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {

        ImageView imgThumb, imgStatus;
        TextView txtResult, txtDescription, txtTime;

        HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            imgThumb = itemView.findViewById(R.id.imgThumb);
            imgStatus = itemView.findViewById(R.id.imgStatus);
            txtResult = itemView.findViewById(R.id.txtResult);
            txtDescription = itemView.findViewById(R.id.txtDesc);
            txtTime = itemView.findViewById(R.id.txtTime);
        }
    }
}
