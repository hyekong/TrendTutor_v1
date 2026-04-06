package com.trendtutor.app.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.trendtutor.app.R;
import com.trendtutor.app.model.Post;
import com.trendtutor.app.ui.trend.TrendTipBottomSheet;
import com.trendtutor.app.viewmodel.PostViewModel;
import com.trendtutor.app.viewmodel.TrendViewModel;

import java.util.List;

/**
 * 홈 탭 화면.
 * - 상단: HOT 트렌드 가로 스크롤 카드
 * - 하단: 최신 커뮤니티 후기 2개 미리보기
 */
public class HomeFragment extends Fragment {

    private TrendViewModel trendViewModel;
    private PostViewModel postViewModel;
    private TrendCardAdapter trendCardAdapter;

    // 후기 미리보기 카드 2개 (include 레이아웃)
    private View postPreview1;
    private View postPreview2;
    private TextView tvEmptyPosts;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        postPreview1 = view.findViewById(R.id.post_preview_1);
        postPreview2 = view.findViewById(R.id.post_preview_2);
        tvEmptyPosts = view.findViewById(R.id.tv_empty_posts);

        setupTrendRecycler(view);
        observeViewModels();
    }

    /** 가로 스크롤 트렌드 RecyclerView를 초기화한다. */
    private void setupTrendRecycler(View view) {
        trendCardAdapter = new TrendCardAdapter();

        RecyclerView rvTrends = view.findViewById(R.id.rv_hot_trends);
        rvTrends.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvTrends.setAdapter(trendCardAdapter);

        // 카드 클릭 → TrendTipBottomSheet를 띄워 트렌드 설명과 꿀팁을 보여준다
        trendCardAdapter.setOnTrendClickListener(trend ->
                TrendTipBottomSheet.newInstance(trend)
                        .show(getChildFragmentManager(), "trend_tip")
        );
    }

    /** ViewModel을 구독해 데이터를 UI에 반영한다. */
    private void observeViewModels() {
        trendViewModel = new ViewModelProvider(this).get(TrendViewModel.class);
        trendViewModel.getHotTrends().observe(getViewLifecycleOwner(), trends -> {
            trendCardAdapter.setTrends(trends);
        });

        postViewModel = new ViewModelProvider(this).get(PostViewModel.class);
        postViewModel.getRecentPosts().observe(getViewLifecycleOwner(), this::bindRecentPosts);
    }

    /**
     * 최신 후기 2개를 카드에 바인딩한다.
     * 게시물이 없으면 빈 상태 메시지를 표시한다.
     */
    private void bindRecentPosts(List<Post> posts) {
        if (posts == null || posts.isEmpty()) {
            postPreview1.setVisibility(View.GONE);
            postPreview2.setVisibility(View.GONE);
            tvEmptyPosts.setVisibility(View.VISIBLE);
            return;
        }

        tvEmptyPosts.setVisibility(View.GONE);

        // 첫 번째 카드
        bindPostCard(postPreview1, posts.get(0));
        postPreview1.setVisibility(View.VISIBLE);

        // 두 번째 카드 (게시물이 2개 이상일 때만)
        if (posts.size() >= 2) {
            bindPostCard(postPreview2, posts.get(1));
            postPreview2.setVisibility(View.VISIBLE);
        } else {
            postPreview2.setVisibility(View.GONE);
        }
    }

    /** 게시물 데이터를 미리보기 카드 View에 바인딩한다. */
    private void bindPostCard(View cardView, Post post) {
        TextView tvEmoji = cardView.findViewById(R.id.tv_post_emoji);
        TextView tvBody = cardView.findViewById(R.id.tv_post_body);
        TextView tvTag = cardView.findViewById(R.id.tv_post_tag);
        TextView tvLikes = cardView.findViewById(R.id.tv_post_likes);

        tvEmoji.setText(post.emoji != null ? post.emoji : "💬");
        tvBody.setText(post.body);
        tvTag.setText(post.tag != null ? post.tag : "");
        tvLikes.setText("❤️ " + post.likeCount);
    }
}
