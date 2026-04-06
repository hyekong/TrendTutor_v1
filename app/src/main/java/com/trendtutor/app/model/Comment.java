package com.trendtutor.app.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * 댓글 Entity.
 * postId는 posts 테이블, userId는 users 테이블의 외래키이다.
 */
@Entity(
    tableName = "comments",
    foreignKeys = {
        @ForeignKey(
            entity = Post.class,
            parentColumns = "postId",
            childColumns = "postId",
            onDelete = ForeignKey.CASCADE   // 게시물 삭제 → 댓글 자동 삭제
        ),
        @ForeignKey(
            entity = User.class,
            parentColumns = "userId",
            childColumns = "userId",
            onDelete = ForeignKey.CASCADE   // 사용자 삭제 → 댓글 자동 삭제
        )
    },
    indices = {
        @Index("postId"),
        @Index("userId")
    }
)
public class Comment {

    /** 자동 증가 기본키 */
    @PrimaryKey(autoGenerate = true)
    public int commentId;

    /** 댓글이 달린 게시물 (posts.postId 참조) */
    public int postId;

    /** 댓글 작성자 (users.userId 참조) */
    public int userId;

    /** 댓글 본문 */
    public String text;

    /** 댓글 작성 시각 (System.currentTimeMillis()) */
    public long createdAt;

    /**
     * 댓글 작성자 닉네임 (비정규화 캐싱).
     * CommentAdapter에서 users 테이블 JOIN 없이 표시하기 위해 저장한다.
     */
    public String nickname;
}
