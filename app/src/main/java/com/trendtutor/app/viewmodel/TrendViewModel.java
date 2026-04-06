package com.trendtutor.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trendtutor.app.model.Trend;
import com.trendtutor.app.repository.TrendRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * 트렌드 데이터 ViewModel.
 * 카테고리 필터 + 검색어를 조합해 filteredTrends를 업데이트한다.
 */
public class TrendViewModel extends AndroidViewModel {

    private final TrendRepository repository;

    /** HOT 트렌드 목록 (홈 화면 가로 스크롤용) */
    private final MutableLiveData<List<Trend>> hotTrends = new MutableLiveData<>();

    /** 카테고리 + 검색어가 적용된 트렌드 목록 (트렌드 사전 탭용) */
    private final MutableLiveData<List<Trend>> filteredTrends = new MutableLiveData<>();

    // 현재 필터 상태 — setCategory / setSearchQuery 호출 시 applyFilter()로 재계산
    private String currentCategory = "전체";
    private String currentQuery = "";

    public TrendViewModel(@NonNull Application application) {
        super(application);
        repository = new TrendRepository(application);
        hotTrends.setValue(repository.getHotTrends());
        filteredTrends.setValue(repository.getAllTrends());
    }

    public LiveData<List<Trend>> getHotTrends() {
        return hotTrends;
    }

    public LiveData<List<Trend>> getFilteredTrends() {
        return filteredTrends;
    }

    /**
     * 카테고리 필터를 변경하고 목록을 갱신한다.
     * @param category "전체" | "신조어" | "음식" | "밈"
     */
    public void setCategory(String category) {
        currentCategory = category;
        applyFilter();
    }

    /**
     * 검색어를 변경하고 목록을 갱신한다.
     * 이름 또는 설명에 검색어가 포함된 트렌드만 남긴다.
     */
    public void setSearchQuery(String query) {
        currentQuery = query != null ? query.trim() : "";
        applyFilter();
    }

    /** currentCategory + currentQuery를 조합해 filteredTrends를 업데이트한다. */
    private void applyFilter() {
        List<Trend> byCategory = repository.getTrendsByCategory(currentCategory);

        if (currentQuery.isEmpty()) {
            filteredTrends.setValue(byCategory);
            return;
        }

        String lower = currentQuery.toLowerCase();
        List<Trend> result = new ArrayList<>();
        for (Trend t : byCategory) {
            if (t.name.toLowerCase().contains(lower)
                    || t.desc.toLowerCase().contains(lower)) {
                result.add(t);
            }
        }
        filteredTrends.setValue(result);
    }
}
