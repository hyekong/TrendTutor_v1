package com.trendtutor.app.ui.trend;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.trendtutor.app.R;
import com.trendtutor.app.model.Trend;

import java.util.ArrayList;
import java.util.List;

/**
 * 트렌드 사전 목록 RecyclerView 어댑터.
 * item_trend_list.xml을 사용해 세로 목록을 표시한다.
 *
 * 카테고리에 따라 뱃지 배경색·텍스트 색상이 달라진다.
 *   음식   → 연노랑 배경 / 갈색 텍스트
 *   신조어  → 연초록 배경 / 진초록 텍스트
 *   밈     → 연보라 배경 / 보라 텍스트
 */
public class TrendAdapter extends RecyclerView.Adapter<TrendAdapter.ViewHolder> {

    private List<Trend> trends = new ArrayList<>();

    /** 항목 클릭 시 꿀팁 BottomSheet를 열기 위한 리스너 */
    public interface OnTrendClickListener {
        void onTrendClick(Trend trend);
    }

    private OnTrendClickListener clickListener;

    public void setOnTrendClickListener(OnTrendClickListener listener) {
        this.clickListener = listener;
    }

    /** 데이터를 교체하고 UI를 갱신한다. */
    public void setTrends(List<Trend> newTrends) {
        this.trends = newTrends != null ? newTrends : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trend_list, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Trend trend = trends.get(position);

        // imageRes 이름으로 drawable 조회 → 없으면 플레이스홀더
        int resId = holder.ivImage.getContext().getResources().getIdentifier(
                trend.imageRes, "drawable",
                holder.ivImage.getContext().getPackageName());
        holder.ivImage.setImageResource(resId != 0 ? resId : R.drawable.img_trend_placeholder);

        holder.tvName.setText(trend.name);
        holder.tvCategory.setText(trend.category);
        holder.tvDesc.setText(trend.desc);
        holder.tvScore.setText("🔥 " + trend.score);

        // 카테고리별 뱃지 배경·텍스트 색상 분기
        applyBadgeStyle(holder.tvCategory, trend.category);

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onTrendClick(trend);
        });
    }

    /**
     * 카테고리 문자열에 따라 뱃지 drawable과 텍스트 색상을 적용한다.
     * colors.xml에 정의된 색상 변수만 사용한다.
     */
    private void applyBadgeStyle(TextView badge, String category) {
        int bgRes;
        int textColorRes;

        switch (category) {
            case "음식":
                bgRes       = R.drawable.bg_badge_food;
                textColorRes = R.color.badge_food_text;
                break;
            case "밈":
                bgRes       = R.drawable.bg_badge_meme;
                textColorRes = R.color.badge_meme_text;
                break;
            case "신조어":
            default:
                bgRes       = R.drawable.bg_badge_word;
                textColorRes = R.color.badge_word_text;
                break;
        }

        badge.setBackgroundResource(bgRes);
        badge.setTextColor(ContextCompat.getColor(badge.getContext(), textColorRes));
    }

    @Override
    public int getItemCount() {
        return trends.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView  tvName, tvCategory, tvDesc, tvScore;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage    = itemView.findViewById(R.id.iv_trend_image);
            tvName     = itemView.findViewById(R.id.tv_name);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvDesc     = itemView.findViewById(R.id.tv_desc);
            tvScore    = itemView.findViewById(R.id.tv_score);
        }
    }
}
