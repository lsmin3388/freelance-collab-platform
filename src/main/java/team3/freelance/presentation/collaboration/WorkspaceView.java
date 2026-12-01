package team3.freelance.presentation.collaboration;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.SessionAttribute;
import team3.freelance.domain.service.collaboration.CollaborationService;
import team3.freelance.domain.service.common.LoginSession;

/** 프로젝트 진행 화면 (Added). 이번 구현에서는 진행 현황과 활동 이력만. */
@Controller
public class WorkspaceView {

    private final CollaborationService collaborationService;

    public WorkspaceView(CollaborationService collaborationService) {
        this.collaborationService = collaborationService;
    }

    /** showHistory() */
    @GetMapping("/projects/{projectId}/history")
    public String showHistory(@SessionAttribute(name = LoginSession.KEY, required = false) LoginSession s,
                              @PathVariable Long projectId, Model model) {
        model.addAttribute("p", collaborationService.getProgress(s, projectId));
        model.addAttribute("rows", collaborationService.getHistory(s, projectId));
        return "history";
    }
}
