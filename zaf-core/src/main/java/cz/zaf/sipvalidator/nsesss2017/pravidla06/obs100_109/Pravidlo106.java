package cz.zaf.sipvalidator.nsesss2017.pravidla06.obs100_109;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;

import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.sipvalidator.nsesss2017.JmenaElementu;
import cz.zaf.sipvalidator.nsesss2017.K06_Obsahova;
import cz.zaf.sipvalidator.nsesss2017.NsesssV3;
import cz.zaf.sipvalidator.nsesss2017.ValuesGetter;
import cz.zaf.sipvalidator.nsesss2017.pravidla06.K06PravidloBase;

//
// Pokud existuje jakýkoli element <nsesss:Komponenty>, ze všech dětských
// elementů <nsesss:Komponenta> se stejnou hodnotou atributu poradi, mezi
// kterými existuje jakýkoli element <nsesss:Komponenta> s hodnotou atributu
// forma_uchovani originál ve výstupním datovém formátu, existuje právě jeden
// element <nsesss:Komponenta>, který obsahuje atribut forma_uchovani s hodnotou
// originál ve výstupním datovém formátu a současně atribut verze s hodnotou
// nejvyššího čísla verze.
//
public class Pravidlo106 extends K06PravidloBase {

    static Logger log = LoggerFactory.getLogger(Pravidlo106.class);

    public static final String OBS106 = "obs106";

    public Pravidlo106() {
        super(OBS106,
                "Pokud existuje jakýkoli element <nsesss:Komponenty>, ze všech dětských elementů <nsesss:Komponenta> se stejnou hodnotou atributu poradi, mezi kterými existuje jakýkoli element <nsesss:Komponenta> s hodnotou atributu forma_uchovani originál ve výstupním datovém formátu, existuje právě jeden element <nsesss:Komponenta>, který obsahuje atribut forma_uchovani s hodnotou originál ve výstupním datovém formátu a současně atribut verze s hodnotou nejvyššího čísla verze.",
                "Uvedena je chybně verze originálu ve výstupním datovém formátu komponent (počítačových souborů).",
                "Informační list NA, čá. 6/2020, č. 3/2020.");
    }

    @Override
    protected void kontrola() {
        // Zjisteni seznamu komponent ciste digitalnich dokumentu
        List<Element> komponenty = metsParser.getNodes(NsesssV3.KOMPONENTA);
        if (CollectionUtils.isEmpty(komponenty)) {
            return;
        }
        // dokumenty v poradi, v jakem jsou v souboru, hlasi se tak vzdy stejna chyba (#97)
        Map<Element, Map<Integer, List<Element>>> doks = new LinkedHashMap<>();
        for (Element komponenta : komponenty) {
            // Kontrola, zda je soucast digit dokumentu?
            Element komponentyNode = (Element) komponenta.getParentNode();
            Element dokumentNode = (Element) komponentyNode.getParentNode();

            String poradiKomponentyStr = ValuesGetter.getValueOfAttribut(komponenta, JmenaElementu.PORADI);
            Integer poradiKomponeta = Integer.valueOf(poradiKomponentyStr);

            Map<Integer, List<Element>> komponentyDlePoradi = doks.computeIfAbsent(dokumentNode,
                    dn -> new HashMap<>());
            List<Element> kompList = komponentyDlePoradi.computeIfAbsent(poradiKomponeta, pk -> new ArrayList<>());
            kompList.add(komponenta);
        }
        // Kontrola dat
        for (Entry<Element, Map<Integer, List<Element>>> digitDok : doks.entrySet()) {
            Element digiDokNode = digitDok.getKey();
            for (Entry<Integer, List<Element>> komponentyNaPozici : digitDok.getValue().entrySet()) {
                Integer pozice = komponentyNaPozici.getKey();
                List<Element> komps = komponentyNaPozici.getValue();
                kontrola(digiDokNode, pozice, komps);
            }
        }
    }

    private void kontrola(Element dokNode, Integer pozice, List<Element> komps) {

        Integer nejvyssiVerzeVystFormatu = null;
        Integer nejvyssiVerze = null;
        Element kompVeVystFormatu = null;

        for (Element komp : komps) {
            Integer verze = ValuesGetter.getAttribute(komp, JmenaElementu.VERZE);
            if (nejvyssiVerze == null || verze > nejvyssiVerze) {
                nejvyssiVerze = verze;
            }
            String formUchovani = ValuesGetter.getValueOfAttribut(komp, JmenaElementu.FORMA_UCHOVANI);
            if (JmenaElementu.FORMA_UCHOVANI_ORIGINAL_VE_VYST_DAT_FORMATU.equals(formUchovani)) {
                if (nejvyssiVerzeVystFormatu == null || verze > nejvyssiVerzeVystFormatu) {
                    nejvyssiVerzeVystFormatu = verze;
                    kompVeVystFormatu = komp;
                }
            }
        }

        if (nejvyssiVerzeVystFormatu != null) {
            if (nejvyssiVerze > nejvyssiVerzeVystFormatu) {
                List<Element> list = new ArrayList<>();
                list.add(dokNode);
                list.add(kompVeVystFormatu);
                nastavChybu(BaseCode.CHYBI_KOMPONENTA,
                        "Existuje komponenta s vyšší verzí v nevýstupním formátu než je komponenta ve výstupním formátu, pozice: "
                        + pozice + ", kolidující verze: " + nejvyssiVerzeVystFormatu,
                            list, K06_Obsahova.getEntityId(list));
            }
        }
    }
}
