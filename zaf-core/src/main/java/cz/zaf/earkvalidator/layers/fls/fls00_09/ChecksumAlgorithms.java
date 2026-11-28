package cz.zaf.earkvalidator.layers.fls.fls00_09;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.List;

import org.apache.commons.codec.digest.DigestUtils;

import cz.zaf.schemas.mets.MetsNS;

/**
 * Algoritmy kontrolních součtů souborů balíčku.
 *
 * METS uvádí algoritmus v atributu CHECKSUMTYPE (např. SHA-512),
 * PREMIS v messageDigestAlgorithm podle slovníku LOC
 * cryptographicHashFunctions (např. sha512). Názvy se porovnávají
 * v normalizovaném tvaru: malá písmena bez pomlček.
 */
public final class ChecksumAlgorithms {

	/**
	 * Podporované hodnoty mets/@CHECKSUMTYPE. Shodují se s názvy
	 * algoritmů v java.security.MessageDigest.
	 */
	public static final List<String> SUPPORTED_METS_TYPES = List.of("MD5", "SHA-1", "SHA-256", "SHA-384", MetsNS.CHECKSUMTYPE_SHA_512);

	private ChecksumAlgorithms() {
	}

	/**
	 * Normalizovaný název algoritmu, např. SHA-512 i sha512 dají sha512.
	 */
	public static String normalize(String algorithm) {
		if (algorithm == null) {
			return null;
		}
		return algorithm.trim().toLowerCase(Locale.ROOT).replace("-", "");
	}

	public static boolean isSupportedMetsType(String checksumType) {
		return checksumType != null && SUPPORTED_METS_TYPES.contains(checksumType);
	}

	/**
	 * Spočte kontrolní součet souboru, soubor čte proudově.
	 *
	 * @param checksumType podporovaná hodnota mets/@CHECKSUMTYPE
	 * @return kontrolní součet v hex tvaru (malá písmena)
	 */
	public static String digestHex(String checksumType, Path file) throws IOException {
		try (InputStream is = Files.newInputStream(file)) {
			return new DigestUtils(checksumType).digestAsHex(is);
		}
	}
}
