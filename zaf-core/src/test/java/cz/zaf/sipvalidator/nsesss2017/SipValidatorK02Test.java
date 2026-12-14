package cz.zaf.sipvalidator.nsesss2017;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import cz.zaf.common.result.RuleValidationError;
import cz.zaf.common.result.ValidationStatus;
import cz.zaf.sipvalidator.nsesss2017.pravidla02.kod00_09.Pravidlo1;
import cz.zaf.sipvalidator.nsesss2017.profily.ZakladniProfilValidace;
import cz.zaf.sipvalidator.sip.SipInfo.LoadType;

public class SipValidatorK02Test extends SipValidatorTestBase {

    static public final String PATH_DATA_K02 = "testdata/NSESSS2017/02 KONTROLA ZNAKOVE SADY";

    void testPackageK02(String path,
                        ValidationStatus stavKontroly, String[] pravidlaOk, String[] pravidlaChybna) {
        testPackage(PATH_DATA_K02 + "/" + path, LoadType.LT_DIR,
                    ZakladniProfilValidace.SKARTACE_METADATA,
                    TypUrovenKontroly.ZNAKOVE_SADY,
                    stavKontroly, pravidlaOk, pravidlaChybna);
    }

    /**
     * Ověří text chyby kod1: chybějící kódování v XML deklaraci a prázdný soubor
     * jsou chybou pravidla, ne vnitřní chybou validátoru (#98).
     */
    void testKod1Hlaseni(String path, String vypisChyby) {
        RuleValidationError err = validatePackage(PATH_DATA_K02 + "/" + path, LoadType.LT_DIR,
                ZakladniProfilValidace.SKARTACE_METADATA, TypUrovenKontroly.ZNAKOVE_SADY)
                .getPravidlo(Pravidlo1.KOD);
        assertNotNull(err, () -> path + ": chybí chyba pravidla " + Pravidlo1.KOD);
        assertEquals(vypisChyby, err.getVypisChyby(), path);
    }

    @Test
    void testK02_01() {
        testPackageK02("kod1-chyba1", ValidationStatus.ERROR,
                       new String[] {},
                       new String[] { Pravidlo1.KOD });
    }

    @Test
    void testK02_02() {
        testPackageK02("kod1-chyba2", ValidationStatus.ERROR,
                       new String[] {},
                       new String[] { Pravidlo1.KOD });
    }

    @Test
    void testK02_03() {
        testPackageK02("kod1-chyba3", ValidationStatus.ERROR,
                       new String[] {},
                       new String[] { Pravidlo1.KOD });
    }

    @Test
    void testK02_04() {
        testPackageK02("kod1-chyba4", ValidationStatus.ERROR,
                       new String[] {},
                       new String[] { Pravidlo1.KOD });
    }

    @Test
    void testK02_05() {
        testPackageK02("kod1-chyba5", ValidationStatus.ERROR,
                       new String[] {},
                       new String[] { Pravidlo1.KOD });
    }

    @Test
    void testK02_06() {
        testPackageK02("kod1-chyba6", ValidationStatus.ERROR,
                       new String[] {},
                       new String[] { Pravidlo1.KOD });
    }

    @Test
    void testK02_07() {
        testPackageK02("kod1-chyba7", ValidationStatus.ERROR,
                       new String[] {},
                       new String[] { Pravidlo1.KOD });
    }

    @Test
    void testK02_08() {
        testPackageK02("kod1-chyba8", ValidationStatus.ERROR,
                       new String[] {},
                       new String[] { Pravidlo1.KOD });
    }

    @Test
    void testK02_09() {
        testPackageK02("kod1-chyba9", ValidationStatus.ERROR,
                       new String[] {},
                       new String[] { Pravidlo1.KOD });
    }

    @Test
    void testK02_10() {
        testPackageK02("kod1-chyba10", ValidationStatus.ERROR,
                       new String[] {},
                       new String[] { Pravidlo1.KOD });
    }

    @Test
    void testK02_11() {
        testPackageK02("kod1-chyba11", ValidationStatus.ERROR,
                       new String[] {},
                       new String[] { Pravidlo1.KOD });
    }

    /**
     * kod1: bez XML deklarace (#98).
     */
    @Test
    void testK02_12() {
        testPackageK02("kod1-chyba12", ValidationStatus.ERROR,
                       new String[] {},
                       new String[] { Pravidlo1.KOD });
        testKod1Hlaseni("kod1-chyba12", "XML deklarace neuvádí kódování (atribut encoding). Kódování souboru: utf-8.");
    }

    /**
     * kod1: XML deklarace bez kódování (#98).
     */
    @Test
    void testK02_13() {
        testPackageK02("kod1-chyba13", ValidationStatus.ERROR,
                       new String[] {},
                       new String[] { Pravidlo1.KOD });
        testKod1Hlaseni("kod1-chyba13", "XML deklarace neuvádí kódování (atribut encoding). Kódování souboru: utf-8.");
    }

    /**
     * kod1: prázdný soubor (#98).
     */
    @Test
    void testK02_14() {
        testPackageK02("kod1-chyba14", ValidationStatus.ERROR,
                       new String[] {},
                       new String[] { Pravidlo1.KOD });
        testKod1Hlaseni("kod1-chyba14", "Soubor mets.xml je prázdný.");
    }

    /**
     * kod1: soubor jen s mezerami a konci řádků (#98).
     */
    @Test
    void testK02_15() {
        testPackageK02("kod1-chyba15", ValidationStatus.ERROR,
                       new String[] {},
                       new String[] { Pravidlo1.KOD });
        testKod1Hlaseni("kod1-chyba15", "Soubor mets.xml obsahuje jen bílé znaky (mezery, tabulátory, konce řádků).");
    }

    /**
     * kod1: soubor ve windows-1250 bez deklarace kódování, detekce bez deklarace určí windows-1252 (#99).
     */
    @Test
    void testK02_16() {
        testPackageK02("kod1-chyba16", ValidationStatus.ERROR,
                       new String[] {},
                       new String[] { Pravidlo1.KOD });
        testKod1Hlaseni("kod1-chyba16", "Kódování souboru: windows-1252. Deklarované kódování: neuvedeno.");
    }

    @Test
    void testK02_OK_1() {
        testPackageK02("kod1-OK", ValidationStatus.OK,
                       new String[] { Pravidlo1.KOD },
                       new String[] {});
    }
}
