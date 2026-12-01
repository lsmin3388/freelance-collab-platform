package team3.freelance.data.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import team3.freelance.domain.model.project.Attachment;
import team3.freelance.domain.model.project.Project;
import team3.freelance.domain.model.project.ProjectState;
import team3.freelance.domain.model.project.Proposal;

import java.util.List;
import java.util.Optional;

/**
 * 프로젝트 저장소 (Added). 루트 Project와 그 구성 객체를 projectId로 함께 불러오고 저장한다.
 * 구성 객체는 cascade로 함께 저장된다.
 */
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * 상태를 바꾸는 요청에서 쓴다. 같은 프로젝트에 대한 동시 요청(예: 양측이 같은 순간 확인)을
     * 행 잠금으로 한 줄로 세워, 두 요청이 서로의 확인을 못 보고 둘 다 '대기'로 끝나는 일을 막는다.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Project p where p.id = :id")
    Optional<Project> findByIdForUpdate(@Param("id") Long id);

    List<Project> findByStateOrderByCreatedAtDesc(ProjectState state);

    @Query("select p from Project p where p.client.id = :userId order by p.createdAt desc")
    List<Project> findByClient(@Param("userId") Long userId);

    @Query("select pr from Proposal pr join fetch pr.project where pr.freelancer.id = :userId order by pr.submittedAt desc")
    List<Proposal> findProposalsByFreelancer(@Param("userId") Long userId);

    @Query("select a from Attachment a where a.id = :attachmentId")
    Optional<Attachment> findAttachment(@Param("attachmentId") Long attachmentId);

    /** 첨부 파일이 속한 프로젝트 (결과물 파일 내려받기 권한 확인용) */
    @Query("select p from Project p join p.deliverables d join d.attachments a where a.id = :attachmentId")
    Optional<Project> findByAttachment(@Param("attachmentId") Long attachmentId);
}
