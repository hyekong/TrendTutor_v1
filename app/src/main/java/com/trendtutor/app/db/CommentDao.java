package com.trendtutor.app.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.trendtutor.app.model.Comment;

import java.util.List;

/**
 * 댓글 테이블 DAO.
 */
@Dao
public interface CommentDao {

    /**
     * 새 댓글을 삽입한다.
     * @return 삽입된 행의 rowId
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertComment(Comment comment);

    /**
     * 특정 게시물의 댓글을 작성 시간순으로 조회한다.
     * LiveData로 반환되어 새 댓글 작성 시 UI가 자동 갱신된다.
     * @param postId 댓글을 조회할 게시물 ID
     */
    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY createdAt ASC")
    LiveData<List<Comment>> getByPostId(int postId);
}
