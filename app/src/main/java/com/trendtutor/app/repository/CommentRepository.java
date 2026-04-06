package com.trendtutor.app.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.trendtutor.app.db.AppDatabase;
import com.trendtutor.app.db.CommentDao;
import com.trendtutor.app.model.Comment;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 댓글 Repository.
 * ViewModel과 CommentDao 사이의 중간 계층.
 * Room DB 쓰기는 반드시 백그라운드 스레드에서 실행해야 한다.
 */
public class CommentRepository {

    private final CommentDao commentDao;

    /** 댓글 삽입 작업을 직렬화하는 단일 스레드 실행기 */
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    public CommentRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        commentDao = db.commentDao();
    }

    /**
     * 특정 게시물의 댓글 목록을 LiveData로 반환한다.
     * 새 댓글이 추가되면 Room이 자동으로 Observer에게 알린다.
     * @param postId 댓글을 조회할 게시물 ID
     */
    public LiveData<List<Comment>> getCommentsByPost(int postId) {
        return commentDao.getByPostId(postId);
    }

    /**
     * 새 댓글을 저장한다.
     * @param comment 저장할 댓글 객체 (nickname, text, postId, userId, createdAt 설정 필요)
     */
    public void insertComment(Comment comment) {
        executor.execute(() -> commentDao.insertComment(comment));
    }
}
