package team3.freelance.domain.service.matching;

import org.springframework.transaction.annotation.Transactional;
import team3.freelance.data.repository.ProjectRepository;
import team3.freelance.data.repository.UserRepository;
import team3.freelance.domain.model.account.User;
import team3.freelance.domain.model.common.DomainException;
import team3.freelance.domain.model.common.ErrorCode;
import team3.freelance.domain.model.project.Project;
import team3.freelance.domain.model.project.ProjectState;
import team3.freelance.domain.service.common.LoginSession;
import team3.freelance.domain.service.common.ReadModels.*;

import java.util.List;

/** 탐색 서비스 (Added). 모집 중 프로젝트 목록과 프로젝트 상세. */
public class SearchService {

    private final ProjectRepository projects;
    private final UserRepository users;

    public SearchService(ProjectRepository projects, UserRepository users) {
        this.projects = projects;
        this.users = users;
    }

    /** searchProjects(조건): 모집 중만 (B_1) */
    @Transactional(readOnly = true)
    public List<ProjectSummary> searchProjects() {
        return projects.findByStateOrderByCreatedAtDesc(ProjectState.RECRUITING).stream()
                .map(ProjectSummary::of).toList();
    }

    /** getProjectDetail(projectId): 보는 사람에 따라 의뢰자·선정 프리랜서 여부를 함께 돌려준다. */
    @Transactional(readOnly = true)
    public ProjectDetail getProjectDetail(LoginSession s, Long projectId) {
        Project p = projects.findById(projectId).orElseThrow(() -> new DomainException(ErrorCode.NOT_FOUND));
        User viewer = s == null ? null : users.findById(s.userId()).orElse(null);   // 공개 조회: 로그인하지 않아도 된다
        return ProjectDetail.of(p, viewer);
    }
}
