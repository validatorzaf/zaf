package cz.zaf.validator.ws;

import java.util.HashMap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ZafApplication {

	/**
	 * Default upload limit, same as the default package size limit
	 * of the rule dat06 (zaf.aip.max.size).
	 *
	 * Without it Spring Boot defaults apply (1 MB per file, 10 MB per request).
	 * Can be overridden in zaf-ws.yml.
	 */
	public static final String DEFAULT_MAX_UPLOAD_SIZE = "10GB";

	public static void main(String[] args) {
		var app = new SpringApplication(ZafApplication.class);
		var props = new HashMap<String, Object>();
		props.put("spring.config.name", "zaf-ws");
		props.put("spring.servlet.multipart.max-file-size", DEFAULT_MAX_UPLOAD_SIZE);
		props.put("spring.servlet.multipart.max-request-size", DEFAULT_MAX_UPLOAD_SIZE);
		app.setDefaultProperties(props);
		app.run(args);
	}

}
