package cz.zaf.earkvalidator.layers.fls.fls00_09;

import java.nio.file.Path;
import java.util.List;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.eadvalidator.ap2023.EadLoader;
import cz.zaf.eadvalidator.ap2023.ValidatorEadInner;
import cz.zaf.eadvalidator.ap2023.profile.AP2023Profile;
import cz.zaf.earkvalidator.AipRule;
import cz.zaf.earkvalidator.AipValidationContext;
import cz.zaf.earkvalidator.eark.EarkConstants;
import cz.zaf.earkvalidator.eark.EarkCz;
import cz.zaf.schema.mets_1_12_1.DivType;
import cz.zaf.schema.mets_1_12_1.MdSecType;
import cz.zaf.schema.mets_1_12_1.MdSecType.MdRef;
import cz.zaf.schema.mets_1_12_1.StructMapType;
import cz.zaf.schemas.mets.MetsNS;

/**
 * Příprava kontroly souborů EAD.
 *
 * Profil kontroly se určí podle dmdSec/@GROUPID:
 * INHERENT - inherentní popis, CONTEXTUAL - kontextuální archivní popis.
 */
public class Rule05 extends AipRule {
	public static final String CODE = "fls05";
	public static final String RULE_TEXT = "Lze zahájit kontroly správnosti souborů ve formátu EAD.";
	public static final String RULE_ERROR = "Nepodařilo se připravit kontrolu souborů ve formátu EAD.";
	public static final String RULE_SOURCE = "CZDAX-PMD0202";

	public Rule05() {
		super(CODE, RULE_TEXT, RULE_ERROR, RULE_SOURCE);
	}

	@Override
	public void evalImpl() {
		List<StructMapType> structMaps = ctx.getMets().getStructMap();
		StructMapType physicalStructMap = structMaps.stream().filter(sm -> EarkConstants.STRUCTMAP_TYPE_PHYSICAL.equals(sm.getTYPE())).findFirst().orElse(null);
		if(physicalStructMap==null) {
			throw new ZafException(BaseCode.CHYBI_ELEMENT, "Nenalezen element mets/structMap.", ctx.formatMetsPosition(ctx.getMets()));
		}
		List<DivType> divs = physicalStructMap.getDiv().getDiv();
		for(DivType div: divs) {
			String label = div.getLabelValue8();
			if(EarkConstants.STRUCTMAP_LABEL_METADATA.equals(label)) {
				for(Object dmdId: div.getDMDID()) {
					MdSecType mdSec = (MdSecType) dmdId;
					MdRef mdRef = mdSec.getMdRef();
					if(MetsNS.MDTYPE_EAD.equals(mdRef.getMDTYPE())) {
						prepareEadValidation(mdRef.getHref(), getProfile(mdSec));
					}
				}
			}
		}
	}

	private AP2023Profile getProfile(MdSecType mdSec) {
		String groupId = mdSec.getGROUPID();
		if(EarkCz.GROUPID_INHERENT.equals(groupId)) {
			return AP2023Profile.EARK_INHERENT_DESC;
		}
		if(EarkCz.GROUPID_CONTEXTUAL.equals(groupId)) {
			return AP2023Profile.EARK_CONTEXTUAL_DESC;
		}
		// hodnotu GROUPID kontroluje obs14
		throw new ZafException(BaseCode.CHYBNA_HODNOTA_ATRIBUTU, "Nelze určit typ popisu, mets/dmdSec/@GROUPID: "+groupId+".", ctx.formatMetsPosition(mdSec));
	}

	private void prepareEadValidation(String relativePath, AP2023Profile profile) {
		Path aipPath = ctx.getLoader().getAipPath();
		Path eadPath = aipPath.resolve(relativePath);

		EadLoader eadLoader = new EadLoader(eadPath, ctx.getValidationResult());
		ValidatorEadInner<AipValidationContext> vpi = new ValidatorEadInner<>(relativePath, eadLoader, profile);
		this.ctx.addInnerFileValidation(vpi, relativePath);
	}

}
