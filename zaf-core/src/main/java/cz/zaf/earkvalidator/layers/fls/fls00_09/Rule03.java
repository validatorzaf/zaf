package cz.zaf.earkvalidator.layers.fls.fls00_09;

import cz.zaf.premisvalidator.profile.PremisProfile;

public class Rule03 extends PremisPrepareRuleBase {
	public static final String CODE = "fls03";
	public static final String RULE_TEXT = "Lze zahájit kontroly správnosti souborů ve formátu PREMIS.";
	public static final String RULE_ERROR = "Nepodařilo se připravit kontrolu souborů ve formátu PREMIS.";
	public static final String RULE_SOURCE = "CZDAX-PMD0201";

	public Rule03() {
		super(CODE, RULE_TEXT, RULE_ERROR, RULE_SOURCE);
	}

	@Override
	protected PremisProfile getPackageInfoProfile() {
		return PremisProfile.PACKAGE_INFO;
	}
}
