package cz.zaf.sipvalidator.nsesss2024.pravidla06.obs60_69;

import java.util.List;

import org.w3c.dom.Element;

import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.sipvalidator.nsesss2024.NsesssV4;
import cz.zaf.sipvalidator.nsesss2024.ValuesGetter;
import cz.zaf.sipvalidator.nsesss2024.pravidla06.K06PravidloBase;
import static cz.zaf.sipvalidator.nsesss2024.pravidla06.K06PravidloBase.getMistoChyby;
import java.text.ParseException;
import java.util.Date;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;

public class Pravidlo63b extends K06PravidloBase {

    static final public String OBS63B = "obs63b";

    public Pravidlo63b() {
        super(OBS63B,
                "Pokud je základní entitou spis (nsesss:Spis), potom v hierarchii dětských elementů nsesss:EvidencniUdaje, nsesss:VyrizeniUzavreni je hodnota roku v elementu nsesss:Datum nižší než aktuální rok.",
                "Rok vyřízení/uzavření spisu není nižší než aktuální rok.",
                "§ 15 odst. 3 vyhlášky č. 259/2012 Sb.");
    }

    //OBSAHOVÁ č.63b Pokud je základní entitou spis (nsesss:Spis), potom v hierarchii dětských elementů nsesss:EvidencniUdaje, nsesss:VyrizeniUzavreni je hodnota 
    // roku v elementu nsesss:Datum nižší než aktuální rok.
    @Override
    protected void kontrola() {
        List<Element> zakladniEntity = metsParser.getZakladniEntity();
        int aktualniRok = this.kontrola.getLocalDate().getYear();
        Date zacatekRoku = parseDatum(aktualniRok + "-01-01");
        if (!CollectionUtils.isEmpty(zakladniEntity)) {
            for (Element elZaklEntita : zakladniEntity) {
                String zaklEntName = elZaklEntita.getNodeName();
                if (zaklEntName.equals(NsesssV4.SPIS)) {
                    Element elDatum = ValuesGetter.getXChild(elZaklEntita, NsesssV4.EVIDENCNI_UDAJE, NsesssV4.VYRIZENI_UZAVRENI, NsesssV4.DATUM);
                    if (elDatum == null) {
                        nastavChybu(BaseCode.CHYBI_ELEMENT, "Nenalezen element <nsesss:Datum>.", getMistoChyby(elZaklEntita), getEntityId(elZaklEntita));
                    } else {
                        String datumStr = elDatum.getTextContent();
                        Date datum = parseDatum(datumStr);
                        if (datum == null) {
                            nastavChybu(BaseCode.CHYBNA_HODNOTA_ELEMENTU, "Element <nsesss:Datum> obsahuje datum v nesprávném formátu: " + datumStr + ".", getMistoChyby(elDatum), getEntityId(elZaklEntita));
                        } else if (!datum.before(zacatekRoku)) {
                            nastavChybu(BaseCode.CHYBNA_HODNOTA_ELEMENTU, "Element <nsesss:Datum> obsahuje datum, jehož rok není nižší než aktuální rok: " + datumStr + ".", getMistoChyby(elDatum), getEntityId(elZaklEntita));
                        }
                    }
                }
            }
        }
    }

    /**
     * @return datum nebo null, pokud hodnota není ve formátu yyyy-MM-dd
     */
    private static Date parseDatum(String datumStr) {
        try {
            return DateUtils.parseDate(datumStr, "yyyy-MM-dd");
        } catch (ParseException e) {
            return null;
        }
    }

}
