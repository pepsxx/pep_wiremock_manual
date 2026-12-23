package pep.util;

import org.jspecify.annotations.NonNull;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Утилитный класс для определения каталога, из которого запущен jar
 * (или каталога с классами при exploded-развёртывании).
 *
 * <p>Класс не предназначен для создания экземпляров.
 */
public final class JarDirUtil {

    private static final Path JAR_DIR = computeJarDir();


    private JarDirUtil() {
    }


    /**
     * То же, что {@link #resolveAbsolutePath(String)}, но возвращает результат
     * в виде строки. Никогда не возвращает {@code null}.
     */
    @NonNull
    public static String resolveAbsolutePathAsString(@NonNull final String path) {
        return resolveAbsolutePath(path).toString();
    }


    /**
     * Преобразует путь в абсолютный.
     * Если путь относительный — разрешает его относительно каталога jar.
     * Если абсолютный — возвращает нормализованным как есть.
     * Никогда не возвращает {@code null}.
     */
    @NonNull
    public static Path resolveAbsolutePath(@NonNull final String path) {
        final Path p = Path.of(path);
        return p.isAbsolute()
                ? p.normalize()
                : getJarDir().resolve(p).normalize();
    }


    /**
     * Возвращает каталог, из которого загружен этот класс:
     * каталог с jar-файлом либо сам каталог классов.
     * Fallback — текущая рабочая директория.
     * Никогда не возвращает {@code null}.
     */
    @NonNull
    public static Path getJarDir() {
        return JAR_DIR;
    }

    @NonNull
    private static Path computeJarDir() {
        final Path cwd = Path.of("").toAbsolutePath();
        try {
            final URL codeLocation = JarDirUtil.class.getProtectionDomain()
                    .getCodeSource().getLocation();
            final Path loadedFrom = Path.of(codeLocation.toURI());
            final Path dir = Files.isDirectory(loadedFrom) ? loadedFrom : loadedFrom.getParent();
            return dir == null ? cwd : dir;
        } catch (Exception _) {
            return cwd;
        }
    }
}