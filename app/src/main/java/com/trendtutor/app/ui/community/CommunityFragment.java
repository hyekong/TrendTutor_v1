package com.trendtutor.app.ui.community;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.trendtutor.app.R;
import com.trendtutor.app.model.Post;
import com.trendtutor.app.viewmodel.PostViewModel;

/**
 * 커뮤니티 탭 화면.
 *
 * 게시물 피드(RecyclerView) + 상단 글쓰기 버튼(composer) + FAB → 글쓰기 BottomSheet.
 * 비로그인 상태에서 글쓰기·좋아요·댓글 시도 시 Toast 안내를 표시한다.
 *
 * 규칙:
 *   - ViewModel 구독은 observe()로만
 *   - DB 접근은 ViewModel → Repository 경로로만
 */
public class CommunityFragment extends Fragment {

    private PostViewModel viewModel;
    private PostAdapter   adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_community, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(PostViewModel.class);

        setupRecyclerView(view);
        setupWriteButtons(view);
        observeViewModel(view);
    }

    /** RecyclerView와 PostAdapter를 초기화하고 액션 리스너를 등록한다. */
    private void setupRecyclerView(View view) {
        adapter = new PostAdapter();
        adapter.setOnPostActionListener(new PostAdapter.OnPostActionListener() {
            @Override
            public void onLikeClick(Post post) {
                if (!viewModel.isLoggedIn()) {
                    showLoginToast(); return;
                }
                viewModel.toggleLike(post.postId);
                // LiveData 갱신으로 UI 자동 업데이트
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCommentClick(Post post) {
                if (!viewModel.isLoggedIn()) {
                    showLoginToast(); return;
                }
                CommentBottomSheet.newInstance(post.postId)
                        .show(getChildFragmentManager(), "comment_sheet");
            }

            @Override
            public void onShareClick(Post post) {
                Toast.makeText(getContext(), "링크가 복사됐어요! 🔗", Toast.LENGTH_SHORT).show();
            }

            @Override
            public boolean isLiked(int postId) {
                return viewModel.isLiked(postId);
            }
        });

        RecyclerView rv = view.findViewById(R.id.rv_posts);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        rv.setAdapter(adapter);
    }

    /** 상단 컴포저 버튼과 FAB 클릭을 처리한다. */
    private void setupWriteButtons(View view) {
        view.findViewById(R.id.btn_composer).setOnClickListener(v -> openWriteSheet());
        view.findViewById(R.id.fab_write).setOnClickListener(v -> openWriteSheet());
    }

    /** PostViewModel의 allPosts를 구독해 게시물 목록을 갱신한다. */
    private void observeViewModel(View view) {
        View tvEmpty = view.findViewById(R.id.tv_empty);
        RecyclerView rv = view.findViewById(R.id.rv_posts);

        viewModel.getAllPosts().observe(getViewLifecycleOwner(), posts -> {
            adapter.setPosts(posts);
            boolean empty = posts == null || posts.isEmpty();
            tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            rv.setVisibility(empty ? View.GONE : View.VISIBLE);
        });
    }

    /** 글쓰기 BottomSheet를 열거나 비로그인 안내를 표시한다. */
    private void openWriteSheet() {
        if (!viewModel.isLoggedIn()) {
            Toast.makeText(getContext(), "로그인이 필요해요", Toast.LENGTH_SHORT).show();
            return;
        }
        PostWriteBottomSheet.newInstance()
                .show(getChildFragmentManager(), "write_sheet");
    }

    private void showLoginToast() {
        Toast.makeText(getContext(), "로그인 후 이용해주세요", Toast.LENGTH_SHORT).show();
    }
}
