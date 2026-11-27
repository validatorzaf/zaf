package cz.zaf.earkvalidator.layers.fls.fls00_09;

import cz.zaf.premisvalidator.profile.PremisProfile;

/**
 * Příprava kontroly souborů PREMIS ve změnovém balíčku.
 *
 * PACKAGE-INFO.xml se kontroluje profilem pro změnový balíček,
 * ostatní soubory PREMIS (např. PREMIS.xml s událostí vzniku
 * kontextuálního popisu, CZDAP-IPM0002) profilem pro metadata.
 */
public class Rule04 extends PremisPrepareRuleBase {
	public static final String CODE = "fls04";
	public static final String RULE_TEXT = "Lze zahájit kontroly správnosti souborů ve formátu PREMIS ve změnovém balíčku.";
	public static final String RULE_ERROR = "Nepodařilo se připravit kontrolu souborů ve formátu PREMIS.";
	public static final String RULE_SOURCE = "CZDAX-PMD0201, CZDAP-IPF0201";

	public Rule04() {
		super(CODE, RULE_TEXT, RULE_ERROR, RULE_SOURCE);
	}

	@Override
	protected PremisProfile getPackageInfoProfile() {
		return PremisProfile.PACKAGE_INFO_CHANGE;
	}
}
