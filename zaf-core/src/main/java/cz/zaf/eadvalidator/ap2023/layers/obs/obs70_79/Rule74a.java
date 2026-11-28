package cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79;

import java.util.Map;
import java.util.Set;

import cz.zaf.eadvalidator.ap2023.profile.ProfileRevision;
import cz.zaf.schema.ead3.Physdescstructured;
import cz.zaf.schema.ead3.Physfacet;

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
public class Rule74a extends PhysfacetRuleBase {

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
        super(CODE, RULE_TEXT, RULE_SOURCE);
    }

    @Override
    protected void prepare() {
        allowed = ctx.isProfileRevisionAtLeast(ProfileRevision.CZ_EAD3_PROFILE_20260501) ? ALLOWED : ALLOWED_OLD;
    }

    @Override
    protected String getCheckedLocaltype(Physdescstructured physdescstructured, Physfacet physfacet) {
        String localtype = physfacet.getLocaltype();
        Set<String> unittypes = localtype == null ? null : allowed.get(localtype);
        // element u nepovoleného druhu není označen jako zkontrolovaný (hlásí obs999)
        if (unittypes != null && unittypes.contains(getUnittype(physdescstructured))) {
            return localtype;
        }
        return null;
    }
}
