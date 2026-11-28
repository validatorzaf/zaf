package cz.zaf.earkvalidator;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import javax.xml.stream.Location;

import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Element;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.common.result.ValidationResult;
import cz.zaf.common.validation.BaseValidationContext;
import cz.zaf.common.validation.InnerFileValidator;
import cz.zaf.earkvalidator.eark.EarkConstants;
import cz.zaf.schema.mets_1_12_1.Mets;
import cz.zaf.schema.mets_1_12_1.StructMapType;
import jakarta.xml.bind.annotation.XmlType;

public class AipValidationContext extends BaseValidationContext {
	
	/**
	 * AIP loader
	 */
	private AipLoader aipLoader;
	
	private Element metsRootElement = null;
	
	private List<InnerValidatorRequest> innerValidators = new ArrayList<>();

	/**
	 * Hodnoty sdílené mezi pravidly, viz {@link #getShared(Class, Function)}
	 */
	private final Map<Class<?>, Object> sharedValues = new HashMap<>();

	public static class InnerValidatorRequest {
		final InnerFileValidator<AipValidationContext> innerValidator;
		final String innerFilePath;
		
		public InnerValidatorRequest(InnerFileValidator<AipValidationContext> innerValidator, String innerFilePath) {
			this.innerValidator = innerValidator;
			this.innerFilePath = innerFilePath;
		}

		public InnerFileValidator<AipValidationContext> getInnerValidator() {
			return innerValidator;
		}

		public String getInnerFilePath() {
			return innerFilePath;
		}
		
	};

	public AipValidationContext(final AipLoader aipLoader, 
			final List<String> excludeChecks) {
		super(excludeChecks);
		this.aipLoader = aipLoader;
	}

	@Override
	public ValidationResult getValidationResult() {
		return aipLoader.getResult();
	}

	public AipLoader getLoader() {
		return aipLoader;
	}

	public Element getMetsRootElement() {
		return metsRootElement;
	}
	public void setMetsRootElement(Element metsRootElement) {
		this.metsRootElement = metsRootElement;
	}

	public Mets getMets() {
		return aipLoader.getMets();
	}

	/**
	 * Vrátí fyzickou strukturální mapu (mets/structMap/@TYPE=PHYSICAL).
	 *
	 * @throws ZafException pokud fyzická strukturální mapa chybí
	 */
	public StructMapType getPhysicalStructMap() {
		Mets mets = getMets();
		return mets.getStructMap().stream()
				.filter(sm -> EarkConstants.STRUCTMAP_TYPE_PHYSICAL.equals(sm.getTYPE()))
				.findFirst()
				.orElseThrow(() -> new ZafException(BaseCode.CHYBI_ELEMENT, "Nenalezen element mets/structMap.", formatMetsPosition(mets)));
	}

	/**
	 * Převede relativní cestu z METS.xml na cestu v balíčku.
	 *
	 * Cesta, která po normalizaci vede mimo adresář balíčku (absolutní cesta,
	 * použití ..), se nevyhodnocuje. Takovou cestu hlásí fls01, ostatní
	 * pravidla ji přeskočí.
	 *
	 * @param href relativní cesta k souboru v balíčku
	 * @return cesta k souboru nebo null, pokud vede mimo balíček
	 */
	public Path resolveInPackage(String href) {
		if (href == null) {
			return null;
		}
		Path aipPath = aipLoader.getAipPath().toAbsolutePath().normalize();
		Path filePath;
		try {
			filePath = aipPath.resolve(href).normalize();
		} catch (InvalidPathException e) {
			return null;
		}
		if (!filePath.startsWith(aipPath)) {
			return null;
		}
		return filePath;
	}

	/**
	 * Vrátí sdílenou hodnotu pro více pravidel, při prvním použití ji vytvoří.
	 *
	 * Slouží pro data, jejichž příprava je nákladná (např. načtené soubory PREMIS).
	 * Pokud vytvoření selže výjimkou, hodnota se neuloží.
	 *
	 * @param type typ hodnoty, slouží jako klíč
	 * @param factory vytvoření hodnoty
	 */
	public <T> T getShared(Class<T> type, Function<AipValidationContext, T> factory) {
		Object value = sharedValues.get(type);
		if (value == null) {
			value = factory.apply(this);
			sharedValues.put(type, value);
		}
		return type.cast(value);
	}

	public String formatMetsPosition(Object object) {
		Location loc = aipLoader.getMetsLocation(object);
		StringBuilder sb = new StringBuilder(); 
		if(loc!=null) {
			if(loc.getLineNumber()>0) {
				sb.append("Řádek ").append(loc.getLineNumber());
			}
			if(loc.getColumnNumber()>0) {
				sb.append(":").append(loc.getColumnNumber());
			}			
		}

		// vypis elementu
		boolean elementFound = false;
		Class<?> clazz = object.getClass();
		if(clazz.isAnnotationPresent(XmlType.class)) {			
			XmlType xmlType = clazz.getAnnotation(XmlType.class);
			String name = xmlType.name();
			if(StringUtils.isNotBlank(name)) {
				if (sb.length() > 0) {
					sb.append(", ");
				}
				sb.append("element: <").append(name).append(">");
				elementFound = true;
			}
		}
		if(!elementFound) {
			if(sb.length()>0) {
				sb.append(", ");
			}			
			sb.append("objekt: ");
			sb.append(object.getClass().getSimpleName());
		}
		return sb.toString();
	}

    /**
     * Allow to add next validator
     * @param innerFileValidator
     * @param innerFilePath
     */
	public void addInnerFileValidation(InnerFileValidator<AipValidationContext> innerFileValidator, String innerFilePath) {
		innerValidators.add(new InnerValidatorRequest(innerFileValidator, innerFilePath));
	}

	/**
	 * @return the innerValidators
	 */
	public List<InnerValidatorRequest > getInnerValidators() {
		return innerValidators;
	}
}
