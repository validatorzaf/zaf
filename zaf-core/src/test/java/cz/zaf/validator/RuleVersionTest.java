package cz.zaf.validator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import cz.zaf.eadvalidator.ap2023.ValidatorAp2023;
import cz.zaf.earkvalidator.ValidatorDAAIP2024;
import cz.zaf.sipvalidator.nsesss2017.NsesssV3;
import cz.zaf.sipvalidator.nsesss2024.NsesssV4;

/**
 * Verze pravidel uváděná v protokolu se shoduje s poslední verzí
 * v přehledu změn pravidel (zmeny.adoc) daného typu validace.
 *
 * Při zápisu nové verze do přehledu změn je nutné zvýšit i verzi v kódu.
 */
public class RuleVersionTest {

    /**
     * Dokumentace je v sousedním modulu doc. Test se spouští z adresáře
     * modulu zaf-core, případně z kořene projektu.
     */
    private static final Path[] DOC_DIRS = {
            Path.of("..", "doc", "src", "main", "asciidoc"),
            Path.of("doc", "src", "main", "asciidoc")
    };

    /**
     * Nadpis verze, např. "== v8, 29.11.2026" nebo "== v3 (připravovaná verze)"
     */
    private static final Pattern VERSION_HEADING = Pattern.compile("(?m)^== v(\\d+)");

    @Test
    void testAP2023() throws IOException {
        assertRuleVersion("AP2023", ValidatorAp2023.ZAF_RULE_VERSION);
    }

    @Test
    void testDAAIP2024() throws IOException {
        assertRuleVersion("DAAIP2024", ValidatorDAAIP2024.ZAF_RULE_VERSION);
    }

    @Test
    void testNSESSS2017() throws IOException {
        assertRuleVersion("NSESSS2017", NsesssV3.ZAF_RULE_VERSION);
    }

    @Test
    void testNSESSS2024() throws IOException {
        assertRuleVersion("NSESSS2024", NsesssV4.ZAF_RULE_VERSION);
    }

    private void assertRuleVersion(String validatorType, String ruleVersion) throws IOException {
        Path changes = findChanges(validatorType);
        // bez dokumentace (např. samostatné sestavení modulu) nelze verzi ověřit
        assumeTrue(changes != null, "Přehled změn pravidel není dostupný: " + validatorType);

        int lastVersion = 0;
        Matcher matcher = VERSION_HEADING.matcher(Files.readString(changes, StandardCharsets.UTF_8));
        while (matcher.find()) {
            lastVersion = Math.max(lastVersion, Integer.parseInt(matcher.group(1)));
        }

        assertEquals(Integer.toString(lastVersion), ruleVersion,
                "Verze pravidel " + validatorType + " v kódu se liší od poslední verze v " + changes);
    }

    private Path findChanges(String validatorType) {
        for (Path docDir : DOC_DIRS) {
            Path changes = docDir.resolve(validatorType).resolve("zmeny.adoc");
            if (Files.isRegularFile(changes)) {
                return changes;
            }
        }
        return null;
    }
}
