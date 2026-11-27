package cz.zaf.validator.ws.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.web.servlet.MultipartProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.unit.DataSize;

import cz.zaf.common.FileOps;

/**
 * Effective limit of the uploaded file
 *
 * Limit is derived from spring.servlet.multipart.max-file-size
 * and spring.servlet.multipart.max-request-size.
 */
@Component
public class UploadLimit {

	@Autowired
	private MultipartProperties multipartProperties;

	/**
	 * Return maximal size of uploaded file in bytes
	 *
	 * @return maximal size or -1 if size is not limited
	 */
	public long getMaxBytes() {
		long fileLimit = toBytes(multipartProperties.getMaxFileSize());
		long requestLimit = toBytes(multipartProperties.getMaxRequestSize());
		if (fileLimit < 0) {
			return requestLimit;
		}
		if (requestLimit < 0) {
			return fileLimit;
		}
		return Math.min(fileLimit, requestLimit);
	}

	/**
	 * Return user friendly maximal size of uploaded file
	 *
	 * @return formatted size or null if size is not limited
	 */
	public String getMaxFormatted() {
		long maxBytes = getMaxBytes();
		return maxBytes < 0 ? null : FileOps.formatSize(maxBytes);
	}

	private static long toBytes(DataSize size) {
		if (size == null || size.isNegative()) {
			return -1;
		}
		return size.toBytes();
	}
}
