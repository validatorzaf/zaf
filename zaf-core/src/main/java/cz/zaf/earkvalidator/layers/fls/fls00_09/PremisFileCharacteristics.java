package cz.zaf.earkvalidator.layers.fls.fls00_09;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.earkvalidator.AipValidationContext;
import cz.zaf.earkvalidator.eark.PremisConstants;
import cz.zaf.premisvalidator.PremisValidationContext;
import cz.zaf.schema.mets_1_12_1.MdSecType.MdRef;
import cz.zaf.schema.premis3.File;
import cz.zaf.schema.premis3.FixityComplexType;
import cz.zaf.schema.premis3.ObjectCharacteristicsComplexType;
import cz.zaf.schema.premis3.ObjectComplexType;
import cz.zaf.schema.premis3.ObjectIdentifierComplexType;

/**
 * Kontrolní součty a velikosti souborů uvedené v souborech PREMIS balíčku.
 *
 * Objekt PREMIS typu soubor se k souboru v METS.xml váže lokálním
 * identifikátorem rovným mets/@ID (file nebo mdSec), viz CZDAX-PMP0102.
 *
 * U objektu odpovídajícího fyzickému souboru smí být uvedena jen aktuální
 * a platná metadata (CZDAX-PMP0101). Vrací se proto hodnoty ze všech
 * souborů PREMIS, starší soubory nemají výjimku.
 */
public class PremisFileCharacteristics {

	/**
	 * Hodnota nalezená v souboru PREMIS
	 *
	 * @param value hodnota
	 * @param premisHref cesta k souboru PREMIS v balíčku
	 * @param position pozice elementu v souboru PREMIS
	 */
	public record Value<T>(T value, String premisHref, String position) {
		public String formatPosition() {
			return "Soubor: " + premisHref + ", " + position;
		}
	}

	/**
	 * Načtený soubor PREMIS s charakteristikami objektů podle lokálního identifikátoru
	 */
	private record PremisSource(String href,
			PremisValidationContext premisCtx,
			Map<String, List<ObjectCharacteristicsComplexType>> characteristicsById) {
	}

	/**
	 * Soubory PREMIS v pořadí podle METS.xml
	 */
	private final List<PremisSource> sources;

	private PremisFileCharacteristics(List<PremisSource> sources) {
		this.sources = sources;
	}

	/**
	 * Načte všechny soubory PREMIS odkazované z METS.xml.
	 * Chybějící soubory přeskočí, hlásí je fls01.
	 *
	 * @throws ZafException pokud některý soubor PREMIS nelze načíst
	 */
	public static PremisFileCharacteristics load(AipValidationContext ctx) {
		List<PremisSource> sources = new ArrayList<>();
		for (MdRef mdRef : PremisPrepareRuleBase.findPremisRefs(ctx)) {
			if (Files.isRegularFile(ctx.getLoader().getAipPath().resolve(mdRef.getHref()))) {
				sources.add(loadSource(ctx, mdRef));
			}
		}
		return new PremisFileCharacteristics(sources);
	}

	private static PremisSource loadSource(AipValidationContext ctx, MdRef mdRef) {
		String href = mdRef.getHref();
		Path premisPath = ctx.getLoader().getAipPath().resolve(href);
		PremisValidationContext premisCtx = new PremisValidationContext(premisPath);
		try {
			if (premisCtx.getLoader().load() == null) {
				throw new IllegalStateException("Parsing failed", premisCtx.getLoader().getParserError());
			}
			premisCtx.getLoader().loadJaxb();
		} catch (Exception e) {
			throw new ZafException(BaseCode.CHYBNA_KOMPONENTA,
					"Soubor PREMIS nelze načíst: " + href + ".",
					ctx.formatMetsPosition(mdRef), e);
		}

		Map<String, List<ObjectCharacteristicsComplexType>> characteristicsById = new HashMap<>();
		for (ObjectComplexType obj : premisCtx.getLoader().getRootObj().getObject()) {
			if (!(obj instanceof File)) {
				continue;
			}
			File file = (File) obj;
			for (ObjectIdentifierComplexType ident : file.getObjectIdentifier()) {
				if (ident.getObjectIdentifierType() != null
						&& PremisConstants.IDENT_TYPE_LOCAL.equals(ident.getObjectIdentifierType().getValue())
						&& ident.getObjectIdentifierValue() != null) {
					characteristicsById.computeIfAbsent(ident.getObjectIdentifierValue(), k -> new ArrayList<>())
							.addAll(file.getObjectCharacteristics());
				}
			}
		}
		return new PremisSource(href, premisCtx, characteristicsById);
	}

	/**
	 * Všechny kontrolní součty objektu s daným algoritmem ze všech souborů PREMIS.
	 *
	 * @param objectId lokální identifikátor objektu (mets/@ID)
	 * @param algorithm algoritmus v libovolném tvaru (SHA-512, sha512)
	 * @return nalezené hodnoty, prázdný seznam pokud nejsou uvedeny
	 */
	public List<Value<String>> getFixity(String objectId, String algorithm) {
		String normAlg = ChecksumAlgorithms.normalize(algorithm);
		return collect(objectId, (oc, add) -> {
			for (FixityComplexType fixity : oc.getFixity()) {
				if (fixity.getMessageDigestAlgorithm() != null
						&& normAlg.equals(ChecksumAlgorithms.normalize(fixity.getMessageDigestAlgorithm().getValue()))) {
					add.accept(fixity.getMessageDigest(), fixity);
				}
			}
		});
	}

	/**
	 * Všechny velikosti objektu ze všech souborů PREMIS.
	 *
	 * @param objectId lokální identifikátor objektu (mets/@ID)
	 * @return nalezené hodnoty, prázdný seznam pokud nejsou uvedeny
	 */
	public List<Value<Long>> getSizes(String objectId) {
		return collect(objectId, (oc, add) -> {
			if (oc.getSize() != null) {
				add.accept(oc.getSize(), oc);
			}
		});
	}

	private <T> List<Value<T>> collect(String objectId,
			BiConsumer<ObjectCharacteristicsComplexType, BiConsumer<T, Object>> extractor) {
		if (objectId == null) {
			return List.of();
		}
		List<Value<T>> values = new ArrayList<>();
		for (PremisSource source : sources) {
			List<ObjectCharacteristicsComplexType> ocs = source.characteristicsById().get(objectId);
			if (ocs == null) {
				continue;
			}
			for (ObjectCharacteristicsComplexType oc : ocs) {
				extractor.accept(oc, (value, element) -> values.add(
						new Value<>(value, source.href(), source.premisCtx().formatPosition(element))));
			}
		}
		return values;
	}
}
