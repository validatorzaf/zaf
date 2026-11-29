package cz.zaf.common.validation;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.common.exceptions.codes.ErrorCode;
import cz.zaf.common.result.EntityId;
import cz.zaf.common.result.RuleValidationError;
import cz.zaf.common.result.ValidationLayerResult;
import cz.zaf.common.result.ValidationStatus;

public abstract class BaseValidationLayer<T extends ValidationLayerContext, RCtx>
        implements ValidationLayer<T> {

    static Logger log = LoggerFactory.getLogger(BaseValidationLayer.class);

    protected T ctx;

    private final ValidationLayerType validationType;

    protected ValidationLayerResult validationResult;
    
    /**
     * Name of checked inner file
     * 
     * Might be null if validation is not based on inner file.
     */
    protected final String innerFileName;

    protected BaseValidationLayer(final ValidationLayerType validationType) {
    	this(validationType, null);
    }

    protected BaseValidationLayer(final ValidationLayerType validationType, final String innerFileName) {
        this.validationType = validationType;
        this.innerFileName = innerFileName;
    }

    @Override
    public ValidationLayerType getType() {
        return validationType;
    }
    
    @Override
    public String getInnerFileName() {
    	return innerFileName;
    }

    public T getContext() {
        return ctx;
    }

    @Override
    final public void validate(T context, ValidationLayerResult result) throws Exception {
        this.ctx = context;
        this.validationResult = result;

        if(innerFileName != null) {
        	log.debug("Zahajena kontrola {}: {}", innerFileName, validationType.getDescription());
        } else {
        	log.debug("Zahajena kontrola: {}", validationType.getDescription());
        }
        

        long startTime = System.currentTimeMillis();
        validateImpl();

        long finishTime = System.currentTimeMillis();


        if(log.isDebugEnabled()) {
        	StringBuilder errorMessage = new StringBuilder();        	
        	String msgInnerFileName = (innerFileName != null)?" [" + innerFileName + "]":StringUtils.EMPTY;
        	errorMessage.append("Dokoncena kontrola").append(msgInnerFileName).append(": ");
        	
        	String stav = result.getValidationStatus().toString(); 
            if(result.getValidationStatus() == ValidationStatus.ERROR) {
            	// collect error messages
    	        stav = stav + ", chyby: " + result.getPravidla().toString();
            }
   			
            log.debug(errorMessage.toString()+"{}, doba trvani: {}ms, stav: {}", 
   					validationType.getDescription(), finishTime - startTime, stav);	        
        }

        this.validationResult = null;
        this.ctx = null;

    }

    public void pridejChybu(Rule<RCtx> pravidlo,
                            ErrorCode errorCode,
                            String detailChyby,
                            String mistoChyby,
                            List<EntityId> entityIds) {
        RuleValidationError p = new RuleValidationError(pravidlo,
                detailChyby,
                mistoChyby,
                errorCode,
                entityIds);
        validationResult.add(p);
    }

    public void pridejChybu(RuleValidationError p) {
        validationResult.add(p);
    }
    
	public List<Rule<RCtx>> createRules(List<Class<? extends BaseRule<RCtx>>> ruleClasses) {
		return createRules(ruleClasses.toArray(new Class<?>[0]));
	}

    /**
     * Create rules from classes.
     * @param ruleClasses
     * @return
     */
    @SuppressWarnings("unchecked")
    protected List<Rule<RCtx>> createRules(Class<?>[] ruleClasses) {
    	List<Rule<RCtx>> rules = new ArrayList<>(ruleClasses.length);
    	for (Class<?> ruleClass : ruleClasses) {
			try {
				Constructor<?> constr = ruleClass.getDeclaredConstructor();
				Rule<RCtx> rule = (Rule<RCtx>)constr.newInstance();
				rules.add(rule);
			} catch (Exception e) {
				throw new IllegalStateException("Nelze vytvořit třídu pravidla: " + ruleClass.getName());
			}
		}
		return rules;
	}

    // this method is not used and probably could be removed
    // or refactor to be usable (problem is generic collection of rules
    protected void provedKontrolu(RCtx kontrolaContext, List<? extends Rule<RCtx>> rules) {

        for (var rule : rules) {

            provedKontrolu(kontrolaContext, rule);
        }
    }

    protected void provedKontrolu(RCtx kontrolaContext, Rule<RCtx>[] rules) {
        for (var rule : rules) {

            provedKontrolu(kontrolaContext, rule);
        }
    }

    protected void provedKontrolu(RCtx kontrolaCtx, Rule<RCtx> pravidlo) {

        // skip excluded checks
        if (ctx.isExcluded(pravidlo.getCode())) {
            return;
        }

        ZafException zafException = null;
        Exception unknownException = null;

        try {
            pravidlo.eval(kontrolaCtx);
        } catch (ZafException e) {
            zafException = e;
        } catch (TooManyRuleErrorsException e) {
            // maximal number of errors reached and the evaluation was aborted,
            // errors collected so far are reported below
        } catch (Exception e) {
            unknownException = e;
        }

        // report recoverable errors collected during the evaluation,
        // in order of detection
        if (kontrolaCtx instanceof RuleErrorCollector collector) {
            for (ZafException e : collector.takeErrors()) {
                pridejChybu(pravidlo, e.getErrorCode(), e.getMessage(), e.getMistoChyby(), e.getEntityIds());
            }
        }

        // exception which aborted the evaluation is reported as the last error
        if (zafException != null) {
            pridejChybu(pravidlo,
                        zafException.getErrorCode(),
                        zafException.getMessage(),
                        zafException.getMistoChyby(),
                        zafException.getEntityIds());
        } else if (unknownException != null) {
            log.error("Neočekávaná výjimka při vyhodnocení pravidla {}", pravidlo.getCode(), unknownException);
            pridejChybu(pravidlo, BaseCode.NEZNAMA_CHYBA, formatVnitrniChyba(unknownException), null, null);
        }
    }

    /**
     * Prefix of the error message for an unexpected exception in a rule
     */
    public static final String VNITRNI_CHYBA_PREFIX = "Pravidlo nebylo možné vyhodnotit (vnitřní chyba validátoru): ";

    /**
     * Format message of an unexpected exception in a rule.
     *
     * Message has to be distinguishable from a rule violation.
     *
     * @param e
     *            unexpected exception
     * @return error message
     */
    static String formatVnitrniChyba(Exception e) {
        StringBuilder sb = new StringBuilder(VNITRNI_CHYBA_PREFIX);
        sb.append(e.getClass().getName());
        String detail = e.getLocalizedMessage();
        if (StringUtils.isNotEmpty(detail)) {
            sb.append(": ").append(detail);
        }
        return sb.toString();
    }

    /**
     * Implementation of the validation
     */
    protected abstract void validateImpl();
}
