package team3.freelance.data.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

/**
 * 파일 저장소 (Added). 파일 본문을 저장하고 저장키를 돌려준다. 같은 키에 덮어쓰지 않는다(CREATE_NEW).
 * 업무 데이터(Attachment)에는 저장키만 남는다.
 */
@Component
public class FileStorage {

    private final Path root;

    public FileStorage(@Value("${app.file-storage.root}") String root) {
        this.root = Path.of(root).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.root);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** store(파일) : 저장키 */
    public String store(byte[] content) {
        String key = UUID.randomUUID().toString();
        try {
            Files.write(root.resolve(key), content, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new UncheckedIOException("파일 저장 실패", e);
        }
        return key;
    }

    /** load(저장키) : 파일 */
    public byte[] load(String key) {
        Path p = root.resolve(key).normalize();
        if (!p.startsWith(root)) throw new IllegalArgumentException("잘못된 저장키");
        try {
            return Files.readAllBytes(p);
        } catch (IOException e) {
            throw new UncheckedIOException("파일 읽기 실패", e);
        }
    }
}
