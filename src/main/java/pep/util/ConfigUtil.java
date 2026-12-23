package pep.util;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Утилитный класс для получения конфигурационных параметров WireMock.
 *
 * <p>Поддерживает настройку корневого каталога файлов,
 * IP-адреса привязки серверного сокета и порта
 * через аргументы командной строки, переменные окружения и файл конфигурации.
 *
 * <p>Для параметров предусмотрены значения по умолчанию.
 *
 * <p>Класс не предназначен для создания экземпляров.
 */
public final class ConfigUtil {

    private static final Logger log = LoggerFactory.getLogger(ConfigUtil.class);

    private static final int DEFAULT_PORT = 9090; // 0 - автоматический выбор свободного порта.
    private static final String DEFAULT_BIND_ADDRESS = "127.0.0.1"; // Доступность на уровне приложения: 0.0.0.0 - все сетевые интерфейсы; 127.0.0.1 - только локальный интерфейс.
    private static final String DEFAULT_USING_FILES_UNDER_DIRECTORY = "wiremock-data";

    private static final String ENVIRONMENT_PORT = "WIREMOCK_PORT";
    private static final String ENVIRONMENT_BIND_ADDRESS = "WIREMOCK_BIND_ADDRESS";
    private static final String ENVIRONMENT_USING_FILES_UNDER_DIRECTORY = "WIREMOCK_USING_FILES_UNDER_DIRECTORY";

    private static final String ARGUMENT_PORT = "--port";
    private static final String ARGUMENT_BIND_ADDRESS = "--bind-address";
    private static final String ARGUMENT_USING_FILES_UNDER_DIRECTORY = "--using-files-under-directory";


    private ConfigUtil() {
    }


    /**
     * Возвращает путь к корневому каталогу файлов WireMock.
     *
     * <p>Значение определяется в следующем порядке:
     * аргумент командной строки {@code --using-files-under-directory},
     * переменная окружения {@code WIREMOCK_USING_FILES_UNDER_DIRECTORY},
     * свойство {@code wiremock.using-files-under-directory} из файла конфигурации;
     * значение по умолчанию.
     *
     * @param args аргументы командной строки.
     * @return путь к корневому каталогу.
     */
    @NonNull
    public static String getUsingFilesUnderDirectory(String[] args) {
        final String propertyUsingFilesUnderDirectory = PropertiesUtil.getUsingFilesUnderDirectory();
        return getConfigValue(
                args,
                ARGUMENT_USING_FILES_UNDER_DIRECTORY,
                propertyUsingFilesUnderDirectory,
                ENVIRONMENT_USING_FILES_UNDER_DIRECTORY,
                DEFAULT_USING_FILES_UNDER_DIRECTORY
        );
    }


    /**
     * Возвращает IP-адрес, к которому WireMock будет привязывать серверный сокет.
     *
     * <p>Значение определяется в следующем порядке:
     * аргумент командной строки {@code --bind-address},
     * переменная окружения {@code WIREMOCK_BIND_ADDRESS},
     * свойство {@code wiremock.bind-address} из файла конфигурации;
     * значение по умолчанию.
     *
     * @param args аргументы командной строки.
     * @return IP-адрес для привязки серверного сокета.
     */
    @NonNull
    public static String getBindAddress(String[] args) {
        final String propertyBindAddress = PropertiesUtil.getBindAddress();
        return getConfigValue(
                args,
                ARGUMENT_BIND_ADDRESS,
                propertyBindAddress,
                ENVIRONMENT_BIND_ADDRESS,
                DEFAULT_BIND_ADDRESS
        );
    }


    /**
     * Возвращает порт, на котором WireMock будет принимать подключения.
     *
     * <p>Значение определяется в следующем порядке:
     * аргумент командной строки {@code --port},
     * переменная окружения {@code WIREMOCK_PORT},
     * свойство {@code wiremock.port} из файла конфигурации;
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
        final String propertyPort = PropertiesUtil.getPort();
        try {
            final int port = Integer.parseInt(getConfigValue(
                    args,
                    ARGUMENT_PORT,
                    propertyPort,
                    ENVIRONMENT_PORT,
                    String.valueOf(DEFAULT_PORT)
            ));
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
     *     <li>Аргумент командной строки;</li>
     *     <li>Переменная окружения;</li>
     *     <li>Свойство из файла конфигурации;</li>
     *     <li>Значение по умолчанию.</li>
     * </ol>
     *
     * <p>Аргумент командной строки учитывается, если следующий элемент
     * массива не равен {@code null}, содержит хотя бы один непробельный
     * символ и не начинается с {@code --}.
     *
     * @param args                аргументы командной строки.
     * @param argument            имя аргумента командной строки.
     * @param defaultValue        значение по умолчанию.
     * @param propertyValue       значение свойства из файла конфигурации.
     * @param environmentVariable имя переменной окружения.
     * @return найденное значение или значение по умолчанию.
     */
    @NonNull
    private static String getConfigValue(
            String[] args,
            @NonNull String argument,
            @Nullable String propertyValue,
            @NonNull String environmentVariable,
            @NonNull String defaultValue) {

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
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        } else if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
        } else {
            return defaultValue;
        }
    }


    /**
     * Создаёт каталоги {@code mappings} и {@code __files} в корне файлового
     * хранилища WireMock. Необходимо вызывать до сохранения заглушек
     * ({@code POST /__admin/mappings/save}), так как WireMock не создаёт их сам.
     * Идемпотентен. Ошибки ввода-вывода логируются и не пробрасываются.
     *
     * @param usingFilesUnderDirectory корневой каталог файлового хранилища WireMock
     */
    public static void doMakeDir(final String usingFilesUnderDirectory) {
        log.info("doMakeDir:");
        final var rootDir = Path.of(usingFilesUnderDirectory);
        final Path filesPath = rootDir.resolve("__files");
        final Path mappingPath = rootDir.resolve("mappings");
        try {
            log.info("- MakeDir: {}", filesPath);
            Files.createDirectories(filesPath);
            log.info("- MakeDir: {}", mappingPath);
            Files.createDirectories(mappingPath);
        } catch (IOException _) {
            log.info("Exception during an attempt to create a directory");
        }
    }
}