package cz.zaf.premis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import cz.zaf.common.result.RuleValidationError;
import cz.zaf.common.result.ValidationStatus;
import cz.zaf.premisvalidator.ValidationLayers;
import cz.zaf.premisvalidator.layers.enc.enc00_09.Rule01;
import cz.zaf.premisvalidator.profile.PremisProfile;

public class PremisEncTest extends PremisValidatorTestBase {

    static public final String PATH_TESTDATA = "testdata/PREMIS";
    
    @Test
    void testEnc_01_OK01() {
    	testEnc("sdilene-ok1.xml",
                ValidationStatus.OK,
                new String[] { Rule01.CODE },
                new String[] {});
    }

    
    @Test
    void testEnc_01_Chyba01() {
    	testEnc("01-KONTROLA ZNAKOVE SADY/01_chyba1.xml",
                ValidationStatus.ERROR,
                new String[] { },
                new String[] {Rule01.CODE});
    }

    @Test
    void testEnc_01_Chyba02() {
    	testEnc("01-KONTROLA ZNAKOVE SADY/01_chyba2.xml",
                ValidationStatus.ERROR,
                new String[] { },
                new String[] {Rule01.CODE});
    }

    @Test
    void testEnc_01_Chyba03() {
    	testEnc("01-KONTROLA ZNAKOVE SADY/01_chyba3.xml",
                ValidationStatus.ERROR,
                new String[] { },
                new String[] {Rule01.CODE});
    }

    @Test
    void testEnc_01_Chyba04() {
    	testEnc("01-KONTROLA ZNAKOVE SADY/01_chyba4.xml",
                ValidationStatus.ERROR,
                new String[] { },
                new String[] {Rule01.CODE});
    }

    /**
     * kod01: soubor ve windows-1250 bez deklarace kódování, detekce bez deklarace určí windows-1252 (#99).
     */
    @Test
    void testEnc_01_Chyba05() {
        testEncVypis("01-KONTROLA ZNAKOVE SADY/01_chyba5.xml",
                "Kódování souboru: windows-1252. Deklarované kódování: neuvedeno.");
    }

    /**
     * kod01: prázdný soubor (#99).
     */
    @Test
    void testEnc_01_Chyba06() {
        testEncVypis("01-KONTROLA ZNAKOVE SADY/01_chyba6.xml",
                "Soubor je prázdný.");
    }

    /**
     * kod01: soubor jen s mezerami a konci řádků (#99).
     */
    @Test
    void testEnc_01_Chyba07() {
        testEncVypis("01-KONTROLA ZNAKOVE SADY/01_chyba7.xml",
                "Soubor obsahuje jen bílé znaky (mezery, tabulátory, konce řádků).");
    }

    /**
     * Ověří, že kod01 neprošlo, a text chyby.
     */
    private void testEncVypis(String path, String vypisChyby) {
        testEnc(path, ValidationStatus.ERROR, new String[] {}, new String[] { Rule01.CODE });
        RuleValidationError err = validateRule(PATH_TESTDATA + "/" + path,
                ValidationLayers.ENCODING, PremisProfile.METADATA, Rule01.CODE);
        assertNotNull(err, () -> path + ": chybí chyba pravidla " + Rule01.CODE);
        assertEquals(vypisChyby, err.getVypisChyby(), path);
    }

    private void testEnc(String path,
            ValidationStatus status,
            String[] oks,
            String[] fails) {
		testPremis(PATH_TESTDATA + "/" + path,
				ValidationLayers.ENCODING,
				status,
				PremisProfile.METADATA,
				oks, fails);
	}	
}
