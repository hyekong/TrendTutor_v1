package com.trendtutor.app.ui.community;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.trendtutor.app.R;
import com.trendtutor.app.model.Post;

import java.util.ArrayList;
import java.util.List;

/**
 * 커뮤니티 게시물 목록 RecyclerView 어댑터.
 * item_post.xml을 사용해 카드 형태로 게시물을 표시한다.
 *
 * 좋아요/댓글/공유 클릭 이벤트는 OnPostActionListener를 통해 Fragment로 위임한다.
 */
public class PostAdapter extends RecyclerView.Adapter<PostAdapter.ViewHolder> {

    private List<Post> posts = new ArrayList<>();

    /**
     * 게시물 액션 클릭 리스너.
     * 실제 처리 로직은 CommunityFragment에서 담당한다.
     */
    public interface OnPostActionListener {
        void onLikeClick(Post post);
        void onCommentClick(Post post);
        void onShareClick(Post post);
        /** 해당 게시물이 현재 사용자에게 좋아요 상태인지 반환 */
        boolean isLiked(int postId);
    }

    private OnPostActionListener actionListener;

    public void setOnPostActionListener(OnPostActionListener listener) {
        this.actionListener = listener;
    }

    /** 게시물 목록을 교체하고 UI를 갱신한다. */
    public void setPosts(List<Post> newPosts) {
        this.posts = newPosts != null ? newPosts : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_post, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Post post = posts.get(position);

        // 이모지 썸네일
        holder.tvEmoji.setText(post.emoji != null ? post.emoji : "💬");

        // 아바타 이니셜
        String initial = (post.nickname != null && !post.nickname.isEmpty())
                ? String.valueOf(post.nickname.charAt(0))
                : "익";
        holder.tvAvatar.setText(initial);

        // 닉네임
        holder.tvNickname.setText(post.nickname != null ? post.nickname : "익명");

        // 자녀나이 — null/빈값이면 숨김
        if (post.childAges != null && !post.childAges.isEmpty()) {
            holder.tvChildAges.setVisibility(View.VISIBLE);
            holder.tvChildAges.setText(post.childAges);
        } else {
            holder.tvChildAges.setVisibility(View.GONE);
        }

        // 태그 뱃지
        holder.tvTag.setText(post.tag != null ? post.tag : "");

        // 작성 시각
        holder.tvTime.setText(formatTime(post.createdAt));

        // 본문
        holder.tvBody.setText(post.body);

        // 좋아요 수 + 하트 아이콘 상태
        holder.tvLikeCount.setText(String.valueOf(post.likeCount));
        boolean liked = actionListener != null && actionListener.isLiked(post.postId);
        holder.ivLike.setImageResource(liked ? R.drawable.ic_heart_filled : R.drawable.ic_heart);

        // 클릭 이벤트
        holder.btnLike.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onLikeClick(post);
        });
        holder.btnComment.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onCommentClick(post);
        });
        holder.btnShare.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onShareClick(post);
        });
    }

    @Override
    public int getItemCount() {
        return posts.size();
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
        TextView  tvEmoji, tvAvatar, tvNickname, tvChildAges, tvTag, tvTime, tvBody, tvLikeCount;
        ImageView ivLike;
        View      btnLike, btnComment;
        ImageView btnShare;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji      = itemView.findViewById(R.id.tv_post_emoji);
            tvAvatar     = itemView.findViewById(R.id.tv_post_avatar);
            tvNickname   = itemView.findViewById(R.id.tv_post_nickname);
            tvChildAges  = itemView.findViewById(R.id.tv_post_child_ages);
            tvTag        = itemView.findViewById(R.id.tv_post_tag);
            tvTime       = itemView.findViewById(R.id.tv_post_time);
            tvBody       = itemView.findViewById(R.id.tv_post_body);
            tvLikeCount  = itemView.findViewById(R.id.tv_like_count);
            ivLike       = itemView.findViewById(R.id.iv_like);
            btnLike      = itemView.findViewById(R.id.btn_like);
            btnComment   = itemView.findViewById(R.id.btn_comment);
            btnShare     = itemView.findViewById(R.id.btn_share);
        }
    }
}
