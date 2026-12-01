package team3.freelance.data.external;


/** 결제·정산 서비스 «Mock». 정산 결과(성공·실패)만 돌려준다. */
public class PaymentService {

    private volatile boolean alwaysFail;

    public PaymentService(boolean alwaysFail) {
        this.alwaysFail = alwaysFail;
    }

    /** settle(프로젝트ID, 금액) : {성공 | 실패} */
    public boolean settle(Long projectId, int amount) {
        return !alwaysFail && amount > 0;
    }

    public void setAlwaysFail(boolean alwaysFail) {
        this.alwaysFail = alwaysFail;
    }
}
