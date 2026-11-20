package team3.freelance.data.external;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 인증 서비스 «Mock». 이메일·비밀번호를 메모리에 두고 인증 결과만 돌려준다. */
@Component
public class AuthService {

    private final Map<String, String> accounts = new ConcurrentHashMap<>();

    /** register(이메일, 비밀번호) : 인증결과 */
    public boolean register(String email, String password) {
        return accounts.putIfAbsent(email, password) == null;
    }

    /** authenticate(이메일, 비밀번호) : 인증결과 */
    public boolean authenticate(String email, String password) {
        return password != null && password.equals(accounts.get(email));
    }
}
