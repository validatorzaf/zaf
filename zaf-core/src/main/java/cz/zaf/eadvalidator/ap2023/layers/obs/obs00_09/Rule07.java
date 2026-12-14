package cz.zaf.eadvalidator.ap2023.layers.obs.obs00_09;


import java.util.List;

import org.apache.commons.collections4.CollectionUtils;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.eadvalidator.ap2023.Ap2023Constants;
import cz.zaf.eadvalidator.ap2023.EadRule;
import cz.zaf.schema.ead3.Date;
import cz.zaf.schema.ead3.Ead;
import cz.zaf.schema.ead3.Filedesc;
import cz.zaf.schema.ead3.Publicationstmt;

public class Rule07 extends EadRule {
	
	static final public String CODE = "obs7";
	static final public String RULE_TEXT = "Element <publicationstmt> obsahuje právě jeden element <date> s atributem \"localtype\" o hodnotě \"RELEASE_DATE_PLACE\". Tento element <date> obsahuje neprázdnou hodnotu.";
	static final public String RULE_ERROR = "Element <publicationstmt> neobsahuje právě jeden element <date> s atributem \"localtype\" o hodnotě \"RELEASE_DATE_PLACE\". Případně je tento element <date> prázdný.";
	static final public String RULE_SOURCE = "Část 4.1.2 profilu EAD3 MV ČR"; 
	
	public Rule07() {
		super(CODE, RULE_TEXT, RULE_ERROR, RULE_SOURCE);
	}

	@Override
	protected void evalImpl() {
		Ead ead = ctx.getEad();
		// must exist / ze schematu
		Filedesc fileDesc = ead.getControl().getFiledesc();
		Publicationstmt publStmt = fileDesc.getPublicationstmt();
		if(publStmt==null) {
			throw new ZafException(BaseCode.CHYBI_ELEMENT, "Chybi element.", ctx.formatEadPosition(fileDesc));
		}
		List<Object> pdas = publStmt.getPublisherOrDateOrAddress();
		if(CollectionUtils.isEmpty(pdas)) {
			throw new ZafException(BaseCode.CHYBI_ELEMENT, "Chybi element.", ctx.formatEadPosition(publStmt));
		}
		Date found = null;
		for(Object pda: pdas) {
			if(pda instanceof Date) {
				Date date = (Date)pda;
				if(Ap2023Constants.LOCALTYPE_RELEASE_DATE_PLACE.equals(date.getLocaltype())) {
					if(found!=null) {
						throw new ZafException(BaseCode.DUPLICITA, "Duplicitní element.", ctx.formatEadPosition(date));
					}
					found = date;
					ctx.markValidatedAttribute(date, "localtype");
					ctx.markValidatedContent(date);
					DateTextValue.check(ctx, date);
				}
			}
		}
		if(found==null) {
			throw new ZafException(BaseCode.CHYBI_ELEMENT, "Chybi element.", ctx.formatEadPosition(publStmt));
		}
	}
}
