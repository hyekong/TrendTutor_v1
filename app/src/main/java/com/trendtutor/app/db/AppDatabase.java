package com.trendtutor.app.db;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.trendtutor.app.model.Comment;
import com.trendtutor.app.model.Post;
import com.trendtutor.app.model.User;

import java.util.concurrent.Executors;

/**
 * Room 데이터베이스 싱글턴.
 *
 * version 3: DB 재생성으로 SEED_CALLBACK(샘플 게시물 4개) 재실행.
 *   - v2까지는 이미 설치된 기기에서 onCreate가 발동하지 않아 시드 데이터가 미삽입됐음.
 *   - fallbackToDestructiveMigration()이 기존 DB를 삭제·재생성하므로 onCreate가 다시 실행됨.
 * fallbackToDestructiveMigration() 사용 중 — 배포 전 addMigrations()로 교체 필요.
 */
@Database(
    entities = { User.class, Post.class, Comment.class },
    version = 3,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DB_NAME = "trendtutor.db";

    /** 싱글턴 인스턴스 — volatile로 멀티스레드 가시성 보장 */
    private static volatile AppDatabase instance;

    // DAO 접근자 (Room이 구현체 자동 생성)
    public abstract UserDao    userDao();
    public abstract PostDao    postDao();
    public abstract CommentDao commentDao();

    // ──────────────────────────────────────────
    // 샘플 데이터 시드 콜백
    // ──────────────────────────────────────────

    /**
     * DB 최초 생성 시 한 번만 실행.
     * SupportSQLiteDatabase를 직접 사용해 샘플 사용자 4명 + 게시물 4개를 삽입한다.
     * (DAO 대신 raw SQL을 사용해 콜백 내 초기화 타이밍 문제를 회피)
     */
    private static final RoomDatabase.Callback SEED_CALLBACK = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            Executors.newSingleThreadExecutor().execute(() -> {
                long now = System.currentTimeMillis();

                // 샘플 사용자 4명 삽입 (autoincrement → userId 1,2,3,4)
                db.execSQL(
                    "INSERT INTO users (nickname, email, passwordHash, childAges, createdAt) VALUES " +
                    "('두쫀쿠러버',  'sample1@app.com', '', '자녀 13살', " + (now - 7_200_000) + ")," +
                    "('친구같은아빠',  'sample2@app.com', '', '자녀 16살', " + (now - 5_400_000) + ")," +
                    "('자유엄마',  'sample3@app.com', '', '자녀 20살', " + (now - 3_600_000) + ")," +
                    "('토깽이맘','sample4@app.com', '', '자녀 11살', " + (now - 1_800_000) + ")"
                );

                // 샘플 게시물 4개 삽입
                db.execSQL(
                    "INSERT INTO posts (userId, nickname, childAges, body, tag, emoji, likeCount, createdAt) VALUES " +
                    "(1,'두쫀쿠러버','자녀 13살'," +
                    "'13살 딸아이랑 두쫀쿠 먹으러 갔는데 줄이 엄청 길더라고요! " +
                    "기다리는 45분 동안 오랜만에 진짜 수다 떨었어요 🥹'," +
                    "'두쫀쿠','🍪',12," + (now - 7_200_000) + ")," +

                    "(2,'친구같은아빠','자녀 16살'," +
                    "'아들이 문자로 GMG? 보내서 뭔 뜻인지 몰라서 응? 했다가... " +
                    "나중에 찾아보니 가면 가? 였네요 😂'," +
                    "'GMG','😂',8," + (now - 5_400_000) + ")," +

                    "(3,'자유엄마','자녀 20살'," +
                    "'딸래미랑 오랜만에 데이트 하고왔어요! 버터떡 처음 먹어봤는데 맛있네요 " +
                    "다음엔 초코바게트 먹으러 가려구요~^^ '," +
                    "'버터떡','🍯',15," + (now - 3_600_000) + ")," +

                    "(4,'토깽이맘','자녀 16살'," +
                    "'자녀가 자꾸 말 끝마다 야르라고 하길래 안좋은 뜻인가 걱정했는데 그냥 감탄사군요..하하'," +
                    "'토깽이맘','🍕',6," + (now - 1_800_000) + ")"
                );
            });
        }
    };

    // ──────────────────────────────────────────
    // 싱글턴 팩토리
    // ──────────────────────────────────────────

    /**
     * DB 인스턴스를 반환한다 (double-checked locking).
     * @param context Application Context를 전달해야 메모리 누수가 없다.
     */
    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            DB_NAME
                        )
                        .fallbackToDestructiveMigration() // 개발 중 — 배포 전 Migration으로 교체
                        .addCallback(SEED_CALLBACK)
                        .build();
                }
            }
        }
        return instance;
    }
}
