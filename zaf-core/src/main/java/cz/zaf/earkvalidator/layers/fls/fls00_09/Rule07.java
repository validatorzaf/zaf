package cz.zaf.earkvalidator.layers.fls.fls00_09;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.commons.lang3.StringUtils;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.earkvalidator.AipRule;

/**
 * Kontrolní součty souborů odpovídají hodnotám uvedeným v METS.xml.
 *
 * Chybějící soubor, soubor jiné než deklarované velikosti a odkaz mimo
 * balíček hlásí fls01, zde se přeskočí a součet se nepočítá.
 */
public class Rule07 extends AipRule {
	public static final String CODE = "fls07";
	public static final String RULE_TEXT = "Kontrolní součty souborů odpovídají hodnotám uvedeným v METS.xml.";
	public static final String RULE_ERROR = "Kontrolní součet souboru neodpovídá hodnotě uvedené v METS.xml.";
	public static final String RULE_SOURCE = "CZDAX-PMD0103, CZDAX-PMT0314, CZDAX-PMT0415, CZDAX-PMT0520";

	public Rule07() {
		super(CODE, RULE_TEXT, RULE_ERROR, RULE_SOURCE);
	}

	@Override
	protected void evalImpl() {
		for (MetsFileRef fileRef : MetsFileRef.collect(ctx)) {
			checkFile(fileRef);
		}
	}

	private void checkFile(MetsFileRef fileRef) {
		String expected = fileRef.checksum();
		if (StringUtils.isBlank(expected)) {
			// povinnost atributu kontrolují pravidla obs16, obs24 a obs33
			return;
		}
		String checksumType = fileRef.checksumType();
		if (!ChecksumAlgorithms.isSupportedMetsType(checksumType)) {
			throw new ZafException(BaseCode.CHYBNA_HODNOTA_ATRIBUTU,
					"Nepodporovaný algoritmus kontrolního součtu: " + checksumType + ", cesta: " + fileRef.href()
							+ ", podporované: " + String.join(", ", ChecksumAlgorithms.SUPPORTED_METS_TYPES) + ".",
					ctx.formatMetsPosition(fileRef.srcObj()));
		}

		Path filePath = fileRef.resolve(ctx);
		String actual;
		try {
			if (filePath == null || !Files.isRegularFile(filePath)) {
				return;
			}
			if (fileRef.size() != null && Files.size(filePath) != fileRef.size()) {
				return;
			}
			actual = ChecksumAlgorithms.digestHex(checksumType, filePath);
		} catch (IOException e) {
			throw new ZafException(BaseCode.CHYBNA_KOMPONENTA, "Chyba IO, cesta: " + fileRef.href(), e);
		}

		if (!actual.equalsIgnoreCase(expected.trim())) {
			throw new ZafException(BaseCode.CHYBNA_KOMPONENTA,
					"Odlišný skutečný a deklarovaný kontrolní součet souboru, cesta: " + fileRef.href()
							+ ", algoritmus: " + checksumType
							+ ", skutečný: " + actual
							+ ", deklarovaný: " + expected,
					ctx.formatMetsPosition(fileRef.srcObj()));
		}
	}
}
