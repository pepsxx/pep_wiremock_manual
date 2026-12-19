package pep.util;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Утилитный класс для получения конфигурационных параметров WireMock.
 *
 * <p>Поддерживает настройку корневого каталога файлов,
 * IP-адреса привязки серверного сокета и порта
 * через аргументы командной строки и переменные окружения.
 *
 * <p>Для параметров предусмотрены значения по умолчанию.
 *
 * <p>Класс не предназначен для создания экземпляров.
 */
public class ConfigUtil {

    private static final Logger log = LoggerFactory.getLogger(ConfigUtil.class);

    private static final int DEFAULT_PORT = 9090; // 0 - автоматический выбор свободного порта.
    private static final String DEFAULT_HOST = "0.0.0.0"; // Доступность на уровне приложения: 0.0.0.0 - все сетевые интерфейсы; 127.0.0.1 - только локальный интерфейс.
    private static final String DEFAULT_ROOT_DIR = "wiremock-data";


    private ConfigUtil() {
    }


    /**
     * Возвращает путь к корневому каталогу файлов WireMock.
     *
     * <p>Значение определяется в следующем порядке:
     * аргумент командной строки {@code --root-dir},
     * переменная окружения {@code WIREMOCK_ROOT_DIR},
     * значение по умолчанию.
     *
     * @param args аргументы командной строки.
     * @return путь к корневому каталогу.
     */
    public static String getUsingFilesUnderDirectory(String[] args) {
        return getConfigValue(
                args, "--root-dir", DEFAULT_ROOT_DIR, "WIREMOCK_ROOT_DIR");
    }


    /**
     * Возвращает IP-адрес, к которому WireMock будет привязывать серверный сокет.
     *
     * <p>Значение определяется в следующем порядке:
     * аргумент командной строки {@code --host},
     * переменная окружения {@code WIREMOCK_HOST},
     * значение по умолчанию.
     *
     * @param args аргументы командной строки.
     * @return IP-адрес для привязки серверного сокета.
     */
    public static String getBindAddress(String[] args) {
        return getConfigValue(
                args, "--host", DEFAULT_HOST, "WIREMOCK_HOST");
    }


    /**
     * Возвращает порт, на котором WireMock будет принимать подключения.
     *
     * <p>Значение определяется в следующем порядке:
     * аргумент командной строки {@code --port},
     * переменная окружения {@code WIREMOCK_PORT},
     * значение по умолчанию.
     *
     * <p>Если полученное значение не является целым числом
     * или выходит за допустимый диапазон от 0 до 65535,
     * используется порт по умолчанию.
     *
     * @param args аргументы командной строки.
     * @return заданный порт или порт по умолчанию при некорректном значении.
     */
    public static int getPort(String[] args) {
        try {
            final int port = Integer.parseInt(getConfigValue(
                    args, "--port", String.valueOf(DEFAULT_PORT), "WIREMOCK_PORT"));
            if (port < 0 || 65535 < port) {
                throw new NumberFormatException();
            }
            return port;
        } catch (NumberFormatException _) {
            log.warn("Invalid port. Using default: {}", DEFAULT_PORT);
            return DEFAULT_PORT;
        }
    }


    /**
     * Получает значение конфигурационного параметра с учётом приоритета источников.
     *
     * <p>Значение определяется в следующем порядке:
     * <ol>
     *     <li>Аргументы командной строки;</li>
     *     <li>Переменная окружения;</li>
     *     <li>Значение по умолчанию.</li>
     * </ol>
     *
     * <p>Аргумент командной строки учитывается, если следующий элемент
     * массива не равен {@code null}, не является пустым или состоящим
     * из пробелов и не начинается с {@code --}.
     *
     * @param args                аргументы командной строки.
     * @param argument            имя аргумента командной строки.
     * @param defaultValue        значение по умолчанию.
     * @param environmentVariable имя переменной окружения.
     * @return найденное значение или значение по умолчанию.
     */
    @NonNull
    private static String getConfigValue(
            String[] args,
            @NonNull String argument,
            @NonNull String defaultValue,
            @NonNull String environmentVariable) {

        if (args != null) {
            for (int i = 0; i < args.length - 1; i++) {
                if (argument.equals(args[i])
                        && args[i + 1] != null
                        && !args[i + 1].isBlank()
                        && !args[i + 1].startsWith("--")) {
                    return args[i + 1];
                }
            }
        }
        final String environmentValue = System.getenv(environmentVariable);
        return (environmentValue != null && !environmentValue.isBlank())
                ? environmentValue
                : defaultValue;
    }
}