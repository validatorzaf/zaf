package cz.zaf.earkvalidator.daaip2024;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import cz.zaf.common.result.RuleValidationError;
import cz.zaf.common.result.ValidationStatus;
import cz.zaf.earkvalidator.ValidationLayers;
import cz.zaf.earkvalidator.layers.enc.enc00_09.Rule01;
import cz.zaf.earkvalidator.profile.DAAIP2024Profile;

public class EncTest extends AipValidatorTestBase {
	
    static public final String PATH_TESTDATA = "testdata/DAAIP2024";

    @Test
    void testEnc_01_OK01() {
    	testEnc("OK1/8b58672e-7893-45c3-ab37-2b133389329d",
                ValidationStatus.OK,
                new String[] { Rule01.CODE },
                new String[] {});
    }
    
    @Test
    void testEnc_01_CHYBA01() {
    	testEnc("02-KONTROLA ZNAKOVE SADY/01-CHYBA01/8b58672e-7893-45c3-ab37-2b133389329d",
                ValidationStatus.ERROR,
                new String[] {  },
                new String[] { Rule01.CODE });
    }

    @Test
    void testEnc_01_CHYBA02() {
    	testEnc("02-KONTROLA ZNAKOVE SADY/01-CHYBA02/8b58672e-7893-45c3-ab37-2b133389329d",
                ValidationStatus.ERROR,
                new String[] {  },
                new String[] { Rule01.CODE });
    }

    @Test
    void testEnc_01_CHYBA03() {
    	testEnc("02-KONTROLA ZNAKOVE SADY/01-CHYBA03/8b58672e-7893-45c3-ab37-2b133389329d",
                ValidationStatus.ERROR,
                new String[] {  },
                new String[] { Rule01.CODE });
    }

    @Test
    void testEnc_01_CHYBA04() {
    	testEnc("02-KONTROLA ZNAKOVE SADY/01-CHYBA04/8b58672e-7893-45c3-ab37-2b133389329d",
                ValidationStatus.ERROR,
                new String[] {  },
                new String[] { Rule01.CODE });
    }

    /**
     * kod01: METS.xml ve windows-1250 bez deklarace kódování (#99).
     */
    @Test
    void testEnc_01_CHYBA05() {
        testEncVypis("02-KONTROLA ZNAKOVE SADY/01-CHYBA05/8b58672e-7893-45c3-ab37-2b133389329d",
                "Kódování souboru: windows-1250. Deklarované kódování: neuvedeno.");
    }

    /**
     * kod01: prázdný METS.xml (#99).
     */
    @Test
    void testEnc_01_CHYBA06() {
        testEncVypis("02-KONTROLA ZNAKOVE SADY/01-CHYBA06/8b58672e-7893-45c3-ab37-2b133389329d",
                "Soubor METS.xml je prázdný.");
    }

    /**
     * kod01: METS.xml jen s mezerami a konci řádků (#99).
     */
    @Test
    void testEnc_01_CHYBA07() {
        testEncVypis("02-KONTROLA ZNAKOVE SADY/01-CHYBA07/8b58672e-7893-45c3-ab37-2b133389329d",
                "Soubor METS.xml obsahuje jen bílé znaky (mezery, tabulátory, konce řádků).");
    }

    /**
     * Ověří, že kod01 neprošlo, a text chyby.
     */
    private void testEncVypis(String path, String vypisChyby) {
        testEnc(path, ValidationStatus.ERROR, new String[] {}, new String[] { Rule01.CODE });
        RuleValidationError err = validateRule(PATH_TESTDATA + "/" + path,
                DAAIP2024Profile.AIP, ValidationLayers.ENCODING, Rule01.CODE);
        assertNotNull(err, () -> path + ": chybí chyba pravidla " + Rule01.CODE);
        assertEquals(vypisChyby, err.getVypisChyby(), path);
    }

    private void testEnc(String path,
            ValidationStatus status,
            String[] oks,
            String[] fails) {
		testAip(PATH_TESTDATA + "/" + path,
				DAAIP2024Profile.AIP,
				ValidationLayers.ENCODING,
				status, oks, fails);
	}
}
