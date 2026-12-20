package pep.util;

import org.jspecify.annotations.NonNull;

/**
 * Утилитный класс для формирования справочной информации о запуске WireMock.
 *
 * <p>Описывает доступные параметры конфигурации, способы их передачи
 * и приоритет источников настроек.
 *
 * <p>Класс не предназначен для создания экземпляров.
 */
public final class HelpPrintUtil {

    private HelpPrintUtil() {
    }


    /**
     * Формирует справочную информацию о параметрах запуска WireMock.
     *
     * @return строка с описанием параметров и вариантов запуска.
     */
    @NonNull
    public static String getHelpStr() {
        return """
                WireMock configuration
                ======================
                
                Configuration parameters can be specified using command-line arguments,
                environment variables or the config/wiremock.properties file.
                
                Configuration priority (highest to lowest):
                  1. Command-line arguments
                  2. Environment variables
                  3. config/wiremock.properties
                  4. Default values
                
                A parameter is taken from the first source where it is configured.
                
                
                PARAMETERS
                ----------
                
                1. Port
                   Description: Port on which WireMock accepts incoming connections.
                   Command-line: --port <port>
                   Environment:  WIREMOCK_PORT
                   Properties:   wiremock.port
                   Default:      9090
                   Valid range:  0-65535
                
                2. Bind address
                   Description: IP address to which the WireMock server socket is bound.
                   Command-line: --bind-address <address>
                   Environment:  WIREMOCK_BIND_ADDRESS
                   Properties:   wiremock.bind-address
                   Default:      127.0.0.1
                
                3. Files directory
                   Description: Root directory containing WireMock mappings and files.
                   Command-line: --using-files-under-directory <path>
                   Environment:  WIREMOCK_USING_FILES_UNDER_DIRECTORY
                   Properties:   wiremock.using-files-under-directory
                   Default:      wiremock-data
                
                
                CONFIGURATION FILE
                ------------------
                
                File: config/wiremock.properties
                
                Example:
                
                  wiremock.port=9090
                  wiremock.bind-address=127.0.0.1
                  wiremock.using-files-under-directory=wiremock-data
                
                
                LAUNCH EXAMPLES
                ---------------
                
                1. Using default values:
                
                   java -jar wiremock.jar
                
                2. Using command-line arguments:
                
                   java -jar wiremock.jar --port 8080 --bind-address 0.0.0.0 --using-files-under-directory data
                
                3. Using environment variables:
                
                   WIREMOCK_PORT=8080
                   WIREMOCK_BIND_ADDRESS=0.0.0.0
                   WIREMOCK_USING_FILES_UNDER_DIRECTORY=data
                
                4. Using config/wiremock.properties:
                
                   wiremock.port=8080
                   wiremock.bind-address=0.0.0.0
                   wiremock.using-files-under-directory=data
                
                5. Using multiple configuration sources:
                
                   java -jar wiremock.jar --port 8081
                
                   In this example:
                     - Port is taken from the command-line argument (8081).
                     - Bind address is taken from the environment, properties file
                       or default value, depending on availability.
                     - Files directory is taken from the environment, properties file
                       or default value, depending on availability.
                
                
                NOTES
                -----
                
                - Higher-priority sources override lower-priority sources.
                - Command-line arguments must be followed by a value.
                - Missing, blank or invalid command-line values are not accepted
                  as parameter values.""";
    }
}