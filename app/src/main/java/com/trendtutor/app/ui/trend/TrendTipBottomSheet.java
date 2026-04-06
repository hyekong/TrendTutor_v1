package com.trendtutor.app.ui.trend;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.trendtutor.app.R;
import com.trendtutor.app.model.Trend;

/**
 * 트렌드 꿀팁 BottomSheet.
 * 트렌드 항목 클릭 시 하단에서 올라와 설명(desc)과 꿀팁(tip)을 표시한다.
 * 카테고리별로 뱃지 색상이 달라진다.
 *
 * 사용 예:
 *   TrendTipBottomSheet.newInstance(trend)
 *       .show(getChildFragmentManager(), null);
 */
public class TrendTipBottomSheet extends BottomSheetDialogFragment {

    // Bundle key 상수
    private static final String KEY_IMAGE_RES = "imageRes"; // drawable 파일명
    private static final String KEY_NAME      = "name";
    private static final String KEY_CATEGORY  = "category";
    private static final String KEY_DESC      = "desc";
    private static final String KEY_TIP       = "tip";

    /**
     * Trend 객체를 Bundle로 변환해 BottomSheet 인스턴스를 생성한다.
     * Fragment는 직접 객체를 필드로 보유하면 안 되므로 Bundle로 전달한다.
     */
    public static TrendTipBottomSheet newInstance(Trend trend) {
        TrendTipBottomSheet sheet = new TrendTipBottomSheet();
        Bundle args = new Bundle();
        args.putString(KEY_IMAGE_RES, trend.imageRes);
        args.putString(KEY_NAME,      trend.name);
        args.putString(KEY_CATEGORY,  trend.category);
        args.putString(KEY_DESC,      trend.desc);
        args.putString(KEY_TIP,       trend.tip);
        sheet.setArguments(args);
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_trend_tip, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = getArguments();
        if (args == null) return;

        String category  = args.getString(KEY_CATEGORY,  "");
        String imageRes  = args.getString(KEY_IMAGE_RES, "");

        // imageRes 이름으로 drawable 조회 → 없으면 플레이스홀더
        ImageView ivImage = view.findViewById(R.id.iv_bs_image);
        int resId = view.getContext().getResources().getIdentifier(
                imageRes, "drawable", view.getContext().getPackageName());
        ivImage.setImageResource(resId != 0 ? resId : R.drawable.img_trend_placeholder);

        ((TextView) view.findViewById(R.id.tv_bs_name))    .setText(args.getString(KEY_NAME));
        ((TextView) view.findViewById(R.id.tv_bs_desc))    .setText(args.getString(KEY_DESC));
        ((TextView) view.findViewById(R.id.tv_bs_tip))     .setText(args.getString(KEY_TIP));

        // 카테고리 뱃지에 색상 적용
        TextView tvCategory = view.findViewById(R.id.tv_bs_category);
        tvCategory.setText(category);
        applyBadgeStyle(tvCategory, category);
    }

    /**
     * 카테고리 문자열에 따라 뱃지 drawable과 텍스트 색상을 적용한다.
     * TrendAdapter와 동일한 로직을 사용해 일관성을 유지한다.
     */
    private void applyBadgeStyle(TextView badge, String category) {
        int bgRes;
        int textColorRes;

        switch (category) {
            case "음식":
                bgRes        = R.drawable.bg_badge_food;
                textColorRes = R.color.badge_food_text;
                break;
            case "밈":
                bgRes        = R.drawable.bg_badge_meme;
                textColorRes = R.color.badge_meme_text;
                break;
            case "신조어":
            default:
                bgRes        = R.drawable.bg_badge_word;
                textColorRes = R.color.badge_word_text;
                break;
        }

        badge.setBackgroundResource(bgRes);
        badge.setTextColor(ContextCompat.getColor(badge.getContext(), textColorRes));
    }
}
