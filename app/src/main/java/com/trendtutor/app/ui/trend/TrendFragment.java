package com.trendtutor.app.ui.trend;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.trendtutor.app.R;
import com.trendtutor.app.viewmodel.TrendViewModel;

/**
 * 트렌드 사전 탭 화면.
 * 검색창 + 카테고리 칩 필터 + 트렌드 목록 + 꿀팁 BottomSheet.
 */
public class TrendFragment extends Fragment {

    private TrendViewModel viewModel;
    private TrendAdapter adapter;
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_trend, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvEmpty = view.findViewById(R.id.tv_empty);

        setupRecyclerView(view);
        setupSearch(view);
        setupCategoryChips(view);
        observeViewModel();
    }

    /** RecyclerView와 어댑터를 초기화한다. */
    private void setupRecyclerView(View view) {
        adapter = new TrendAdapter();
        adapter.setOnTrendClickListener(trend ->
                TrendTipBottomSheet.newInstance(trend)
                        .show(getChildFragmentManager(), "tip_sheet")
        );

        RecyclerView rv = view.findViewById(R.id.rv_trends);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        rv.setAdapter(adapter);
    }

    /** 검색창 텍스트 변경을 ViewModel에 전달한다. */
    private void setupSearch(View view) {
        TextInputEditText etSearch = view.findViewById(R.id.et_search);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s.toString());
            }
        });
    }

    /** 카테고리 칩 선택을 ViewModel에 전달한다. */
    private void setupCategoryChips(View view) {
        ChipGroup chipGroup = view.findViewById(R.id.chip_group_category);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;

            int id = checkedIds.get(0);
            String category;
            if      (id == R.id.chip_word) category = "신조어";
            else if (id == R.id.chip_food) category = "음식";
            else if (id == R.id.chip_meme) category = "밈";
            else                           category = "전체";

            viewModel.setCategory(category);
        });
    }

    /** ViewModel의 filteredTrends를 구독해 목록을 업데이트한다. */
    private void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(TrendViewModel.class);
        viewModel.getFilteredTrends().observe(getViewLifecycleOwner(), trends -> {
            adapter.setTrends(trends);

            // 검색 결과가 없으면 안내 메시지 표시
            boolean isEmpty = trends == null || trends.isEmpty();
            tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        });
    }
}
