package com.campus.defissportifs.ui.adapter;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.campus.defissportifs.databinding.ItemResultSubmissionBinding;
import com.campus.defissportifs.model.ResultSubmission;
import com.campus.defissportifs.util.DateUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;


public class ResultSubmissionAdapter extends RecyclerView.Adapter<ResultSubmissionAdapter.ViewHolder> {

    public interface OnReviewActionListener {
        void onAccept(ResultSubmission submission);
        void onReject(ResultSubmission submission);
    }

    private final List<ResultSubmission> items = new ArrayList<>();
    private final OnReviewActionListener listener;

    public ResultSubmissionAdapter(OnReviewActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<ResultSubmission> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemResultSubmissionBinding binding = ItemResultSubmissionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemResultSubmissionBinding binding;

        ViewHolder(ItemResultSubmissionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(ResultSubmission sub) {
            binding.tvChallengeTitle.setText(sub.getChallengeTitle());
            binding.tvStudentName.setText(sub.getStudentName() + " (" + sub.getStudentInstitution() + ")");
            binding.tvSubmittedScore.setText("Score soumis : "
                    + DateUtils.formatScore(sub.getSubmittedScore(), sub.getChallengeUnit()));
            binding.tvSubmittedDate.setText("Soumis le " + DateUtils.formatDateTime(sub.getSubmittedAt()));

            if (sub.getComment() != null && !sub.getComment().isEmpty()) {
                binding.tvComment.setVisibility(View.VISIBLE);
                binding.tvComment.setText("Note : " + sub.getComment());
            } else {
                binding.tvComment.setVisibility(View.GONE);
            }

            if (sub.getProofLink() != null && !sub.getProofLink().isEmpty()) {
                binding.tvProofLink.setVisibility(View.VISIBLE);
                binding.tvProofLink.setText("Preuve lien : " + sub.getProofLink());
                binding.tvProofLink.setOnClickListener(v -> {
                    Intent viewIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(sub.getProofLink()));
                    v.getContext().startActivity(viewIntent);
                });
            } else {
                binding.tvProofLink.setVisibility(View.GONE);
            }

            if (sub.getProofImageUri() != null && !sub.getProofImageUri().isEmpty()) {
                File imgFile = new File(sub.getProofImageUri());
                if (imgFile.exists()) {
                    binding.ivProofImage.setVisibility(View.VISIBLE);
                    binding.ivProofImage.setImageURI(Uri.fromFile(imgFile));
                } else {
                    binding.ivProofImage.setVisibility(View.GONE);
                }
            } else {
                binding.ivProofImage.setVisibility(View.GONE);
            }

            binding.btnAccept.setOnClickListener(v -> {
                if (listener != null) listener.onAccept(sub);
            });
            binding.btnReject.setOnClickListener(v -> {
                if (listener != null) listener.onReject(sub);
            });
        }
    }
}
