package cz.zaf.earkvalidator.layers.fls.fls00_09;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.earkvalidator.AipRule;
import cz.zaf.earkvalidator.AipValidationContext;
import cz.zaf.earkvalidator.eark.EarkConstants;
import cz.zaf.earkvalidator.eark.EarkCz;
import cz.zaf.premisvalidator.PremisValidationContext;
import cz.zaf.premisvalidator.RepresentationInfo;
import cz.zaf.premisvalidator.ValidatorPremisInner;
import cz.zaf.premisvalidator.profile.PremisProfile;
import cz.zaf.schema.mets_1_12_1.DivType;
import cz.zaf.schema.mets_1_12_1.MdSecType;
import cz.zaf.schema.mets_1_12_1.MdSecType.MdRef;
import cz.zaf.schema.mets_1_12_1.MetsType.FileSec.FileGrp;
import cz.zaf.schema.mets_1_12_1.StructMapType;
import cz.zaf.schemas.mets.MetsNS;

/**
 * Společný základ pravidel připravujících kontrolu souborů PREMIS.
 *
 * Prochází administrativní metadata odkazovaná z divu Metadata fyzické
 * strukturální mapy a pro každý soubor PREMIS registruje vnořenou validaci.
 * Odvozené pravidlo určí profil kontroly podle cesty k souboru.
 */
public abstract class PremisPrepareRuleBase extends AipRule {

	public static final String PACKAGE_INFO_PATH = "metadata/preservation/" + EarkCz.PACKAGE_INFO_FILENAME;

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
		for (MdRef mdRef : findPremisRefs(ctx)) {
			preparePremisValidation(mdRef.getHref());
		}
	}

	/**
	 * Vrátí odkazy na soubory PREMIS z administrativních metadat
	 * divu Metadata fyzické strukturální mapy.
	 */
	public static List<MdRef> findPremisRefs(AipValidationContext ctx) {
		List<StructMapType> structMaps = ctx.getMets().getStructMap();
		StructMapType physicalStructMap = structMaps.stream()
				.filter(sm -> EarkConstants.STRUCTMAP_TYPE_PHYSICAL.equals(sm.getTYPE()))
				.findFirst().orElse(null);
		if (physicalStructMap == null) {
			throw new ZafException(BaseCode.CHYBI_ELEMENT, "Nenalezen element mets/structMap.", ctx.formatMetsPosition(ctx.getMets()));
		}
		List<MdRef> result = new ArrayList<>();
		for (DivType div : physicalStructMap.getDiv().getDiv()) {
			if (EarkConstants.STRUCTMAP_LABEL_METADATA.equals(div.getLabelValue8())) {
				for (Object admId : div.getADMID()) {
					MdRef mdRef = ((MdSecType) admId).getMdRef();
					if (MetsNS.MDTYPE_PREMIS.equals(mdRef.getMDTYPE())) {
						result.add(mdRef);
					}
				}
			}
		}
		return result;
	}

	private void preparePremisValidation(String relativePath) {
		Path aipPath = ctx.getLoader().getAipPath();
		Path premisPath = aipPath.resolve(relativePath);

		PremisProfile profile = PACKAGE_INFO_PATH.equals(relativePath) ? getPackageInfoProfile() : PremisProfile.METADATA;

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
