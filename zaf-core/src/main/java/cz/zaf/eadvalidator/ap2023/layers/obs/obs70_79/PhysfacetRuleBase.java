package cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79;

import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.eadvalidator.ap2023.EadRule;
import cz.zaf.schema.ead3.Did;
import cz.zaf.schema.ead3.Physdescstructured;
import cz.zaf.schema.ead3.Physfacet;
import cz.zaf.schema.ead3.Unittype;

/**
 * Společný základ pravidel pro elementy physfacet (obs74, obs74a - obs74d).
 *
 * Kontrolují se elementy physfacet v elementu physdescstructured
 * s atributem physdescstructuredtype="materialtype" a coverage="whole"
 * na úrovni archdesc i všech úrovní popisu. Odvozené pravidlo určí,
 * které hodnoty atributu localtype kontroluje. Každá kontrolovaná hodnota
 * se smí vyskytovat nejvýše jednou a element obsahuje prostý text.
 */
public abstract class PhysfacetRuleBase extends EadRule {

    static final public String RULE_ERROR = "Některý element <physfacet>, který je obsažen v elementu <physdescstructured> s atributem \"physdescstructuredtype\" o hodnotě \"materialtype\" a zároveň atributem \"coverage\" o hodnotě \"whole\", nemá atribut \"localtype\", obsahuje nepovolenou hodnotu anebo má nepovolený výskyt.";

    protected PhysfacetRuleBase(String code, String ruleText, String ruleSource) {
        super(code, ruleText, RULE_ERROR, ruleSource);
    }

    @Override
    protected void evalImpl() {
        prepare();
        validate(ctx.getEad().getArchdesc().getDid());
        ctx.getEadLevelIterator().iterate((c, parent) -> validate(c.getDid()));
    }

    /**
     * Příprava před kontrolou, např. podle revize profilu
     */
    protected void prepare() {
    }

    /**
     * Vrátí hodnotu localtype, pod kterou pravidlo element kontroluje,
     * nebo null, pokud jej toto pravidlo nekontroluje.
     *
     * Hodnota slouží i pro kontrolu opakování, může se proto lišit od
     * hodnoty v elementu (např. sjednocení původního a aktuálního názvu).
     */
    protected abstract String getCheckedLocaltype(Physdescstructured physdescstructured, Physfacet physfacet);

    /**
     * Doplňující kontrola hodnoty elementu, výchozí implementace nic nekontroluje.
     *
     * @param localtype hodnota vrácená z {@link #getCheckedLocaltype}
     * @param value neprázdná textová hodnota elementu
     */
    protected void validateValue(Physfacet physfacet, String localtype, String value) {
    }

    private void validate(Did did) {
        for (Object child : did.getMDid()) {
            if (child instanceof Physdescstructured physdescstructured && isMaterialWhole(physdescstructured)) {
                validatePhysdescstructured(physdescstructured);
            }
        }
    }

    protected void validatePhysdescstructured(Physdescstructured physdescstructured) {
        Set<String> found = new HashSet<>();
        for (Object object : physdescstructured.getPhysfacetOrDimensions()) {
            if (object instanceof Physfacet physfacet) {
                String localtype = getCheckedLocaltype(physdescstructured, physfacet);
                if (localtype == null) {
                    continue;
                }
                try {
                    if (!found.add(localtype)) {
                        throw new ZafException(BaseCode.NEPOVOLENY_ELEMENT, "Nalezen nepovolený element physfacet.", ctx.formatEadPosition(physfacet));
                    }
                    ctx.markValidatedAttribute(physfacet, "localtype");
                    ctx.markValidatedContent(physfacet);
                    String value = checkTextContent(physfacet);
                    validateValue(physfacet, localtype, value);
                } catch (ZafException e) {
                    // sběr chyby a pokračování v kontrole dalších elementů
                    ctx.addError(e);
                }
            }
        }
    }

    /**
     * Element obsahuje právě jednu neprázdnou textovou hodnotu.
     *
     * @return hodnota elementu
     */
    private String checkTextContent(Physfacet physfacet) {
        List<Serializable> content = physfacet.getContent();
        if (content.size() != 1) {
            throw new ZafException(BaseCode.CHYBI_HODNOTA_ELEMENTU, "Chybná hodnota v elementu.", ctx.formatEadPosition(physfacet));
        }
        if (!(content.get(0) instanceof String str)) {
            throw new ZafException(BaseCode.CHYBI_HODNOTA_ELEMENTU, "Chybný typ hodnoty v elementu.", ctx.formatEadPosition(physfacet));
        }
        if (StringUtils.isBlank(str)) {
            throw new ZafException(BaseCode.CHYBI_HODNOTA_ELEMENTU, "Prázdná hodnota elementu.", ctx.formatEadPosition(physfacet));
        }
        return str;
    }

    private static boolean isMaterialWhole(Physdescstructured physdescstructured) {
        return StringUtils.equals("materialtype", physdescstructured.getPhysdescstructuredtype())
                && StringUtils.equals("whole", physdescstructured.getCoverage());
    }

    /**
     * Druh archiválie (hodnota elementu unittype), může být null
     */
    protected static String getUnittype(Physdescstructured physdescstructured) {
        Unittype unittype = physdescstructured.getUnittype();
        return unittype == null ? null : unittype.getContent();
    }
}
