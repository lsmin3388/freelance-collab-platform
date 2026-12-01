package team3.freelance;

import org.junit.jupiter.api.Test;
import team3.freelance.data.external.AuthService;
import team3.freelance.data.external.NotificationService;
import team3.freelance.data.external.PaymentService;
import team3.freelance.data.repository.FileStorage;
import team3.freelance.data.repository.ProjectRepository;
import team3.freelance.data.repository.UserRepository;
import team3.freelance.domain.service.account.AccountService;
import team3.freelance.domain.service.collaboration.AgreementService;
import team3.freelance.domain.service.collaboration.CollaborationService;
import team3.freelance.domain.service.common.AccessGuard;
import team3.freelance.domain.service.delivery.DeliveryService;
import team3.freelance.domain.service.matching.MatchingService;
import team3.freelance.domain.service.matching.ProjectService;
import team3.freelance.domain.service.matching.SearchService;
import team3.freelance.presentation.account.LoginView;
import team3.freelance.presentation.account.ProfileView;
import team3.freelance.presentation.collaboration.AgreementView;
import team3.freelance.presentation.collaboration.WorkspaceView;
import team3.freelance.presentation.delivery.DeliverableView;
import team3.freelance.presentation.delivery.ReviewView;
import team3.freelance.presentation.matching.ProjectDetailView;
import team3.freelance.presentation.matching.ProjectFormView;
import team3.freelance.presentation.matching.ProposalListView;
import team3.freelance.presentation.matching.SearchView;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 생성자로 받는 의존이 설계 문서 Phase 2 계층 구조(그림 2-2 ~ 2-6)의 의존 화살표 안에 있는지 확인한다.
 * AppConfig가 생성자로 조립하므로, 생성자 파라미터가 곧 실제 의존이다.
 * 설계에는 있지만 이번 구현 범위 밖 기능(포트폴리오·프리랜서 검색·변경 요청 등)에만 쓰는 의존은 아직 없어도 된다.
 */
class DesignDependencyTest {

    /** 설계의 화살표 (구현한 클래스끼리만). 트랜잭션 관리자는 저장 단위를 묶는 기반 시설이라 제외한다. */
    static final Map<Class<?>, Set<Class<?>>> DESIGN = Map.ofEntries(
            // Presentation → Domain.Service
            Map.entry(SearchView.class, Set.of(SearchService.class, AccountService.class)),
            Map.entry(ProjectFormView.class, Set.of(ProjectService.class)),
            Map.entry(ProjectDetailView.class, Set.of(SearchService.class, MatchingService.class)),
            Map.entry(ProposalListView.class, Set.of(MatchingService.class, AccountService.class)),
            Map.entry(AgreementView.class, Set.of(AgreementService.class)),
            Map.entry(WorkspaceView.class, Set.of(CollaborationService.class, AgreementService.class)),
            Map.entry(DeliverableView.class, Set.of(DeliveryService.class)),
            Map.entry(ReviewView.class, Set.of(DeliveryService.class, CollaborationService.class)),
            Map.entry(LoginView.class, Set.of(AccountService.class)),
            Map.entry(ProfileView.class, Set.of(AccountService.class, ProjectService.class, MatchingService.class)),
            // Domain.Service → Data
            Map.entry(AccessGuard.class, Set.of(UserRepository.class)),
            Map.entry(AccountService.class, Set.of(AccessGuard.class, UserRepository.class, FileStorage.class, AuthService.class)),
            Map.entry(SearchService.class, Set.of(ProjectRepository.class, UserRepository.class)),
            Map.entry(ProjectService.class, Set.of(AccessGuard.class, ProjectRepository.class)),
            Map.entry(MatchingService.class, Set.of(AccessGuard.class, ProjectRepository.class, UserRepository.class,
                    NotificationService.class)),
            Map.entry(AgreementService.class, Set.of(AccessGuard.class, ProjectRepository.class, NotificationService.class)),
            Map.entry(CollaborationService.class, Set.of(AccessGuard.class, ProjectRepository.class, FileStorage.class)),
            Map.entry(DeliveryService.class, Set.of(AccessGuard.class, ProjectRepository.class, FileStorage.class,
                    PaymentService.class, NotificationService.class)));

    static final Set<String> INFRA = Set.of("org.springframework.transaction.PlatformTransactionManager");

    @Test
    void 생성자_의존은_설계의_의존_화살표_안에_있다() {
        DESIGN.forEach((cls, allowed) -> {
            Constructor<?>[] ctors = cls.getConstructors();
            assertThat(ctors).as(cls.getSimpleName() + " public 생성자는 하나").hasSize(1);
            Set<Class<?>> used = Arrays.stream(ctors[0].getParameterTypes())
                    .filter(t -> !INFRA.contains(t.getName()))
                    .collect(Collectors.toSet());
            assertThat(allowed).as(cls.getSimpleName() + "의 의존").containsAll(used);
        });
    }
}
