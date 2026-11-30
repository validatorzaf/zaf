package cz.zaf.common.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.common.result.RuleValidationError;
import cz.zaf.common.result.ValidationLayerResult;
import cz.zaf.common.result.ValidationResult;
import cz.zaf.common.result.ValidationStatus;

public class BaseValidationLayerTest {

    static final ValidationLayerType TEST_LAYER_TYPE = () -> "Testovací vrstva";

    static final ValidationLayerContext TEST_CONTEXT = new ValidationLayerContext() {

        @Override
        public ValidationResult getValidationResult() {
            return null;
        }

        @Override
        public boolean isExcluded(String code) {
            return false;
        }
    };

    static class TestRule implements Rule<Object> {

        final Runnable impl;

        TestRule(Runnable impl) {
            this.impl = impl;
        }

        @Override
        public String getCode() {
            return "test01";
        }

        @Override
        public String getRuleSource() {
            return "Test";
        }

        @Override
        public String getDescription() {
            return "Testovací pravidlo";
        }

        @Override
        public String getGenericError() {
            return "Testovací pravidlo je porušeno";
        }

        @Override
        public void eval(Object ctx) {
            impl.run();
        }
    }

    static class TestLayer extends BaseValidationLayer<ValidationLayerContext, Object> {

        final Rule<Object> rule;

        TestLayer(Rule<Object> rule) {
            super(TEST_LAYER_TYPE);
            this.rule = rule;
        }

        @Override
        protected void validateImpl() {
            provedKontrolu(new Object(), rule);
        }
    }

    private RuleValidationError validate(Runnable ruleImpl) throws Exception {
        ValidationLayerResult result = new ValidationLayerResult(TEST_LAYER_TYPE, null);
        new TestLayer(new TestRule(ruleImpl)).validate(TEST_CONTEXT, result);
        assertEquals(ValidationStatus.ERROR, result.getValidationStatus());
        assertEquals(1, result.getPravidla().size());
        RuleValidationError error = result.getPravidlo("test01");
        assertNotNull(error);
        return error;
    }

    @Test
    void testUnexpectedExceptionWithMessage() throws Exception {
        RuleValidationError error = validate(() -> {
            throw new IllegalStateException("neočekávaný stav");
        });
        assertEquals(BaseCode.NEZNAMA_CHYBA, error.getKodChyby());
        assertEquals(BaseValidationLayer.VNITRNI_CHYBA_PREFIX + "java.lang.IllegalStateException: neočekávaný stav",
                     error.getVypisChyby());
        assertNull(error.getMistoChyby());
    }

    @Test
    void testUnexpectedExceptionWithoutMessage() throws Exception {
        RuleValidationError error = validate(() -> {
            throw new NullPointerException();
        });
        assertEquals(BaseCode.NEZNAMA_CHYBA, error.getKodChyby());
        assertEquals(BaseValidationLayer.VNITRNI_CHYBA_PREFIX + "java.lang.NullPointerException",
                     error.getVypisChyby());
    }

    @Test
    void testRuleViolation() throws Exception {
        RuleValidationError error = validate(() -> {
            throw new ZafException(BaseCode.CHYBI_ELEMENT, "Chybí element <test>.", "místo");
        });
        assertEquals(BaseCode.CHYBI_ELEMENT, error.getKodChyby());
        assertEquals("Chybí element <test>.", error.getVypisChyby());
        assertEquals("místo", error.getMistoChyby());
    }
}
