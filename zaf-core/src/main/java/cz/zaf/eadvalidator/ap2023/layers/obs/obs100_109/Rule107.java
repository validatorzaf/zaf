package cz.zaf.eadvalidator.ap2023.layers.obs.obs100_109;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.eadvalidator.ap2023.EadRule;
import cz.zaf.schema.ead3.Archdesc;
import cz.zaf.schema.ead3.C;
import cz.zaf.schema.ead3.Dao;
import cz.zaf.schema.ead3.Did;
import cz.zaf.schema.ead3.Relation;
import cz.zaf.schema.ead3.Relations;
import cz.zaf.schemas.ead.EadNS;

/**
 * Možnost zveřejnění jednotky popisu, reprodukce a role entity.
 *
 * Pravidlo ověřuje atribut "audience" na elementech &lt;archdesc&gt;,
 * &lt;c&gt;, &lt;dao&gt; a &lt;relation&gt; (role entit). U prvků popisu
 * &lt;unittitle&gt;, &lt;scopecontent&gt;, &lt;accruals&gt; a
 * &lt;didnote&gt; atribut ověřují pravidla obs42 a obs70.
 *
 * Atribut "audience" na elementu &lt;relation&gt; jiného typu (například
 * souřadnice) pravidlo neoznačí jako ověřený, takže jej ohlásí obs999.
 */
public class Rule107 extends EadRule {

    static final public String CODE = "obs107";
    static final public String RULE_TEXT = "Atribut \"audience\" (možnost zveřejnění) lze uvést u elementů <archdesc>, <c>, <dao> a u elementu <relation>, který má atribut \"relationtype\" o hodnotě \"cpfrelation\" nebo \"resourcerelation\". U elementů <archdesc>, <dao> a <relation> má atribut hodnotu \"internal\". U elementu <c> má atribut hodnotu \"internal\" nebo \"external\". Hodnotu \"external\" lze uvést jen u jednotky popisu, jejíž nadřazená jednotka popisu není zveřejněna, tj. nejbližší nadřazený element <c> nebo <archdesc> s uvedeným atributem \"audience\" má hodnotu \"internal\".";
    static final public String RULE_ERROR = "Atribut \"audience\" elementu <archdesc>, <dao> nebo <relation> nemá hodnotu \"internal\". Případně má atribut \"audience\" elementu <c> hodnotu \"external\", přestože nadřazená jednotka popisu je zveřejněna.";
    static final public String RULE_SOURCE = "Část 3.6 profilu EAD3 MV ČR";

    private static final String ATTR_AUDIENCE = "audience";

    public Rule107() {
        super(CODE, RULE_TEXT, RULE_ERROR, RULE_SOURCE);
    }

    @Override
    protected void evalImpl() {
        Archdesc archDesc = ctx.getEad().getArchdesc();

        // Příznak nezveřejnění jednotlivých úrovní včetně omezení zděděného
        // z vyšší úrovně. Klíčem je instance elementu <c>.
        Map<C, Boolean> restrictedLevels = new IdentityHashMap<>();

        boolean rootRestricted = validateInternalOnly(archDesc, "archdesc", archDesc.getAudience());
        validateDid(archDesc.getDid());
        validateRelations(archDesc.getAccessrestrictOrAccrualsOrAcqinfo());

        // rodič je vždy zpracován dříve než jeho podřízené úrovně
        ctx.getEadLevelIterator().iterate((c, parent) -> {
            boolean parentRestricted = (parent == null) ? rootRestricted : restrictedLevels.get(parent);
            restrictedLevels.put(c, validateLevel(c, parentRestricted));

            validateDid(c.getDid());
            validateRelations(c.getMDescBase());
        });
    }

    /**
     * Ověří atribut audience elementu &lt;c&gt;.
     *
     * @param parentRestricted nadřazená jednotka popisu není zveřejněna
     * @return true, pokud jednotka popisu není zveřejněna
     */
    private boolean validateLevel(C c, boolean parentRestricted) {
        String audience = c.getAudience();
        if (audience == null) {
            // omezení se dědí z vyšší úrovně
            return parentRestricted;
        }
        // atribut je ověřen i v případě chyby, obs999 jej znovu nehlásí
        ctx.markValidatedAttributeOnly(c, ATTR_AUDIENCE);

        if (EadNS.AUDIENCE_INTERNAL.equals(audience)) {
            return true;
        }
        if (EadNS.AUDIENCE_EXTERNAL.equals(audience)) {
            if (!parentRestricted) {
                ctx.addError(new ZafException(BaseCode.CHYBNA_HODNOTA_ATRIBUTU,
                        "Hodnotu atributu audience=\"external\" lze uvést jen u jednotky popisu, jejíž nadřazená jednotka popisu není zveřejněna (audience=\"internal\").",
                        ctx.formatEadPosition(c)));
            }
            return false;
        }
        ctx.addError(new ZafException(BaseCode.CHYBNA_HODNOTA_ATRIBUTU,
                "Nepovolená hodnota atributu audience: \"" + audience + "\".",
                ctx.formatEadPosition(c)));
        return parentRestricted;
    }

    private void validateDid(Did did) {
        if (did == null) {
            return;
        }
        for (Object didChild : did.getMDid()) {
            if (didChild instanceof Dao dao) {
                validateInternalOnly(dao, "dao", dao.getAudience());
            }
        }
    }

    private void validateRelations(List<Object> list) {
        for (Object obj : list) {
            if (obj instanceof Relations relations) {
                for (Relation relation : relations.getRelation()) {
                    String relationtype = relation.getRelationtype();
                    // omezení zveřejnění lze uvést jen u rolí entit
                    if (StringUtils.equals("cpfrelation", relationtype)
                            || StringUtils.equals("resourcerelation", relationtype)) {
                        validateInternalOnly(relation, "relation", relation.getAudience());
                    }
                }
            }
        }
    }

    /**
     * Ověří atribut audience elementu, u něhož je povolena jen hodnota "internal".
     *
     * @return true, pokud je uvedena hodnota "internal"
     */
    private boolean validateInternalOnly(Object element, String elementName, String audience) {
        if (audience == null) {
            return false;
        }
        // atribut je ověřen i v případě chyby, obs999 jej znovu nehlásí
        ctx.markValidatedAttributeOnly(element, ATTR_AUDIENCE);

        if (!EadNS.AUDIENCE_INTERNAL.equals(audience)) {
            ctx.addError(new ZafException(BaseCode.CHYBNA_HODNOTA_ATRIBUTU,
                    "Atribut audience elementu <" + ctx.getEadElementName(elementName)
                            + "> může mít jen hodnotu \"internal\", uvedena hodnota: \"" + audience + "\".",
                    ctx.formatEadPosition(element)));
            return false;
        }
        return true;
    }
}
