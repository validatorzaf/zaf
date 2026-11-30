package cz.zaf.eadvalidator.ap2023.layers.obs.obs100_109;

/**
 * Role entit v inherentním popisu.
 *
 * Shodné s obs103, navíc je povolena role zpracovatel (PROCESSOR), která se podle
 * profilu EAD3 (8.2, Tabulka rolí, březen 2026) používá jen v inherentním popisu
 * pro zachycení zpracovatele.
 */
public class Rule103a extends Rule103 {

    static final public String CODE = "obs103a";
    static final public String RULE_TEXT = "Atributy \"linkrole\" a \"linktitle\" elementu <relation>, který má atribut \"relationtype\" o hodnotě \"cpfrelation\" nebo \"resourcerelation\", obsahují povolené hodnoty (viz karta Tabulka rolí), které si vzájemně odpovídají. Atribut \"linktitle\" může obsahovat jinou hodnotu než povoluje Tabulka rolí. V inherentním popisu je navíc povolena role zpracovatel (PROCESSOR), která se podle profilu používá jen v inherentním popisu pro zachycení zpracovatele.";
    static final public String RULE_ERROR = "Atributy \"linkrole\" a \"linktitle\" elementu <relation>, který má atribut \"relationtype\" o hodnotě \"cpfrelation\" nebo \"resourcerelation\", obsahují nepovolené hodnoty. Případně si jejich hodnoty vzájemně neodpovídají.";
    static final public String RULE_SOURCE = "Část 8.2 a 8.2.3 profilu EAD3 MV ČR";

    public Rule103a() {
        super(CODE, RULE_TEXT, RULE_ERROR, RULE_SOURCE, true);
    }
}
