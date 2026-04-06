package com.trendtutor.app.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.trendtutor.app.model.User;

/**
 * 사용자 테이블 DAO (Data Access Object).
 * Repository를 통해서만 호출한다 — ViewModel에서 직접 사용 금지.
 */
@Dao
public interface UserDao {

    /**
     * 새 사용자를 삽입한다.
     * 이메일이 충돌하면 기존 레코드를 덮어쓴다.
     * @return 삽입된 행의 rowId
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(User user);

    /**
     * 이메일로 사용자를 조회한다 (로그인 시 사용).
     * @param email 조회할 이메일
     * @return 일치하는 User, 없으면 null
     */
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User findByEmail(String email);

    /**
     * userId로 사용자를 조회한다.
     * @param userId 조회할 userId
     * @return 일치하는 User, 없으면 null
     */
    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    User findById(int userId);

    /**
     * 사용자 정보를 수정한다 (닉네임, 자녀 나이 등 변경 시 사용).
     */
    @Update
    void update(User user);

    /**
     * 사용자를 삭제한다 (회원 탈퇴 시 사용).
     * CASCADE 설정으로 해당 사용자의 게시물·댓글도 함께 삭제된다.
     */
    @Delete
    void delete(User user);
}
