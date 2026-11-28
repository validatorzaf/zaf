package cz.zaf.earkvalidator.layers.fls.fls00_09;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.earkvalidator.AipRule;

public class Rule01 extends AipRule {
	public static final String CODE = "fls01";
	public static final String RULE_TEXT = "V balíčku jsou k dispozici všechny soubory uvedené v METS.xml.";
	public static final String RULE_ERROR = "Chybí deklarovaný soubor.";
	public static final String RULE_SOURCE = "CZDAX-PPR0307";

	public Rule01() {
		super(CODE, RULE_TEXT, RULE_ERROR, RULE_SOURCE);
	}

	@Override
	public void evalImpl() {
		// check existence of files from the package
		// iterate PHYSICAL structure map and read all linked files
		for (MetsFileRef fileRef : MetsFileRef.collect(ctx)) {
			checkFile(fileRef);
		}
	}

	private void checkFile(MetsFileRef fileRef) {
		Path filePath = fileRef.resolve(ctx);
		// odkaz mimo balíček ostatní pravidla přeskočí, hlásí se zde
		if(filePath==null) {
			throw new ZafException(BaseCode.CHYBNA_HODNOTA_ATRIBUTU, "Cesta k souboru vede mimo balíček: "+fileRef.href(),
					ctx.formatMetsPosition(fileRef.srcObj()));
		}
		// check existence of the file
		if(!Files.isRegularFile(filePath)) {
			throw new ZafException(BaseCode.CHYBI_KOMPONENTA, "Nenalezen soubor: "+fileRef.href(),
					ctx.formatMetsPosition(fileRef.srcObj()));
		}
		Long expectedSize = fileRef.size();
		if(expectedSize!=null) {
			try {
				long realSize = Files.size(filePath);
				if(realSize!=expectedSize) {
					throw new ZafException(BaseCode.CHYBNA_KOMPONENTA, "Odlišná skutečná a deklarovaná velikost souboru, cesta: "+fileRef.href() + ", skutečná: " + realSize + ", deklarovaná: " + expectedSize,
							ctx.formatMetsPosition(fileRef.srcObj()));
				}
			} catch (IOException e) {
				throw new ZafException(BaseCode.CHYBNA_KOMPONENTA, "Chyba IO, cesta: "+fileRef.href(), e);
			}
		}
		// kontrolní součet ověřuje fls07
	}

}
