package pep.util;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Утилитный класс для получения конфигурационных параметров WireMock из файла.
 *
 * <p>Поддерживает получение корневого каталога файлов,
 * IP-адреса привязки серверного сокета и порта WireMock.
 *
 * <p>Если файл недоступен, параметр отсутствует или его значение
 * не задано, возвращается {@code null}.
 *
 * <p>Класс не предназначен для создания экземпляров.
 */
public final class PropertiesUtil {

    private static final Logger log = LoggerFactory.getLogger(PropertiesUtil.class);

    private static final Path CONFIG_FILE = Path.of("config", "wiremock.properties");

    private static final String PROPERTY_PORT = "wiremock.port";
    private static final String PROPERTY_BIND_ADDRESS = "wiremock.bind-address";
    private static final String PROPERTY_USING_FILES_UNDER_DIRECTORY = "wiremock.using-files-under-directory";

    private static final Properties PROPERTIES = loadProperties();


    private PropertiesUtil() {
    }


    /**
     * Загружает конфигурационные свойства из файла.
     *
     * @return загруженные свойства или {@code null}, если файл
     * отсутствует или произошла ошибка чтения.
     */
    @Nullable
    private static Properties loadProperties() {
        if (!Files.isRegularFile(CONFIG_FILE)) {
            log.warn("Properties file not found: {}", CONFIG_FILE);
            return null;
        }
        final Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(CONFIG_FILE)) {
            properties.load(input);
            return properties;
        } catch (IOException e) {
            log.warn("Failed to load properties file: {}", CONFIG_FILE, e);
            return null;
        }
    }


    /**
     * Возвращает значение конфигурационного параметра.
     *
     * <p>Пустые значения и значения, состоящие из пробелов,
     * считаются незаданными.
     *
     * @param propertyName имя конфигурационного параметра.
     * @return значение параметра без пробелов по краям
     * или {@code null}, если параметр отсутствует или не задан.
     */
    @Nullable
    private static String getProperty(String propertyName) {
        if (PROPERTIES == null || PROPERTIES.isEmpty()) {
            log.warn("Property '{}' is unavailable: properties are empty or not loaded", propertyName);
            return null;
        }
        final String value = PROPERTIES.getProperty(propertyName);
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }


    /**
     * Возвращает путь к корневому каталогу файлов WireMock.
     *
     * @return путь к корневому каталогу или {@code null},
     * если параметр не задан.
     */
    @Nullable
    public static String getUsingFilesUnderDirectory() {
        return getProperty(PROPERTY_USING_FILES_UNDER_DIRECTORY);
    }


    /**
     * Возвращает IP-адрес, к которому WireMock будет привязывать серверный сокет.
     *
     * @return IP-адрес для привязки серверного сокета или {@code null},
     * если параметр не задан.
     */
    @Nullable
    public static String getBindAddress() {
        return getProperty(PROPERTY_BIND_ADDRESS);
    }


    /**
     * Возвращает порт, на котором WireMock будет принимать подключения.
     *
     * @return заданный порт или {@code null}, если параметр не задан.
     */
    @Nullable
    public static String getPort() {
        return getProperty(PROPERTY_PORT);
    }
}