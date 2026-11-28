package cz.zaf.earkvalidator.layers.fls.fls00_09;

import java.util.List;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.earkvalidator.AipRule;
import cz.zaf.earkvalidator.layers.fls.fls00_09.PremisFileCharacteristics.Value;

/**
 * Velikosti souboru uvedené v PREMIS odpovídají METS.xml.
 *
 * Porovnává se každá velikost ve všech souborech PREMIS
 * (CZDAX-PMP0101, CZDAX-PMP0105).
 * Shodu hodnoty v METS.xml se souborem ověřuje fls01.
 */
public class Rule09 extends AipRule {
	public static final String CODE = "fls09";
	public static final String RULE_TEXT = "Velikosti souborů uvedené v PREMIS odpovídají hodnotám uvedeným v METS.xml.";
	public static final String RULE_ERROR = "Velikost souboru uvedená v PREMIS neodpovídá hodnotě uvedené v METS.xml.";
	public static final String RULE_SOURCE = "CZDAX-PMP0101, CZDAX-PMP0105";

	public Rule09() {
		super(CODE, RULE_TEXT, RULE_ERROR, RULE_SOURCE);
	}

	@Override
	protected void evalImpl() {
		List<MetsFileRef> fileRefs = MetsFileRef.collect(ctx);
		PremisFileCharacteristics premis = PremisFileCharacteristics.load(ctx);
		for (MetsFileRef fileRef : fileRefs) {
			Long expected = fileRef.size();
			if (expected == null) {
				continue;
			}
			for (Value<Long> size : premis.getSizes(fileRef.id())) {
				if (!expected.equals(size.value())) {
					throw new ZafException(BaseCode.CHYBNA_HODNOTA_ELEMENTU,
							"Odlišná velikost souboru v PREMIS a v METS.xml, cesta: " + fileRef.href()
									+ ", PREMIS: " + size.value()
									+ " (" + size.formatPosition() + ")"
									+ ", METS.xml: " + expected,
							ctx.formatMetsPosition(fileRef.srcObj()));
				}
			}
		}
	}
}
