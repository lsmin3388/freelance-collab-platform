package team3.freelance.data.external;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 알림 서비스 «Mock». 실제로 보내지 않고 결과(성공·실패)만 돌려주며, 호출마다 통지 기록을 남긴다.
 * 통지 기록은 업무 저장 단위와 별개의 트랜잭션이다(REQUIRES_NEW).
 */
@Component
public class NotificationService {

    private final NotificationLogRepository logs;
    private volatile boolean alwaysFail;

    public NotificationService(NotificationLogRepository logs,
                               @Value("${mock.notification.always-fail:false}") boolean alwaysFail) {
        this.logs = logs;
        this.alwaysFail = alwaysFail;
    }

    /** send(수신자ID, 유형, 내용) : {성공 | 실패} */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean send(String recipientId, String type, String content) {
        boolean success = !alwaysFail;
        logs.save(new NotificationLog(recipientId, type, content, success));
        return success;
    }

    /** 시험·시연용: 실패를 흉내 낸다. */
    public void setAlwaysFail(boolean alwaysFail) {
        this.alwaysFail = alwaysFail;
    }
}
