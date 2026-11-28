package cz.zaf.earkvalidator.layers.fls.fls00_09;

import java.util.ArrayList;
import java.util.List;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.earkvalidator.AipValidationContext;
import cz.zaf.earkvalidator.eark.EarkConstants;
import cz.zaf.schema.mets_1_12_1.DivType;
import cz.zaf.schema.mets_1_12_1.DivType.Fptr;
import cz.zaf.schema.mets_1_12_1.FileType;
import cz.zaf.schema.mets_1_12_1.FileType.FLocat;
import cz.zaf.schema.mets_1_12_1.MdSecType;
import cz.zaf.schema.mets_1_12_1.MdSecType.MdRef;
import cz.zaf.schema.mets_1_12_1.MetsType.FileSec.FileGrp;
import cz.zaf.schema.mets_1_12_1.StructMapType;

/**
 * Soubor balíčku deklarovaný v METS.xml.
 *
 * Odkaz vzniká z mdRef v mets/dmdSec a mets/amdSec
 * nebo z mets/fileSec/fileGrp/file/FLocat.
 *
 * @param srcObj element METS s deklarovanými hodnotami (mdRef nebo file), pro hlášení pozice
 * @param id identifikátor elementu METS (mdSec/@ID nebo file/@ID), na který odkazují objekty PREMIS
 * @param href relativní cesta k souboru v balíčku
 * @param size deklarovaná velikost, může být null
 * @param checksumType deklarovaný algoritmus kontrolního součtu, může být null
 * @param checksum deklarovaný kontrolní součet, může být null
 */
public record MetsFileRef(Object srcObj,
		String id,
		String href,
		Long size,
		String checksumType,
		String checksum) {

	/**
	 * Vrátí soubory odkazované z fyzické strukturální mapy.
	 *
	 * @throws ZafException pokud fyzická strukturální mapa chybí nebo má neočekávaný obsah
	 */
	public static List<MetsFileRef> collect(AipValidationContext ctx) {
		List<StructMapType> structMaps = ctx.getMets().getStructMap();
		StructMapType physicalStructMap = structMaps.stream()
				.filter(sm -> EarkConstants.STRUCTMAP_TYPE_PHYSICAL.equals(sm.getTYPE()))
				.findFirst().orElse(null);
		if (physicalStructMap == null) {
			throw new ZafException(BaseCode.CHYBI_ELEMENT, "Nenalezen element mets/structMap.", ctx.formatMetsPosition(ctx.getMets()));
		}
		List<MetsFileRef> result = new ArrayList<>();
		for (DivType div : physicalStructMap.getDiv().getDiv()) {
			String label = div.getLabelValue8();
			if (EarkConstants.STRUCTMAP_LABEL_SCHEMAS.equals(label) ||
					EarkConstants.STRUCTMAP_LABEL_DOCUMENTATION.equals(label) ||
					EarkConstants.STRUCTMAP_LABEL_REPRESENTATIONS.equals(label)) {
				for (Fptr fptr : div.getFptr()) {
					FileGrp fileGrp = (FileGrp) fptr.getFILEID();
					for (FileType fileElem : fileGrp.getFile()) {
						FLocat fileRef = fileElem.getFLocat().get(0);
						result.add(new MetsFileRef(fileElem, fileElem.getID(), fileRef.getHref(),
								fileElem.getSIZE(), fileElem.getCHECKSUMTYPE(), fileElem.getCHECKSUM()));
					}
				}
			} else if (EarkConstants.STRUCTMAP_LABEL_METADATA.equals(label)) {
				for (Object dmdId : div.getDMDID()) {
					result.add(of((MdSecType) dmdId));
				}
				for (Object admId : div.getADMID()) {
					result.add(of((MdSecType) admId));
				}
			} else {
				throw new ZafException(BaseCode.CHYBNY_ELEMENT, "Neočekávaný type elementu mets/structMap/div/div, label: " + label + ".", ctx.formatMetsPosition(div));
			}
		}
		return result;
	}

	private static MetsFileRef of(MdSecType mdSec) {
		MdRef mdRef = mdSec.getMdRef();
		return new MetsFileRef(mdRef, mdSec.getID(), mdRef.getHref(),
				mdRef.getSIZE(), mdRef.getCHECKSUMTYPE(), mdRef.getCHECKSUM());
	}
}
