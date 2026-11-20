package team3.freelance.data.external;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** 통지 기록. 알림 서비스(Mock) 호출 한 건의 수신자·유형·성공 여부. */
@Entity
public class NotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String recipientId;   // 수신자ID
    private String type;          // 유형
    @Column(length = 1000)
    private String content;
    private boolean success;      // 결과 {성공 | 실패}
    private LocalDateTime loggedAt;

    protected NotificationLog() {
    }

    NotificationLog(String recipientId, String type, String content, boolean success) {
        this.recipientId = recipientId;
        this.type = type;
        this.content = content;
        this.success = success;
        this.loggedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getRecipientId() { return recipientId; }
    public String getType() { return type; }
    public String getContent() { return content; }
    public boolean isSuccess() { return success; }
    public LocalDateTime getLoggedAt() { return loggedAt; }
}
