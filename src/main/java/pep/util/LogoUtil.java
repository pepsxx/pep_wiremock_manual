package pep.util;

import org.jspecify.annotations.NonNull;

public class LogoUtil {

    private LogoUtil() {
    }

    private static final String LINE_STR = """
            -----------------------------------------------------------------------------""";
    private static final String LOGO_STR = """
            -                                              $$                           -
            - $$$$$$$$     $$$$$$   $$$$$$$$            $$$$$$$$  $$$$  $$$$ $$$$  $$$$ -
            - $$$$$$$$$   $$$$$$$$  $$$$$$$$$          $$$$$$$$$$ $$$$  $$$$ $$$$  $$$$ -
            - $$$$  $$$$ $$$$  $$$$ $$$$  $$$$         $$$$   $$$  $$$  $$$   $$$  $$$  -
            - $$$$  $$$$ $$$$  $$$$ $$$$  $$$$         $$$$         $$$$$$     $$$$$$   -
            - $$$$$$$$$  $$$$$$$$$$ $$$$$$$$$          $$$$$$$$$     $$$$       $$$$    -
            - $$$$$$$$   $$$$$$$$$$ $$$$$$$$            $$$$$$$$$    $$$$       $$$$    -
            - $$$$       $$$$       $$$$                     $$$$   $$$$$$     $$$$$$   -
            - $$$$       $$$$  $$$$ $$$$               $$$   $$$$  $$$  $$$   $$$  $$$  -
            - $$$$        $$$$$$$$  $$$$     $$$$$$$$  $$$$$$$$$$ $$$$  $$$$ $$$$  $$$$ -
            - $$$$          $$$$    $$$$     $$$$$$$$   $$$$$$$$  $$$$  $$$$ $$$$  $$$$ -
            -                                              $$                           -""";

    public static @NonNull String getLogoStr() {
        return """
                %s
                %s
                %s""".formatted(LINE_STR, LOGO_STR, LINE_STR);
    }

    public static @NonNull String getLineStr() {
        return LINE_STR;
    }
}
