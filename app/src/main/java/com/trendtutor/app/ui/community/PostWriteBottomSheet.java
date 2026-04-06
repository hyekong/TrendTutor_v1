package com.trendtutor.app.ui.community;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.trendtutor.app.R;
import com.trendtutor.app.viewmodel.PostViewModel;

/**
 * 글쓰기 BottomSheet.
 * 태그 선택 → 분위기 Spinner → 본문 입력 → 공유하기 버튼으로 게시물을 작성한다.
 * PostViewModel은 부모 Fragment(CommunityFragment) 스코프를 공유한다.
 */
public class PostWriteBottomSheet extends BottomSheetDialogFragment {

    /** 분위기 항목: Spinner에 표시할 텍스트 */
    private static final String[] MOOD_LABELS =
            {"😊 따뜻해요", "🎉 성공했어요", "😅 어려웠어요", "❓ 이게뭐죠?"};

    /** 분위기별 게시물 대표 이모지 (Spinner 선택 순서와 1:1 대응) */
    private static final String[] MOOD_EMOJIS = {"😊", "🎉", "😅", "❓"};

    public static PostWriteBottomSheet newInstance() {
        return new PostWriteBottomSheet();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_post_write, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 부모 Fragment(CommunityFragment)의 ViewModel을 공유
        PostViewModel viewModel =
                new ViewModelProvider(requireParentFragment()).get(PostViewModel.class);

        // 분위기 Spinner 초기화
        Spinner spinnerMood = view.findViewById(R.id.spinner_mood);
        ArrayAdapter<String> moodAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                MOOD_LABELS
        );
        moodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMood.setAdapter(moodAdapter);

        // 공유하기 버튼
        view.findViewById(R.id.btn_submit_post).setOnClickListener(v ->
                submitPost(view, viewModel, spinnerMood)
        );
    }

    /** 입력값을 검증하고 PostViewModel.addPost()를 호출한다. */
    private void submitPost(View view, PostViewModel viewModel, Spinner spinnerMood) {
        // 태그 선택 확인
        ChipGroup chipGroupTag = view.findViewById(R.id.chip_group_tag);
        int checkedId = chipGroupTag.getCheckedChipId();
        if (checkedId == View.NO_ID) {
            Toast.makeText(getContext(), "태그를 선택해주세요", Toast.LENGTH_SHORT).show();
            return;
        }
        String tag = ((Chip) view.findViewById(checkedId)).getText().toString();

        // 본문 확인
        TextInputEditText etBody = view.findViewById(R.id.et_post_body);
        String body = etBody.getText() != null ? etBody.getText().toString().trim() : "";
        if (body.isEmpty()) {
            Toast.makeText(getContext(), "내용을 입력해주세요", Toast.LENGTH_SHORT).show();
            return;
        }

        // 분위기 이모지
        String emoji = MOOD_EMOJIS[spinnerMood.getSelectedItemPosition()];

        viewModel.addPost(body, tag, emoji);
        Toast.makeText(getContext(), "후기가 공유됐어요! 🥰", Toast.LENGTH_SHORT).show();
        dismiss();
    }
}
