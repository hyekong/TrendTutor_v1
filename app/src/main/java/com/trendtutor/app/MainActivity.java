package com.trendtutor.app;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.trendtutor.app.ui.auth.LoginActivity;

/**
 * 앱의 단일 Activity.
 * BottomNavigationView + NavHostFragment를 연결해 4탭 구조를 구성한다.
 *
 * 동작 원리:
 * 1. onCreate 진입 시 SharedPreferences에 userId가 없으면 LoginActivity로 이동 후 종료.
 * 2. 로그인 상태가 확인되면 FragmentContainerView(nav_host_fragment)에서 NavController를 가져온다.
 * 3. NavigationUI.setupWithNavController()가 탭 선택 ↔ Fragment 교체를 자동 처리한다.
 * 4. 메뉴 item id == nav_graph destination id 이므로 별도 리스너 불필요.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 로그인 여부 확인 — userId가 없으면 로그인 화면으로 이동
        int userId = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE)
                .getInt(LoginActivity.KEY_USER_ID, -1);
        if (userId == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        // NavHostFragment에서 NavController를 가져온다.
        // findNavController(R.id.nav_host_fragment)는 FragmentContainerView에서 동작하지 않으므로
        // 반드시 NavHostFragment를 통해 얻어야 한다.
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        NavController navController = navHostFragment.getNavController();

        // BottomNavigationView와 NavController를 연결한다.
        // - 탭 클릭 → 해당 destination으로 이동
        // - 화면 전환 시 탭 선택 상태 자동 업데이트
        // - Back 버튼 누르면 startDestination(홈)으로 pop
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        NavigationUI.setupWithNavController(bottomNav, navController);
    }
}
