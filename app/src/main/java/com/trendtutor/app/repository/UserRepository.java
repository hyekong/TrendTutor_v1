package com.trendtutor.app.repository;

import android.app.Application;

import com.trendtutor.app.db.AppDatabase;
import com.trendtutor.app.db.UserDao;
import com.trendtutor.app.model.User;

/**
 * 사용자 Repository.
 * AuthViewModel의 ExecutorService 위에서 동기 방식으로 호출된다.
 * (DAO가 LiveData가 아닌 단순 반환 타입을 사용하므로 별도 스레드 불필요)
 *
 * 주의: findByEmailSync / insertSync 는 반드시 백그라운드 스레드에서 호출해야 한다.
 */
public class UserRepository {

    private final UserDao userDao;

    public UserRepository(Application application) {
        // Application Context를 사용해 메모리 누수 방지
        AppDatabase db = AppDatabase.getInstance(application);
        userDao = db.userDao();
    }

    /**
     * 이메일로 사용자를 조회한다 (동기 호출 — 백그라운드 스레드 필수).
     * @param email 조회할 이메일 주소
     * @return 일치하는 User, 없으면 null
     */
    public User findByEmailSync(String email) {
        return userDao.findByEmail(email);
    }

    /**
     * 새 사용자를 DB에 삽입하고 생성된 userId를 반환한다 (동기 호출).
     * @param user 저장할 User 객체 (userId는 0 또는 미설정)
     * @return 삽입된 행의 rowId (= 새 userId)
     */
    public long insertSync(User user) {
        return userDao.insert(user);
    }
}
