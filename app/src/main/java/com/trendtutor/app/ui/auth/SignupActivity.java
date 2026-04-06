package com.trendtutor.app.ui.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.trendtutor.app.MainActivity;
import com.trendtutor.app.R;
import com.trendtutor.app.viewmodel.AuthViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * 회원가입 화면.
 *
 * 흐름:
 *   1. 닉네임·이메일·비밀번호·자녀 나이 입력
 *   2. 유효성 검사 통과 시 AuthViewModel.signup() 호출
 *   3. 가입 성공 → SharedPreferences에 userId·nickname·initial 저장 → MainActivity
 *   4. 뒤로가기(Toolbar 또는 시스템 Back) → LoginActivity 복귀
 *
 * 유효성 기준:
 *   - 닉네임: 2자 이상
 *   - 이메일: Android Patterns.EMAIL_ADDRESS 형식
 *   - 비밀번호: 6자 이상
 *   - 자녀 나이: 1개 이상 선택
 */
public class SignupActivity extends AppCompatActivity {

    private AuthViewModel     viewModel;
    private TextInputLayout   layoutNickname, layoutEmail, layoutPassword;
    private TextInputEditText etNickname, etEmail, etPassword;
    private ChipGroup         chipGroupAges;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        findViews();
        setupToolbar();
        setupSignupButton();
        observeSignupResult();
    }

    private void findViews() {
        layoutNickname = findViewById(R.id.layout_nickname);
        layoutEmail    = findViewById(R.id.layout_signup_email);
        layoutPassword = findViewById(R.id.layout_signup_password);
        etNickname     = findViewById(R.id.et_nickname);
        etEmail        = findViewById(R.id.et_signup_email);
        etPassword     = findViewById(R.id.et_signup_password);
        chipGroupAges  = findViewById(R.id.chip_group_ages);
    }

    /** Toolbar의 뒤로가기 아이콘을 활성화하고 누르면 finish()한다. */
    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar_signup);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupSignupButton() {
        MaterialButton btnSignup = findViewById(R.id.btn_signup);
        btnSignup.setOnClickListener(v -> attemptSignup());
    }

    /**
     * 입력값을 검증하고 모두 통과하면 ViewModel에 회원가입을 요청한다.
     * 오류가 있으면 해당 필드에 에러 메시지를 표시하고 즉시 반환한다.
     */
    private void attemptSignup() {
        String nickname = etNickname.getText() != null ? etNickname.getText().toString().trim() : "";
        String email    = etEmail.getText()    != null ? etEmail.getText().toString().trim()    : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString()        : "";

        // ── 유효성 검사 ──
        if (nickname.length() < 2) {
            layoutNickname.setError("닉네임을 2자 이상 입력해주세요");
            return;
        }
        layoutNickname.setError(null);

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError("올바른 이메일 형식이 아니에요");
            return;
        }
        layoutEmail.setError(null);

        if (password.length() < 6) {
            layoutPassword.setError("비밀번호를 6자 이상 입력해주세요");
            return;
        }
        layoutPassword.setError(null);

        String childAges = collectSelectedAges();
        if (childAges.isEmpty()) {
            Toast.makeText(this, "자녀 나이를 1개 이상 선택해주세요", Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel.signup(nickname, email, password, childAges);
    }

    /**
     * ChipGroup에서 선택된 칩의 텍스트를 쉼표로 연결해 반환한다.
     * 선택된 칩이 없으면 빈 문자열을 반환한다.
     */
    private String collectSelectedAges() {
        List<String> selected = new ArrayList<>();
        for (int i = 0; i < chipGroupAges.getChildCount(); i++) {
            Chip chip = (Chip) chipGroupAges.getChildAt(i);
            if (chip.isChecked()) {
                selected.add(chip.getText().toString());
            }
        }
        return String.join(",", selected);
    }

    /** AuthViewModel의 회원가입 결과를 구독한다. */
    private void observeSignupResult() {
        viewModel.getSignupResult().observe(this, result -> {
            if (result.success) {
                saveLoginPrefs(result.userId, result.nickname, result.childAges);
                goToMain();
            } else {
                Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** 가입 성공 정보를 SharedPreferences에 저장한다. LoginActivity와 동일한 키 사용. */
    private void saveLoginPrefs(int userId, String nickname, String childAges) {
        String initial = (nickname != null && !nickname.isEmpty())
                ? String.valueOf(nickname.charAt(0)) : "익";
        getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE).edit()
                .putInt(LoginActivity.KEY_USER_ID,     userId)
                .putString(LoginActivity.KEY_NICKNAME,  nickname)
                .putString(LoginActivity.KEY_INITIAL,   initial)
                .putString(LoginActivity.KEY_CHILD_AGES, childAges != null ? childAges : "")
                .apply();
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
