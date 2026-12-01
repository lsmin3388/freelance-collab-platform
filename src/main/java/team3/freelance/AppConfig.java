package team3.freelance;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import team3.freelance.data.external.AuthService;
import team3.freelance.data.external.NotificationLogRepository;
import team3.freelance.data.external.NotificationService;
import team3.freelance.data.external.PaymentService;
import team3.freelance.data.repository.FileStorage;
import team3.freelance.data.repository.ProjectRepository;
import team3.freelance.data.repository.UserRepository;
import team3.freelance.domain.service.AccessGuard;
import team3.freelance.domain.service.AccountService;
import team3.freelance.domain.service.AgreementService;
import team3.freelance.domain.service.CollaborationService;
import team3.freelance.domain.service.DeliveryService;
import team3.freelance.domain.service.MatchingService;
import team3.freelance.domain.service.ProjectService;
import team3.freelance.domain.service.SearchService;
import team3.freelance.presentation.AgreementView;
import team3.freelance.presentation.DeliverableView;
import team3.freelance.presentation.LoginView;
import team3.freelance.presentation.ProfileView;
import team3.freelance.presentation.ProjectDetailView;
import team3.freelance.presentation.ProjectFormView;
import team3.freelance.presentation.ProposalListView;
import team3.freelance.presentation.ReviewView;
import team3.freelance.presentation.SearchView;
import team3.freelance.presentation.ViewErrorHandler;
import team3.freelance.presentation.WorkspaceView;

/**
 * 객체 조립 (Composition Root). 컴포넌트 스캔을 쓰지 않고, 모든 객체를 여기서 생성자로 만들어 연결한다.
 * 연결은 설계 문서 Phase 2 계층 구조(그림 2-1 ~ 2-6)의 의존 화살표와 같다.
 * Presentation → Domain.Service → Data(Repository · External Mock) 한 방향으로만 넘겨 준다.
 *
 * Spring이 만들어 주는 것(JPA Repository, 트랜잭션 관리자)과 설정값은 이 클래스의 생성자로만 받는다.
 * 그 밖의 객체는 아래 메서드가 서로를 불러 생성자에 넘긴다. @Configuration이므로 같은 메서드를
 * 여러 번 불러도 객체는 하나만 만들어진다.
 */
@Configuration
public class AppConfig {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final NotificationLogRepository notificationLogRepository;
    private final PlatformTransactionManager txManager;
    private final String fileStorageRoot;
    private final boolean notificationAlwaysFail;
    private final boolean paymentAlwaysFail;

    public AppConfig(ProjectRepository projectRepository, UserRepository userRepository,
                     NotificationLogRepository notificationLogRepository, PlatformTransactionManager txManager,
                     @Value("${app.file-storage.root}") String fileStorageRoot,
                     @Value("${mock.notification.always-fail:false}") boolean notificationAlwaysFail,
                     @Value("${mock.payment.always-fail:false}") boolean paymentAlwaysFail) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.notificationLogRepository = notificationLogRepository;
        this.txManager = txManager;
        this.fileStorageRoot = fileStorageRoot;
        this.notificationAlwaysFail = notificationAlwaysFail;
        this.paymentAlwaysFail = paymentAlwaysFail;
    }

    // ---------------- Data.Repository ----------------

    @Bean
    public FileStorage fileStorage() {
        return new FileStorage(fileStorageRoot);
    }

    // ---------------- Data.External (Mock) ----------------

    @Bean
    public AuthService authService() {
        return new AuthService();
    }

    @Bean
    public NotificationService notificationService() {
        return new NotificationService(notificationLogRepository, notificationAlwaysFail);
    }

    @Bean
    public PaymentService paymentService() {
        return new PaymentService(paymentAlwaysFail);
    }

    // ---------------- Domain.Service ----------------

    @Bean
    public AccessGuard accessGuard() {
        return new AccessGuard(userRepository);
    }

    @Bean
    public AccountService accountService() {
        return new AccountService(userRepository, authService());
    }

    @Bean
    public SearchService searchService() {
        return new SearchService(projectRepository, userRepository);
    }

    @Bean
    public ProjectService projectService() {
        return new ProjectService(accessGuard(), projectRepository);
    }

    @Bean
    public MatchingService matchingService() {
        return new MatchingService(accessGuard(), projectRepository, notificationService(), txManager);
    }

    @Bean
    public AgreementService agreementService() {
        return new AgreementService(accessGuard(), projectRepository, notificationService(), txManager);
    }

    @Bean
    public CollaborationService collaborationService() {
        return new CollaborationService(accessGuard(), projectRepository, fileStorage());
    }

    @Bean
    public DeliveryService deliveryService() {
        return new DeliveryService(accessGuard(), projectRepository, fileStorage(), paymentService(),
                notificationService(), txManager);
    }

    // ---------------- Presentation ----------------

    @Bean
    public LoginView loginView() {
        return new LoginView(accountService());
    }

    @Bean
    public ProfileView profileView() {
        return new ProfileView(projectService(), matchingService());
    }

    @Bean
    public SearchView searchView() {
        return new SearchView(searchService());
    }

    @Bean
    public ProjectFormView projectFormView() {
        return new ProjectFormView(projectService());
    }

    @Bean
    public ProjectDetailView projectDetailView() {
        return new ProjectDetailView(searchService(), matchingService());
    }

    @Bean
    public ProposalListView proposalListView() {
        return new ProposalListView(matchingService());
    }

    @Bean
    public AgreementView agreementView() {
        return new AgreementView(agreementService());
    }

    @Bean
    public WorkspaceView workspaceView() {
        return new WorkspaceView(collaborationService());
    }

    @Bean
    public DeliverableView deliverableView() {
        return new DeliverableView(deliveryService());
    }

    @Bean
    public ReviewView reviewView() {
        return new ReviewView(deliveryService(), collaborationService());
    }

    @Bean
    public ViewErrorHandler viewErrorHandler() {
        return new ViewErrorHandler();
    }

    // ---------------- 시연 데이터 ----------------

    @Bean
    @ConditionalOnProperty(name = "app.seed-demo-data", havingValue = "true")
    DemoData demoData() {
        return new DemoData(accountService(), projectService(), matchingService());
    }
}
