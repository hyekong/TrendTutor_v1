package com.trendtutor.app.ui.community;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.textfield.TextInputEditText;
import com.trendtutor.app.R;
import com.trendtutor.app.viewmodel.PostViewModel;

/**
 * 댓글 BottomSheet.
 * 특정 게시물의 댓글 목록을 표시하고, 하단 입력창으로 댓글을 추가할 수 있다.
 * PostViewModel은 부모 Fragment(CommunityFragment) 스코프를 공유한다.
 */
public class CommentBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_POST_ID = "post_id";

    /**
     * 게시물 ID를 Bundle로 전달해 인스턴스를 생성한다.
     * @param postId 댓글을 표시할 게시물 ID
     */
    public static CommentBottomSheet newInstance(int postId) {
        CommentBottomSheet sheet = new CommentBottomSheet();
        Bundle args = new Bundle();
        args.putInt(ARG_POST_ID, postId);
        sheet.setArguments(args);
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_comment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int postId = getArguments() != null ? getArguments().getInt(ARG_POST_ID, -1) : -1;
        if (postId == -1) { dismiss(); return; }

        // 부모 Fragment의 ViewModel 공유
        PostViewModel viewModel =
                new ViewModelProvider(requireParentFragment()).get(PostViewModel.class);

        // 댓글 어댑터 + RecyclerView 초기화
        CommentAdapter adapter = new CommentAdapter();
        RecyclerView rv = view.findViewById(R.id.rv_comments);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        rv.setAdapter(adapter);

        View tvNoComments = view.findViewById(R.id.tv_no_comments);

        // 댓글 목록 구독
        viewModel.getCommentsForPost(postId).observe(getViewLifecycleOwner(), comments -> {
            adapter.setComments(comments);
            boolean empty = comments == null || comments.isEmpty();
            tvNoComments.setVisibility(empty ? View.VISIBLE : View.GONE);
            rv.setVisibility(empty ? View.GONE : View.VISIBLE);
            // 새 댓글 추가 시 가장 아래로 스크롤
            if (!empty) rv.scrollToPosition(comments.size() - 1);
        });

        // 전송 버튼
        TextInputEditText etComment = view.findViewById(R.id.et_comment);
        view.findViewById(R.id.btn_send_comment).setOnClickListener(v -> {
            String text = etComment.getText() != null
                    ? etComment.getText().toString().trim() : "";
            if (text.isEmpty()) {
                Toast.makeText(getContext(), "댓글을 입력해주세요", Toast.LENGTH_SHORT).show();
                return;
            }
            viewModel.addComment(postId, text);
            etComment.setText("");
        });
    }
}
