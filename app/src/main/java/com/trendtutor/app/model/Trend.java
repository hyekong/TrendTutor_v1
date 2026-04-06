package com.trendtutor.app.model;

/**
 * 트렌드 데이터 POJO.
 * DB에 저장하지 않고 assets/trends.json에서 Gson으로 읽어 사용한다.
 *
 * trends.json 예시:
 * {
 *   "id": "trend_001",
 *   "category": "신조어",
 *   "emoji": "💬",
 *   "name": "갓생",
 *   "score": 98,
 *   "hot": true,
 *   "desc": "하루를 알차게 살아가는 삶을 뜻하는 신조어",
 *   "tip": "자녀에게 '오늘 갓생 살았어?'라고 물어보세요!"
 * }
 */
public class Trend {

    /** 고유 식별자. 예: "trend_001" */
    public String id;

    /** 카테고리. "신조어" | "음식" | "밈" */
    public String category;

    /** 대표 이모지 (레거시 — 현재는 imageRes로 대체) */
    public String emoji;

    /**
     * res/drawable 이미지 파일명 (확장자 제외).
     * 예: "trend_001" → res/drawable/trend_001.png
     * 파일이 없으면 img_trend_placeholder가 표시된다.
     */
    public String imageRes;

    /** 트렌드 이름 */
    public String name;

    /** 인기 점수 (0~100) */
    public int score;

    /** 지금 핫한 트렌드 여부 (홈 가로 스크롤에 표시) */
    public boolean hot;

    /** 트렌드 설명 */
    public String desc;

    /** 부모님을 위한 활용 꿀팁 (BottomSheet에 표시) */
    public String tip;
}
