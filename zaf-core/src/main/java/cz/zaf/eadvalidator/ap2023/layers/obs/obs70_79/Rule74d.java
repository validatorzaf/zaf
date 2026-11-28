package cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79;

import java.util.Set;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.schema.ead3.Physdescstructured;
import cz.zaf.schema.ead3.Physfacet;

public class Rule74d extends PhysfacetRuleBase {

    static final public String CODE = "obs74d";
    static final public String RULE_TEXT = """
    Každý element <physdescstructured> s atributem "physdescstructuredtype" o hodnotě "materialtype" a zároveň atributem "coverage" o hodnotě "whole", 
    může obsahovat element <physfacet> s atributem "localtype" s hodnotou EXTRA_PART a hodnotou elementu "ANALOG" nebo "DIGITAL".
    Element <physfacet> obsahuje pouze prostý text a s vybranou hodnotou atributu se může vyskytovat nejvýše jednou.
    """;
    static final public String RULE_SOURCE = "Část 6.2.1 profilu EAD3 MV ČR";

    static final String EXTRA_PART = "EXTRA_PART";

    static final Set<String> EXTRA_PART_VALUES = Set.of("ANALOG", "DIGITAL");

    public Rule74d() {
        super(CODE, RULE_TEXT, RULE_SOURCE);
    }

    @Override
    protected String getCheckedLocaltype(Physdescstructured physdescstructured, Physfacet physfacet) {
        return EXTRA_PART.equals(physfacet.getLocaltype()) ? EXTRA_PART : null;
    }

    @Override
    protected void validateValue(Physfacet physfacet, String localtype, String value) {
        if (!EXTRA_PART_VALUES.contains(value)) {
            throw new ZafException(BaseCode.CHYBNA_HODNOTA_ELEMENTU, "Element physfacet obsahuje nepovolenou hodnotu: " + value + ".", ctx.formatEadPosition(physfacet));
        }
    }
}
