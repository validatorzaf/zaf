package cz.zaf.earkvalidator.layers.fls.fls00_09;

import java.util.List;

import org.apache.commons.lang3.StringUtils;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.earkvalidator.AipRule;
import cz.zaf.earkvalidator.layers.fls.fls00_09.PremisFileCharacteristics.Value;

/**
 * Kontrolní součty souboru uvedené v PREMIS odpovídají METS.xml.
 *
 * Porovnává se každá fixity s algoritmem uvedeným v mets/@CHECKSUMTYPE
 * (SHA-512, v PREMIS sha512) ve všech souborech PREMIS (CZDAX-PMP0101,
 * CZDAX-PMP0104). Fixity s jiným algoritmem se nekontroluje.
 * Shodu hodnoty v METS.xml se souborem ověřuje fls07.
 */
public class Rule08 extends AipRule {
	public static final String CODE = "fls08";
	public static final String RULE_TEXT = "Kontrolní součty souborů uvedené v PREMIS odpovídají hodnotám uvedeným v METS.xml.";
	public static final String RULE_ERROR = "Kontrolní součet souboru uvedený v PREMIS neodpovídá hodnotě uvedené v METS.xml.";
	public static final String RULE_SOURCE = "CZDAX-PMP0101, CZDAX-PMP0104";

	public Rule08() {
		super(CODE, RULE_TEXT, RULE_ERROR, RULE_SOURCE);
	}

	@Override
	protected void evalImpl() {
		List<MetsFileRef> fileRefs = MetsFileRef.collect(ctx);
		PremisFileCharacteristics premis = PremisFileCharacteristics.load(ctx);
		for (MetsFileRef fileRef : fileRefs) {
			String expected = fileRef.checksum();
			if (StringUtils.isBlank(expected) || StringUtils.isBlank(fileRef.checksumType())) {
				continue;
			}
			for (Value<String> fixity : premis.getFixity(fileRef.id(), fileRef.checksumType())) {
				String digest = fixity.value();
				if (digest == null || !digest.trim().equalsIgnoreCase(expected.trim())) {
					throw new ZafException(BaseCode.CHYBNA_HODNOTA_ELEMENTU,
							"Odlišný kontrolní součet v PREMIS a v METS.xml, cesta: " + fileRef.href()
									+ ", algoritmus: " + fileRef.checksumType()
									+ ", PREMIS: " + digest
									+ " (" + fixity.formatPosition() + ")"
									+ ", METS.xml: " + expected,
							ctx.formatMetsPosition(fileRef.srcObj()));
				}
			}
		}
	}
}
