package team3.freelance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Import;

/**
 * 컴포넌트 스캔(@SpringBootApplication의 @ComponentScan)을 쓰지 않는다.
 * 애플리케이션 객체는 모두 AppConfig에서 생성자로 조립한다.
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@Import(AppConfig.class)
public class FreelanceApplication {
    public static void main(String[] args) {
        SpringApplication.run(FreelanceApplication.class, args);
    }
}
