package cz.zaf.eadvalidator.ap2023.layers.obs.obs00_09;

import java.io.Serializable;

import org.apache.commons.lang3.StringUtils;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.eadvalidator.ap2023.EadValidationContext;
import cz.zaf.schema.ead3.Date;
import jakarta.xml.bind.JAXBElement;

/**
 * Kontrola hodnoty elementu &lt;date&gt; v &lt;publicationstmt&gt; (obs7, obs8, obs9):
 * element obsahuje neprázdný text a žádný vnořený element.
 */
final class DateTextValue {

	private DateTextValue() {
	}

	static void check(EadValidationContext ctx, Date date) {
		StringBuilder text = new StringBuilder();
		for (Serializable item : date.getContent()) {
			if (item instanceof String str) {
				text.append(str);
			} else {
				throw new ZafException(BaseCode.CHYBNA_HODNOTA_ELEMENTU,
						"Chybná hodnota elementu, obsahuje vnořený element <" + elementName(item) + ">.",
						ctx.formatEadPosition(date));
			}
		}
		if (StringUtils.isBlank(text)) {
			throw new ZafException(BaseCode.CHYBNA_HODNOTA_ELEMENTU, "Prázdná hodnota elementu.",
					ctx.formatEadPosition(date));
		}
	}

	/**
	 * Název vnořeného elementu ze smíšeného obsahu. JAXB ho vrací zabalený
	 * v JAXBElement, jehož toString() je jen označení objektu.
	 */
	private static String elementName(Serializable item) {
		if (item instanceof JAXBElement<?> jaxbElement) {
			return jaxbElement.getName().getLocalPart();
		}
		return item.getClass().getSimpleName();
	}
}
