package com.trendtutor.app.viewmodel;

import android.app.Application;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.trendtutor.app.model.Comment;
import com.trendtutor.app.model.Post;
import com.trendtutor.app.repository.CommentRepository;
import com.trendtutor.app.repository.PostRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 게시물·댓글 ViewModel.
 * PostRepository / CommentRepository를 통해 Room DB 데이터를 LiveData로 제공한다.
 *
 * SharedPreferences 키:
 *   "user_prefs"   → 파일명
 *   "pref_user_id" → 로그인한 userId (int, 기본값 -1)
 *   "pref_nickname"→ 닉네임 (String)
 *   "pref_liked"   → 좋아요한 postId Set<String>
 */
public class PostViewModel extends AndroidViewModel {

    // SharedPreferences 상수
    private static final String PREFS_NAME   = "user_prefs";
    private static final String KEY_USER_ID  = "pref_user_id";
    private static final String KEY_NICKNAME = "pref_nickname";
    private static final String KEY_LIKED    = "pref_liked";

    private final PostRepository    postRepository;
    private final CommentRepository commentRepository;

    /** 전체 게시물 목록 (커뮤니티 피드) */
    private final LiveData<List<Post>> allPosts;

    /** 최근 2개 게시물 (홈 화면 미리보기) */
    private final LiveData<List<Post>> recentPosts;

    public PostViewModel(@NonNull Application application) {
        super(application);
        postRepository    = new PostRepository(application);
        commentRepository = new CommentRepository(application);
        allPosts          = postRepository.getAllPosts();
        recentPosts       = postRepository.getRecentPosts(2);
    }

    // ── 게시물 읽기 ──

    public LiveData<List<Post>> getAllPosts()    { return allPosts; }
    public LiveData<List<Post>> getRecentPosts() { return recentPosts; }

    public LiveData<List<Post>> getPostsByUser(int userId) {
        return postRepository.getPostsByUser(userId);
    }

    // ── 게시물 쓰기 ──

    /**
     * 새 게시물을 작성한다.
     * SharedPreferences에서 현재 사용자 정보를 읽어 Post 객체를 생성한다.
     *
     * @param body  본문 텍스트
     * @param tag   태그 (예: "두쫀쿠", "GMG")
     * @param emoji 분위기 이모지 (예: "😊", "🎉")
     */
    public void addPost(String body, String tag, String emoji) {
        SharedPreferences prefs = getPrefs();
        String nickname = prefs.getString(KEY_NICKNAME, "익명");
        int    userId   = prefs.getInt(KEY_USER_ID, 0);

        Post post     = new Post();
        post.userId   = Math.max(userId, 0);
        post.nickname = nickname;
        post.body     = body;
        post.tag      = tag;
        post.emoji    = emoji;
        post.likeCount = 0;
        post.createdAt = System.currentTimeMillis();
        postRepository.insertPost(post);
    }

    /** 게시물을 삭제한다. */
    public void deletePost(Post post) { postRepository.deletePost(post); }

    // ── 좋아요 토글 ──

    /**
     * 좋아요를 토글한다.
     * 이미 좋아요 상태이면 취소(likeCount-1), 아니면 추가(likeCount+1).
     * 좋아요 상태는 SharedPreferences의 StringSet으로 기기에 저장된다.
     *
     * @param postId 좋아요를 토글할 게시물 ID
     */
    public void toggleLike(int postId) {
        SharedPreferences prefs = getPrefs();
        Set<String> liked = new HashSet<>(
            prefs.getStringSet(KEY_LIKED, new HashSet<>())
        );
        String key = String.valueOf(postId);

        if (liked.contains(key)) {
            liked.remove(key);
            postRepository.unlikePost(postId);
        } else {
            liked.add(key);
            postRepository.likePost(postId);
        }
        prefs.edit().putStringSet(KEY_LIKED, liked).apply();
    }

    /**
     * 특정 게시물의 좋아요 여부를 반환한다.
     * PostAdapter.onBindViewHolder에서 하트 아이콘 상태를 결정할 때 사용한다.
     */
    public boolean isLiked(int postId) {
        Set<String> liked = getPrefs().getStringSet(KEY_LIKED, new HashSet<>());
        return liked.contains(String.valueOf(postId));
    }

    // ── 댓글 ──

    /**
     * 특정 게시물의 댓글 목록을 LiveData로 반환한다.
     * CommentBottomSheet에서 observe()로 구독한다.
     */
    public LiveData<List<Comment>> getCommentsForPost(int postId) {
        return commentRepository.getCommentsByPost(postId);
    }

    /**
     * 새 댓글을 작성한다.
     * SharedPreferences에서 현재 사용자 닉네임을 읽어 Comment 객체를 생성한다.
     *
     * @param postId 댓글을 달 게시물 ID
     * @param text   댓글 본문
     */
    public void addComment(int postId, String text) {
        SharedPreferences prefs = getPrefs();
        String nickname = prefs.getString(KEY_NICKNAME, "익명");
        int    userId   = prefs.getInt(KEY_USER_ID, 0);

        Comment comment   = new Comment();
        comment.postId    = postId;
        comment.userId    = Math.max(userId, 0);
        comment.nickname  = nickname;
        comment.text      = text;
        comment.createdAt = System.currentTimeMillis();
        commentRepository.insertComment(comment);
    }

    // ── 프로필 통계 ──

    /**
     * 특정 사용자의 게시물 수를 LiveData로 반환한다 (프로필 화면 통계 카드용).
     * @param userId 조회할 사용자 ID
     */
    public LiveData<Integer> getPostCountByUser(int userId) {
        return postRepository.getPostCountByUser(userId);
    }

    /**
     * 특정 사용자가 받은 총 좋아요 수를 LiveData로 반환한다 (프로필 화면 통계 카드용).
     * 게시물이 없으면 null이 올 수 있으므로 Fragment에서 null-safe 처리 필요.
     * @param userId 조회할 사용자 ID
     */
    public LiveData<Integer> getLikeCountByUser(int userId) {
        return postRepository.getLikeCountByUser(userId);
    }

    // ── 로그인 상태 확인 ──

    /** 로그인 여부를 반환한다 (userId == -1 이면 비로그인). */
    public boolean isLoggedIn() {
        return getPrefs().getInt(KEY_USER_ID, -1) != -1;
    }

    // ── 헬퍼 ──

    private SharedPreferences getPrefs() {
        return getApplication().getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE);
    }
}
