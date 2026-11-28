package cz.zaf.earkvalidator.layers.fls.fls00_09;

import java.nio.file.Path;

import cz.zaf.earkvalidator.AipRule;
import cz.zaf.earkvalidator.AipValidationContext;
import cz.zaf.earkvalidator.eark.EarkConstants;
import cz.zaf.premisvalidator.PremisValidationContext;
import cz.zaf.premisvalidator.RepresentationInfo;
import cz.zaf.premisvalidator.ValidatorPremisInner;
import cz.zaf.premisvalidator.profile.PremisProfile;
import cz.zaf.schema.mets_1_12_1.MdSecType.MdRef;
import cz.zaf.schema.mets_1_12_1.MetsType.FileSec.FileGrp;

/**
 * Společný základ pravidel připravujících kontrolu souborů PREMIS.
 *
 * Prochází administrativní metadata odkazovaná z divu Metadata fyzické
 * strukturální mapy a pro každý soubor PREMIS registruje vnořenou validaci.
 * Odvozené pravidlo určí profil kontroly podle cesty k souboru.
 */
public abstract class PremisPrepareRuleBase extends AipRule {

	protected PremisPrepareRuleBase(final String code,
			final String ruleText,
			final String ruleError,
			final String ruleSource) {
		super(code, ruleText, ruleError, ruleSource);
	}

	/**
	 * Profil kontroly pro PACKAGE-INFO.xml
	 */
	protected abstract PremisProfile getPackageInfoProfile();

	@Override
	public void evalImpl() {
		for (MdRef mdRef : PremisFiles.findRefs(ctx)) {
			Path premisPath = ctx.resolveInPackage(mdRef.getHref());
			// odkaz mimo balíček hlásí fls01
			if (premisPath != null) {
				preparePremisValidation(mdRef.getHref(), premisPath);
			}
		}
	}

	private void preparePremisValidation(String relativePath, Path premisPath) {
		PremisProfile profile = PremisFiles.PACKAGE_INFO_PATH.equals(relativePath) ? getPackageInfoProfile() : PremisProfile.METADATA;

		PremisValidationContext premisCtx = new PremisValidationContext(premisPath);
		// context will be deleted after finishing this rule
		final var localCtx = ctx;
		premisCtx.setRepresentationReader(repId -> {
			var fileSec = localCtx.getMets().getFileSec();
			if (fileSec != null) {
				for (FileGrp grp : fileSec.getFileGrp()) {
					if (grp.getID().equals(repId)) {
						if (grp.getUSE().startsWith(EarkConstants.USE_REPRESENTATIONS)) {
							String name = grp.getUSE().substring(EarkConstants.USE_REPRESENTATIONS.length());
							return new RepresentationInfo(repId, name, grp);
						}
					}
				}
			}
			return null;
		});
		ValidatorPremisInner<AipValidationContext> vpi = new ValidatorPremisInner<>(relativePath, premisCtx, profile);
		ctx.addInnerFileValidation(vpi, relativePath);
	}
}
