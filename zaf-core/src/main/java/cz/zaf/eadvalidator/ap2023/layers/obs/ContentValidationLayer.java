package cz.zaf.eadvalidator.ap2023.layers.obs;

import java.util.List;

import cz.zaf.common.validation.BaseRule;
import cz.zaf.common.validation.BaseValidationLayer;
import cz.zaf.common.validation.Rule;
import cz.zaf.common.validation.ValidationSubprofile;
import cz.zaf.eadvalidator.ap2023.EadValidationContext;
import cz.zaf.eadvalidator.ap2023.ValidationLayers;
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

public class ContentValidationLayer extends BaseValidationLayer<EadValidationContext, EadValidationContext> {

	private ValidationSubprofile profilValidace;
	
    //archivní popis (dva archivy si něco předají a nemusí to mít podobu pomůcky nemusí to být úplné
	List<Class<? extends BaseRule<EadValidationContext>>> archDescRules = List.of(
            Rule01.class,
            Rule03.class,
            Rule04.class,
            Rule04a.class,
            Rule05a.class,
            Rule14.class,
            Rule16.class,
            Rule18.class,
            Rule19.class,
            Rule20.class,
            Rule21.class,
            Rule22.class,
            Rule24a.class,
            Rule25.class,
            Rule31.class,
            Rule35.class,
            Rule36.class,
            Rule37.class,
            Rule38.class,
            Rule42.class,
            Rule43.class,
            Rule44.class,
            Rule45a.class,
            Rule49.class,
            Rule50.class,
            Rule50a.class,
            Rule51.class,
            Rule52.class,
            Rule53.class,
            Rule54.class,
            Rule55.class,
            Rule56.class,
            Rule57.class,
            Rule58.class,
            Rule60.class,
            Rule61.class,
            Rule62.class,
            Rule63.class,
            Rule64.class,
            Rule65.class,
            Rule66.class,
            Rule67.class,
            Rule68.class,
            Rule69.class,
            Rule70.class,
            Rule71.class,
            Rule72.class,
            Rule73.class,
            Rule74.class,
            Rule74a.class,
            Rule74b.class,
            Rule74c.class,
            Rule75.class,
            Rule77.class,
            Rule78.class,
            Rule79.class,
            Rule80.class,
            Rule83.class,
            Rule84.class,
            Rule85.class,
            Rule89.class,
            Rule93.class,
            Rule94.class,
            Rule95.class,
            Rule96.class,
            Rule96a.class,
            Rule96b.class,
            Rule97.class,
            Rule98.class,
            Rule99.class,
            Rule101.class,
            Rule103.class,
            Rule104a.class, // dočasně místo Rule104 - povoleny slabé entity (elzasw/ead3doc#62)
            Rule105.class,
            Rule106.class,
            Rule107.class,
            Rule999.class
    );

    // pomůcka = archivní pomůcka (vyhláška má náležitosti odpovídající záhlaví atd)
	List<Class<? extends BaseRule<EadValidationContext>>> findingAidRules = List.of(
            Rule01.class,
            Rule02.class,
            Rule03.class,
            Rule04.class,
            Rule04a.class,
            Rule05.class,
            Rule06.class,
            Rule07.class,
            Rule08.class,
            Rule09.class,
            Rule11.class,
            Rule12.class,
            Rule13.class,
            Rule14.class,
            Rule15.class,
            Rule16.class,
            Rule17.class,
            Rule18.class,
            Rule19.class,
            Rule20.class,
            Rule21.class,
            Rule22.class,
            Rule23.class,
            Rule24.class,
            Rule25.class,
            Rule31.class,
            Rule35.class,
            Rule36.class,
            Rule37.class,
            Rule38.class,
            Rule42.class,
            Rule43.class,
            Rule44.class,
            Rule45.class,
            Rule49.class,
            Rule50.class,
            Rule50a.class,
            Rule51.class,
            Rule52.class,
            Rule53.class,
            Rule54.class,
            Rule55.class,
            Rule56.class,
            Rule57.class,
            Rule58.class,
            Rule60.class,
            Rule61.class,
            Rule62.class,
            Rule63.class,
            Rule64.class,
            Rule65.class,
            Rule66.class,
            Rule67.class,
            Rule68.class,
            Rule69.class,
            Rule70.class,
            Rule71.class,
            Rule72.class,
            Rule73.class,
            Rule74.class,
            Rule74a.class,
            Rule74b.class,
            Rule74c.class,
            Rule75.class,
            Rule77.class,
            Rule78.class,
            Rule79.class,
            Rule80.class,
            Rule81.class,
            Rule82.class,
            Rule83.class,
            Rule84.class,
            Rule85.class,
            Rule89.class,
            Rule93.class,
            Rule94.class,
            Rule95.class,
            Rule96.class,
            Rule96a.class,
            Rule96b.class,
            Rule97.class,
            Rule98.class,
            Rule99.class,
            Rule101.class,
            Rule103.class,
            Rule104a.class, // dočasně místo Rule104 - povoleny slabé entity (elzasw/ead3doc#62)
            Rule105.class,
            Rule106.class,
            Rule107.class,
            Rule999.class  // TODO: enable once all rules mark validated elements
    );

	//inherentní arch. popis v aipu popis od puvodce(obecne) -  např co se vyteží ze SIP podle NS
	List<Class<? extends BaseRule<EadValidationContext>>> inherentDescRules = List.of(
            Rule01.class,
            Rule03.class,
            Rule04.class,
            Rule04a.class,
            Rule05a.class,
            Rule14.class,
            Rule16.class,
            Rule18.class,
            Rule19.class,
            Rule20.class,
            Rule21.class, 
            Rule22.class,
            Rule24a.class,
            Rule25.class,
            Rule31.class,
            Rule35a.class,
            Rule36a.class,
            Rule36b.class,
            Rule37a.class,
            Rule38.class,
            Rule42.class,
            Rule43.class,
            Rule44.class,
            Rule45a.class,
            Rule49.class,
            Rule50.class,
            Rule50a.class,
            Rule51.class,
            Rule52.class,
            Rule53.class,
            Rule54.class,
            Rule55.class,
            Rule56.class,
            Rule57.class,
            Rule58.class,
            Rule60.class,
            Rule61.class,
            Rule62.class,
            Rule63.class,
            Rule64.class,
            Rule65.class,
            Rule66.class,
            Rule67.class,
            Rule68.class,
            Rule69.class,
            Rule70.class,
            Rule71.class,
            Rule72.class,
            Rule73.class,
            Rule74.class,
            Rule74a.class,
            Rule74b.class,
            Rule74c.class,
            Rule74d.class,
            Rule75.class,
            Rule77.class,
            Rule78.class,
            Rule79.class,
            Rule80.class,
            Rule83.class,
            Rule84.class,
            Rule85.class,
            Rule89.class,
            Rule93.class,
            Rule94.class,
            Rule95.class,
            Rule96.class,
            Rule96a.class,
            Rule97.class,
            Rule98.class,
            Rule101.class,
            Rule103a.class, // v inherentním popisu navíc role zpracovatel (PROCESSOR)
            Rule104a.class,
            Rule105.class,
            Rule106.class,
            Rule107.class,
            Rule999.class
   );

    //kontextuální popis - tím popíše arrchiválii a je to uloženo v AIP
	List<Class<? extends BaseRule<EadValidationContext>>> contextDescRules = List.of(
            Rule01.class,
            Rule03.class,
            Rule04.class,
            Rule04a.class,
            Rule05a.class,
            Rule14.class,
            Rule16.class,
            Rule18.class,
            Rule19.class,
            Rule20.class,
            Rule21.class,
            Rule22.class,
            Rule24a.class,
            Rule25.class,
            Rule31.class,
            Rule35.class,
            Rule36.class,
            Rule37a.class,
            Rule38.class,
            Rule42.class,
            Rule43.class,
            Rule44.class,
            Rule45a.class,
            Rule49.class,
            Rule50.class,
            Rule50a.class,
            Rule51.class,
            Rule52.class,
            Rule53.class,
            Rule54.class,
            Rule55.class,
            Rule56.class,
            Rule57.class,
            Rule58.class,
            Rule60.class,
            Rule61.class,
            Rule62.class,
            Rule63.class,
            Rule64.class,
            Rule65.class,
            Rule66.class,
            Rule67.class,
            Rule68.class,
            Rule69.class,
            Rule70.class,
            Rule71.class,
            Rule72.class,
            Rule73.class,
            Rule74.class,
            Rule74a.class,
            Rule74b.class,
            Rule74c.class,
            Rule75.class,
            Rule77.class,
            Rule78.class,
            Rule79.class,
            Rule80.class,
            Rule83.class,
            Rule84.class,
            Rule85.class,
            Rule89.class,
            Rule93.class,
            Rule94.class,
            Rule95.class,
            Rule96.class,
            Rule96a.class,
            Rule97.class,
            Rule98.class,
            Rule99.class,
            Rule101.class,
            Rule103.class,
            Rule104a.class, // dočasně místo Rule104 - povoleny slabé entity (elzasw/ead3doc#62)
            Rule105.class,
            Rule106.class,
            Rule107.class,
            Rule999.class
                        );

	public ContentValidationLayer(ValidationSubprofile profilValidace, String innerFileName) {
		super(ValidationLayers.OBSAH, innerFileName);
		this.profilValidace = profilValidace;
	}

	@Override
	protected void validateImpl() {
		this.provedKontrolu(ctx, createRules());
	}

	public List<? extends Rule<EadValidationContext>> createRules() {
		
		List<Class<? extends BaseRule<EadValidationContext>>> ruleClasses;
		if(profilValidace==AP2023Profile.ARCH_DESC) {
			ruleClasses = archDescRules;
		} else if(profilValidace==AP2023Profile.FINDING_AID) {
			ruleClasses = findingAidRules;
		} else if(profilValidace==AP2023Profile.EARK_INHERENT_DESC) {
			ruleClasses = inherentDescRules; 
		} else if(profilValidace==AP2023Profile.EARK_CONTEXTUAL_DESC) {
			ruleClasses = contextDescRules;
		} else {
			throw new IllegalStateException("Neznámý profil: " + profilValidace);
		}
		
		return createRules(ruleClasses);
	}
}
