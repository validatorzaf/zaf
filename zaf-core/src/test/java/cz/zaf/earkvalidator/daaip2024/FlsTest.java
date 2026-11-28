package cz.zaf.earkvalidator.daaip2024;

import org.junit.jupiter.api.Test;

import cz.zaf.common.result.ValidationStatus;
import cz.zaf.earkvalidator.ValidationLayers;
import cz.zaf.earkvalidator.layers.fls.fls00_09.Rule01;
import cz.zaf.earkvalidator.layers.fls.fls00_09.Rule02;
import cz.zaf.earkvalidator.layers.fls.fls00_09.Rule03;
import cz.zaf.earkvalidator.layers.fls.fls00_09.Rule04;
import cz.zaf.earkvalidator.layers.fls.fls00_09.Rule05;
import cz.zaf.earkvalidator.layers.fls.fls00_09.Rule06;
import cz.zaf.earkvalidator.layers.fls.fls00_09.Rule07;
import cz.zaf.earkvalidator.layers.fls.fls00_09.Rule08;
import cz.zaf.earkvalidator.layers.fls.fls00_09.Rule09;
import cz.zaf.earkvalidator.profile.DAAIP2024Profile;

public class FlsTest extends AipValidatorTestBase  {
	static public final String PATH_TESTDATA = "testdata/DAAIP2024";
	static final String PREMIS_PATH = "metadata/preservation/PREMIS.xml";
	static final String EAD_CONTEXT_PATH = "metadata/descriptive/EAD-CONTEXT.xml";

    @Test
    void testFls_01_OK01() {
    	testFls("OK1/8b58672e-7893-45c3-ab37-2b133389329d",
                ValidationStatus.OK,
                new String[] { Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule05.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE },
                new String[] {});
    }	

    /**
     * Rozšířený AIP:
     * <ul>
     * <li>dokumentace a schémata,</li>
     * <li>PACKAGE-INFO.xml s událostmi exp a ipc,</li>
     * <li>kontextuální archivní popis podle profilu CZ_EAD3_PROFILE_20240301,
     * kontrola profilem kontextuálního popisu (#69),</li>
     * <li>objekt popsaný ve dvou souborech PREMIS (PREMIS.xml a PREMIS2.xml) se shodným
     * součtem a velikostí, navíc součet sha256, který se s METS.xml neporovnává (#72).</li>
     * </ul>
     */
    @Test
    void testFls_01_OK02() {
    	String path = PATH_TESTDATA + "/OK2/8b58672e-7893-45c3-ab37-2b133389329d";
    	testFls("OK2/8b58672e-7893-45c3-ab37-2b133389329d",
                ValidationStatus.OK,
                new String[] { Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule05.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE },
                new String[] {});
    	// vcetne vnorenych kontrol PACKAGE-INFO.xml, PREMIS.xml, PREMIS2.xml, pruvodka.xml a EAD-CONTEXT.xml
    	testFull(path, DAAIP2024Profile.AIP, true);
    	testEadContext(path, DAAIP2024Profile.AIP, ValidationStatus.OK);
    }

    /**
     * Změnový balíček s kontextuálním popisem s archdesc/@level="otherlevel" (balicek).
     * Inherentní popis to připouští (obs35a), kontextuální ne (obs35).
     */
    @Test
    void testFls_05_CHYBA01() {
    	String path = PATH_TESTDATA + "/07-KONTROLA SOUBORU/05-CHYBA01/04ccc520-c5a9-4c9f-a83f-28d91fd37aa7";
    	testFlsSipChange("07-KONTROLA SOUBORU/05-CHYBA01/04ccc520-c5a9-4c9f-a83f-28d91fd37aa7",
                ValidationStatus.OK,
                new String[] { Rule01.CODE, Rule02.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE },
                new String[] {});
    	testEadContext(path, DAAIP2024Profile.SIP_CHANGE, ValidationStatus.ERROR);
    	testFull(path, DAAIP2024Profile.SIP_CHANGE, false);
    }

    /**
     * AIP s kontextuálním popisem s archdesc/@level="otherlevel" (balicek).
     */
    @Test
    void testFls_05_CHYBA02() {
    	String path = PATH_TESTDATA + "/07-KONTROLA SOUBORU/05-CHYBA02/8b58672e-7893-45c3-ab37-2b133389329d";
    	testFls("07-KONTROLA SOUBORU/05-CHYBA02/8b58672e-7893-45c3-ab37-2b133389329d",
                ValidationStatus.OK,
                new String[] { Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule05.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE },
                new String[] {});
    	testEadContext(path, DAAIP2024Profile.AIP, ValidationStatus.ERROR);
    	testFull(path, DAAIP2024Profile.AIP, false);
    }

    /**
     * Změnový balíček:
     * <ul>
     * <li>PREMIS.xml s událostí vzniku kontextuálního popisu (CZDAP-IPM0002, #68),</li>
     * <li>kontextuální popis kontrolovaný profilem kontextuálního popisu (obs35, #69),</li>
     * <li>volitelný control/filedesc/titlestmt/subtitle, který obs999 nehlásí (obs5a, #71),</li>
     * <li>profil CZ_EAD3_PROFILE_20260501 (#70): jiné datace DISPATCH a DELIVERY (obs56),
     * barevnost COLOR a písmo WRITING (obs74b), legenda LEGEND u druhu lio (obs74c).</li>
     * </ul>
     */
    @Test
    void testFls_05_OK03() {
    	String path = PATH_TESTDATA + "/OK3/04ccc520-c5a9-4c9f-a83f-28d91fd37aa7";
    	testFlsSipChange("OK3/04ccc520-c5a9-4c9f-a83f-28d91fd37aa7",
                ValidationStatus.OK,
                new String[] { Rule01.CODE, Rule02.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE },
                new String[] {});
    	// vcetne vnorenych kontrol PACKAGE-INFO.xml, PREMIS.xml a EAD-CONTEXT.xml
    	testFull(path, DAAIP2024Profile.SIP_CHANGE, true);
    	testAip(path, DAAIP2024Profile.SIP_CHANGE,
    			cz.zaf.premisvalidator.ValidationLayers.OBSAH,
    			ValidationStatus.OK,
    			new String[] { cz.zaf.premisvalidator.layers.obs.obs00_09.Rule02.CODE },
    			new String[] {},
    			PREMIS_PATH);
    	testAip(path, DAAIP2024Profile.SIP_CHANGE,
    			cz.zaf.eadvalidator.ap2023.ValidationLayers.OBSAH,
    			ValidationStatus.OK,
    			new String[] {
    					cz.zaf.eadvalidator.ap2023.layers.obs.obs00_09.Rule05a.CODE,
    					cz.zaf.eadvalidator.ap2023.layers.obs.obs30_39.Rule35.CODE,
    					cz.zaf.eadvalidator.ap2023.layers.obs.obs50_59.Rule56.CODE,
    					cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79.Rule74b.CODE,
    					cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79.Rule74c.CODE,
    					cz.zaf.eadvalidator.ap2023.layers.obs.obs900_999.Rule999.CODE },
    			new String[] {},
    			EAD_CONTEXT_PATH);
    }

    /**
     * Změnový balíček s kontextuálním popisem s opakovaným subtitle (obs5a, #71).
     */
    @Test
    void testFls_05_CHYBA03() {
    	String path = PATH_TESTDATA + "/07-KONTROLA SOUBORU/05-CHYBA03/04ccc520-c5a9-4c9f-a83f-28d91fd37aa7";
    	testFlsSipChange("07-KONTROLA SOUBORU/05-CHYBA03/04ccc520-c5a9-4c9f-a83f-28d91fd37aa7",
                ValidationStatus.OK,
                new String[] { Rule01.CODE, Rule02.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE },
                new String[] {});
    	testFull(path, DAAIP2024Profile.SIP_CHANGE, false);
    	testEadContextSubtitle(path, ValidationStatus.ERROR);
    }

    private void testEadContextSubtitle(String path, ValidationStatus status) {
    	String obs5a = cz.zaf.eadvalidator.ap2023.layers.obs.obs00_09.Rule05a.CODE;
    	String obs999 = cz.zaf.eadvalidator.ap2023.layers.obs.obs900_999.Rule999.CODE;
    	testAip(path, DAAIP2024Profile.SIP_CHANGE,
    			cz.zaf.eadvalidator.ap2023.ValidationLayers.OBSAH,
    			status,
    			status == ValidationStatus.OK ? new String[] { obs5a, obs999 } : new String[] {},
    			status == ValidationStatus.OK ? new String[] {} : new String[] { obs5a },
    			EAD_CONTEXT_PATH);
    }

    /**
     * Kontrola obsahu EAD-CONTEXT.xml ve vnořené kontrole EAD.
     * Pravidlo obs35 je jen v profilu kontextuálního popisu.
     */
    private void testEadContext(String path, DAAIP2024Profile profile, ValidationStatus status) {
    	String rule = cz.zaf.eadvalidator.ap2023.layers.obs.obs30_39.Rule35.CODE;
    	testAip(path, profile,
    			cz.zaf.eadvalidator.ap2023.ValidationLayers.OBSAH,
    			status,
    			status == ValidationStatus.OK ? new String[] { rule } : new String[] {},
    			status == ValidationStatus.OK ? new String[] {} : new String[] { rule },
    			EAD_CONTEXT_PATH);
    }

    /**
     * Změnový balíček s PREMIS.xml s nepovoleným typem události (ing).
     * Chybí tím i událost cre, proto selže i fls06.
     */
    @Test
    void testFls_04_CHYBA01() {
    	String path = PATH_TESTDATA + "/07-KONTROLA SOUBORU/04-CHYBA01/04ccc520-c5a9-4c9f-a83f-28d91fd37aa7";
    	testFlsSipChange("07-KONTROLA SOUBORU/04-CHYBA01/04ccc520-c5a9-4c9f-a83f-28d91fd37aa7",
                ValidationStatus.ERROR,
                new String[] { Rule01.CODE, Rule02.CODE, Rule04.CODE, Rule05.CODE },
                new String[] { Rule06.CODE });
    	testAip(path,
    			DAAIP2024Profile.SIP_CHANGE,
    			cz.zaf.premisvalidator.ValidationLayers.OBSAH,
    			ValidationStatus.ERROR,
    			new String[] {},
    			new String[] { cz.zaf.premisvalidator.layers.obs.obs00_09.Rule02.CODE },
    			PREMIS_PATH);
    	testFull(path, DAAIP2024Profile.SIP_CHANGE, false);
    }

    /**
     * Změnový balíček bez PREMIS.xml - vznik kontextuálního popisu
     * není zdokumentován (CZDAP-IPM0002).
     */
    @Test
    void testFls_06_CHYBA01() {
    	testFls06Error("06-CHYBA01");
    }

    /**
     * Událost cre odkazuje na kontextuální popis jen v roli sou, nikoliv out.
     */
    @Test
    void testFls_06_CHYBA02() {
    	testFls06Error("06-CHYBA02");
    }

    /**
     * Agent v roli imp není software.
     */
    @Test
    void testFls_06_CHYBA03() {
    	testFls06Error("06-CHYBA03");
    }

    /**
     * Událost cre odkazuje na kontextuální popis, ale chybí objekt typu soubor.
     */
    @Test
    void testFls_06_CHYBA04() {
    	testFls06Error("06-CHYBA04");
    }

    /**
     * Výstupem události cre je jiný objekt než kontextuální popis.
     */
    @Test
    void testFls_06_CHYBA05() {
    	testFls06Error("06-CHYBA05");
    }

    private void testFls06Error(String dir) {
    	String path = "07-KONTROLA SOUBORU/" + dir + "/04ccc520-c5a9-4c9f-a83f-28d91fd37aa7";
    	testFlsSipChange(path,
                ValidationStatus.ERROR,
                new String[] { Rule01.CODE, Rule02.CODE, Rule04.CODE, Rule05.CODE },
                new String[] { Rule06.CODE });
    	// chyba fls06 se musi projevit v celkovem vysledku
    	// i kdyz vnorene kontroly PREMIS projdou
    	testFull(PATH_TESTDATA + "/" + path, DAAIP2024Profile.SIP_CHANGE, false);
    }

    @Test
    void testFls_01_CHYBA01() {
    	testFls("07-KONTROLA SOUBORU/01-CHYBA01/8b58672e-7893-45c3-ab37-2b133389329d",
                ValidationStatus.ERROR,
                new String[] { Rule02.CODE },
                new String[] { Rule01.CODE });
    }	

    /**
     * Odkaz na soubor mimo balíček (representations/submission/data/komponenty/../../../../../priloha.pdf).
     * Cesta projde kontrolou předpony v obs30, soubor existuje a odpovídá
     * deklarované velikosti i součtu, odkaz hlásí jen fls01, ostatní pravidla jej přeskočí.
     */
    @Test
    void testFls_01_CHYBA02() {
    	testFls("07-KONTROLA SOUBORU/01-CHYBA02/8b58672e-7893-45c3-ab37-2b133389329d",
                ValidationStatus.ERROR,
                new String[] { Rule02.CODE, Rule03.CODE, Rule05.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE },
                new String[] { Rule01.CODE });
    }

    @Test
    void testFls_02_CHYBA01() {
    	testFls("07-KONTROLA SOUBORU/02-CHYBA01/8b58672e-7893-45c3-ab37-2b133389329d",
                ValidationStatus.ERROR,
                new String[] { Rule01.CODE },
                new String[] { Rule02.CODE });
    }

    /**
     * Chybný kontrolní součet v METS.xml u dmdSec/mdRef (#72).
     */
    @Test
    void testFls_07_CHYBA01() {
    	testFls07Error("07-CHYBA01");
    }

    /**
     * Chybný kontrolní součet v METS.xml u amdSec/digiprovMD/mdRef (#72).
     */
    @Test
    void testFls_07_CHYBA02() {
    	testFls07Error("07-CHYBA02");
    }

    /**
     * Chybný kontrolní součet v METS.xml u fileSec/fileGrp/file (#72).
     */
    @Test
    void testFls_07_CHYBA03() {
    	testFls07Error("07-CHYBA03");
    }

    private void testFls07Error(String dir) {
    	String path = "07-KONTROLA SOUBORU/" + dir + "/8b58672e-7893-45c3-ab37-2b133389329d";
    	testFls(path,
                ValidationStatus.ERROR,
                new String[] { Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule05.CODE, Rule08.CODE, Rule09.CODE },
                new String[] { Rule07.CODE });
    }

    /**
     * Kontrolní součet v PREMIS se liší od METS.xml (#72).
     */
    @Test
    void testFls_08_CHYBA01() {
    	testFls("07-KONTROLA SOUBORU/08-CHYBA01/8b58672e-7893-45c3-ab37-2b133389329d",
                ValidationStatus.ERROR,
                new String[] { Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule05.CODE, Rule07.CODE, Rule09.CODE },
                new String[] { Rule08.CODE });
    }

    /**
     * Objekt je popsán ve dvou souborech PREMIS, novější PREMIS2.xml uvádí správný
     * součet, starší PREMIS.xml zastaralý. Zastaralá hodnota je chybou (CZDAX-PMP0101, #72).
     */
    @Test
    void testFls_08_CHYBA02() {
    	testFls("07-KONTROLA SOUBORU/08-CHYBA02/8b58672e-7893-45c3-ab37-2b133389329d",
                ValidationStatus.ERROR,
                new String[] { Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule05.CODE, Rule07.CODE, Rule09.CODE },
                new String[] { Rule08.CODE });
    }

    /**
     * Objekt je popsán ve dvou souborech PREMIS, novější PREMIS2.xml uvádí správnou
     * velikost, starší PREMIS.xml zastaralou. Zastaralá hodnota je chybou (CZDAX-PMP0101, #72).
     */
    @Test
    void testFls_09_CHYBA02() {
    	testFls("07-KONTROLA SOUBORU/09-CHYBA02/8b58672e-7893-45c3-ab37-2b133389329d",
                ValidationStatus.ERROR,
                new String[] { Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule05.CODE, Rule07.CODE, Rule08.CODE },
                new String[] { Rule09.CODE });
    }

    /**
     * Velikost v PREMIS se liší od METS.xml (#72).
     */
    @Test
    void testFls_09_CHYBA01() {
    	testFls("07-KONTROLA SOUBORU/09-CHYBA01/8b58672e-7893-45c3-ab37-2b133389329d",
                ValidationStatus.ERROR,
                new String[] { Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule05.CODE, Rule07.CODE, Rule08.CODE },
                new String[] { Rule09.CODE });
    }

    /**
     * Chybějící PREMIS.xml hlásí jen fls01, fls08 a fls09 jej přeskočí.
     */
    @Test
    void testFls_01_CHYBA01_premis() {
    	testFls("07-KONTROLA SOUBORU/01-CHYBA01/8b58672e-7893-45c3-ab37-2b133389329d",
                ValidationStatus.ERROR,
                new String[] { Rule07.CODE, Rule08.CODE, Rule09.CODE },
                new String[] { Rule01.CODE });
    }

    private void testFls(String path,
            ValidationStatus status,
            String[] oks,
            String[] fails) {
		testAip(PATH_TESTDATA + "/" + path,
				DAAIP2024Profile.AIP,
				ValidationLayers.FILES,
				status, oks, fails);
	}
    
    private void testFlsSipChange(String path,
            ValidationStatus status,
            String[] oks,
            String[] fails) {
		testAip(PATH_TESTDATA + "/" + path,
				DAAIP2024Profile.SIP_CHANGE,
				ValidationLayers.FILES,
				status, oks, fails);
	}    
}
