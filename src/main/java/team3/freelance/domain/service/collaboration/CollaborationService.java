package team3.freelance.domain.service.collaboration;

import org.springframework.transaction.annotation.Transactional;
import team3.freelance.data.repository.FileStorage;
import team3.freelance.data.repository.ProjectRepository;
import team3.freelance.domain.model.account.User;
import team3.freelance.domain.model.common.DomainException;
import team3.freelance.domain.model.common.ErrorCode;
import team3.freelance.domain.model.project.Agreement;
import team3.freelance.domain.model.project.Attachment;
import team3.freelance.domain.model.project.Project;
import team3.freelance.domain.model.project.ProjectState;
import team3.freelance.domain.service.common.AccessGuard;
import team3.freelance.domain.service.common.LoginSession;
import team3.freelance.domain.service.common.ReadModels.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** 협업 서비스 (Added). 이번 구현에서는 진행 현황·활동 이력 조회와 결과물 파일 내려받기만 둔다. */
public class CollaborationService {

    private final AccessGuard guard;
    private final ProjectRepository projects;
    private final FileStorage fileStorage;

    public CollaborationService(AccessGuard guard, ProjectRepository projects, FileStorage fileStorage) {
        this.guard = guard;
        this.projects = projects;
        this.fileStorage = fileStorage;
    }

    /** getProgress(세션, projectId) : 진행현황 (F_4): 참여자만 */
    @Transactional(readOnly = true)
    public ProjectDetail getProgress(LoginSession s, Long projectId) {
        User u = guard.currentUser(s);
        return ProjectDetail.of(loadForParticipant(u, projectId), u);
    }

    /** getHistory(세션, projectId) (F_4): 참여자만, 최신 순 */
    @Transactional(readOnly = true)
    public List<HistoryRow> getHistory(LoginSession s, Long projectId) {
        User u = guard.currentUser(s);
        Project p = loadForParticipant(u, projectId);
        // 이력의 행위자는 의뢰자 또는 합의 상대였던 프리랜서이다 (행위자ID → 이름).
        Map<Long, String> names = new HashMap<>();
        names.put(p.getClient().getId(), p.getClient().getName());
        for (Agreement a : p.getAgreements()) {
            User f = a.getProposal().getFreelancer();
            names.put(f.getId(), f.getName());
        }
        Function<ProjectState, String> label = st -> st == null ? "" : st.label();
        return p.getHistory().stream()
                .map(h -> new HistoryRow(h.getOccurredAt(), h.getType().label(), h.getContent(),
                        label.apply(h.getFromState()), label.apply(h.getToState()),
                        names.getOrDefault(h.getActorId(), "?")))
                .toList().reversed();
    }

    private Project loadForParticipant(User u, Long projectId) {
        Project p = projects.findById(projectId).orElseThrow(() -> new DomainException(ErrorCode.NOT_FOUND));
        if (!p.isOwnedBy(u) && !p.isAssignedTo(u)) throw new DomainException(ErrorCode.NOT_PARTICIPANT);
        return p;
    }

    /** download(세션, attachmentId) : 파일 (H_1). 결과물 파일은 프로젝트 참여자만 내려받는다. */
    @Transactional(readOnly = true)
    public FileDownload download(LoginSession s, Long attachmentId) {
        User u = guard.currentUser(s);
        Project p = projects.findByAttachment(attachmentId).orElseThrow(() -> new DomainException(ErrorCode.NOT_FOUND));
        if (!p.isOwnedBy(u) && !p.isAssignedTo(u)) throw new DomainException(ErrorCode.NOT_PARTICIPANT);
        Attachment a = projects.findAttachment(attachmentId).orElseThrow(() -> new DomainException(ErrorCode.NOT_FOUND));
        return new FileDownload(a.getFileName(), fileStorage.load(a.getStorageKey()));
    }
}
