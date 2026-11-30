package cz.zaf.earkvalidator.layers.fls;

import java.util.List;

import cz.zaf.common.validation.BaseRule;
import cz.zaf.common.validation.BaseValidationLayer;
import cz.zaf.common.validation.Rule;
import cz.zaf.earkvalidator.AipValidationContext;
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

public class FilesValidationLayer extends BaseValidationLayer<AipValidationContext, AipValidationContext> {

	private static final List<Class<? extends BaseRule<AipValidationContext>>> aipRuleClasses = List.of(
			Rule01.class,
			Rule02.class,
			Rule03.class,
			Rule05.class,
			Rule07.class,
			Rule08.class,
			Rule09.class
			);
	
	private static final List<Class<? extends BaseRule<AipValidationContext>>> sipChangeRuleClasses = List.of(
			Rule01.class,
			Rule02.class,
			Rule04.class,
			Rule05.class,
			Rule06.class,
			Rule07.class,
			Rule08.class,
			Rule09.class
			);

	private List<Class<? extends BaseRule<AipValidationContext>>> ruleClasses;
	
	public FilesValidationLayer(DAAIP2024Profile daaip2024Profile) {
		super(ValidationLayers.FILES);
		
		switch(daaip2024Profile) {
		case AIP:
		case DIP_METADATA:
		case DIP_CONTENT:
			ruleClasses = aipRuleClasses;
			break;
		case SIP_CHANGE:
			ruleClasses = sipChangeRuleClasses;
			break;
		}
	}
	
	@Override
	protected void validateImpl() {		
		this.provedKontrolu(ctx, createRules());		
	}

	public List<? extends Rule<AipValidationContext>> createRules() {
		return createRules(ruleClasses);
	}

}
