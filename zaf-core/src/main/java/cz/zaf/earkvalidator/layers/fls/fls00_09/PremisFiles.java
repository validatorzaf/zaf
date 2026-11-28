package cz.zaf.earkvalidator.layers.fls.fls00_09;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.earkvalidator.AipValidationContext;
import cz.zaf.earkvalidator.eark.EarkConstants;
import cz.zaf.earkvalidator.eark.EarkCz;
import cz.zaf.premisvalidator.PremisValidationContext;
import cz.zaf.schema.mets_1_12_1.DivType;
import cz.zaf.schema.mets_1_12_1.MdSecType;
import cz.zaf.schema.mets_1_12_1.MdSecType.MdRef;
import cz.zaf.schema.premis3.PremisComplexType;
import cz.zaf.schemas.mets.MetsNS;

/**
 * Soubory PREMIS balíčku pro pravidla, která potřebují obsah více souborů
 * PREMIS najednou (fls06, fls08, fls09).
 *
 * Vnořené kontroly jednotlivých souborů PREMIS se spouští až po kontrole
 * balíčku a každá z nich vidí jen jeden soubor, proto se soubory načítají
 * zde. Načtené soubory jsou sdílené mezi pravidly v rámci jedné kontroly.
 */
public final class PremisFiles {

	public static final String PACKAGE_INFO_PATH = "metadata/preservation/" + EarkCz.PACKAGE_INFO_FILENAME;

	/**
	 * Načtený soubor PREMIS
	 *
	 * @param mdRef odkaz na soubor v METS.xml
	 * @param href cesta k souboru PREMIS v balíčku
	 * @param premisCtx kontext s načteným souborem
	 */
	public record PremisFile(MdRef mdRef, String href, PremisValidationContext premisCtx) {

		public PremisComplexType getRoot() {
			return premisCtx.getLoader().getRootObj();
		}

		public boolean isPackageInfo() {
			return PACKAGE_INFO_PATH.equals(href);
		}

		/**
		 * Pozice elementu v souboru PREMIS včetně cesty k souboru
		 */
		public String formatPosition(Object element) {
			return "Soubor: " + href + ", " + premisCtx.formatPosition(element);
		}
	}

	/**
	 * Soubory PREMIS v pořadí podle METS.xml
	 */
	private final List<PremisFile> files;

	private PremisFiles(List<PremisFile> files) {
		this.files = files;
	}

	/**
	 * Vrátí odkazy na soubory PREMIS z administrativních metadat
	 * divu Metadata fyzické strukturální mapy.
	 */
	public static List<MdRef> findRefs(AipValidationContext ctx) {
		List<MdRef> result = new ArrayList<>();
		for (DivType div : ctx.getPhysicalStructMap().getDiv().getDiv()) {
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

	/**
	 * Vrátí všechny soubory PREMIS odkazované z METS.xml.
	 *
	 * Soubory se načtou jen jednou za kontrolu balíčku. Chybějící soubory
	 * a odkazy mimo balíček přeskočí, hlásí je fls01.
	 *
	 * @throws ZafException pokud některý soubor PREMIS nelze načíst
	 */
	public static List<PremisFile> get(AipValidationContext ctx) {
		return ctx.getShared(PremisFiles.class, PremisFiles::load).files;
	}

	private static PremisFiles load(AipValidationContext ctx) {
		List<PremisFile> files = new ArrayList<>();
		for (MdRef mdRef : findRefs(ctx)) {
			Path premisPath = ctx.resolveInPackage(mdRef.getHref());
			if (premisPath != null && Files.isRegularFile(premisPath)) {
				files.add(loadFile(ctx, mdRef, premisPath));
			}
		}
		return new PremisFiles(List.copyOf(files));
	}

	private static PremisFile loadFile(AipValidationContext ctx, MdRef mdRef, Path premisPath) {
		PremisValidationContext premisCtx = new PremisValidationContext(premisPath);
		Exception error;
		try {
			if (premisCtx.getLoader().load() != null) {
				premisCtx.getLoader().loadJaxb();
				return new PremisFile(mdRef, mdRef.getHref(), premisCtx);
			}
			error = premisCtx.getLoader().getParserError();
		} catch (Exception e) {
			error = e;
		}
		throw new ZafException(BaseCode.CHYBNA_KOMPONENTA,
				"Soubor PREMIS nelze načíst: " + mdRef.getHref() + ".",
				ctx.formatMetsPosition(mdRef), error);
	}
}
