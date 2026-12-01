package team3.freelance.domain.model.common;

/** 입력 문자열 검사 (필수 항목 확인에 쓴다) */
public final class Text {

    private Text() {
    }

    public static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
