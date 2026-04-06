package com.trendtutor.app.ui.profile;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.trendtutor.app.R;
import com.trendtutor.app.ui.auth.LoginActivity;
import com.trendtutor.app.viewmodel.PostViewModel;

/**
 * 프로필 탭 화면.
 *
 * 동작 흐름:
 *   1. onViewCreated에서 SharedPreferences의 userId를 확인한다.
 *   2. 비로그인(-1): group_login_prompt를 표시하고 "로그인하기" 버튼을 연결한다.
 *   3. 로그인: group_profile_content를 표시하고 헤더·통계·설정 메뉴를 초기화한다.
 *
 * SharedPreferences 키 (LoginActivity 상수 재사용):
 *   pref_user_id   / pref_nickname / pref_initial / pref_child_ages
 */
public class ProfileFragment extends Fragment {

    private PostViewModel postViewModel;

    // ──────────────────────────────────────────
    // 생명주기
    // ──────────────────────────────────────────

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        postViewModel = new ViewModelProvider(this).get(PostViewModel.class);

        SharedPreferences prefs = requireActivity()
                .getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
        int userId = prefs.getInt(LoginActivity.KEY_USER_ID, -1);

        if (userId == -1) {
            // 비로그인 상태 → 로그인 유도 화면 표시
            showLoginPrompt(view);
        } else {
            // 로그인 상태 → 프로필 화면 표시
            String nickname  = prefs.getString(LoginActivity.KEY_NICKNAME,   "사용자");
            String initial   = prefs.getString(LoginActivity.KEY_INITIAL,    "익");
            String childAges = prefs.getString(LoginActivity.KEY_CHILD_AGES, "");
            showProfile(view, userId, nickname, initial, childAges);
        }
    }

    // ──────────────────────────────────────────
    // 비로그인 상태
    // ──────────────────────────────────────────

    /**
     * 로그인 유도 화면(group_login_prompt)을 표시하고 버튼에 LoginActivity 이동을 연결한다.
     */
    private void showLoginPrompt(View root) {
        root.findViewById(R.id.group_login_prompt).setVisibility(View.VISIBLE);
        root.findViewById(R.id.btn_go_login).setOnClickListener(v ->
                startActivity(new Intent(requireActivity(), LoginActivity.class))
        );
    }

    // ──────────────────────────────────────────
    // 로그인 상태
    // ──────────────────────────────────────────

    /** 프로필 콘텐츠(group_profile_content)를 표시하고 각 영역을 초기화한다. */
    private void showProfile(View root, int userId, String nickname, String initial, String childAges) {
        root.findViewById(R.id.group_profile_content).setVisibility(View.VISIBLE);
        bindHeader(root, nickname, initial, childAges);
        setupStats(root, userId);
        setupSettings(root);
    }

    /**
     * 헤더 영역(아바타·닉네임·자녀나이)에 SharedPreferences 데이터를 바인딩한다.
     */
    private void bindHeader(View root, String nickname, String initial, String childAges) {
        ((TextView) root.findViewById(R.id.tv_avatar_initial)).setText(initial);
        ((TextView) root.findViewById(R.id.tv_nickname)).setText(nickname);

        TextView tvChildAges = root.findViewById(R.id.tv_child_ages);
        if (childAges != null && !childAges.isEmpty()) {
            tvChildAges.setText("자녀: " + childAges);
        } else {
            // 자녀 나이 정보가 없으면 서브텍스트를 숨긴다
            tvChildAges.setVisibility(View.GONE);
        }
    }

    /**
     * 통계 카드에 PostViewModel의 LiveData를 연결한다.
     * getLikeCountByUser는 게시물이 없으면 null을 반환할 수 있으므로 null-safe 처리한다.
     */
    private void setupStats(View root, int userId) {
        TextView tvPostCount = root.findViewById(R.id.tv_stat_post_count);
        TextView tvLikeCount = root.findViewById(R.id.tv_stat_like_count);

        postViewModel.getPostCountByUser(userId).observe(getViewLifecycleOwner(), count ->
                tvPostCount.setText(count != null ? String.valueOf(count) : "0")
        );
        postViewModel.getLikeCountByUser(userId).observe(getViewLifecycleOwner(), count ->
                tvLikeCount.setText(count != null ? String.valueOf(count) : "0")
        );
    }

    /**
     * 설정 메뉴 4개에 클릭 리스너를 연결한다.
     * 알림·자녀정보·뉴스레터는 "준비 중" Toast, 로그아웃은 확인 다이얼로그를 표시한다.
     */
    private void setupSettings(View root) {
        String coming = "준비 중이에요! 🛠️";

        root.findViewById(R.id.card_notification).setOnClickListener(v ->
                Toast.makeText(requireContext(), coming, Toast.LENGTH_SHORT).show()
        );
        root.findViewById(R.id.card_child_info).setOnClickListener(v ->
                Toast.makeText(requireContext(), coming, Toast.LENGTH_SHORT).show()
        );
        root.findViewById(R.id.card_newsletter).setOnClickListener(v ->
                Toast.makeText(requireContext(), coming, Toast.LENGTH_SHORT).show()
        );
        root.findViewById(R.id.card_logout).setOnClickListener(v ->
                showLogoutDialog()
        );
    }

    /**
     * 로그아웃 확인 다이얼로그를 표시한다.
     * 확인 시: SharedPreferences 초기화 → LoginActivity 이동 (백스택 전체 클리어).
     */
    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("로그아웃")
                .setMessage("로그아웃 할까요?")
                .setPositiveButton("확인", (dialog, which) -> {
                    // SharedPreferences 전체 초기화 (userId 등 모든 로그인 정보 삭제)
                    requireActivity()
                            .getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE)
                            .edit().clear().apply();

                    // LoginActivity를 새 태스크로 시작하고 기존 백스택을 모두 제거
                    Intent intent = new Intent(requireActivity(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                })
                .setNegativeButton("취소", null)
                .show();
    }
}
