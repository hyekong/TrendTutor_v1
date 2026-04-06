package com.trendtutor.app.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.trendtutor.app.R;
import com.trendtutor.app.model.Trend;

import java.util.ArrayList;
import java.util.List;

/**
 * 홈 화면 가로 스크롤 트렌드 카드 어댑터.
 * item_trend_card.xml 레이아웃을 사용한다.
 */
public class TrendCardAdapter extends RecyclerView.Adapter<TrendCardAdapter.ViewHolder> {

    private List<Trend> trends = new ArrayList<>();

    /** 클릭 리스너 인터페이스 — TrendFragment의 꿀팁 BottomSheet와 연동 */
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
                .inflate(R.layout.item_trend_card, parent, false);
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
        holder.tvScore.setText("🔥 " + trend.score);

        // 카드 클릭 시 꿀팁 BottomSheet 열기
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onTrendClick(trend);
        });
    }

    @Override
    public int getItemCount() {
        return trends.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView  tvName;
        TextView  tvCategory;
        TextView  tvScore;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage    = itemView.findViewById(R.id.iv_trend_image);
            tvName     = itemView.findViewById(R.id.tv_trend_name);
            tvCategory = itemView.findViewById(R.id.tv_trend_category);
            tvScore    = itemView.findViewById(R.id.tv_trend_score);
        }
    }
}
