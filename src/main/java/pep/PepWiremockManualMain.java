package pep;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.wiremock.gui.WireMockGuiExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pep.util.ConfigUtil;
import pep.util.HelpPrintUtil;
import pep.util.JarDirUtil;
import pep.util.LogoUtil;

public class PepWiremockManualMain {

    static {
        System.setProperty("LOG_DIR", JarDirUtil.getJarDir().resolve("logs").toString());
    }

    private static final Logger log = LoggerFactory.getLogger(PepWiremockManualMain.class);


    static void main(String[] args) {

        log.info("\n{}", LogoUtil.getLogoStr());
        log.info("\n{}", HelpPrintUtil.getHelpStr());
        log.info(LogoUtil.getLineStr());

        log.info("doConfig:");
        final var port = ConfigUtil.getPort(args);
        final var bindAddress = ConfigUtil.getBindAddress(args);
        final var usingFilesUnderDirectory = JarDirUtil.resolveAbsolutePathAsString(ConfigUtil.getUsingFilesUnderDirectory(args));
        final var extension = new WireMockGuiExtension();
        log.info("- Port: {}", port);
        log.info("- Extension: {}", extension.getClass().getSimpleName());
        log.info("- BindAddress: {}", bindAddress);
        log.info("- UsingFilesUnderDirectory: {}", usingFilesUnderDirectory);
        log.info(LogoUtil.getLineStr());

        ConfigUtil.doMakeDir(usingFilesUnderDirectory);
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
        log.info("- WireMock curl to save stub: curl -X POST http://localhost:{}/__admin/mappings/save", wireMockServer.port());
        log.info(LogoUtil.getLineStr());
    }
}