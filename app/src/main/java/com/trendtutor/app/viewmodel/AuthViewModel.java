package com.trendtutor.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trendtutor.app.model.User;
import com.trendtutor.app.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 인증 ViewModel.
 * 로그인·회원가입 비즈니스 로직을 담당한다.
 *
 * 결과는 LiveData<AuthResult>로 Activity에 전달되며,
 * Activity는 observe()로 수신한 뒤 SharedPreferences 저장 및 화면 이동을 처리한다.
 */
public class AuthViewModel extends AndroidViewModel {

    // ──────────────────────────────────────────
    // 인증 결과 데이터 클래스
    // ──────────────────────────────────────────

    /**
     * 로그인·회원가입 결과를 담는 불변 클래스.
     * success=true이면 userId·nickname·childAges 사용, false이면 message로 오류 안내.
     */
    public static class AuthResult {
        public final boolean success;
        public final String  message;    // 실패 시 사용자에게 표시할 오류 메시지
        public final int     userId;
        public final String  nickname;
        public final String  childAges;  // 자녀 나이 문자열 (쉼표 구분). 프로필 헤더 표시용

        public AuthResult(boolean success, String message, int userId, String nickname, String childAges) {
            this.success   = success;
            this.message   = message;
            this.userId    = userId;
            this.nickname  = nickname;
            this.childAges = childAges;
        }
    }

    // ──────────────────────────────────────────
    // 필드
    // ──────────────────────────────────────────

    private final UserRepository userRepository;

    /** DB 조회는 메인 스레드 금지 — 단일 스레드 실행기로 직렬화 */
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<AuthResult> loginResult  = new MutableLiveData<>();
    private final MutableLiveData<AuthResult> signupResult = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        userRepository = new UserRepository(application);
    }

    public LiveData<AuthResult> getLoginResult()  { return loginResult; }
    public LiveData<AuthResult> getSignupResult() { return signupResult; }

    // ──────────────────────────────────────────
    // 로그인
    // ──────────────────────────────────────────

    /**
     * 이메일·비밀번호로 로그인을 시도한다.
     * 결과는 loginResult LiveData로 수신한다.
     *
     * @param email    입력된 이메일
     * @param password 입력된 비밀번호 (평문)
     */
    public void login(String email, String password) {
        executor.execute(() -> {
            User user = userRepository.findByEmailSync(email.trim().toLowerCase());

            // 사용자가 없거나 비밀번호 불일치
            if (user == null || !user.passwordHash.equals(hashPassword(password))) {
                loginResult.postValue(new AuthResult(
                        false, "이메일 또는 비밀번호가 틀렸어요", -1, null, null));
            } else {
                loginResult.postValue(
                        new AuthResult(true, null, user.userId, user.nickname, user.childAges));
            }
        });
    }

    // ──────────────────────────────────────────
    // 회원가입
    // ──────────────────────────────────────────

    /**
     * 회원가입을 처리한다.
     * 이메일 중복 확인 후 새 계정을 생성하고 signupResult LiveData로 결과를 전달한다.
     *
     * @param nickname  닉네임 (2자 이상)
     * @param email     이메일
     * @param password  비밀번호 (평문, 6자 이상)
     * @param childAges 자녀 나이 (쉼표 구분 문자열. 예: "초등저학년,중학생")
     */
    public void signup(String nickname, String email, String password, String childAges) {
        executor.execute(() -> {
            String normalizedEmail = email.trim().toLowerCase();

            // 이메일 중복 확인
            if (userRepository.findByEmailSync(normalizedEmail) != null) {
                signupResult.postValue(new AuthResult(
                        false, "이미 사용 중인 이메일이에요", -1, null, null));
                return;
            }

            // 새 사용자 생성
            User user         = new User();
            user.nickname     = nickname.trim();
            user.email        = normalizedEmail;
            user.passwordHash = hashPassword(password);
            user.childAges    = childAges;
            user.createdAt    = System.currentTimeMillis();

            long newUserId = userRepository.insertSync(user);
            if (newUserId > 0) {
                signupResult.postValue(
                        new AuthResult(true, null, (int) newUserId, user.nickname, user.childAges));
            } else {
                signupResult.postValue(
                        new AuthResult(false, "가입 중 오류가 발생했어요", -1, null, null));
            }
        });
    }

    // ──────────────────────────────────────────
    // 유틸
    // ──────────────────────────────────────────

    /**
     * 비밀번호를 SHA-256으로 해시한다.
     * Android에서는 SHA-256이 반드시 지원되므로 catch는 이론상 실행되지 않는다.
     */
    private static String hashPassword(String password) {
        try {
            MessageDigest md    = MessageDigest.getInstance("SHA-256");
            byte[]        hash  = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb    = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return password; // Android에서는 발생 안 함
        }
    }
}
