package cz.zaf.eadvalidator.ap2023.layers.ns.ns00_09;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Element;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.common.xml.PositionalXMLReader;
import cz.zaf.eadvalidator.ap2023.EadRule;
import cz.zaf.eadvalidator.ap2023.profile.ProfileRevision;
import cz.zaf.schemas.cam.CamNS;
import cz.zaf.schemas.cam.CamNSv2;

public class Rule03 extends EadRule {
	static final public String CODE = "ns3";

	public Rule03() {
        super(CODE,
                "Element <ead:ead> má atribut \"xmlns:cam\" o hodnotě \"http://cam.tacr.cz/2019\" nebo \"http://cam.tacr.cz/2025\" (profily od května 2026).",
                "Umístění schématu systému CAM je popsáno chybně.",
                "Část 1.4 profilu EAD3 MV ČR");
	}

	@Override
	protected void evalImpl() {
		Element eadRoot = ctx.getRootElement();

		@SuppressWarnings("unchecked")
		Map<String, String> nsMapping = (Map<String, String>) eadRoot.getUserData(PositionalXMLReader.NS_MAPPING);
		String value = (nsMapping!=null)?nsMapping.get("cam"):null;
		if(StringUtils.isEmpty(value)) {
			throw new ZafException(BaseCode.CHYBI_ATRIBUT, "Nenalezen platný atribut xmlns:cam");
		}

		ctx.markValidatedAttributeDom(eadRoot, "xmlns:cam");

		// For profile CZ_EAD3_PROFILE_20260501 and newer, allow both CAM v1 and v2
		if(ctx.isProfileRevisionAtLeast(ProfileRevision.CZ_EAD3_PROFILE_20260501)) {
			if(!CamNS.NS_CAM.equals(value) && !CamNSv2.NS_CAM.equals(value)) {
				throw new ZafException(BaseCode.CHYBI_HODNOTA_ATRIBUTU, "Chybná hodnota xmlns:cam: "+value);
			}
			return;
		}

		if(!CamNS.NS_CAM.equals(value)) {
			throw new ZafException(BaseCode.CHYBI_HODNOTA_ATRIBUTU, "Chybná hodnota xmlns:cam: "+value);
		}
	}
}
