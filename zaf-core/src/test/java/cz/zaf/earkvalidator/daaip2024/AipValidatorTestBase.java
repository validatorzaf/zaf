package cz.zaf.earkvalidator.daaip2024;

import static org.junit.jupiter.api.Assertions.fail;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.common.result.RuleValidationError;
import cz.zaf.common.result.ValidationLayerResult;
import cz.zaf.common.result.ValidationResult;
import cz.zaf.common.result.ValidationStatus;
import cz.zaf.common.validation.ValidationLayerType;
import cz.zaf.earkvalidator.ValidatorDAAIP2024;
import cz.zaf.earkvalidator.profile.DAAIP2024Profile;
import cz.zaf.validator.TestHelper;

public class AipValidatorTestBase {
	
	private Logger log = LoggerFactory.getLogger(AipValidatorTestBase.class);

	protected void testAip(String inputPath, 
			DAAIP2024Profile validationProfile, 
			ValidationLayerType validationType, 
			ValidationStatus status,
			String[] pravidlaOk, String[] pravidlaChybna) {
		testAip(inputPath, validationProfile, validationType, status, pravidlaOk, pravidlaChybna, null);
	}
	
	protected void testFull(String inputPath, 
			DAAIP2024Profile validationProfile, boolean expectedSuccess) {
        log.debug("Loading AIP: {}, urovenKontroly: {}", inputPath, validationProfile);
        ValidatorDAAIP2024 vdaaip = new ValidatorDAAIP2024(validationProfile, null, null, false);


        ValidationResult result;
        try {
            Path sourcePath = TestHelper.getPath(inputPath);
            Path absPath = sourcePath.toAbsolutePath();

            result = vdaaip.validate(absPath);
        } catch (Exception e) {
            if (e instanceof ZafException) {
                throw (ZafException) e;
            }
            throw new ZafException(BaseCode.CHYBA, "Error to run validate", e);
        }
		
        if(expectedSuccess) {
        	if(result.isFailed()) {
        		StringBuilder sb = new StringBuilder();
        		sb.append("Očekáváno OK, ale nastala chyba.");
        		var layers = result.getValidationLayerResults();
        		for(var layer: layers) {
	        		if(layer.getValidationStatus()==ValidationStatus.ERROR) {
		        		sb.append("Error in layer:").append(layer.getValidationType());
		        		if(layer.getInnerFileName()!=null) {
			        		sb.append(", file: ").append(layer.getInnerFileName());
		        		}
		        		sb.append(".\n");
		        		for(var rule: layer.getPravidla()) {
		        			sb.append(rule.toString()).append("\n");
		        		}
	        		}
        		}
        		
        		throw new ZafException(BaseCode.CHYBA, sb.toString());
        	}
        } else {
        	if(!result.isFailed()) {
        		throw new ZafException(BaseCode.CHYBA, "Očekávána CHYBA, ale je OK.");
        	}
        }		
	}	

	protected void testAip(String inputPath, 
			DAAIP2024Profile validationProfile, 
			ValidationLayerType validationType, 
			ValidationStatus status,
			String[] pravidlaOk, String[] pravidlaChybna,
			String innerFileName) {
        log.debug("Loading AIP: {}, urovenKontroly: {}", inputPath, validationProfile);
        ValidatorDAAIP2024 vdaaip = new ValidatorDAAIP2024(validationProfile, null, null, false);


        ValidationResult result;
        try {
            Path sourcePath = TestHelper.getPath(inputPath);
            Path absPath = sourcePath.toAbsolutePath();

            result = vdaaip.validate(absPath);
        } catch (Exception e) {
            if (e instanceof ZafException) {
                throw (ZafException) e;
            }
            throw new ZafException(BaseCode.CHYBA, "Error to run validate", e);
        }

        for (ValidationLayerResult vlr : result.getValidationLayerResults()) {
            if (vlr.getValidationType() == validationType
            		&& (innerFileName == null || innerFileName.equals(vlr.getInnerFileName()))) {
                testAip(inputPath, vlr, status, pravidlaOk, pravidlaChybna, innerFileName);
                return;
            }
        }

        StringBuilder sb = new StringBuilder();
		sb.append("Validation results not found, name: ").append(validationType);
		if(result.getValidationLayerResults().size() > 0) {
			// add validation layer results
			sb.append(" Other results: ");
			for(ValidationLayerResult vlr : result.getValidationLayerResults()) {
				sb.append("\n").append(vlr.getValidationType()).append(": ").append(vlr.isOk()?"OK":"FAIL");
				if(vlr.isFailed()) {
					for(var failedRule: vlr.getPravidla()) {
						sb.append("\n\t").append(failedRule.getId()).append(": ").append(failedRule.getVypisChyby());
					}
				}
			}
		}
        fail(sb.toString());		
	}

	private void testAip(String inputPath, 
			ValidationLayerResult validationResult, 
			ValidationStatus status, 
			String[] pravidlaOk,
			String[] pravidlaChybna,
			String innerFileName) {
		TestHelper.checkTestResult(inputPath, status, validationResult, pravidlaOk, pravidlaChybna, innerFileName);		
	}

	/**
	 * Zvaliduje balíček a vrátí chybu pravidla na dané úrovni kontroly, nebo null.
	 */
	protected RuleValidationError validateRule(String inputPath,
			DAAIP2024Profile validationProfile,
			ValidationLayerType validationType,
			String ruleCode) {
		ValidatorDAAIP2024 vdaaip = new ValidatorDAAIP2024(validationProfile, null, null, false);
		ValidationResult result;
		try {
			result = vdaaip.validate(TestHelper.getPath(inputPath).toAbsolutePath());
		} catch (Exception e) {
			throw new ZafException(BaseCode.CHYBA, "Error to run validate", e);
		}
		for (ValidationLayerResult vlr : result.getValidationLayerResults()) {
			if (vlr.getValidationType() == validationType) {
				return vlr.getPravidlo(ruleCode);
			}
		}
		return null;
	}

}
