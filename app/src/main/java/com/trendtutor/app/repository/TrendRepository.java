package com.trendtutor.app.repository;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.trendtutor.app.model.Trend;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 트렌드 데이터 Repository.
 * assets/trends.json을 읽어 Trend 목록을 제공한다.
 * DB가 아닌 로컬 JSON 파일을 사용하므로 비동기 처리 불필요.
 */
public class TrendRepository {

    private final Context context;

    public TrendRepository(Context context) {
        // Application Context를 사용해 메모리 누수 방지
        this.context = context.getApplicationContext();
    }

    /**
     * assets/trends.json 전체 트렌드 목록을 반환한다.
     * 파일 읽기 실패 시 빈 리스트를 반환한다.
     */
    public List<Trend> getAllTrends() {
        try {
            InputStream is = context.getAssets().open("trends.json");
            byte[] buffer = new byte[is.available()];
            is.read(buffer);
            is.close();

            String json = new String(buffer, StandardCharsets.UTF_8);
            Type listType = new TypeToken<List<Trend>>() {}.getType();
            return new Gson().fromJson(json, listType);

        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    /**
     * hot == true인 트렌드를 score 내림차순으로 반환한다.
     * 홈 화면 가로 스크롤 카드에 사용된다.
     */
    public List<Trend> getHotTrends() {
        List<Trend> all = getAllTrends();
        List<Trend> hot = new ArrayList<>();

        for (Trend t : all) {
            if (t.hot) hot.add(t);
        }

        // score 높은 순 정렬
        hot.sort((a, b) -> b.score - a.score);
        return hot;
    }

    /**
     * 특정 카테고리의 트렌드를 반환한다.
     * TrendFragment 카테고리 탭 필터링에 사용된다.
     *
     * @param category "신조어" | "음식" | "밈" | "전체"
     */
    public List<Trend> getTrendsByCategory(String category) {
        if ("전체".equals(category)) return getAllTrends();

        List<Trend> result = new ArrayList<>();
        for (Trend t : getAllTrends()) {
            if (category.equals(t.category)) result.add(t);
        }
        return result;
    }
}
