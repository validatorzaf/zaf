package cz.zaf.eadvalidator.ap2023;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import cz.zaf.common.result.ValidationLayerResult;
import cz.zaf.common.result.ValidationStatus;
import cz.zaf.eadvalidator.ap2023.layers.enc.enc00_09.Rule01;
import cz.zaf.eadvalidator.ap2023.profile.AP2023Profile;

public class EadValidatorL01Test extends EadValidatorTestBase {

    static public final String PATH_TESTDATA = "testdata/AP2023";

    @Test
    void testKOD_01_OK01() {
    	testEnc("sdilene_OK1.xml",
                ValidationStatus.OK,
                new String[] { Rule01.CODE },
                new String[] {});
    }

    @Test
    void testKOD_01_CHYBA01() {
    	testEnc("01-KONTROLA ZNAKOVE SADY/01_chyba1.xml",
                ValidationStatus.ERROR,
                new String[] { },
                new String[] {Rule01.CODE });
    }

    @Test
    void testKOD_01_CHYBA02() {
    	testEnc("01-KONTROLA ZNAKOVE SADY/01_chyba2.xml",
                ValidationStatus.ERROR,
                new String[] { },
                new String[] {Rule01.CODE });
    }

    @Test
    void testKOD_01_CHYBA03() {
    	testEnc("01-KONTROLA ZNAKOVE SADY/01_chyba3.xml",
                ValidationStatus.ERROR,
                new String[] { },
                new String[] {Rule01.CODE });
    }

    @Test
    void testKOD_01_CHYBA04() {
    	testEnc("01-KONTROLA ZNAKOVE SADY/01_chyba4.xml",
                ValidationStatus.ERROR,
                new String[] { },
                new String[] {Rule01.CODE });

        // chybí deklarace kódování (#83)
        ValidationLayerResult vlr = validateEad(PATH_TESTDATA + "/01-KONTROLA ZNAKOVE SADY/01_chyba4.xml",
                AP2023Profile.ARCH_DESC, ValidationLayers.ENCODING);
        assertEquals("XML deklarace neuvádí kódování (atribut encoding). Kódování souboru: utf-8.",
                vlr.getPravidlo(Rule01.CODE).getVypisChyby());
    }

    /**
     * kod1: soubor ve windows-1250 bez deklarace kódování, detekce bez deklarace určí iso-8859-1 (#99).
     */
    @Test
    void testKOD_01_CHYBA05() {
        testEncVypis("01-KONTROLA ZNAKOVE SADY/01_chyba5.xml",
                "Kódování souboru: iso-8859-1. Deklarované kódování: neuvedeno.");
    }

    /**
     * kod1: prázdný soubor (#99).
     */
    @Test
    void testKOD_01_CHYBA06() {
        testEncVypis("01-KONTROLA ZNAKOVE SADY/01_chyba6.xml",
                "Soubor je prázdný.");
    }

    /**
     * kod1: soubor jen s mezerami a konci řádků (#99).
     */
    @Test
    void testKOD_01_CHYBA07() {
        testEncVypis("01-KONTROLA ZNAKOVE SADY/01_chyba7.xml",
                "Soubor obsahuje jen bílé znaky (mezery, tabulátory, konce řádků).");
    }

    /**
     * Ověří, že kod1 neprošlo, a text chyby.
     */
    private void testEncVypis(String path, String vypisChyby) {
        testEnc(path, ValidationStatus.ERROR, new String[] { }, new String[] { Rule01.CODE });
        ValidationLayerResult vlr = validateEad(PATH_TESTDATA + "/" + path,
                AP2023Profile.ARCH_DESC, ValidationLayers.ENCODING);
        assertEquals(vypisChyby, vlr.getPravidlo(Rule01.CODE).getVypisChyby(), path);
    }

    private void testEnc(String path,
                         ValidationStatus status,
                         String[] oks,
                         String[] fails) {
        testEad(PATH_TESTDATA + "/" + path,
                AP2023Profile.ARCH_DESC,
                ValidationLayers.ENCODING,
                status,
                oks, fails);

    }

}
