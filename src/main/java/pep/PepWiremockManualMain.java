package pep;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.wiremock.gui.WireMockGuiExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pep.util.LogoUtil;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

public class PepWiremockManualMain {

    private static final int PORT_NUMBER = 9090;
    private static final Logger log = LoggerFactory.getLogger(PepWiremockManualMain.class);

    public static void main(String[] args) {
        log.info("\n{}",LogoUtil.getLogoStr());
        var wireMockServer = new WireMockServer(
                options()
                        .port(PORT_NUMBER)
                        .usingFilesUnderDirectory("wiremock-data")
                        .extensions(new WireMockGuiExtension())
        );

        wireMockServer.start();
        log.info(LogoUtil.getLineStr());
        log.info("WireMock Started:  http://localhost:{}",PORT_NUMBER);
        log.info("WireMock AdminGui: http://localhost:{}/__admin/gui",PORT_NUMBER);
        log.info(LogoUtil.getLineStr());
    }
}