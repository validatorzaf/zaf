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
		// Read (and discard) the rest of a rejected upload, otherwise Tomcat
		// closes the connection and the client does not receive the response
		// with error 413 (Content Too Large)
		props.put("server.tomcat.max-swallow-size", "-1");
		// Keep the JSON property order of the REST API (declaration order, as with Jackson 2);
		// Jackson 3 sorts properties alphabetically by default
		props.put("spring.jackson.mapper.sort-properties-alphabetically", "false");
		// OpenAPI description and Swagger UI are part of the service; set explicitly,
		// otherwise springdoc warns at startup that they are enabled by default
		props.put("springdoc.api-docs.enabled", "true");
		props.put("springdoc.swagger-ui.enabled", "true");
		app.setDefaultProperties(props);
		app.run(args);
	}

}
