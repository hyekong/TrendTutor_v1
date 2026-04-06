package com.trendtutor.app.ui.community;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.trendtutor.app.R;
import com.trendtutor.app.model.Comment;

import java.util.ArrayList;
import java.util.List;

/**
 * 댓글 목록 RecyclerView 어댑터.
 * 아바타(이니셜) + 닉네임 + 말풍선 형태로 댓글을 표시한다.
 */
public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.ViewHolder> {

    private List<Comment> comments = new ArrayList<>();

    /** 댓글 목록을 교체하고 UI를 갱신한다. */
    public void setComments(List<Comment> newComments) {
        this.comments = newComments != null ? newComments : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_comment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Comment comment = comments.get(position);

        // 아바타 이니셜 — nickname이 null/빈값이면 '익' 표시
        String initial = (comment.nickname != null && !comment.nickname.isEmpty())
                ? String.valueOf(comment.nickname.charAt(0))
                : "익";
        holder.tvAvatar.setText(initial);

        holder.tvNickname.setText(comment.nickname != null ? comment.nickname : "익명");
        holder.tvText.setText(comment.text);
        holder.tvTime.setText(formatTime(comment.createdAt));
    }

    @Override
    public int getItemCount() {
        return comments.size();
    }

    /** 경과 시간을 "n분 전" 형식으로 포맷한다. */
    private String formatTime(long createdAt) {
        long diff = System.currentTimeMillis() - createdAt;
        if (diff < 60_000)       return "방금 전";
        if (diff < 3_600_000)    return (diff / 60_000)    + "분 전";
        if (diff < 86_400_000)   return (diff / 3_600_000) + "시간 전";
        return (diff / 86_400_000) + "일 전";
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAvatar, tvNickname, tvText, tvTime;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatar   = itemView.findViewById(R.id.tv_comment_avatar);
            tvNickname = itemView.findViewById(R.id.tv_comment_nickname);
            tvText     = itemView.findViewById(R.id.tv_comment_text);
            tvTime     = itemView.findViewById(R.id.tv_comment_time);
        }
    }
}
