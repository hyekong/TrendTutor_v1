package com.trendtutor.app.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.trendtutor.app.model.Post;

import java.util.List;

/**
 * 게시물 테이블 DAO.
 * LiveData를 반환하는 메서드는 Room이 자동으로 백그라운드에서 실행하고,
 * 데이터 변경 시 Observer에게 자동 알림을 보낸다.
 */
@Dao
public interface PostDao {

    /**
     * 새 게시물을 삽입한다.
     * @return 삽입된 행의 rowId
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertPost(Post post);

    /**
     * 전체 게시물을 최신순으로 조회한다 (커뮤니티 피드).
     * LiveData로 반환되어 데이터 변경 시 UI가 자동 갱신된다.
     */
    @Query("SELECT * FROM posts ORDER BY createdAt DESC")
    LiveData<List<Post>> getAllPosts();

    /**
     * 특정 사용자의 게시물을 최신순으로 조회한다 (프로필 화면).
     * @param userId 조회할 사용자 ID
     */
    @Query("SELECT * FROM posts WHERE userId = :userId ORDER BY createdAt DESC")
    LiveData<List<Post>> getPostsByUser(int userId);

    /**
     * 게시물의 좋아요 수를 1 증가시킨다.
     * 실제 앱에서는 likes 테이블에도 레코드를 추가해야 중복 좋아요를 방지할 수 있다.
     * @param postId 좋아요를 누를 게시물 ID
     */
    @Query("UPDATE posts SET likeCount = likeCount + 1 WHERE postId = :postId")
    void likePost(int postId);

    /**
     * 최근 게시물 N개를 반환한다 (홈 화면 미리보기용).
     * @param limit 가져올 게시물 수
     */
    @Query("SELECT * FROM posts ORDER BY createdAt DESC LIMIT :limit")
    LiveData<List<Post>> getRecentPosts(int limit);

    /**
     * 게시물의 좋아요 수를 1 감소시킨다 (최소 0 보장).
     * toggleLike 취소 시 호출된다.
     * @param postId 좋아요를 취소할 게시물 ID
     */
    @Query("UPDATE posts SET likeCount = MAX(0, likeCount - 1) WHERE postId = :postId")
    void unlikePost(int postId);

    /**
     * 특정 사용자의 게시물 수를 반환한다 (프로필 통계용).
     * COUNT(*)는 항상 정수를 반환하므로 null 이 발생하지 않는다.
     * @param userId 조회할 사용자 ID
     */
    @Query("SELECT COUNT(*) FROM posts WHERE userId = :userId")
    LiveData<Integer> getPostCountByUser(int userId);

    /**
     * 특정 사용자가 받은 총 좋아요 수를 반환한다 (프로필 통계용).
     * 게시물이 없으면 SUM이 NULL을 반환할 수 있으므로 Fragment에서 null 처리 필요.
     * @param userId 조회할 사용자 ID
     */
    @Query("SELECT SUM(likeCount) FROM posts WHERE userId = :userId")
    LiveData<Integer> getLikeCountByUser(int userId);

    /**
     * 게시물을 삭제한다.
     * CASCADE 설정으로 해당 게시물의 댓글도 함께 삭제된다.
     */
    @Delete
    void delete(Post post);
}
