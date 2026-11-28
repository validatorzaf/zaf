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
import cz.zaf.schema.ead3.Unittype;
import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Koroborace, počet otisků a pořadí otisku (část 6.4, 6.5 a 6.6 profilu).
 *
 * Profil druh archiválie výslovně nestanoví, vymezení odpovídá příkladům
 * v profilu a Základním pravidlům (ZP 5.7.3 - 5.7.5):
 * - koroborace a pořadí otisku: typáře a otisky (pec, raz, otd),
 * - počet otisků: listiny (lio, lip), typáře a otisky (pec, raz, otd).
 *
 * Pro profily před květnem 2026 je tolerována i koroborace a pořadí otisku
 * u listin (lio, lip), které dřívější verze pravidla vyžadovala.
 */
public class Rule74a extends EadRule {

    static final public String CODE = "obs74a";
    static final public String RULE_TEXT = """
    Každý element <physdescstructured> s atributem "physdescstructuredtype" o hodnotě "materialtype" a zároveň atributem "coverage" o hodnotě "whole"
    může obsahovat element <physfacet> s atributem "localtype" o některé z následujících hodnot:
    - CORROBORATIO, pokud obsahuje element <unittype> s hodnotou pec, raz nebo otd,
    - IMPRINT_COUNT, pokud obsahuje element <unittype> s hodnotou lio, lip, pec, raz nebo otd,
    - IMPRINT_ORDER, pokud obsahuje element <unittype> s hodnotou pec, raz nebo otd.
    Element <physfacet> obsahuje pouze prostý text a s vybranou hodnotou atributu se může vyskytovat nejvýše jednou.
    Pro profily vydané před květnem 2026 jsou hodnoty CORROBORATIO a IMPRINT_ORDER tolerovány také u elementu <unittype> s hodnotou lio nebo lip.
    """;
    static final public String RULE_ERROR = "Některý element <physfacet>, který je obsažen v elementu <physdescstructured> s atributem \"physdescstructuredtype\" o hodnotě \"materialtype\" a zároveň atributem \"coverage\" o hodnotě \"whole\", nemá atribut \"localtype\", obsahuje nepovolenou hodnotu anebo má nepovolený výskyt.";
    static final public String RULE_SOURCE = "Část 6.4, 6.5 a 6.6 profilu EAD3 MV ČR";

    static final Set<String> SEALS = Set.of("pec", "raz", "otd");
    static final Set<String> SEALS_AND_CHARTERS = Set.of("pec", "raz", "otd", "lio", "lip");

    /**
     * Povolené druhy archiválií pro jednotlivé hodnoty localtype
     */
    static final Map<String, Set<String>> ALLOWED = Map.of(
            "CORROBORATIO", SEALS,
            "IMPRINT_COUNT", SEALS_AND_CHARTERS,
            "IMPRINT_ORDER", SEALS);

    /**
     * Povolené druhy archiválií pro profily před květnem 2026
     */
    static final Map<String, Set<String>> ALLOWED_OLD = Map.of(
            "CORROBORATIO", SEALS_AND_CHARTERS,
            "IMPRINT_COUNT", SEALS_AND_CHARTERS,
            "IMPRINT_ORDER", SEALS_AND_CHARTERS);

    private Map<String, Set<String>> allowed;

    public Rule74a() {
        super(CODE, RULE_TEXT, RULE_ERROR, RULE_SOURCE);
    }

    @Override
    protected void evalImpl() {
        allowed = ctx.getProfileRevision() == ProfileRevision.CZ_EAD3_PROFILE_20260501 ? ALLOWED : ALLOWED_OLD;

        Archdesc archDesc = ctx.getEad().getArchdesc();
        Did didA = archDesc.getDid();
        validate(didA.getMDid());

        ctx.getEadLevelIterator().iterate((c, parent) -> {
            Did didC = c.getDid();
            validate(didC.getMDid());
        });

    }

    private void validate(List<Object> childList) {
        for (Object child : childList) {
            if (child instanceof Physdescstructured physdescstructured) {
                if (isPhysdescstructured(physdescstructured)) {
                    validatePhysdescstructured(physdescstructured);
                }
            }
        }
    }

    private void validatePhysdescstructured(Physdescstructured physdescstructured) {
        String unittype = getUnittype(physdescstructured);
        Set<String> founded = new HashSet<>();
        List<Object> physfacetOrDimensions = physdescstructured.getPhysfacetOrDimensions();
        for (Object object : physfacetOrDimensions) {
            if (object instanceof Physfacet physfacet) {
                String localtype = physfacet.getLocaltype();
                Set<String> unittypes = StringUtils.isEmpty(localtype) ? null : allowed.get(localtype);
                // element u nepovoleného druhu není označen jako zkontrolovaný (hlásí obs999)
                if (unittypes != null && unittypes.contains(unittype)) {
                    try {
                        if (!founded.add(localtype)) {
                            throw new ZafException(BaseCode.NEPOVOLENY_ELEMENT, "Nalezen nepovolený element physfacet.", ctx.formatEadPosition(physfacet));
                        }
                        ctx.markValidatedAttribute(physfacet, "localtype");
                        ctx.markValidatedContent(physfacet);
                        chceckContent(physfacet);
                    } catch (ZafException e) {
                        // sběr chyby a pokračování v kontrole dalších elementů
                        ctx.addError(e);
                    }
                }
            }
        }
    }

    private void chceckContent(Physfacet physfacet) {
        List<Serializable> content = physfacet.getContent();
        if (content.size() != 1) {
            throw new ZafException(BaseCode.CHYBI_HODNOTA_ELEMENTU, "Chybná hodnota v elementu.", ctx.formatEadPosition(physfacet));
        }
        Serializable partContent = content.get(0);
        if (partContent instanceof String str) {
            if (StringUtils.isBlank(str)) {
                throw new ZafException(BaseCode.CHYBI_HODNOTA_ELEMENTU, "Prázdná hodnota elementu.", ctx.formatEadPosition(physfacet));
            }

        } else {
            throw new ZafException(BaseCode.CHYBI_HODNOTA_ELEMENTU, "Chybný typ hodnoty v elementu.", ctx.formatEadPosition(physfacet));
        }
    }

    private boolean isPhysdescstructured(Physdescstructured physdescstructured) {
        String physdescstructuredtype = physdescstructured.getPhysdescstructuredtype();
        String coverage = physdescstructured.getCoverage();
        return StringUtils.equals("materialtype", physdescstructuredtype) && StringUtils.equals("whole", coverage);
    }

    private String getUnittype(Physdescstructured physdescstructured) {
        Unittype unittype = physdescstructured.getUnittype();
        if (unittype == null) {
            return null;
        }
        return unittype.getContent();
    }

}
