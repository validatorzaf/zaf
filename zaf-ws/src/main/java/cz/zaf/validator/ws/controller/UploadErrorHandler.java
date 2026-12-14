package cz.zaf.validator.ws.controller;

import java.net.URI;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.ModelAndView;

import cz.zaf.validator.ws.config.UploadLimit;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Handling of uploads exceeding the configured size limit
 *
 * Exception is thrown when the multipart request is parsed,
 * before the request is mapped to a controller. Target (UI or REST API)
 * is therefore derived from the request path.
 */
@ControllerAdvice
public class UploadErrorHandler {

	private static final Logger log = LoggerFactory.getLogger(UploadErrorHandler.class);

	static final String HEADER_CORRELATION_ID = "X-Correlation-Id";

	static final HttpStatus CONTENT_TOO_LARGE = HttpStatus.valueOf(413);

	@Value("${zaf.ui.enabled:false}")
	private boolean uiEnabled;

	@Autowired
	private UploadLimit uploadLimit;

	@Autowired
	private MessageSource messageSource;

	@Autowired
	private LocaleResolver localeResolver;

	/**
	 * Return the upload form with error message (UI)
	 * or problem detail (REST API).
	 *
	 * Return type is resolved from the actual returned value.
	 */
	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public Object handleMaxUploadSizeExceeded(MaxUploadSizeExceededException e, HttpServletRequest request) {
		String maxSize = uploadLimit.getMaxFormatted();
		log.warn("Uploaded file is too large, path: {}, limit: {}, size: {}", request.getServletPath(), maxSize,
				request.getContentLengthLong());

		if (uiEnabled && "/upload".equals(request.getServletPath())) {
			Locale locale = localeResolver.resolveLocale(request);
			ModelAndView mav = new ModelAndView("index", CONTENT_TOO_LARGE);
			ZafUIController.addFormAttributes(mav.getModel(), uploadLimit);
			mav.addObject("errorMessage", messageSource.getMessage("upload.tooLarge",
					new Object[] { maxSize }, locale));
			return mav;
		}

		ProblemDetail problem = ProblemDetail.forStatusAndDetail(CONTENT_TOO_LARGE,
				"Uploaded file is too large. Maximum allowed size: " + maxSize);
		problem.setTitle("Content Too Large");
		// Since Spring Framework 7, type and instance (request path) are no longer filled in automatically
		problem.setType(URI.create("about:blank"));
		problem.setInstance(URI.create(request.getRequestURI()));
		var response = ResponseEntity.status(CONTENT_TOO_LARGE)
				.contentType(MediaType.APPLICATION_PROBLEM_JSON);
		String correlationId = request.getHeader(HEADER_CORRELATION_ID);
		if (correlationId != null) {
			response.header(HEADER_CORRELATION_ID, correlationId);
		}
		return response.body(problem);
	}
}
