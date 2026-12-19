package pep;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.wiremock.gui.WireMockGuiExtension;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pep.util.LogoUtil;

public class PepWiremockManualMain {

    private static final Logger log = LoggerFactory.getLogger(PepWiremockManualMain.class);

    private static final int DEFAULT_PORT = 9090; // 0 - автоматический выбор свободного порта.
    private static final String DEFAULT_HOST = "0.0.0.0"; // Доступность на уровне приложения: 0.0.0.0 - все сетевые интерфейсы; 127.0.0.1 - только локальный интерфейс.
    private static final String DEFAULT_ROOT_DIR = "wiremock-data";


    static void main(String[] args) {

        log.info("\n{}", LogoUtil.getLogoStr());

        log.info("doConfig:");
        final var port = getPort(args);
        final var bindAddress = getBindAddress(args);
        final var usingFilesUnderDirectory = getUsingFilesUnderDirectory(args);
        final var extension = new WireMockGuiExtension();
        log.info("- Port: {}", port);
        log.info("- Extension: {}", extension.getClass().getSimpleName());
        log.info("- BindAddress: {}", bindAddress);
        log.info("- UsingFilesUnderDirectory: {}", usingFilesUnderDirectory);
        log.info(LogoUtil.getLineStr());

        final var wireMockServer = new WireMockServer(
                WireMockConfiguration.options()
                        .port(port)
                        .extensions(extension)
                        .bindAddress(bindAddress)
                        .usingFilesUnderDirectory(usingFilesUnderDirectory));

        log.info("doStart:");
        wireMockServer.start();
        log.info("- WireMock Started:  http://localhost:{}", wireMockServer.port());
        log.info("- WireMock AdminGui: http://localhost:{}/__admin/gui", wireMockServer.port());
        log.info(LogoUtil.getLineStr());
    }


    private static String getUsingFilesUnderDirectory(String[] args) {
        return getConfigValue(
                args, "--root-dir", DEFAULT_ROOT_DIR, "WIREMOCK_ROOT_DIR");
    }


    private static String getBindAddress(String[] args) {
        return getConfigValue(
                args, "--host", DEFAULT_HOST, "WIREMOCK_HOST");
    }


    private static int getPort(String[] args) {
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


    private static String getConfigValue(
            String[] args,
            @NonNull String argument,
            @NonNull String defaultValue,
            @NonNull String environmentVariable) {

        if (args != null) {
            for (int i = 0; i < args.length - 1; i++) {
                if (argument.equals(args[i])
                        && !args[i + 1].isBlank()
                        && !args[i + 1].startsWith("--")) {
                    return args[i + 1];
                }
            }
        }
        return System.getenv().getOrDefault(environmentVariable, defaultValue);
    }
}