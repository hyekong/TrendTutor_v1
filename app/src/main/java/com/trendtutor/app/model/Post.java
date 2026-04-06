package com.trendtutor.app.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * 커뮤니티 게시물 Entity.
 * userId는 users 테이블의 외래키이며, 사용자 삭제 시 해당 게시물도 함께 삭제된다.
 */
@Entity(
    tableName = "posts",
    foreignKeys = @ForeignKey(
        entity = User.class,
        parentColumns = "userId",
        childColumns = "userId",
        onDelete = ForeignKey.CASCADE   // 사용자 삭제 → 게시물 자동 삭제
    ),
    indices = @Index("userId")          // FK 컬럼에 인덱스 추가 (조회 성능 향상)
)
public class Post {

    /** 자동 증가 기본키 */
    @PrimaryKey(autoGenerate = true)
    public int postId;

    /** 게시물 작성자 (users.userId 참조) */
    public int userId;

    /** 게시물 본문 내용 */
    public String body;

    /**
     * 트렌드 태그. 예: "신조어", "음식", "밈"
     * TrendFragment 카테고리와 연동된다.
     */
    public String tag;

    /** 게시물 대표 이모지. 예: "🍜" */
    public String emoji;

    /** 좋아요 수 (likes 테이블 집계값을 캐싱) */
    public int likeCount;

    /** 게시물 작성 시각 (System.currentTimeMillis()) */
    public long createdAt;

    /**
     * 게시물 작성자 닉네임 (비정규화 캐싱).
     * users 테이블 JOIN 없이 목록 표시를 위해 작성 시 복사해 저장한다.
     */
    public String nickname;

    /**
     * 작성자의 자녀 나이 표시 문자열. 예: "자녀 13살"
     * null 또는 빈 문자열이면 UI에서 표시하지 않는다.
     */
    public String childAges;
}
