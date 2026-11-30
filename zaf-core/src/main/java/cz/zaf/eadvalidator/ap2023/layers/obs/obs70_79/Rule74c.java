package cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79;

import cz.zaf.schema.ead3.Physdescstructured;
import cz.zaf.schema.ead3.Physfacet;

/**
 * Legenda, opis, nápis, exerque (část 6.17 profilu).
 *
 * Profil neomezuje prvek popisu na konkrétní druh archiválie (příklad v profilu
 * uvádí unittype "item"), kontrola proto platí pro libovolný element unittype.
 */
public class Rule74c extends PhysfacetRuleBase {

    static final public String CODE = "obs74c";
    static final public String RULE_TEXT = """
    Každý element <physdescstructured> s atributem "physdescstructuredtype" o hodnotě "materialtype" a zároveň atributem "coverage" o hodnotě "whole"
    může obsahovat element <physfacet> s atributem "localtype" s hodnotou LEGEND (bez omezení druhu archiválie).
    Element <physfacet> obsahuje pouze prostý text a s vybranou hodnotou atributu se může vyskytovat nejvýše jednou.
    """;
    static final public String RULE_SOURCE = "Část 6.17 profilu EAD3 MV ČR";

    static final String LEGEND = "LEGEND";

    public Rule74c() {
        super(CODE, RULE_TEXT, RULE_SOURCE);
    }

    @Override
    protected String getCheckedLocaltype(Physdescstructured physdescstructured, Physfacet physfacet) {
        return LEGEND.equals(physfacet.getLocaltype()) ? LEGEND : null;
    }
}
