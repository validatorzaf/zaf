package cz.zaf.earkvalidator.layers.fls.fls00_09;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.earkvalidator.AipRule;
import cz.zaf.earkvalidator.eark.EarkCz;
import cz.zaf.earkvalidator.eark.PremisConstants;
import cz.zaf.premisvalidator.PremisValidationContext;
import cz.zaf.schema.mets_1_12_1.MdSecType;
import cz.zaf.schema.mets_1_12_1.MdSecType.MdRef;
import cz.zaf.schema.premis3.AgentComplexType;
import cz.zaf.schema.premis3.EventComplexType;
import cz.zaf.schema.premis3.File;
import cz.zaf.schema.premis3.LinkingAgentIdentifierComplexType;
import cz.zaf.schema.premis3.LinkingObjectIdentifierComplexType;
import cz.zaf.schema.premis3.ObjectComplexType;
import cz.zaf.schema.premis3.ObjectIdentifierComplexType;
import cz.zaf.schema.premis3.StringPlusAuthority;

/**
 * Kontrola zdokumentování vzniku kontextuálního archivního popisu
 * ve změnovém balíčku (CZDAP-IPM0002).
 *
 * Pro každý dmdSec s GROUPID=CONTEXTUAL musí v některém souboru PREMIS
 * balíčku (mimo PACKAGE-INFO.xml) existovat:
 * - objekt typu soubor s lokálním identifikátorem rovným ID dmdSec,
 * - událost cre odkazující na tento objekt v roli out,
 * - v této události odkaz v roli imp na agenta typu sof.
 *
 * Pravidlo načítá soubory PREMIS samostatně, protože vnořené kontroly
 * jednotlivých souborů PREMIS (fls04) se spouští až po kontrole balíčku
 * a každá z nich vidí jen jeden soubor.
 */
public class Rule06 extends AipRule {
	public static final String CODE = "fls06";
	public static final String RULE_TEXT = "Vznik každého kontextuálního archivního popisu ve změnovém balíčku je zdokumentován událostí v souboru PREMIS.";
	public static final String RULE_ERROR = "Vznik kontextuálního archivního popisu není správně zdokumentován.";
	public static final String RULE_SOURCE = "CZDAP-IPM0002, CZDAX-PMP0303, CZDAX-PMP0304";

	/**
	 * Událost vzniku nalezená v konkrétním souboru PREMIS
	 */
	private static class CreEvent {
		final String premisPath;
		final PremisValidationContext premisCtx;
		final EventComplexType event;

		CreEvent(String premisPath, PremisValidationContext premisCtx, EventComplexType event) {
			this.premisPath = premisPath;
			this.premisCtx = premisCtx;
			this.event = event;
		}

		String formatPosition(Object obj) {
			return "Soubor: " + premisPath + ", " + premisCtx.formatPosition(obj);
		}
	}

	public Rule06() {
		super(CODE, RULE_TEXT, RULE_ERROR, RULE_SOURCE);
	}

	@Override
	protected void evalImpl() {
		List<MdSecType> contextualDmdSecs = new ArrayList<>();
		for (MdSecType dmdSec : ctx.getMets().getDmdSec()) {
			if (EarkCz.GROUPID_CONTEXTUAL.equals(dmdSec.getGROUPID())) {
				contextualDmdSecs.add(dmdSec);
			}
		}
		if (contextualDmdSecs.isEmpty()) {
			return;
		}

		// události vzniku podle ID výstupního objektu
		Map<String, List<CreEvent>> creEventsByObjectId = new HashMap<>();
		for (MdRef mdRef : PremisPrepareRuleBase.findPremisRefs(ctx)) {
			String href = mdRef.getHref();
			if (PremisPrepareRuleBase.PACKAGE_INFO_PATH.equals(href)) {
				continue;
			}
			PremisValidationContext premisCtx = loadPremis(mdRef, href);
			for (EventComplexType event : premisCtx.getLoader().getRootObj().getEvent()) {
				if (!PremisConstants.EVENT_TYPE_CRE.equals(getValue(event.getEventType()))) {
					continue;
				}
				for (LinkingObjectIdentifierComplexType objRef : event.getLinkingObjectIdentifier()) {
					if (PremisConstants.IDENT_TYPE_LOCAL.equals(getValue(objRef.getLinkingObjectIdentifierType()))
							&& hasRole(objRef.getLinkingObjectRole(), PremisConstants.ROLE_OUT)) {
						creEventsByObjectId.computeIfAbsent(objRef.getLinkingObjectIdentifierValue(), k -> new ArrayList<>())
								.add(new CreEvent(href, premisCtx, event));
					}
				}
			}
		}

		for (MdSecType dmdSec : contextualDmdSecs) {
			String dmdId = dmdSec.getID();
			List<CreEvent> creEvents = creEventsByObjectId.get(dmdId);
			if (creEvents == null) {
				throw new ZafException(BaseCode.CHYBI_ELEMENT,
						"Pro kontextuální archivní popis (dmdSec ID: " + dmdId + ") nebyla v souborech PREMIS nalezena událost "
								+ PremisConstants.EVENT_TYPE_CRE + " s odkazem na objekt v roli " + PremisConstants.ROLE_OUT + ".",
						ctx.formatMetsPosition(dmdSec));
			}
			for (CreEvent creEvent : creEvents) {
				checkFileObject(creEvent, dmdId);
				checkSoftwareAgent(creEvent);
			}
		}
	}

	private PremisValidationContext loadPremis(MdRef mdRef, String href) {
		Path premisPath = ctx.getLoader().getAipPath().resolve(href);
		PremisValidationContext premisCtx = new PremisValidationContext(premisPath);
		try {
			if (premisCtx.getLoader().load() == null) {
				throw new IllegalStateException("Parsing failed", premisCtx.getLoader().getParserError());
			}
			premisCtx.getLoader().loadJaxb();
		} catch (Exception e) {
			throw new ZafException(BaseCode.CHYBNA_KOMPONENTA,
					"Soubor PREMIS nelze načíst, nelze ověřit vznik kontextuálního archivního popisu: " + href + ".",
					ctx.formatMetsPosition(mdRef), e);
		}
		return premisCtx;
	}

	/**
	 * Výstupem události musí být objekt typu soubor popsaný ve stejném souboru PREMIS.
	 */
	private void checkFileObject(CreEvent creEvent, String dmdId) {
		for (ObjectComplexType obj : creEvent.premisCtx.getLoader().getRootObj().getObject()) {
			if (obj instanceof File) {
				for (ObjectIdentifierComplexType ident : ((File) obj).getObjectIdentifier()) {
					if (PremisConstants.IDENT_TYPE_LOCAL.equals(getValue(ident.getObjectIdentifierType()))
							&& dmdId.equals(ident.getObjectIdentifierValue())) {
						return;
					}
				}
			}
		}
		throw new ZafException(BaseCode.CHYBI_ELEMENT,
				"Nenalezen objekt typu soubor s lokálním identifikátorem " + dmdId + ".",
				creEvent.formatPosition(creEvent.event));
	}

	/**
	 * Událost musí uvádět software, kterým soubor vznikl (role imp, agent typu sof).
	 */
	private void checkSoftwareAgent(CreEvent creEvent) {
		boolean found = false;
		for (LinkingAgentIdentifierComplexType agentRef : creEvent.event.getLinkingAgentIdentifier()) {
			if (!hasRole(agentRef.getLinkingAgentRole(), PremisConstants.ROLE_IMP)) {
				continue;
			}
			if (!PremisConstants.IDENT_TYPE_LOCAL.equals(getValue(agentRef.getLinkingAgentIdentifierType()))) {
				throw new ZafException(BaseCode.CHYBNA_HODNOTA_ELEMENTU,
						"Nenalezen element linkingAgentIdentifier/linkingAgentIdentifierType=local.",
						creEvent.formatPosition(agentRef));
			}
			String agentId = agentRef.getLinkingAgentIdentifierValue();
			AgentComplexType agent = creEvent.premisCtx.getAgentById(PremisConstants.IDENT_TYPE_LOCAL, agentId);
			if (agent == null) {
				throw new ZafException(BaseCode.CHYBNA_HODNOTA_ELEMENTU,
						"Nenalezen agent: " + agentId + ".", creEvent.formatPosition(agentRef));
			}
			if (!PremisConstants.AGENT_TYPE_SOFTWARE.equals(getValue(agent.getAgentType()))) {
				throw new ZafException(BaseCode.CHYBNA_HODNOTA_ELEMENTU,
						"Agent: " + agentId + " není typu software.", creEvent.formatPosition(agentRef));
			}
			found = true;
		}
		if (!found) {
			throw new ZafException(BaseCode.CHYBI_ELEMENT,
					"Nenalezen element event/linkingAgentIdentifier/linkingAgentRole=" + PremisConstants.ROLE_IMP + ".",
					creEvent.formatPosition(creEvent.event));
		}
	}

	private static boolean hasRole(List<StringPlusAuthority> roles, String role) {
		for (StringPlusAuthority r : roles) {
			if (role.equals(getValue(r))) {
				return true;
			}
		}
		return false;
	}

	private static String getValue(StringPlusAuthority spa) {
		return spa == null ? null : spa.getValue();
	}
}
