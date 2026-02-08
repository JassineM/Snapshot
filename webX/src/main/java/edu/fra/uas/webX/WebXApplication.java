package edu.fra.uas.webX;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.WebApplicationType;
import java.util.Arrays;

@SpringBootApplication
public class WebXApplication {

	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(WebXApplication.class);
		// Enable CLI-only mode when started with: --webx.cli=true
		String cliFlag = System.getProperty("webx.cli", System.getenv("WEBX_CLI_ONLY"));
		boolean cliArg = Arrays.stream(args).anyMatch(a -> a.equalsIgnoreCase("--webx.cli=true")
			|| a.equalsIgnoreCase("--spring.main.web-application-type=none"));
		if ((cliFlag != null && cliFlag.equalsIgnoreCase("true")) || cliArg) {
			app.setWebApplicationType(WebApplicationType.NONE);
			System.out.println("[INFO] Starting in CLI-only mode (no web server)");
		}
		app.run(args);
	}

}
