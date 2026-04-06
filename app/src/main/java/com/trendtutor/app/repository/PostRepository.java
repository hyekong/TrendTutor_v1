package com.trendtutor.app.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.trendtutor.app.db.AppDatabase;
import com.trendtutor.app.db.PostDao;
import com.trendtutor.app.model.Post;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 게시물 Repository.
 * ViewModel과 PostDao 사이의 중간 계층.
 * 모든 DB 쓰기 작업은 별도 스레드에서 실행한다.
 */
public class PostRepository {

    private final PostDao postDao;

    /**
     * Room DB는 메인 스레드에서 쓰기 불가.
     * 단일 스레드 Executor로 쓰기 작업을 순서대로 처리한다.
     */
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    public PostRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        postDao = db.postDao();
    }

    // ── 읽기 (Room이 자동으로 백그라운드에서 실행) ──

    /** 전체 게시물을 최신순으로 반환한다 (LiveData — 변경 시 자동 갱신). */
    public LiveData<List<Post>> getAllPosts() {
        return postDao.getAllPosts();
    }

    /** 최근 게시물 N개를 반환한다 (홈 화면 미리보기용). */
    public LiveData<List<Post>> getRecentPosts(int limit) {
        return postDao.getRecentPosts(limit);
    }

    /** 특정 사용자의 게시물을 반환한다 (프로필 화면용). */
    public LiveData<List<Post>> getPostsByUser(int userId) {
        return postDao.getPostsByUser(userId);
    }

    // ── 쓰기 (백그라운드 스레드에서 실행) ──

    /** 새 게시물을 저장한다. */
    public void insertPost(Post post) {
        executor.execute(() -> postDao.insertPost(post));
    }

    /** 게시물 좋아요 수를 1 증가시킨다. */
    public void likePost(int postId) {
        executor.execute(() -> postDao.likePost(postId));
    }

    /** 게시물의 좋아요 수를 1 감소시킨다 (toggleLike 취소 시 사용). */
    public void unlikePost(int postId) {
        executor.execute(() -> postDao.unlikePost(postId));
    }

    /** 게시물을 삭제한다. */
    public void deletePost(Post post) {
        executor.execute(() -> postDao.delete(post));
    }

    /** 특정 사용자의 게시물 수를 반환한다 (프로필 통계용). */
    public LiveData<Integer> getPostCountByUser(int userId) {
        return postDao.getPostCountByUser(userId);
    }

    /** 특정 사용자가 받은 총 좋아요 수를 반환한다 (프로필 통계용). */
    public LiveData<Integer> getLikeCountByUser(int userId) {
        return postDao.getLikeCountByUser(userId);
    }
}
