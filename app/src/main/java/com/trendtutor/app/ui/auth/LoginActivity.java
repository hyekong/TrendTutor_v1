package com.trendtutor.app.ui.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.trendtutor.app.MainActivity;
import com.trendtutor.app.R;
import com.trendtutor.app.viewmodel.AuthViewModel;

/**
 * 로그인 화면 (Launcher Activity).
 *
 * 흐름:
 *   1. onCreate 진입 → 이미 로그인 상태이면 즉시 MainActivity로 이동
 *   2. 미로그인이면 로그인 폼 표시
 *   3. 로그인 성공 → SharedPreferences에 userId·nickname·initial 저장 → MainActivity
 *   4. "가입하기" 링크 클릭 → SignupActivity
 *
 * SharedPreferences 키 (PostViewModel과 동일 파일명·키명 사용)
 *   파일: "user_prefs"
 *   pref_user_id  (int)    : 로그인한 userId (-1이면 비로그인)
 *   pref_nickname (String) : 닉네임
 *   pref_initial  (String) : 닉네임 첫 글자 (아바타 표시용)
 */
public class LoginActivity extends AppCompatActivity {

    // SharedPreferences 상수 (MainActivity · PostViewModel · SignupActivity · ProfileFragment과 동일)
    public static final String PREFS_NAME     = "user_prefs";
    public static final String KEY_USER_ID    = "pref_user_id";
    public static final String KEY_NICKNAME   = "pref_nickname";
    public static final String KEY_INITIAL    = "pref_initial";
    public static final String KEY_CHILD_AGES = "pref_child_ages";

    private AuthViewModel     viewModel;
    private TextInputLayout   layoutEmail, layoutPassword;
    private TextInputEditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 이미 로그인된 상태이면 폼 없이 바로 메인 화면으로
        if (isLoggedIn()) {
            goToMain();
            return;
        }

        setContentView(R.layout.activity_login);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        findViews();
        setupClickListeners();
        observeLoginResult();
    }

    private void findViews() {
        layoutEmail    = findViewById(R.id.layout_email);
        layoutPassword = findViewById(R.id.layout_password);
        etEmail        = findViewById(R.id.et_email);
        etPassword     = findViewById(R.id.et_password);
    }

    private void setupClickListeners() {
        // 로그인 버튼
        MaterialButton btnLogin = findViewById(R.id.btn_login);
        btnLogin.setOnClickListener(v -> attemptLogin());

        // 회원가입 링크
        findViewById(R.id.tv_goto_signup).setOnClickListener(v ->
                startActivity(new Intent(this, SignupActivity.class))
        );
    }

    /** 입력값을 기본 검증한 뒤 ViewModel에 로그인을 요청한다. */
    private void attemptLogin() {
        String email    = etEmail.getText()    != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString()     : "";

        if (email.isEmpty()) {
            layoutEmail.setError("이메일을 입력해주세요"); return;
        }
        if (password.isEmpty()) {
            layoutPassword.setError("비밀번호를 입력해주세요"); return;
        }
        layoutEmail.setError(null);
        layoutPassword.setError(null);

        viewModel.login(email, password);
    }

    /** AuthViewModel의 로그인 결과를 구독한다. */
    private void observeLoginResult() {
        viewModel.getLoginResult().observe(this, result -> {
            if (result.success) {
                saveLoginPrefs(result.userId, result.nickname, result.childAges);
                goToMain();
            } else {
                Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** 로그인 성공 정보를 SharedPreferences에 저장한다. */
    private void saveLoginPrefs(int userId, String nickname, String childAges) {
        String initial = (nickname != null && !nickname.isEmpty())
                ? String.valueOf(nickname.charAt(0)) : "익";
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
                .putInt(KEY_USER_ID,    userId)
                .putString(KEY_NICKNAME,  nickname)
                .putString(KEY_INITIAL,   initial)
                .putString(KEY_CHILD_AGES, childAges != null ? childAges : "")
                .apply();
    }

    private boolean isLoggedIn() {
        return getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .getInt(KEY_USER_ID, -1) != -1;
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
