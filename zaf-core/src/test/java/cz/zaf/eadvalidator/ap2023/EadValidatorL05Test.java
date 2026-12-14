package cz.zaf.eadvalidator.ap2023;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.common.result.RuleValidationError;
import cz.zaf.common.result.ValidationLayerResult;
import cz.zaf.common.result.ValidationStatus;
import cz.zaf.eadvalidator.ap2023.layers.obs.ContentValidationLayer;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs00_09.Rule01;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs00_09.Rule02;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs00_09.Rule03;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs00_09.Rule04;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs00_09.Rule04a;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs00_09.Rule05;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs00_09.Rule05a;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs00_09.Rule06;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs00_09.Rule07;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs00_09.Rule08;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs00_09.Rule09;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs100_109.Rule101;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs100_109.Rule103;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs100_109.Rule103a;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs100_109.Rule104;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs100_109.Rule104a;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs100_109.Rule105;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs100_109.Rule106;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs100_109.Rule107;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs10_19.Rule11;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs10_19.Rule12;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs10_19.Rule13;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs10_19.Rule14;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs10_19.Rule15;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs10_19.Rule16;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs10_19.Rule17;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs10_19.Rule18;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs10_19.Rule19;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs20_29.Rule20;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs20_29.Rule21;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs20_29.Rule22;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs20_29.Rule23;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs20_29.Rule24;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs20_29.Rule24a;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs20_29.Rule25;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs30_39.Rule31;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs30_39.Rule35;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs30_39.Rule35a;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs30_39.Rule36;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs30_39.Rule36a;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs30_39.Rule36b;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs30_39.Rule37;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs30_39.Rule37a;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs30_39.Rule38;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs40_49.Rule42;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs40_49.Rule43;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs40_49.Rule44;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs40_49.Rule45;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs40_49.Rule45a;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs40_49.Rule49;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs50_59.Rule50;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs50_59.Rule50a;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs50_59.Rule51;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs50_59.Rule52;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs50_59.Rule53;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs50_59.Rule54;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs50_59.Rule55;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs50_59.Rule56;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs50_59.Rule57;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs50_59.Rule58;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs60_69.Rule60;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs60_69.Rule61;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs60_69.Rule62;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs60_69.Rule63;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs60_69.Rule64;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs60_69.Rule65;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs60_69.Rule66;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs60_69.Rule67;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs60_69.Rule68;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs60_69.Rule69;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79.Rule70;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79.Rule71;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79.Rule72;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79.Rule73;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79.Rule74;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79.Rule74a;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79.Rule74b;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79.Rule74c;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79.Rule74d;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79.Rule75;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79.Rule77;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79.Rule78;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs70_79.Rule79;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs80_89.Rule80;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs80_89.Rule81;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs80_89.Rule82;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs80_89.Rule83;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs80_89.Rule84;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs80_89.Rule85;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs80_89.Rule89;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs90_99.Rule93;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs90_99.Rule94;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs90_99.Rule95;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs90_99.Rule96;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs90_99.Rule96a;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs90_99.Rule96b;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs90_99.Rule97;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs90_99.Rule98;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs90_99.Rule99;
import cz.zaf.eadvalidator.ap2023.layers.obs.obs900_999.Rule999;

import cz.zaf.eadvalidator.ap2023.profile.AP2023Profile;
import cz.zaf.validator.TestHelper;

public class EadValidatorL05Test extends EadValidatorTestBase {

    static public final String PATH_TESTDATA = "testdata/AP2023";

    @Test
    void testObs_OK01() {
        testPomucka("sdilene_OK1.xml",
                ValidationStatus.OK,
                new String[]{
                    Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule35a.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE, Rule37a.CODE, Rule38.CODE,
                    Rule42.CODE, Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE, Rule55.CODE, Rule56.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule81.CODE, Rule82.CODE, Rule83.CODE, Rule84.CODE, Rule85.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule96.CODE, Rule97.CODE, Rule98.CODE, Rule99.CODE,
                    Rule101.CODE, Rule103.CODE, Rule104.CODE, Rule104a.CODE, Rule105.CODE
                },
                new String[]{});
    }

    @Test
    void testObs_OK02() {
        testPopis("sdilene_OK2.xml",
                ValidationStatus.OK,
                new String[]{
                    Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule35a.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE, Rule37a.CODE,
                    Rule42.CODE, Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE, Rule55.CODE, Rule56.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule81.CODE, Rule82.CODE, Rule83.CODE, Rule84.CODE, Rule85.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule96.CODE, Rule97.CODE, Rule98.CODE, Rule99.CODE,
                    Rule101.CODE, Rule103.CODE, Rule104.CODE, Rule104a.CODE, Rule105.CODE
                },
                new String[]{});
    }

    @Test
    void testObs_OK03() {
        testInherent("sdilene_OK3.xml",
                ValidationStatus.OK,
                new String[]{
                    Rule01.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule14.CODE, Rule16.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE,
                    Rule31.CODE, Rule35a.CODE, Rule36a.CODE, Rule36b.CODE, Rule37a.CODE,
                    Rule42.CODE, Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE, Rule55.CODE, Rule56.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE,
                    Rule80.CODE, Rule83.CODE, Rule84.CODE, Rule85.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule97.CODE, Rule98.CODE,
                    Rule101.CODE, Rule103.CODE, Rule104a.CODE
                },
                new String[]{});
    }

    @Test
    void testObs_OK04() {
        testPomucka("sdilene_OK4.xml",
                ValidationStatus.OK,
                new String[]{
                    Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule35a.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE, Rule37a.CODE,
                    Rule42.CODE, Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE, Rule55.CODE, Rule56.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule81.CODE, Rule82.CODE, Rule83.CODE, Rule84.CODE, Rule85.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule96.CODE, Rule97.CODE, Rule98.CODE, Rule99.CODE,
                    Rule101.CODE, Rule103.CODE, Rule104.CODE, Rule104a.CODE, Rule105.CODE
                },
                new String[]{});
    }

    @Test
    void testObs_01_chyba01() {
        testPopis("05-KONTROLA OBSAHU/001_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule01.CODE});
    }

    @Test
    void testObs_02_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/002_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule02.CODE});
    }

    @Test
    void testObs_02_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/002_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule02.CODE});
    }

    @Test
    void testObs_02_chyba03() {
        testPomucka("05-KONTROLA OBSAHU/002_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule02.CODE});
    }

    @Test
    void testObs_02_chyba04() {
        testPomucka("05-KONTROLA OBSAHU/002_chyba4.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule02.CODE});
    }

    @Test
    void testObs_02_chyba05() {
        testPomucka("05-KONTROLA OBSAHU/002_chyba5.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule02.CODE});
    }

    @Test
    void testObs_03_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/003_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule03.CODE});
    }

    @Test
    void testObs_03_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/003_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule03.CODE});
    }

    @Test
    void testObs_04_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/004_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule04.CODE});
    }

    @Test
    void testObs_04_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/004_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule04.CODE});
    }

    @Test
    void testObs_04a_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/004a_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule04a.CODE});
    }

    @Test
    void testObs_04a_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/004a_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule04a.CODE});
    }

    @Test
    void testObs_05_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/005_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule05.CODE});
    }

    @Test
    void testObs_05_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/005_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule05.CODE});
    }

    /**
     * Pravidla, která musí projít u inherentního popisu odvozeného z 056_OK1.xml
     * (obs5a: volitelný subtitle mimo archivní pomůcku).
     */
    static final String[] OBS5A_OK_RULES = {
            Rule01.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule14.CODE, Rule16.CODE, Rule18.CODE, Rule19.CODE,
            Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule24a.CODE, Rule25.CODE,
            Rule31.CODE, Rule35a.CODE, Rule36a.CODE, Rule36b.CODE, Rule37a.CODE, Rule38.CODE,
            Rule42.CODE, Rule43.CODE, Rule44.CODE, Rule45a.CODE, Rule49.CODE,
            Rule50.CODE, Rule50a.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE, Rule55.CODE, Rule56.CODE, Rule57.CODE, Rule58.CODE,
            Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
            Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
            Rule80.CODE, Rule83.CODE, Rule84.CODE, Rule85.CODE, Rule89.CODE,
            Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule96.CODE, Rule96a.CODE, Rule97.CODE, Rule98.CODE,
            Rule101.CODE, Rule103.CODE, Rule104a.CODE, Rule106.CODE
    };

    @Test
    void testObs_05a_OK01() {
        // jeden subtitle s prostou textovou hodnotou, obs999 jej nehlásí
        String[] okRules = Arrays.copyOf(OBS5A_OK_RULES, OBS5A_OK_RULES.length + 2);
        okRules[OBS5A_OK_RULES.length] = Rule05a.CODE;
        okRules[OBS5A_OK_RULES.length + 1] = Rule999.CODE;
        testInherent("05-KONTROLA OBSAHU/005a_OK1.xml",
                ValidationStatus.OK,
                okRules,
                new String[]{});
    }

    @Test
    void testObs_05a_OK02() {
        // subtitle neuveden - mimo archivní pomůcku je volitelný
        String[] okRules = Arrays.copyOf(OBS5A_OK_RULES, OBS5A_OK_RULES.length + 2);
        okRules[OBS5A_OK_RULES.length] = Rule05a.CODE;
        okRules[OBS5A_OK_RULES.length + 1] = Rule999.CODE;
        testInherent("05-KONTROLA OBSAHU/056_OK1.xml",
                ValidationStatus.OK,
                okRules,
                new String[]{});
    }

    @Test
    void testObs_05a_chyba01() {
        // opakovaný subtitle
        testInherent("05-KONTROLA OBSAHU/005a_chyba1.xml",
                ValidationStatus.ERROR,
                OBS5A_OK_RULES,
                new String[]{Rule05a.CODE});
        assertObs5aError("05-KONTROLA OBSAHU/005a_chyba1.xml", BaseCode.DUPLICITA);
    }

    @Test
    void testObs_05a_chyba02() {
        // subtitle se smíšeným obsahem (vnořený emph)
        testInherent("05-KONTROLA OBSAHU/005a_chyba2.xml",
                ValidationStatus.ERROR,
                OBS5A_OK_RULES,
                new String[]{Rule05a.CODE});
        assertObs5aError("05-KONTROLA OBSAHU/005a_chyba2.xml", BaseCode.CHYBNA_HODNOTA_ELEMENTU);
    }

    @Test
    void testObs_05a_chyba03() {
        // subtitle jen s bílými znaky; subtitle je označen jako ověřený, obs999 jej nehlásí
        String[] okRules = Arrays.copyOf(OBS5A_OK_RULES, OBS5A_OK_RULES.length + 1);
        okRules[OBS5A_OK_RULES.length] = Rule999.CODE;
        testInherent("05-KONTROLA OBSAHU/005a_chyba3.xml",
                ValidationStatus.ERROR,
                okRules,
                new String[]{Rule05a.CODE});
        assertObs5aError("05-KONTROLA OBSAHU/005a_chyba3.xml", BaseCode.CHYBNA_HODNOTA_ELEMENTU);
    }

    @Test
    void testObs_05a_pomucka() {
        // v archivní pomůcce se obs5a nespouští, chybějící subtitle hlásí obs5
        ValidationLayerResult vlr = validateEad(PATH_TESTDATA + "/05-KONTROLA OBSAHU/005_chyba1.xml",
                AP2023Profile.FINDING_AID,
                ValidationLayers.OBSAH);
        assertEquals(ValidationStatus.ERROR, vlr.getValidationStatus());
        assertEquals(null, vlr.getPravidlo(Rule05a.CODE));
        assertEquals(BaseCode.CHYBI_ELEMENT, vlr.getPravidlo(Rule05.CODE).getKodChyby());
    }

    private void assertObs5aError(String path, BaseCode expectedCode) {
        ValidationLayerResult vlr = validateEad(PATH_TESTDATA + "/" + path,
                AP2023Profile.EARK_INHERENT_DESC,
                ValidationLayers.OBSAH);
        RuleValidationError err = vlr.getPravidlo(Rule05a.CODE);
        assertEquals(expectedCode, err.getKodChyby(), () -> "Chyba obs5a: " + err);
    }

    @Test
    void testObs_06_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/006_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule06.CODE});
    }

    @Test
    void testObs_07_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/007_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule07.CODE});
    }

    @Test
    void testObs_07_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/007_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule07.CODE});
    }

    @Test
    void testObs_07_chyba03() {
        testPomucka("05-KONTROLA OBSAHU/007_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule07.CODE});
    }

    @Test
    void testObs_07_chyba04() {
        testPomucka("05-KONTROLA OBSAHU/007_chyba4.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule07.CODE});
    }

    @Test
    void testObs_08_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/008_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule08.CODE});
    }

    @Test
    void testObs_08_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/008_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule08.CODE});
    }

    @Test
    void testObs_08_chyba03() {
        testPomucka("05-KONTROLA OBSAHU/008_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule08.CODE});
    }

    @Test
    void testObs_08_chyba04() {
        testPomucka("05-KONTROLA OBSAHU/008_chyba4.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule08.CODE});
    }

    @Test
    void testObs_09_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/009_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule09.CODE});
    }

    @Test
    void testObs_09_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/009_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule09.CODE});
    }

    @Test
    void testObs_09_chyba03() {
        testPomucka("05-KONTROLA OBSAHU/009_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule09.CODE});
    }

    @Test
    void testObs_09_chyba04() {
        testPomucka("05-KONTROLA OBSAHU/009_chyba4.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule09.CODE});
    }

    @Test
    void testObs_07_chyba05() {
        // text a vnořený element v <date>
        testPomucka("05-KONTROLA OBSAHU/007_chyba5.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule07.CODE});
    }

    /**
     * obs7, obs8, obs9: hlášení uvádí název vnořeného elementu, ne označení objektu JAXBElement,
     * prázdný element &lt;date&gt; je hlášen jako prázdná hodnota.
     */
    @Test
    void testObs_07_09_vypisChyby() {
        String vnorenyAbbr = "Chybná hodnota elementu, obsahuje vnořený element <abbr>.";
        assertObsVypisChyby("05-KONTROLA OBSAHU/007_chyba4.xml", Rule07.CODE, vnorenyAbbr);
        assertObsVypisChyby("05-KONTROLA OBSAHU/008_chyba4.xml", Rule08.CODE, vnorenyAbbr);
        assertObsVypisChyby("05-KONTROLA OBSAHU/009_chyba4.xml", Rule09.CODE, vnorenyAbbr);
        assertObsVypisChyby("05-KONTROLA OBSAHU/007_chyba5.xml", Rule07.CODE,
                "Chybná hodnota elementu, obsahuje vnořený element <emph>.");
        assertObsVypisChyby("05-KONTROLA OBSAHU/007_chyba3.xml", Rule07.CODE, "Prázdná hodnota elementu.");
    }

    private void assertObsVypisChyby(String path, String ruleCode, String vypisChyby) {
        ValidationLayerResult vlr = validateEad(PATH_TESTDATA + "/" + path,
                AP2023Profile.FINDING_AID,
                ValidationLayers.OBSAH);
        RuleValidationError err = vlr.getPravidlo(ruleCode);
        assertNotNull(err, path);
        assertEquals(BaseCode.CHYBNA_HODNOTA_ELEMENTU, err.getKodChyby(), path);
        assertEquals(vypisChyby, err.getVypisChyby(), path);
        assertTrue(err.getMistoChyby().endsWith("element: <ead:date>"), () -> path + ": " + err.getMistoChyby());
    }

    @Test
    void testObs_11_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/011_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule11.CODE});
    }

    @Test
    void testObs_11_chyba03() {
        testPomucka("05-KONTROLA OBSAHU/011_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule11.CODE});
    }

    @Test
    void testObs_11_chyba05() {
        testPomucka("05-KONTROLA OBSAHU/011_chyba5.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule11.CODE});
    }

    @Test
    void testObs_12_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/012_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE, Rule11.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule12.CODE});
    }

    @Test
    void testObs_12_chyba03() {
        testPomucka("05-KONTROLA OBSAHU/012_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE, Rule11.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule12.CODE});
    }

    @Test
    void testObs_12_chyba05() {
        testPomucka("05-KONTROLA OBSAHU/012_chyba5.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE, Rule11.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule12.CODE});
    }

    @Test
    void testObs_13_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/013_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule13.CODE});
    }

    @Test
    void testObs_14_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/014_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule14.CODE});
    }

    @Test
    void testObs_15_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/015_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule15.CODE});
    }

    @Test
    void testObs_15_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/015_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule15.CODE});
    }

    @Test
    void testObs_16_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/016_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule16.CODE});
    }

    @Test
    void testObs_17_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/017_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule17.CODE});
    }

    @Test
    void testObs_18_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/018_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule18.CODE});
    }

    @Test
    void testObs_19_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/019_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule19.CODE});
    }

    @Test
    void testObs_19_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/019_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule19.CODE});
    }

    @Test
    void testObs_20_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/020_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule20.CODE});
    }

    @Test
    void testObs_20_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/020_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule20.CODE});
    }

    @Test
    void testObs_21_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/021_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE, Rule20.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule21.CODE});
    }

    @Test
    void testObs_20_chyba03() {
        // chybí <agencycode>: hlásí jen obs20, obs21 a obs51 nespadnou na výjimce
        testPomucka("05-KONTROLA OBSAHU/020_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE, Rule79.CODE},
                new String[]{Rule20.CODE});
        ValidationLayerResult vlr = validateEad(PATH_TESTDATA + "/05-KONTROLA OBSAHU/020_chyba3.xml",
                AP2023Profile.FINDING_AID,
                ValidationLayers.OBSAH);
        assertEquals(BaseCode.CHYBI_ELEMENT, vlr.getPravidlo(Rule20.CODE).getKodChyby());
    }

    @Test
    void testObs_21_chyba02() {
        // neplatné číslo archivu v <agencycode>: hlásí obs21, obs51 prefix referenčního označení nekontroluje
        testPomucka("05-KONTROLA OBSAHU/021_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE, Rule79.CODE},
                new String[]{Rule21.CODE});
    }

    @Test
    void testObs_22_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/022_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule22.CODE});
    }

    @Test
    void testObs_23_OK01() {
        // druh pomůcky PROZ_INV_SEZNAM s názvem podle profilu, pravidla CZ_ZP1958 (#82)
        testPomucka("05-KONTROLA OBSAHU/023_OK1.xml",
                ValidationStatus.OK,
                new String[]{
                    Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule35a.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE, Rule37a.CODE, Rule38.CODE,
                    Rule42.CODE, Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE, Rule55.CODE, Rule56.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule81.CODE, Rule82.CODE, Rule83.CODE, Rule84.CODE, Rule85.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule96.CODE, Rule97.CODE, Rule98.CODE, Rule99.CODE,
                    Rule101.CODE, Rule103.CODE, Rule104.CODE, Rule104a.CODE, Rule105.CODE
                },
                new String[]{});
    }

    @Test
    void testObs_23_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/023_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule23.CODE});
    }

    @Test
    void testObs_23_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/023_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule23.CODE});
    }

    @Test
    void testObs_23_chyba03() {
        testPomucka("05-KONTROLA OBSAHU/023_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule23.CODE});
    }

    @Test
    void testObs_23_chyba04() {
        testPomucka("05-KONTROLA OBSAHU/023_chyba4.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule23.CODE});
    }

    @Test
    void testObs_23_chyba05() {
        testPomucka("05-KONTROLA OBSAHU/023_chyba5.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule23.CODE});
    }

    @Test
    void testObs_24_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/024_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule24.CODE});
    }

    @Test
    void testObs_25_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/025_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule25.CODE});
    }

    @Test
    void testObs_25_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/025_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule25.CODE});
    }

    @Test
    void testObs_25_chyba03() {
        testPomucka("05-KONTROLA OBSAHU/025_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule25.CODE});
    }

    @Test
    void testObs_25_chyba04() {
        testPomucka("05-KONTROLA OBSAHU/025_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule25.CODE});
    }

    @Test
    void testObs_25_chyba05() {
        testPomucka("05-KONTROLA OBSAHU/025_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule25.CODE});
    }

    @Test
    void testObs_31_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/031_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule31.CODE});
    }

    @Test
    void testObs_31_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/031_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule31.CODE});
    }

    @Test
    void testObs_31_chyba03() {
        testPomucka("05-KONTROLA OBSAHU/031_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule31.CODE});
    }

    @Test
    void testObs_31_chyba04() {
        testPomucka("05-KONTROLA OBSAHU/031_chyba4.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule31.CODE});
    }

    @Test
    void testObs_31_chyba05() {
        testPomucka("05-KONTROLA OBSAHU/031_chyba5.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule31.CODE});
    }

    @Test
    void testObs_35_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/035_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule35.CODE});
    }

    @Test
    void testObs_35a_chyba01() {
        testInherent("05-KONTROLA OBSAHU/035a_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{},
                new String[]{Rule35a.CODE});
    }

    @Test
    void testObs_36_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/036_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule36.CODE});
        // <c> bez atributu level: chyba pravidla s místem chyby, ne vnitřní chyba validátoru (#84)
        ValidationLayerResult vlr = validateEad(PATH_TESTDATA + "/05-KONTROLA OBSAHU/036_chyba1.xml",
                AP2023Profile.FINDING_AID,
                ValidationLayers.OBSAH);
        RuleValidationError err = vlr.getPravidlo(Rule36.CODE);
        assertEquals(BaseCode.CHYBI_ATRIBUT, err.getKodChyby());
        assertEquals("Chybí atribut level na elementu", err.getVypisChyby());
        assertNotNull(err.getMistoChyby());
    }

    @Test
    void testObs_36_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/036_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule36.CODE});
    }

    @Test
    void testObs_36_chyba03() {
        testPomucka("05-KONTROLA OBSAHU/036_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule36.CODE});
    }

    @Test
    void testObs_36a_chyba01() {
        testInherent("05-KONTROLA OBSAHU/036a_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{},
                new String[]{Rule36a.CODE});
    }

    @Test
    void testObs_36b_chyba01() {
        testInherent("05-KONTROLA OBSAHU/036b_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{},
                new String[]{Rule36b.CODE});
    }

    @Test
    void testObs_37_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/037_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule37.CODE});
    }

    @Test
    void testObs_37a_chyba01() {
        testInherent("05-KONTROLA OBSAHU/037a_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{},
                new String[]{Rule37a.CODE});
    }

    @Test
    void testObs_38_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/038_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule38.CODE});
    }

    @Test
    void testObs_42_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/042_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule42.CODE});
    }

    @Test
    void testObs_42_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/042_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule42.CODE});
    }

    @Test
    void testObs_42_chyba03() {
        testPopis("05-KONTROLA OBSAHU/042_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule42.CODE});
    }

    @Test
    void testObs_43_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/043_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule43.CODE});
    }

    @Test
    void testObs_44_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/044_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule44.CODE});
    }

    @Test
    void testObs_45_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/045_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule45.CODE});
    }

    @Test
    void testObs_45a_chyba01() {
        testInherent("05-KONTROLA OBSAHU/045a_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule45a.CODE});
    }

    @Test
    void testObs_45a_chyba02() {
        testInherent("05-KONTROLA OBSAHU/045a_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule999.CODE});
    }

    @Test
    void testObs_49_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/049_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule49.CODE});
    }

    @Test
    void testObs_50_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/050_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE, Rule51.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule50.CODE});
    }

    @Test
    void testObs_50_chyba02() {
        // Více chybných <unitid> v různých úrovních popisu,
        // pravidlo obs50 hlásí každý chybný <unitid> samostatnou chybou
        ValidationLayerResult vlr = validateEad(PATH_TESTDATA + "/05-KONTROLA OBSAHU/050_chyba2.xml",
                AP2023Profile.FINDING_AID,
                ValidationLayers.OBSAH);
        assertEquals(ValidationStatus.ERROR, vlr.getValidationStatus());

        List<RuleValidationError> obs50Errors = vlr.getPravidla().stream()
                .filter(p -> Rule50.CODE.equals(p.getId()))
                .toList();
        assertEquals(4, obs50Errors.size(), () -> "Očekávány 4 chyby obs50, nalezeno: " + obs50Errors);

        // chyby jsou hlášeny v pořadí dle dokumentu
        assertEquals(BaseCode.CHYBI_ATRIBUT, obs50Errors.get(0).getKodChyby()); // archdesc: chybí localtype
        assertEquals(BaseCode.CHYBNA_HODNOTA_ATRIBUTU, obs50Errors.get(1).getKodChyby()); // série: nepovolený localtype
        assertEquals(BaseCode.CHYBNA_HODNOTA_ATRIBUTU, obs50Errors.get(2).getKodChyby()); // jednotlivost: chybná hodnota label
        assertEquals(BaseCode.CHYBI_ATRIBUT, obs50Errors.get(3).getKodChyby()); // jednotlivost: chybí label
    }

    @Test
    void testObs_65_chyba03() {
        // Neplatný <accessrestrict> (prázdný <p>) na více úrovních popisu.
        // Pravidlo obs65 pokračuje ve vyhodnocení a hlásí každou vadnou úroveň zvlášť
        // (dříve se ukončilo po první chybě).
        ValidationLayerResult vlr = validateEad(PATH_TESTDATA + "/05-KONTROLA OBSAHU/065_chyba3.xml",
                AP2023Profile.FINDING_AID,
                ValidationLayers.OBSAH);
        assertEquals(ValidationStatus.ERROR, vlr.getValidationStatus());

        List<RuleValidationError> obs65Errors = vlr.getPravidla().stream()
                .filter(p -> Rule65.CODE.equals(p.getId()))
                .toList();
        // jedna chyba na každou vadnou úroveň: archdesc, série, jednotlivost
        assertEquals(3, obs65Errors.size(), () -> "Očekávány 3 chyby obs65, nalezeno: " + obs65Errors);
        obs65Errors.forEach(e -> assertEquals(BaseCode.CHYBI_HODNOTA_ELEMENTU, e.getKodChyby()));
    }

    @Test
    void testObs_50a_OK01() {
        // bezvýznamový prvek popisu (unitid s localtype="ID") na archdesc i na c
        testInherent("05-KONTROLA OBSAHU/050a_OK1.xml",
                ValidationStatus.OK,
                new String[]{
                    Rule01.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule14.CODE, Rule16.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule24a.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35a.CODE, Rule36a.CODE, Rule36b.CODE, Rule37a.CODE, Rule38.CODE,
                    Rule42.CODE, Rule43.CODE, Rule44.CODE, Rule45a.CODE, Rule49.CODE,
                    Rule50.CODE, Rule50a.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE, Rule55.CODE, Rule56.CODE, Rule57.CODE, Rule58.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule83.CODE, Rule84.CODE, Rule85.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule96.CODE, Rule96a.CODE, Rule97.CODE, Rule98.CODE,
                    Rule101.CODE, Rule103.CODE, Rule104a.CODE, Rule106.CODE
                },
                new String[]{});
    }

    @Test
    void testObs_50a_chyba01() {
        // hodnota bezvýznamového prvku popisu se neshoduje s atributem "id" jednotky popisu
        testInherent("05-KONTROLA OBSAHU/050a_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule50.CODE},
                new String[]{Rule50a.CODE});
    }

    @Test
    void testObs_50a_chyba02() {
        // bezvýznamový prvek popisu není jediným elementem v <did>
        testInherent("05-KONTROLA OBSAHU/050a_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule50.CODE},
                new String[]{Rule50a.CODE});
    }

    @Test
    void testObs_50a_chyba03() {
        // bezvýznamový prvek popisu má prázdnou hodnotu
        testInherent("05-KONTROLA OBSAHU/050a_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule50.CODE},
                new String[]{Rule50a.CODE});
    }

    @Test
    void testObs_51_OK01() {
        testPomucka("05-KONTROLA OBSAHU/051_OK1.xml",
                ValidationStatus.OK,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE, Rule79.CODE},
                new String[]{});
    }

    @Test
    void testObs_51_OK02() {
        testPomucka("05-KONTROLA OBSAHU/051_OK2.xml",
                ValidationStatus.OK,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE, Rule79.CODE},
                new String[]{});
    }

    @Test
    void testObs_51_OK03() {
        testPomucka("05-KONTROLA OBSAHU/051_OK3.xml",
                ValidationStatus.OK,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE, Rule79.CODE},
                new String[]{});
    }

    @Test
    void testObs_51_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/051_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule51.CODE});
    }

    @Test
    void testObs_51_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/051_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule51.CODE});
    }

    @Test
    void testObs_51_chyba03() {
        testPomucka("05-KONTROLA OBSAHU/051_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule51.CODE});
    }

    @Test
    void testObs_51_chyba04() {
        testPomucka("05-KONTROLA OBSAHU/051_chyba4.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule51.CODE});
    }

    @Test
    void testObs_51_chyba05() {
        testPomucka("05-KONTROLA OBSAHU/051_chyba5.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule51.CODE});
    }

    @Test
    void testObs_51_OK04() {
        testPomucka("05-KONTROLA OBSAHU/051_OK4.xml",
                ValidationStatus.OK,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE, Rule79.CODE},
                new String[]{});
    }

    @Test
    void testObs_51_chyba06() {
        testPomucka("05-KONTROLA OBSAHU/051_chyba6.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule51.CODE});
    }

    @Test
    void testObs_52_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/052_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule52.CODE});
    }

    @Test
    void testObs_53_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/053_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule53.CODE});
    }

    @Test
    void testObs_54_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/054_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule55.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule54.CODE});
    }

    @Test
    void testObs_55_chyba01() {
        testInherent("05-KONTROLA OBSAHU/055_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                        Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                        Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                        Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                        Rule43.CODE, Rule44.CODE, Rule49.CODE,
                        Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                        Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule55.CODE});
    }

    @Test
    void testObs_55_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/055_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule55.CODE});
    }

    @Test
    void testObs_56_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/056_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE, Rule55.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule56.CODE});
    }

    @Test
    void testObs_56_OK01() {
        // všechny typy jiných datací dle profilu, vč. DISPATCH, DELIVERY, PROCESSING, CLOSING (únor 2025)
        String[] okRules = Arrays.copyOf(OBS57_OK_RULES, OBS57_OK_RULES.length + 1);
        okRules[OBS57_OK_RULES.length] = Rule57.CODE;
        testInherent("05-KONTROLA OBSAHU/056_OK1.xml",
                ValidationStatus.OK,
                okRules,
                new String[]{});
    }

    static final String[] OBS57_OK_RULES = {
            Rule01.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule14.CODE, Rule16.CODE, Rule18.CODE, Rule19.CODE,
            Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule24a.CODE, Rule25.CODE,
            Rule31.CODE, Rule35a.CODE, Rule36a.CODE, Rule36b.CODE, Rule37a.CODE, Rule38.CODE,
            Rule42.CODE, Rule43.CODE, Rule44.CODE, Rule45a.CODE, Rule49.CODE,
            Rule50.CODE, Rule50a.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE, Rule55.CODE, Rule56.CODE, Rule58.CODE,
            Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
            Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
            Rule80.CODE, Rule83.CODE, Rule84.CODE, Rule85.CODE, Rule89.CODE,
            Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule96.CODE, Rule96a.CODE, Rule97.CODE, Rule98.CODE,
            Rule101.CODE, Rule103.CODE, Rule104a.CODE, Rule106.CODE
    };

    @Test
    void testObs_57_OK01() {
        // jeden celek (C, Y, YM, D, DT) i intervaly (C-C, Y-Y, YM-D, D-D)
        String[] okRules = Arrays.copyOf(OBS57_OK_RULES, OBS57_OK_RULES.length + 1);
        okRules[OBS57_OK_RULES.length] = Rule57.CODE;
        testInherent("05-KONTROLA OBSAHU/057_OK1.xml",
                ValidationStatus.OK,
                okRules,
                new String[]{});
    }

    @Test
    void testObs_57_chyba01() {
        // altrender="D" pro interval celého roku
        testInherent("05-KONTROLA OBSAHU/057_chyba1.xml",
                ValidationStatus.ERROR,
                OBS57_OK_RULES,
                new String[]{Rule57.CODE});
    }

    @Test
    void testObs_57_chyba02() {
        // todate je menší než fromdate
        testInherent("05-KONTROLA OBSAHU/057_chyba2.xml",
                ValidationStatus.ERROR,
                OBS57_OK_RULES,
                new String[]{Rule57.CODE});
    }

    @Test
    void testObs_57_chyba03() {
        // altrender="YM" pro interval dvou měsíců
        testInherent("05-KONTROLA OBSAHU/057_chyba3.xml",
                ValidationStatus.ERROR,
                OBS57_OK_RULES,
                new String[]{Rule57.CODE});
    }

    @Test
    void testObs_57_chyba04() {
        // altrender="Y" pro interval více let
        testInherent("05-KONTROLA OBSAHU/057_chyba4.xml",
                ValidationStatus.ERROR,
                OBS57_OK_RULES,
                new String[]{Rule57.CODE});
    }

    @Test
    void testObs_58_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/058_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE, Rule55.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE, Rule72.CODE},
                new String[]{Rule58.CODE});
    }
    
    @Test
    void testObs_60_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/060_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE},
                new String[]{Rule60.CODE});
    }

    @Test
    void testObs_60_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/060_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE},
                new String[]{Rule60.CODE});
    }

    @Test
    void testObs_61_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/061_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE},
                new String[]{Rule61.CODE});
    }

    @Test
    void testObs_61_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/061_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE},
                new String[]{Rule61.CODE});
    }

    @Test
    void testObs_62_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/062_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE},
                new String[]{Rule62.CODE});
    }

    @Test
    void testObs_62_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/062_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE},
                new String[]{Rule62.CODE});
    }

    @Test
    void testObs_63_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/063_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE},
                new String[]{Rule63.CODE});
    }

    @Test
    void testObs_63_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/063_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE},
                new String[]{Rule63.CODE});
    }

    @Test
    void testObs_64_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/064_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE},
                new String[]{Rule64.CODE});
    }

    @Test
    void testObs_64_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/064_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE},
                new String[]{Rule64.CODE});
    }

    @Test
    void testObs_65_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/065_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE},
                new String[]{Rule65.CODE});
    }

    @Test
    void testObs_65_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/065_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE},
                new String[]{Rule65.CODE});
    }

    @Test
    void testObs_66_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/066_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE},
                new String[]{Rule66.CODE});
    }

    @Test
    void testObs_66_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/066_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE},
                new String[]{Rule66.CODE});
    }

    @Test
    void testObs_67_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/067_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE},
                new String[]{Rule67.CODE});
    }

    @Test
    void testObs_67_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/067_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE},
                new String[]{Rule67.CODE});
    }

    @Test
    void testObs_68_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/068_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE},
                new String[]{Rule68.CODE});
    }

    @Test
    void testObs_68_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/068_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE},
                new String[]{Rule68.CODE});
    }

    // Odkazy na související JP v <relatedmaterial>: <archref>/<ref target> (#80)

    @Test
    void testObs_68_OK01() {
        // text odkazů a dva odkazy (na <c> a <archdesc>) v jednom elementu
        testPomucka("05-KONTROLA OBSAHU/068_OK1.xml",
                ValidationStatus.OK,
                new String[]{Rule68.CODE, Rule999.CODE},
                new String[]{});
    }

    @Test
    void testObs_68_OK02() {
        // jen odkaz bez textu, příklad z profilu
        testPomucka("05-KONTROLA OBSAHU/068_OK2.xml",
                ValidationStatus.OK,
                new String[]{Rule68.CODE, Rule999.CODE},
                new String[]{});
    }

    @Test
    void testObs_68_chyba03() {
        // target odkazuje na <source>
        assertObs68Error("05-KONTROLA OBSAHU/068_chyba3.xml", BaseCode.CHYBNA_HODNOTA_ATRIBUTU);
    }

    @Test
    void testObs_68_chyba04() {
        // <ref> bez atributu target
        assertObs68Error("05-KONTROLA OBSAHU/068_chyba4.xml", BaseCode.CHYBI_ATRIBUT);
    }

    @Test
    void testObs_68_chyba05() {
        // ani <p>, ani <archref>; element <bibref> hlásí obs999
        assertObs68Error("05-KONTROLA OBSAHU/068_chyba5.xml", BaseCode.CHYBI_ELEMENT, Rule999.CODE);
    }

    @Test
    void testObs_68_chyba06() {
        // <archref> bez <ref>
        assertObs68Error("05-KONTROLA OBSAHU/068_chyba6.xml", BaseCode.CHYBI_ELEMENT);
    }

    @Test
    void testObs_68_chyba07() {
        // prázdný <ref>, následující odkaz je ověřen a obs999 jej nehlásí
        assertObs68Error("05-KONTROLA OBSAHU/068_chyba7.xml", BaseCode.CHYBI_HODNOTA_ELEMENTU);
    }

    @Test
    void testObs_68_chyba08() {
        // opakovaný <relatedmaterial>, druhý výskyt hlásí i obs999
        assertObs68Error("05-KONTROLA OBSAHU/068_chyba8.xml", BaseCode.DUPLICITA, Rule999.CODE);
    }

    /**
     * Ověří kód chyby pravidla obs68 a že kromě něj selhala jen uvedená pravidla.
     * Chybný odkaz nesmí způsobit, že obs999 ohlásí zkontrolované elementy.
     */
    private void assertObs68Error(String path, BaseCode expectedCode, String... otherFailedRules) {
        ValidationLayerResult vlr = validateEad(PATH_TESTDATA + "/" + path,
                AP2023Profile.FINDING_AID,
                ValidationLayers.OBSAH);
        assertEquals(ValidationStatus.ERROR, vlr.getValidationStatus());
        RuleValidationError err = vlr.getPravidlo(Rule68.CODE);
        assertNotNull(err, () -> "Pravidlo obs68 nehlásí chybu: " + path);
        assertEquals(expectedCode, err.getKodChyby(), () -> "Chyba obs68: " + err.getVypisChyby());

        Set<String> expectedFailed = new TreeSet<>(List.of(otherFailedRules));
        expectedFailed.add(Rule68.CODE);
        assertEquals(expectedFailed, new TreeSet<>(failedRules(vlr)), () -> "Chyby: " + describeErrors(vlr));
    }

    @Test
    void testObs_69_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/069_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE},
                new String[]{Rule69.CODE});
    }

    @Test
    void testObs_69_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/069_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE},
                new String[]{Rule69.CODE});
    }

    @Test
    void testObs_70_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/070_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE},
                new String[]{Rule70.CODE});
    }

    @Test
    void testObs_70_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/070_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE},
                new String[]{Rule70.CODE});
    }

    @Test
    void testObs_71_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/071_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE},
                new String[]{Rule71.CODE});
    }

    @Test
    void testObs_72_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/072_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE},
                new String[]{Rule72.CODE});
    }

    @Test
    void testObs_72_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/072_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE},
                new String[]{Rule72.CODE});
    }

    @Test
    void testObs_73_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/073_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE},
                new String[]{Rule73.CODE});
    }

    @Test
    void testObs_74_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/074_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE},
                new String[]{Rule74.CODE});
    }

    @Test
    void testObs_74a_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/074a_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE},
                new String[]{Rule74a.CODE});
    }

    @Test
    void testObs_74a_OK01() {
        // profil 2026: koroborace a pořadí otisku u typářů a otisků, počet otisků i u listin
        testInherent("05-KONTROLA OBSAHU/074a_OK1.xml",
                ValidationStatus.OK,
                OBS57_OK_RULES,
                new String[]{});
    }

    @Test
    void testObs_74a_OK02() {
        // profil 2024: tolerance koroborace a pořadí otisku u listin
        testInherent("05-KONTROLA OBSAHU/074a_OK2.xml",
                ValidationStatus.OK,
                OBS57_OK_RULES,
                new String[]{});
    }

    @Test
    void testObs_74a_chyba02() {
        // profil 2026: koroborace u listiny není povolena
        testInherent("05-KONTROLA OBSAHU/074a_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE},
                new String[]{Rule999.CODE});
    }

    @Test
    void testObs_74b_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/074b_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE},
                new String[]{Rule74b.CODE});
    }

    @Test
    void testObs_74b_chyba02() {
        testInherent("05-KONTROLA OBSAHU/074b_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{},
                new String[]{Rule74b.CODE});
    }

    @Test
    void testObs_74c_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/074c_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE},
                new String[]{Rule74c.CODE});
    }

    @Test
    void testObs_74_OK01() {
        // profil 2026: legenda u libovolného druhu (item, ele, otd), písmo WRITING,
        // strukturovaná podoba techniky vč. barevnosti COLOR, popis obrazu u otd
        testInherent("05-KONTROLA OBSAHU/074_OK1.xml",
                ValidationStatus.OK,
                OBS57_OK_RULES,
                new String[]{});
    }

    @Test
    void testObs_74b_OK01() {
        // profil 2024: tolerance původních hodnot WRITTING a COLOUR,
        // kombinace textové a strukturované podoby techniky není vynucována
        testInherent("05-KONTROLA OBSAHU/074b_OK1.xml",
                ValidationStatus.OK,
                OBS57_OK_RULES,
                new String[]{});
    }

    @Test
    void testObs_74b_chyba03() {
        // profil 2026: kombinace TECHNIQUE a COLOR
        testInherent("05-KONTROLA OBSAHU/074b_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{Rule74.CODE, Rule74a.CODE, Rule74c.CODE},
                new String[]{Rule74b.CODE});
    }

    @Test
    void testObs_74b_chyba04() {
        // profil 2026: odřádkování ve strukturované podobě
        testInherent("05-KONTROLA OBSAHU/074b_chyba4.xml",
                ValidationStatus.ERROR,
                new String[]{Rule74.CODE, Rule74a.CODE, Rule74c.CODE},
                new String[]{Rule74b.CODE});
    }

    @Test
    void testObs_74b_chyba05() {
        // profil 2026: původní hodnota WRITTING není povolena
        testInherent("05-KONTROLA OBSAHU/074b_chyba5.xml",
                ValidationStatus.ERROR,
                new String[]{Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE},
                new String[]{Rule999.CODE});
    }

    @Test
    void testObs_74d_chyba01() {
        testInherent("05-KONTROLA OBSAHU/074d_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE},
                new String[]{Rule74d.CODE});
    }

    @Test
    void testObs_75_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/075_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE},
                new String[]{Rule75.CODE});
    }

    @Test
    void testObs_75_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/075_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE},
                new String[]{Rule75.CODE});
    }

    @Test
    void testObs_77_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/077_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule74d.CODE, Rule75.CODE},
                new String[]{Rule77.CODE});
    }

    @Test
    void testObs_78_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/078_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE},
                new String[]{Rule78.CODE});
    }

    @Test
    void testObs_79_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/079_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE},
                new String[]{Rule79.CODE});
    }
    @Test
    void testObs_80_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/080_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE},
                new String[]{Rule80.CODE});
    }

    @Test
    void testObs_80_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/080_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE},
                new String[]{Rule80.CODE});
    }

    @Test
    void testObs_81_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/081_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE},
                new String[]{Rule81.CODE});
    }

    @Test
    void testObs_81_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/081_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE},
                new String[]{Rule81.CODE});
    }

    @Test
    void testObs_82_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/082_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule81.CODE},
                new String[]{Rule82.CODE});
    }

    @Test
    void testObs_82_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/082_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule81.CODE},
                new String[]{Rule82.CODE});
    }

    @Test
    void testObs_83_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/083_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule81.CODE, Rule82.CODE},
                new String[]{Rule83.CODE});
    }

    @Test
    void testObs_83_chyba02() {
        testInherent("05-KONTROLA OBSAHU/083_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{},
                new String[]{Rule83.CODE});
    }

    @Test
    void testObs_83_chyba03() {
        // jednotlivost s druhem lio a počtem 3 (#79)
        testPomucka("05-KONTROLA OBSAHU/083_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{
                    Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule35a.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE, Rule37a.CODE,
                    Rule42.CODE, Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE, Rule55.CODE, Rule56.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule81.CODE, Rule82.CODE, Rule84.CODE, Rule85.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule96.CODE, Rule97.CODE, Rule98.CODE, Rule99.CODE,
                    Rule101.CODE, Rule103.CODE, Rule104.CODE, Rule104a.CODE, Rule105.CODE
                },
                new String[]{Rule83.CODE});
        ValidationLayerResult vlr = validateEad(PATH_TESTDATA + "/05-KONTROLA OBSAHU/083_chyba3.xml",
                AP2023Profile.FINDING_AID,
                ValidationLayers.OBSAH);
        assertEquals("Element quantity u jednotlivosti neobsahuje očekávanou hodnotu 1, hodnota: 3.",
                vlr.getPravidlo(Rule83.CODE).getVypisChyby());
    }

    @Test
    void testObs_83_chyba04() {
        // jednotlivost s druhem lio a prázdným počtem (#79)
        testPomucka("05-KONTROLA OBSAHU/083_chyba4.xml",
                ValidationStatus.ERROR,
                new String[]{
                    Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule35a.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE, Rule37a.CODE,
                    Rule42.CODE, Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE, Rule55.CODE, Rule56.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule81.CODE, Rule82.CODE, Rule84.CODE, Rule85.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule96.CODE, Rule97.CODE, Rule98.CODE, Rule99.CODE,
                    Rule101.CODE, Rule103.CODE, Rule104.CODE, Rule104a.CODE, Rule105.CODE
                },
                new String[]{Rule83.CODE});
        ValidationLayerResult vlr = validateEad(PATH_TESTDATA + "/05-KONTROLA OBSAHU/083_chyba4.xml",
                AP2023Profile.FINDING_AID,
                ValidationLayers.OBSAH);
        assertEquals("Element quantity u jednotlivosti neobsahuje očekávanou hodnotu 1, element je prázdný.",
                vlr.getPravidlo(Rule83.CODE).getVypisChyby());
    }

    @Test
    void testObs_83_OK01() {
        // kartotéka popsaná jako jednotlivost s počtem zásuvek, součet na kořeni podle obs82 (#79)
        testPomucka("05-KONTROLA OBSAHU/083_OK1.xml",
                ValidationStatus.OK,
                new String[]{
                    Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule35a.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE, Rule37a.CODE,
                    Rule42.CODE, Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE, Rule55.CODE, Rule56.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule81.CODE, Rule82.CODE, Rule83.CODE, Rule84.CODE, Rule85.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule96.CODE, Rule97.CODE, Rule98.CODE, Rule99.CODE,
                    Rule101.CODE, Rule103.CODE, Rule104.CODE, Rule104a.CODE, Rule105.CODE
                },
                new String[]{});
    }

    @Test
    void testObs_84_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/084_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule81.CODE, Rule82.CODE, Rule83.CODE},
                new String[]{Rule84.CODE});
    }

    @Test
    void testObs_84_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/084_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule81.CODE, Rule82.CODE, Rule83.CODE},
                new String[]{Rule84.CODE});
    }

    @Test
    void testObs_85_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/085_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule81.CODE, Rule82.CODE, Rule83.CODE, Rule84.CODE, Rule999.CODE},
                new String[]{Rule85.CODE});
    }

    @Test
    void testObs_89_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/089_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule81.CODE, Rule82.CODE, Rule83.CODE, Rule84.CODE},
                new String[]{Rule89.CODE});
    }

    @Test
    void testObs_89_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/089_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule81.CODE, Rule82.CODE, Rule83.CODE, Rule84.CODE},
                new String[]{Rule89.CODE});
    }

    @Test
    void testObs_93_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/093_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule15.CODE, Rule19.CODE,
                    Rule20.CODE, Rule22.CODE, Rule25.CODE,
                    Rule31.CODE, Rule36.CODE,
                    Rule49.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule75.CODE,
                    Rule84.CODE, Rule89.CODE
                },
                new String[]{Rule93.CODE});
    }

    @Test
    void testObs_94_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/094_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule15.CODE, Rule19.CODE,
                    Rule20.CODE, Rule22.CODE, Rule25.CODE,
                    Rule31.CODE, Rule36.CODE,
                    Rule49.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule75.CODE,
                    Rule84.CODE, Rule89.CODE,
                    Rule93.CODE
                },
                new String[]{Rule94.CODE});
    }

    @Test
    void testObs_95_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/095_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule15.CODE, Rule19.CODE,
                    Rule20.CODE, Rule22.CODE, Rule25.CODE,
                    Rule31.CODE, Rule36.CODE,
                    Rule49.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule75.CODE,
                    Rule84.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE
                },
                new String[]{Rule95.CODE});
    }

    @Test
    void testObs_96_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/096_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule15.CODE, Rule19.CODE,
                    Rule20.CODE, Rule22.CODE, Rule25.CODE,
                    Rule31.CODE, Rule36.CODE,
                    Rule49.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule75.CODE,
                    Rule84.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE
                },
                new String[]{Rule96.CODE});
    }

    @Test
    void testObs_96a_chyba01() {
    	testInherent("05-KONTROLA OBSAHU/096a_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule15.CODE, Rule19.CODE,
                    Rule20.CODE, Rule22.CODE, Rule25.CODE,
                    Rule31.CODE, Rule36.CODE,
                    Rule49.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule75.CODE,
                    Rule84.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE
                },
                new String[]{Rule96a.CODE});
    }

    @Test
    void testObs_96b_chyba01() {
    	testPomucka("05-KONTROLA OBSAHU/096b_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule15.CODE, Rule19.CODE,
                    Rule20.CODE, Rule22.CODE, Rule25.CODE,
                    Rule31.CODE, Rule36.CODE,
                    Rule49.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule75.CODE,
                    Rule84.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule96a.CODE
                },
                new String[]{Rule96b.CODE});
    }

    @Test
    void testObs_97_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/097_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule15.CODE, Rule19.CODE,
                    Rule20.CODE, Rule22.CODE, Rule25.CODE,
                    Rule31.CODE, Rule36.CODE,
                    Rule49.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule75.CODE,
                    Rule84.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE
                },
                new String[]{Rule97.CODE});
    }

    @Test
    void testObs_97_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/097_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule15.CODE, Rule19.CODE,
                    Rule20.CODE, Rule22.CODE, Rule25.CODE,
                    Rule31.CODE, Rule36.CODE,
                    Rule49.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule75.CODE,
                    Rule84.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE
                },
                new String[]{Rule97.CODE});
    }

    @Test
    void testObs_98_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/098_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{},
                new String[]{Rule98.CODE});
    }

    @Test
    void testObs_98_chyba02() {
        testPomucka("05-KONTROLA OBSAHU/098_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{},
                new String[]{Rule98.CODE});
    }

    @Test
    void testObs_98_chyba03() {
        testPomucka("05-KONTROLA OBSAHU/098_chyba3.xml",
                ValidationStatus.ERROR,
                new String[]{},
                new String[]{Rule98.CODE});
    }

    @Test
    void testObs_98_chyba04() {
        // role entity je v nadřazené JP nezveřejněna, zděděná kopie atribut audience nemá (#77)
        RuleValidationError err = assertRuleError("05-KONTROLA OBSAHU/098_chyba4.xml", AP2023Profile.FINDING_AID,
                Rule98.CODE, BaseCode.CHYBNA_HODNOTA_ATRIBUTU);
        assertTrue(err.getVypisChyby().contains("audience"), () -> "Chyba obs98: " + err.getVypisChyby());
    }

    @Test
    void testObs_99_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/099_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule15.CODE, Rule19.CODE,
                    Rule20.CODE, Rule22.CODE, Rule25.CODE,
                    Rule31.CODE, Rule36.CODE,
                    Rule49.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule75.CODE,
                    Rule84.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule97.CODE
                },
                new String[]{Rule99.CODE});
    }

    @Test
    void testObs_101_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/101_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule13.CODE, Rule14.CODE, Rule15.CODE, Rule16.CODE, Rule17.CODE, Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule36a.CODE, Rule36b.CODE, Rule37.CODE,
                    Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule74d.CODE, Rule74d.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule81.CODE, Rule82.CODE, Rule83.CODE, Rule84.CODE, Rule89.CODE},
                new String[]{Rule101.CODE});
    }

    @Test
    void testObs_103_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/103_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{
                    Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule15.CODE, Rule19.CODE,
                    Rule20.CODE, Rule22.CODE, Rule25.CODE,
                    Rule31.CODE, Rule36.CODE,
                    Rule49.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule75.CODE,
                    Rule84.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule97.CODE
                },
                new String[]{Rule103.CODE});
    }

    @Test
    void testObs_103_chyba02_kontext() {
        // role zpracovatel (PROCESSOR) se používá jen v inherentním popisu
        testKontext("05-KONTROLA OBSAHU/103_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule101.CODE, Rule104a.CODE},
                new String[]{Rule103.CODE});
    }

    @Test
    void testObs_103a_OK01_inherent() {
        // role zpracovatel (PROCESSOR) v inherentním popisu
        testInherent("05-KONTROLA OBSAHU/103a_OK1.xml",
                ValidationStatus.OK,
                new String[]{Rule101.CODE, Rule103a.CODE, Rule104a.CODE, Rule105.CODE, Rule999.CODE},
                new String[]{});
    }

    @Test
    void testObs_103a_chyba01_inherent() {
        // neplatná role v inherentním popisu
        testInherent("05-KONTROLA OBSAHU/103a_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{Rule101.CODE, Rule104a.CODE, Rule105.CODE},
                new String[]{Rule103a.CODE});
    }

    @Test
    void testObs_104_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/104_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{
                    Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule15.CODE, Rule19.CODE,
                    Rule20.CODE, Rule22.CODE, Rule25.CODE,
                    Rule31.CODE, Rule36.CODE,
                    Rule49.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule75.CODE,
                    Rule84.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule97.CODE,
                    Rule103.CODE
                },
                // obs104 je dočasně nahrazeno obs104a (slabé entity, elzasw/ead3doc#62)
                new String[]{Rule104a.CODE});
    }

    @Test
    void testObs_104a_chyba01() {
        testInherent("05-KONTROLA OBSAHU/104a_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{},
                new String[]{Rule104a.CODE});
    }

    // Slabé entity (8.2.3) jsou do rozhodnutí elzasw/ead3doc#62 dočasně povoleny ve všech profilech
    static final String[] WEAK_ENTITY_OK_RULES = new String[] {
            Rule101.CODE, Rule103.CODE, Rule104a.CODE, Rule105.CODE, Rule999.CODE
    };

    @Test
    void testObs_104a_OK01_pomucka() {
        testPomucka("05-KONTROLA OBSAHU/104a_OK1.xml",
                ValidationStatus.OK,
                WEAK_ENTITY_OK_RULES,
                new String[]{});
    }

    @Test
    void testObs_104a_OK02_popis() {
        testPopis("05-KONTROLA OBSAHU/104a_OK2.xml",
                ValidationStatus.OK,
                WEAK_ENTITY_OK_RULES,
                new String[]{});
    }

    @Test
    void testObs_104a_OK03_kontext() {
        // kontextový popis se slabými entitami (vč. zděděné)
        testKontext("05-KONTROLA OBSAHU/104a_OK3.xml",
                ValidationStatus.OK,
                WEAK_ENTITY_OK_RULES,
                new String[]{});
    }

    @Test
    void testObs_105_OK01_inherent() {
        // úplně popsaná entita v inherentním popisu
        testInherent("05-KONTROLA OBSAHU/105_OK1.xml",
                ValidationStatus.OK,
                WEAK_ENTITY_OK_RULES,
                new String[]{});
    }

    @Test
    void testObs_105_chyba02_inherent() {
        testInherent("05-KONTROLA OBSAHU/105_chyba2.xml",
                ValidationStatus.ERROR,
                new String[]{Rule101.CODE, Rule103.CODE, Rule104a.CODE},
                new String[]{Rule105.CODE});
    }

    @Test
    void testObs_105_chyba01() {
        testPomucka("05-KONTROLA OBSAHU/105_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{
                    Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule15.CODE, Rule19.CODE,
                    Rule20.CODE, Rule22.CODE, Rule25.CODE,
                    Rule31.CODE, Rule36.CODE,
                    Rule49.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule75.CODE,
                    Rule84.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule97.CODE,
                    Rule103.CODE, Rule104.CODE
                },
                new String[]{Rule105.CODE});
    }

    @Test
    void testObs_106_chyba01() {
    	testPopis("05-KONTROLA OBSAHU/106_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{
                    Rule01.CODE, Rule02.CODE, Rule03.CODE, Rule04.CODE, Rule05.CODE, Rule06.CODE, Rule07.CODE, Rule08.CODE, Rule09.CODE,
                    Rule11.CODE, Rule12.CODE, Rule15.CODE, Rule19.CODE,
                    Rule20.CODE, Rule22.CODE, Rule25.CODE,
                    Rule31.CODE, Rule36.CODE,
                    Rule49.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule75.CODE,
                    Rule84.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule97.CODE,
                    Rule103.CODE, Rule104.CODE, Rule105.CODE
                },
                new String[]{Rule106.CODE});
    }

    // Možnost zveřejnění (atribut audience) jednotky popisu, reprodukce a role entity (#77)

    @Test
    void testObs_107_OK01() {
        // série a jednotlivost nezveřejněny, část jednotlivosti zveřejněna;
        // nezveřejněný digitalizát a role entity včetně zděděné kopie
        testPomucka("05-KONTROLA OBSAHU/107_OK1.xml",
                ValidationStatus.OK,
                new String[]{Rule79.CODE, Rule82.CODE, Rule98.CODE, Rule107.CODE, Rule999.CODE},
                new String[]{});
    }

    @Test
    void testObs_107_OK02() {
        // nezveřejněný archivní soubor, série omezení dědí, jednotlivost je zveřejněna
        testPomucka("05-KONTROLA OBSAHU/107_OK2.xml",
                ValidationStatus.OK,
                new String[]{Rule107.CODE, Rule999.CODE},
                new String[]{});
    }

    @Test
    void testObs_107_OK03_inherent() {
        // inherentní popis: úrovně kontroluje obs36a, atribut audience je ověřen stejně
        testInherent("05-KONTROLA OBSAHU/107_OK3.xml",
                ValidationStatus.OK,
                new String[]{Rule98.CODE, Rule107.CODE, Rule999.CODE},
                new String[]{});
    }

    @Test
    void testObs_107_chyba01() {
        // hodnota external u jednotlivosti, nadřazené úrovně jsou zveřejněny
        assertRuleError("05-KONTROLA OBSAHU/107_chyba1.xml", AP2023Profile.FINDING_AID,
                Rule107.CODE, BaseCode.CHYBNA_HODNOTA_ATRIBUTU);
    }

    @Test
    void testObs_107_chyba02() {
        // hodnota external na kořeni archivního popisu
        assertRuleError("05-KONTROLA OBSAHU/107_chyba2.xml", AP2023Profile.FINDING_AID,
                Rule107.CODE, BaseCode.CHYBNA_HODNOTA_ATRIBUTU);
    }

    @Test
    void testObs_107_chyba03() {
        // hodnota external u digitalizátu
        assertRuleError("05-KONTROLA OBSAHU/107_chyba3.xml", AP2023Profile.FINDING_AID,
                Rule107.CODE, BaseCode.CHYBNA_HODNOTA_ATRIBUTU);
    }

    @Test
    void testObs_107_chyba04() {
        // hodnota external u role entity a shodně u její zděděné kopie (obs98 chybu nehlásí)
        assertRuleError("05-KONTROLA OBSAHU/107_chyba4.xml", AP2023Profile.FINDING_AID,
                Rule107.CODE, BaseCode.CHYBNA_HODNOTA_ATRIBUTU);
    }

    @Test
    void testObs_107_chyba05() {
        // hodnota external u části jednotlivosti, přestože nadřazená jednotlivost je zveřejněna
        assertRuleError("05-KONTROLA OBSAHU/107_chyba5.xml", AP2023Profile.FINDING_AID,
                Rule107.CODE, BaseCode.CHYBNA_HODNOTA_ATRIBUTU);
    }

    @Test
    void testObs_107_chyba06() {
        // atribut audience u souřadnic profil nepřipouští: obs107 jej neověří, hlásí jej obs999
        ValidationLayerResult vlr = validateEad(PATH_TESTDATA + "/05-KONTROLA OBSAHU/107_chyba6.xml",
                AP2023Profile.FINDING_AID,
                ValidationLayers.OBSAH);
        assertEquals(ValidationStatus.ERROR, vlr.getValidationStatus());
        assertEquals(List.of(Rule999.CODE), failedRules(vlr), () -> "Chyby: " + describeErrors(vlr));
    }

    @Test
    void testObs_107_chyba07_inherent() {
        // inherentní popis: hodnota external u jednotlivosti, nadřazené úrovně jsou zveřejněny
        assertRuleError("05-KONTROLA OBSAHU/107_chyba7.xml", AP2023Profile.EARK_INHERENT_DESC,
                Rule107.CODE, BaseCode.CHYBNA_HODNOTA_ATRIBUTU);
    }

    @Test
    void testObs_107_activeInAllProfiles() {
        for (AP2023Profile profile : AP2023Profile.values()) {
            boolean active = new ContentValidationLayer(profile, null).createRules().stream()
                    .anyMatch(rule -> Rule107.CODE.equals(rule.getCode()));
            assertTrue(active, () -> "Pravidlo obs107 není aktivní v profilu: " + profile.getName());
        }
    }

    /**
     * Ověří kód chyby daného pravidla a že kromě něj selhala jen uvedená pravidla.
     * Chybná hodnota nesmí způsobit, že obs999 ohlásí zkontrolované atributy.
     *
     * @return chyba daného pravidla
     */
    private RuleValidationError assertRuleError(String path, AP2023Profile profile, String ruleCode,
            BaseCode expectedCode, String... otherFailedRules) {
        ValidationLayerResult vlr = validateEad(PATH_TESTDATA + "/" + path, profile, ValidationLayers.OBSAH);
        assertEquals(ValidationStatus.ERROR, vlr.getValidationStatus());
        RuleValidationError err = vlr.getPravidlo(ruleCode);
        assertNotNull(err, () -> "Pravidlo " + ruleCode + " nehlásí chybu: " + path
                + ", chyby: " + describeErrors(vlr));
        assertEquals(expectedCode, err.getKodChyby(), () -> "Chyba " + ruleCode + ": " + err.getVypisChyby());

        Set<String> expectedFailed = new TreeSet<>(List.of(otherFailedRules));
        expectedFailed.add(ruleCode);
        assertEquals(expectedFailed, new TreeSet<>(failedRules(vlr)), () -> "Chyby: " + describeErrors(vlr));
        return err;
    }

    @Test
    void testObs_999_chyba01() {
        testPopis("05-KONTROLA OBSAHU/999_chyba1.xml",
                ValidationStatus.ERROR,
                new String[]{
                    Rule01.CODE, Rule03.CODE, Rule04.CODE, Rule04a.CODE,
                    Rule18.CODE, Rule19.CODE,
                    Rule20.CODE, Rule21.CODE, Rule22.CODE, Rule23.CODE, Rule24.CODE, Rule25.CODE,
                    Rule31.CODE, Rule35.CODE, Rule36.CODE, Rule37.CODE,
                    Rule42.CODE, Rule43.CODE, Rule44.CODE, Rule49.CODE,
                    Rule50.CODE, Rule51.CODE, Rule52.CODE, Rule53.CODE, Rule54.CODE, Rule55.CODE, Rule56.CODE,
                    Rule60.CODE, Rule61.CODE, Rule62.CODE, Rule63.CODE, Rule64.CODE, Rule65.CODE, Rule66.CODE, Rule67.CODE, Rule68.CODE, Rule69.CODE,
                    Rule70.CODE, Rule71.CODE, Rule72.CODE, Rule73.CODE, Rule74.CODE, Rule74a.CODE, Rule74b.CODE, Rule74c.CODE, Rule75.CODE, Rule77.CODE, Rule78.CODE, Rule79.CODE,
                    Rule80.CODE, Rule83.CODE, Rule84.CODE, Rule89.CODE,
                    Rule93.CODE, Rule94.CODE, Rule95.CODE, Rule96.CODE, Rule97.CODE, Rule98.CODE, Rule99.CODE,
                    Rule101.CODE, Rule103.CODE, Rule104.CODE, Rule105.CODE
                },
                new String[]{Rule999.CODE});
    }

    @Test
    void testObs_999_OK01() {
        // dva elementy <p> na jednom řádku, druhý nesmí být hlášen jako neověřený (#81)
        testPomucka("05-KONTROLA OBSAHU/999_OK1.xml",
                ValidationStatus.OK,
                new String[]{Rule60.CODE, Rule63.CODE, Rule999.CODE},
                new String[]{});
    }

    // Výsledek kontroly nezávisí na zalomení řádků (#81):
    // soubor zapsaný na jeden řádek dává stejný výsledek jako původní

    @Test
    void testObs_OK01_singleLine(@TempDir Path tempDir) throws IOException {
        assertSingleLineSameResult("sdilene_OK1.xml", AP2023Profile.FINDING_AID, ValidationStatus.OK, tempDir);
    }

    @Test
    void testObs_OK02_singleLine(@TempDir Path tempDir) throws IOException {
        assertSingleLineSameResult("sdilene_OK2.xml", AP2023Profile.ARCH_DESC, ValidationStatus.OK, tempDir);
    }

    @Test
    void testObs_OK03_singleLine(@TempDir Path tempDir) throws IOException {
        assertSingleLineSameResult("sdilene_OK3.xml", AP2023Profile.EARK_INHERENT_DESC, ValidationStatus.OK, tempDir);
    }

    @Test
    void testObs_OK04_singleLine(@TempDir Path tempDir) throws IOException {
        assertSingleLineSameResult("sdilene_OK4.xml", AP2023Profile.FINDING_AID, ValidationStatus.OK, tempDir);
    }

    @Test
    void testObs_999_chyba01_singleLine(@TempDir Path tempDir) throws IOException {
        // nepovolené elementy jsou na jednom řádku hlášeny ve stejném počtu
        assertSingleLineSameResult("05-KONTROLA OBSAHU/999_chyba1.xml", AP2023Profile.ARCH_DESC, ValidationStatus.ERROR, tempDir);
    }

    /**
     * Zapíše soubor na jeden řádek a ověří, že obsahová kontrola skončí
     * stejně jako u původního souboru: stejný stav, stejná chybující pravidla
     * a stejný počet neověřených elementů v obs999.
     */
    private void assertSingleLineSameResult(String path, AP2023Profile profile,
            ValidationStatus status, Path tempDir) throws IOException {
        Path source = TestHelper.getPath(PATH_TESTDATA + "/" + path);
        String xml = Files.readString(source, StandardCharsets.UTF_8);
        Path singleLine = tempDir.resolve(source.getFileName());
        Files.writeString(singleLine, xml.replaceAll("\\R", " "), StandardCharsets.UTF_8);

        ValidationLayerResult expected = validateEad(source, profile, ValidationLayers.OBSAH);
        ValidationLayerResult actual = validateEad(singleLine, profile, ValidationLayers.OBSAH);

        assertEquals(status, expected.getValidationStatus(), () -> "Původní soubor: " + path);
        assertEquals(status, actual.getValidationStatus(),
                () -> "Soubor na jednom řádku: " + path + ", chyby: " + describeErrors(actual));
        assertEquals(failedRules(expected), failedRules(actual),
                () -> "Soubor na jednom řádku: " + path + ", chyby: " + describeErrors(actual));
        assertEquals(unvalidatedCount(expected), unvalidatedCount(actual), () -> "Počet neověřených elementů: " + path);
    }

    private static List<String> failedRules(ValidationLayerResult vlr) {
        return vlr.getPravidla().stream().map(RuleValidationError::getId).sorted().toList();
    }

    private static String describeErrors(ValidationLayerResult vlr) {
        return vlr.getPravidla().stream()
                .map(err -> err.getId() + ": " + err.getVypisChyby())
                .toList().toString();
    }

    /**
     * První řádek hlášení obs999 (celkový počet neověřených elementů),
     * další řádky obsahují polohy závislé na formátování.
     */
    private static String unvalidatedCount(ValidationLayerResult vlr) {
        RuleValidationError err = vlr.getPravidlo(Rule999.CODE);
        return (err == null) ? null : err.getVypisChyby().lines().findFirst().orElse(null);
    }

    private void testPopis(String path,
            ValidationStatus status,
            String[] oks,
            String[] fails) {
        testObs(path, AP2023Profile.ARCH_DESC, status, oks, fails);
    }

    private void testPomucka(String path,
            ValidationStatus status,
            String[] oks,
            String[] fails) {
        testObs(path, AP2023Profile.FINDING_AID, status, oks, fails);
    }

    private void testInherent(String path,
            ValidationStatus status,
            String[] oks,
            String[] fails) {
        testObs(path, AP2023Profile.EARK_INHERENT_DESC, status, oks, fails);
    }

    private void testKontext(String path,
            ValidationStatus status,
            String[] oks,
            String[] fails) {
        testObs(path, AP2023Profile.EARK_CONTEXTUAL_DESC, status, oks, fails);
    }

    private void testObs(String path,
            AP2023Profile profile,
            ValidationStatus status,
            String[] oks,
            String[] fails) {
        testEad(PATH_TESTDATA + "/" + path,
                profile,
                ValidationLayers.OBSAH,
                status,
                oks, fails);
    }
}
