package cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79;

import cz.zaf.schema.ead3.Physdescstructured;
import cz.zaf.schema.ead3.Physfacet;

public class Rule74 extends PhysfacetRuleBase {

    static final public String CODE = "obs74";
    static final public String RULE_TEXT = """
Každý element <physdescstructured> s atributem "physdescstructuredtype" o hodnotě "materialtype" a zároveň atributem "coverage" o hodnotě "whole", 
který obsahuje element <unittype> s některou z následujících hodnot:
- pec
- raz
- otd,
může obsahovat element <physfacet> s atributem "localtype" o hodnotě IMPRINT_IMAGE.
Element <physfacet> obsahuje pouze prostý text a s vybranou hodnotou atributu se může
vyskytovat nejvýše jednou.
""";
    static final public String RULE_SOURCE = "Část 6.3 profilu EAD3 MV ČR";

    static final String IMPRINT_IMAGE = "IMPRINT_IMAGE";

    public Rule74() {
        super(CODE, RULE_TEXT, RULE_SOURCE);
    }

    @Override
    protected String getCheckedLocaltype(Physdescstructured physdescstructured, Physfacet physfacet) {
        if (IMPRINT_IMAGE.equals(physfacet.getLocaltype())
                && Rule74a.SEALS.contains(getUnittype(physdescstructured))) {
            return IMPRINT_IMAGE;
        }
        return null;
    }
}
