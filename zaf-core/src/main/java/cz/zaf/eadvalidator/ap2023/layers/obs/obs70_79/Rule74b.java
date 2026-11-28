package cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79;

import org.apache.commons.lang3.StringUtils;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.eadvalidator.ap2023.EadRule;
import cz.zaf.eadvalidator.ap2023.profile.ProfileRevision;
import cz.zaf.schema.ead3.Archdesc;
import cz.zaf.schema.ead3.Did;
import cz.zaf.schema.ead3.Physdescstructured;
import cz.zaf.schema.ead3.Physfacet;
import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Technika, adjustace, nosič a látka záznamu (část 6.12 a 6.12.1 profilu)
 * a písmo (část 6.15 profilu).
 *
 * Změny profilu:
 * - únor 2025: barevnost ve strukturované podobě (původně COLOUR), zákaz
 *   kombinace textové a strukturované podoby, strukturované hodnoty bez odřádkování,
 * - březen 2026 (CZ_EAD3_PROFILE_20260501): COLOUR -> COLOR, WRITTING -> WRITING.
 *
 * Pro profily před květnem 2026 jsou tolerovány původní hodnoty WRITTING a COLOUR
 * a nejsou vynucována nová omezení strukturované podoby.
 */
public class Rule74b extends EadRule {

    static final public String CODE = "obs74b";
    static final public String RULE_TEXT = """
    Každý element <physdescstructured> s atributem "physdescstructuredtype" o hodnotě "materialtype" a zároveň atributem "coverage" o hodnotě "whole",
    může obsahovat element <physfacet> s atributem "localtype" o některé z následujících hodnot:
    - TECHNIQUE
    - TECHNIQUE_DETAIL
    - MEDIUM_ADJUSTMENT
    - MEDIUM
    - MATERIAL
    - COLOR
    - WRITING.
    Element <physfacet> obsahuje pouze prostý text a s vybranou hodnotou atributu se může vyskytovat nejvýše jednou.
    Textovou podobu techniky (TECHNIQUE) není možné kombinovat se strukturovanou podobou
    (TECHNIQUE_DETAIL, MEDIUM_ADJUSTMENT, MEDIUM, MATERIAL, COLOR), hodnoty strukturované podoby neobsahují odřádkování.
    Pro profily vydané před květnem 2026 jsou tolerovány hodnoty WRITTING a COLOUR a není vynucován zákaz
    kombinace textové a strukturované podoby ani odřádkování.
    """;
    static final public String RULE_ERROR = "Některý element <physfacet>, který je obsažen v elementu <physdescstructured> s atributem \"physdescstructuredtype\" o hodnotě \"materialtype\" a zároveň atributem \"coverage\" o hodnotě \"whole\", nemá atribut \"localtype\", obsahuje nepovolenou hodnotu anebo má nepovolený výskyt.";
    static final public String RULE_SOURCE = "Část 6.12, 6.12.1 a 6.15 profilu EAD3 MV ČR";

    static final String TECHNIQUE = "TECHNIQUE";

    /**
     * Hodnoty strukturované podoby techniky
     */
    static final Set<String> STRUCTURED = Set.of("TECHNIQUE_DETAIL", "MEDIUM_ADJUSTMENT", "MEDIUM", "MATERIAL", "COLOR");

    static final Set<String> ALLOWED = Set.of(TECHNIQUE, "TECHNIQUE_DETAIL", "MEDIUM_ADJUSTMENT", "MEDIUM", "MATERIAL", "COLOR", "WRITING");

    /**
     * Původní hodnoty tolerované pro profily před květnem 2026 a jejich aktuální podoba
     */
    static final Map<String, String> OLD_VALUES = Map.of("WRITTING", "WRITING", "COLOUR", "COLOR");

    /**
     * Profil od května 2026 - bez tolerance původních hodnot, s omezením strukturované podoby
     */
    private boolean strict;

    public Rule74b() {
        super(CODE, RULE_TEXT, RULE_ERROR, RULE_SOURCE);
    }

    @Override
    protected void evalImpl() {
        strict = ctx.getProfileRevision() == ProfileRevision.CZ_EAD3_PROFILE_20260501;

        Archdesc archDesc = ctx.getEad().getArchdesc();
        Did didA = archDesc.getDid();
        validate(didA);

        ctx.getEadLevelIterator().iterate((c, parent) -> {
            Did didC = c.getDid();
            validate(didC);
        });

    }

    private void validate(Did did) {
        List<Object> childList = did.getMDid();
        for (Object child : childList) {
            if (child instanceof Physdescstructured physdescstructured) {
                boolean isWantedPhysdescstructured = isWantedPhysdescstructured(physdescstructured);
                if (isWantedPhysdescstructured) {
                    validatePhysdescstructured(physdescstructured);
                }
            }
        }
    }

    private void validatePhysdescstructured(Physdescstructured physdescstructured) {
        Set<String> founded = new HashSet<>();
        Physfacet technique = null;
        Physfacet structured = null;
        List<Object> physfacetOrDimensions = physdescstructured.getPhysfacetOrDimensions();
        for (Object object : physfacetOrDimensions) {
            if (object instanceof Physfacet physfacet) {
                String localtype = normalizeLocaltype(physfacet.getLocaltype());
                if (localtype != null) {
                    try {
                        if (!founded.add(localtype)) {
                            throw new ZafException(BaseCode.NEPOVOLENY_ELEMENT, "Nalezen nepovolený element physfacet.", ctx.formatEadPosition(physfacet));
                        }
                        ctx.markValidatedAttribute(physfacet, "localtype");
                        ctx.markValidatedContent(physfacet);
                        String value = chceckContent(physfacet);
                        if (TECHNIQUE.equals(localtype)) {
                            technique = physfacet;
                        } else if (STRUCTURED.contains(localtype)) {
                            if (structured == null) {
                                structured = physfacet;
                            }
                            // okrajové bílé znaky (formátování XML) nejsou součástí hodnoty
                            if (strict && StringUtils.containsAny(StringUtils.strip(value), '\n', '\r')) {
                                throw new ZafException(BaseCode.CHYBNA_HODNOTA_ELEMENTU,
                                        "Hodnota strukturované podoby techniky obsahuje odřádkování.",
                                        ctx.formatEadPosition(physfacet));
                            }
                        }
                    } catch (ZafException e) {
                        // sběr chyby a pokračování v kontrole dalších elementů
                        ctx.addError(e);
                    }
                }
            }
        }
        if (strict && technique != null && structured != null) {
            ctx.addError(new ZafException(BaseCode.NEPOVOLENY_ELEMENT,
                    "Textovou podobu techniky (localtype=\"TECHNIQUE\") není možné kombinovat se strukturovanou podobou (localtype=\""
                            + structured.getLocaltype() + "\").",
                    ctx.formatEadPosition(technique)));
        }
    }

    /**
     * Vrátí aktuální podobu hodnoty localtype, pokud je pro profil povolena,
     * jinak null (element není tímto pravidlem kontrolován).
     */
    private String normalizeLocaltype(String localtype) {
        if (StringUtils.isEmpty(localtype)) {
            return null;
        }
        if (ALLOWED.contains(localtype)) {
            return localtype;
        }
        if (!strict) {
            return OLD_VALUES.get(localtype);
        }
        return null;
    }

    private String chceckContent(Physfacet physfacet) {
        List<Serializable> content = physfacet.getContent();
        if (content.size() != 1) {
            throw new ZafException(BaseCode.CHYBI_HODNOTA_ELEMENTU, "Chybná hodnota v elementu.", ctx.formatEadPosition(physfacet));
        }
        Serializable partContent = content.get(0);
        if (partContent instanceof String str) {
            if (StringUtils.isBlank(str)) {
                throw new ZafException(BaseCode.CHYBI_HODNOTA_ELEMENTU, "Prázdná hodnota elementu.", ctx.formatEadPosition(physfacet));
            }
            return str;
        } else {
            throw new ZafException(BaseCode.CHYBI_HODNOTA_ELEMENTU, "Chybný typ hodnoty v elementu.", ctx.formatEadPosition(physfacet));
        }
    }

    private boolean isWantedPhysdescstructured(Physdescstructured physdescstructured) {
        String physdescstructuredtype = physdescstructured.getPhysdescstructuredtype();
        String coverage = physdescstructured.getCoverage();
        boolean isAtributes = StringUtils.equals("materialtype", physdescstructuredtype) && StringUtils.equals("whole", coverage);
        return isAtributes;
    }

}
