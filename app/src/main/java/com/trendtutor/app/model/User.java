package com.trendtutor.app.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

/**
 * 사용자 정보 Entity.
 * Room이 이 클래스를 기반으로 'users' 테이블을 생성한다.
 */
@Entity(tableName = "users")
public class User {

    /** 자동 증가 기본키 */
    @PrimaryKey(autoGenerate = true)
    public int userId;

    /** 화면에 표시되는 닉네임 */
    @NonNull
    public String nickname = "";

    /** 로그인에 사용하는 이메일 (고유값) */
    @NonNull
    public String email = "";

    /** SHA-256 해시된 비밀번호 (평문 저장 금지) */
    @NonNull
    public String passwordHash = "";

    /**
     * 자녀 나이 목록. 예: "8,11"
     * 여러 나이를 쉼표로 구분한 문자열로 저장한다.
     */
    public String childAges;

    /** 계정 생성 시각 (System.currentTimeMillis()) */
    public long createdAt;

    // Room은 기본적으로 public 필드 또는 getter/setter를 사용한다.
    // 여기서는 public 필드 방식을 채택해 코드를 간결하게 유지한다.
}
