package cz.zaf.eadvalidator.ap2023.layers.obs.obs60_69;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.eadvalidator.ap2023.EadRule;
import cz.zaf.schema.ead3.Archdesc;
import cz.zaf.schema.ead3.Archref;
import cz.zaf.schema.ead3.C;
import cz.zaf.schema.ead3.P;
import cz.zaf.schema.ead3.Ref;
import cz.zaf.schema.ead3.Relatedmaterial;
import jakarta.xml.bind.JAXBElement;
import java.io.Serializable;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

public class Rule68 extends EadRule {

    static final public String CODE = "obs68";
    static final public String RULE_TEXT = "Element <relatedmaterial> se může vyskytovat pouze jednou a obsahuje nejvýše jeden neprázdný element <p> a libovolný počet elementů <archref>, vždy alespoň jeden z těchto elementů. Každý element <archref> obsahuje právě jeden neprázdný element <ref> s atributem \"target\" o hodnotě, která odkazuje na element <archdesc> nebo <c> téhož souboru (identifikátor ve formátu \"uuid-\"), nikoli na element <source>.";
    static final public String RULE_ERROR = "Některý element <relatedmaterial> se opakuje, neobsahuje element <p> ani <archref> nebo obsahuje více elementů <p>. Případně je element <p> prázdný nebo některý element <archref> neobsahuje právě jeden neprázdný element <ref> s atributem \"target\" odkazujícím na element <archdesc> nebo <c>.";
    static final public String RULE_SOURCE = "Část 5.19 profilu EAD3 MV ČR";

    public Rule68() {
        super(CODE, RULE_TEXT, RULE_ERROR, RULE_SOURCE);
    }

    @Override
    protected void evalImpl() {
        //archdesc, c, c01, c02, c03, c04, c05, c06, c07, c08, c09, c10, c11, c12, relatedmaterial
        Archdesc archDesc = ctx.getEad().getArchdesc();
        List<Object> archDescChildList = archDesc.getAccessrestrictOrAccrualsOrAcqinfo();
        validate(archDescChildList);

        ctx.getEadLevelIterator().iterate((c, parent) -> {
            List<Object> cChildList = c.getMDescBase();
            validate(cChildList);
        });
    }

    private void validate(List<Object> childList) {
        int mainElementCOunt = 0;
        for (Object child : childList) {
            if (child instanceof Relatedmaterial mainElement) {
                mainElementCOunt++;
                try {
                    if (mainElementCOunt > 1) {
                        throw new ZafException(BaseCode.DUPLICITA, "Opakovaný výskyt elementu.", ctx.formatEadPosition(mainElement));
                    }
                    ctx.markValidatedElement(mainElement);
                    validateContent(mainElement);
                } catch (ZafException e) {
                    // sběr chyby a pokračování v kontrole dalších úrovní
                    ctx.addError(e);
                }
            }
        }
    }

    /**
     * Kontrola obsahu: nejvýše jeden <p> (text odkazů) a libovolný počet
     * <archref> (odkazy na související JP), alespoň jeden z nich.
     *
     * Jiné elementy pravidlo neoznačí jako ověřené, ohlásí je obs999.
     */
    private void validateContent(Relatedmaterial relatedmaterial) {
        int pCount = 0;
        int archrefCount = 0;
        for (Object child : relatedmaterial.getChronlistOrListOrTable()) {
            try {
                if (child instanceof P p) {
                    pCount++;
                    if (pCount > 1) {
                        throw new ZafException(BaseCode.DUPLICITA, "Opakovaný výskyt elementu.", ctx.formatEadPosition(p));
                    }
                    validateP(p);
                } else if (child instanceof Archref archref) {
                    archrefCount++;
                    validateArchref(archref);
                }
            } catch (ZafException e) {
                // sběr chyby a pokračování v kontrole dalších elementů,
                // chyba v jednom odkazu nesmí nechat ostatní neověřené
                ctx.addError(e);
            }
        }
        if (pCount == 0 && archrefCount == 0) {
            throw new ZafException(BaseCode.CHYBI_ELEMENT, "Nenalezen element <ead:p> ani <ead:archref>.", ctx.formatEadPosition(relatedmaterial));
        }
    }

    /**
     * Odkaz na související JP: právě jeden element <ref> a žádný další text.
     */
    private void validateArchref(Archref archref) {
        ctx.markValidatedElement(archref);

        Ref ref = null;
        boolean hasText = false;
        for (Serializable item : archref.getContent()) {
            if (item instanceof String text) {
                hasText = hasText || StringUtils.isNotBlank(text);
            } else if (item instanceof JAXBElement<?> element && element.getValue() instanceof Ref refInst) {
                if (ref != null) {
                    throw new ZafException(BaseCode.DUPLICITA, "Opakovaný výskyt elementu.", ctx.formatEadPosition(refInst));
                }
                ref = refInst;
                ctx.markValidatedElement(ref);
            }
        }
        if (ref == null) {
            throw new ZafException(BaseCode.CHYBI_ELEMENT, "Nenalezen element <ead:ref>.", ctx.formatEadPosition(archref));
        }
        if (hasText) {
            throw new ZafException(BaseCode.CHYBNA_HODNOTA_ELEMENTU, "Element smí obsahovat jen element <ead:ref>.", ctx.formatEadPosition(archref));
        }
        validateRef(ref);
    }

    /**
     * Element <ref>: atribut target odkazuje na jednotku popisu téhož souboru,
     * obsahem je prostý text s pojmenováním odkazované JP.
     */
    private void validateRef(Ref ref) {
        Object target = ref.getTarget();
        if (target == null) {
            throw new ZafException(BaseCode.CHYBI_ATRIBUT, "Chybí atribut target.", ctx.formatEadPosition(ref));
        }
        ctx.markValidatedAttribute(ref, "target");
        // identifikátor ve formátu "uuid-" u <archdesc> a <c> kontroluje obs37, obs37a
        if (!(target instanceof Archdesc) && !(target instanceof C)) {
            throw new ZafException(BaseCode.CHYBNA_HODNOTA_ATRIBUTU, "Atribut target neodkazuje na element <ead:archdesc> nebo <ead:c>.", ctx.formatEadPosition(ref));
        }

        List<Serializable> content = ref.getContent();
        if (content.isEmpty()) {
            throw new ZafException(BaseCode.CHYBI_HODNOTA_ELEMENTU, "Prázdná hodnota elementu.", ctx.formatEadPosition(ref));
        }
        if (content.size() != 1 || !(content.get(0) instanceof String)) {
            throw new ZafException(BaseCode.CHYBI_HODNOTA_ELEMENTU, "Chybný typ hodnoty v elementu.", ctx.formatEadPosition(ref));
        }
        if (StringUtils.isBlank((String) content.get(0))) {
            throw new ZafException(BaseCode.CHYBI_HODNOTA_ELEMENTU, "Prázdná hodnota elementu.", ctx.formatEadPosition(ref));
        }
        ctx.markValidatedContent(ref);
    }
}
