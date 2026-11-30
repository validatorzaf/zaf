/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package cz.zaf.sipvalidator.nsesss2024;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.common.xml.DFDocumentWalker;
import cz.zaf.common.xml.NodeAggregator;
import cz.zaf.common.xml.PositionalXMLReader;
import cz.zaf.sipvalidator.mets.MetsElements;
import cz.zaf.sipvalidator.nsesss.NamedNodeAggregator;
import cz.zaf.sipvalidator.nsesss2024.ValuesGetter;
import cz.zaf.sipvalidator.sip.SipInfo;
import cz.zaf.sipvalidator.sip.SipInfo.SipType;
import java.util.Collections;

/**
 * METS parser
 *
 * provede nacteni METS.xml a pripravi jeho zakladni prehled
 */
public class MetsParser {

    public static final String PEVNY_KRIZOVY_ODKAZ = "nsesss:KrizovyOdkaz[pevny=ano]";

    /**
     * Parsed document
     */
    protected Document document;

    protected Element metsMets, metsDmdSec, metsMdWrap, xmlData, metsHdr;

    /**
     * Seznam zakladnich entit pod elementem xmldata.
     */
    protected List<Element> zakladniEntity;

    /**
     * Seznam chybnych zakladnich entit
     *
     * Obsahuje seznam uzlu s nerozponanou zakladni entitou
     */
    private List<Element> zakladniEntityChybne;

    /**
     * Chyba vzniklá při parsování
     */
    public String parserError;

    /**
     * Mapa dotazu na uzly
     */
    Map<String, List<Element>> nodeQueryCache = new HashMap<>();

    public MetsParser() {
    }

    /*
    public MetsParser(SipInfo sip) throws ParserConfigurationException, SAXException {
    
    }
     */
    public void parse(SipInfo sipInfo) {
        Path cestaMets = sipInfo.getCestaMets();
        if (cestaMets == null) {
            parserError = "Není definována cesta k mets.xml";
            return;
        }
        try (InputStream is = Files.newInputStream(cestaMets)) {
            PositionalXMLReader xmlReader = new PositionalXMLReader();
            document = xmlReader.readXML(is);

            // vlastni nacteni dat
            readDocument(sipInfo);
        } catch (SAXException e) {
            parserError = e.toString();
        } catch (IOException e) {
            parserError = e.toString();
        }

    }

    /**
     * Nacteni zakladnich elementu z metsu
     *
     * @param sipInfo
     */
    private void readDocument(SipInfo sipInfo) {
        Element rootElement = document.getDocumentElement();
        if (rootElement == null || !"mets:mets".equals(rootElement.getNodeName())) {
            return;
        }
        metsMets = rootElement;

        String objid = ValuesGetter.getValueOfAttribut(metsMets, "OBJID");
        if (objid != null) {
            // nastaveni id SIP
            sipInfo.setMetsObjId(objid);
        }
        metsHdr = ValuesGetter.findFirstChild(metsMets, "mets:metsHdr");

        metsDmdSec = ValuesGetter.findFirstChild(metsMets, "mets:dmdSec");
        if (metsDmdSec != null) {
            metsMdWrap = ValuesGetter.findFirstChild(metsDmdSec, "mets:mdWrap");
            if (metsMdWrap != null) {
                xmlData = ValuesGetter.findFirstChild(metsMdWrap, "mets:xmlData");
            }
        }

        readNsesssData(sipInfo);
        // konec        
    }

    private void readNsesssData(SipInfo sipInfo) {
        zakladniEntity = new ArrayList<>();
        zakladniEntityChybne = new ArrayList<>();

        // priprava seznamů uzlu
        DFDocumentWalker dw = new DFDocumentWalker();

        dw.addAggregator(new NamedNodeAggregator(MetsElements.AGENT, nodeQueryCache));
        dw.addAggregator(new NamedNodeAggregator(MetsElements.AMD_SEC, nodeQueryCache));
        dw.addAggregator(new NamedNodeAggregator(MetsElements.DIGIPROV_MD, nodeQueryCache));
        dw.addAggregator(new NamedNodeAggregator(MetsElements.DIV, nodeQueryCache));
        dw.addAggregator(new NamedNodeAggregator(MetsElements.FILE, nodeQueryCache));
        dw.addAggregator(new NamedNodeAggregator(MetsElements.FILE_GRP, nodeQueryCache));
        dw.addAggregator(new NamedNodeAggregator(MetsElements.FLOCAT, nodeQueryCache));
        dw.addAggregator(new NamedNodeAggregator(MetsElements.FPTR, nodeQueryCache));

        if (xmlData != null) {
            NodeList zakladniEntityNodes = xmlData.getChildNodes();
            SipType sipType = null;
            for (int i = 0; i < zakladniEntityNodes.getLength(); i++) {
                Node node = zakladniEntityNodes.item(i);
                if (node.getNodeType() != Node.ELEMENT_NODE) {
                    continue;
                }
                Element elem = (Element) node;
                switch (node.getNodeName()) {
                    case NsesssV4.DOKUMENT:
                        zakladniEntity.add(elem);
                        if (sipType == null) {
                            sipType = SipType.DOKUMENT;
                        }
                        break;
                    case NsesssV4.SPIS:
                        zakladniEntity.add(elem);
                        if (sipType == null) {
                            sipType = SipType.SPIS;
                        }
                        break;
                    case NsesssV4.DIL:
                        zakladniEntity.add(elem);
                        if (sipType == null) {
                            sipType = SipType.DIL;
                        }
                        break;
                    default:
                        zakladniEntityChybne.add(elem);
                }
            }
            sipInfo.setType(sipType);

            dw.addAggregator(new NamedNodeAggregator(NsesssV4.CAS_OVERENI, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.CAS_POUZITI, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.DOKUMENT, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.DIL, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.IDENTIFIKATOR, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.JAZYK, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.KOMPONENTA, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.KOMPONENTY, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.MANIPULACE, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.MATERSKA_ENTITA, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.MATERSKE_ENTITY, nodeQueryCache));
            
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.NAZEV, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.PLATNOST, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.PLNE_URCENY_SPISOVY_ZNAK, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.POSUZOVANY_OKAMZIK, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.SKARTACNI_RIZENI, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.SOUCAST, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.SPIS, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.SPISOVY_PLAN, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.TYPOVY_SPIS, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.URCENE_CASOVE_OBDOBI, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.URCENO_PRO_TYPOVE_SPISY, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.VECNA_SKUPINA, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.VYRIZENI, nodeQueryCache));
            dw.addAggregator(new NamedNodeAggregator(NsesssV4.VYRIZENI_UZAVRENI, nodeQueryCache));

            // pevne krizove odkazy
            dw.addAggregator(new NodeAggregator() {
                List<Element> nodes = new ArrayList<>();

                @Override
                public void visitNode(Node node) {
                    if (node.getNodeType() != Node.ELEMENT_NODE) {
                        return;
                    }
                    Element elem = (Element) node;
                    if (NsesssV4.KRIZOVY_ODKAZ.equals(elem.getNodeName())) {
                        if (ValuesGetter.hasAttributValue(node, "pevny", "ano")) {
                            nodes.add(elem);
                        }
                    }

                }

                @Override
                public void onFinished() {
                    nodeQueryCache.put(PEVNY_KRIZOVY_ODKAZ, nodes);
                }

            });
        }

        dw.walk(document);

        if (zakladniEntity != null && zakladniEntity.isEmpty()) {
            zakladniEntity = null; // kvůli pravidlům
        }
    }

    public Document getDocument() {
        return document;
    }

    /**
     * Vraci korenovy element metsu
     *
     * Po kontrole schématu vrací platný uzel.
     *
     * @return kořenový uzel
     */
    public Element getMetsRootNode() {
        return metsMets;
    }

    public Element getMetsHdr() {
        return metsHdr;
    }

    public Element getMetsMdWrap() {
        return metsMdWrap;
    }

    public Element getMetsDmdSec() {
        return metsDmdSec;
    }

    public Element getMetsXmlData() {
        return xmlData;
    }

    public List<Element> getZakladniEntity() {
        return zakladniEntity;
    }

    public List<Element> getZakladniEntityChybne() {
        return zakladniEntityChybne;
    }

    public List<Element> getNodes(String nodeName) {
        List<Element> nodes = this.nodeQueryCache.get(nodeName);
        if (nodes == null) {
            // následná chyba, příčina je hlášena jiným pravidlem
            throw new ZafException(BaseCode.NEZNAMA_CHYBA, "Element pro vyhodnocení pravidla není načten z důvodu jiné chyby, název elementu: " + nodeName);
        }
        return nodes;

    }

    public List<Element> getElements(String elementName) {
        return getNodes(elementName);
    }

    public List<Element> getDokumenty() {
        return getNodes(NsesssV4.DOKUMENT);
    }
    
    public List<Element> getSpisy() {
        return getNodes(NsesssV4.SPIS);
    }
    
    public List<Element> getEntity(String... entity) {
        List<Element> list = new ArrayList<>();
        for(String entita : entity){
            List<Element> listEntit = getNodes(entita);
            list.addAll(listEntit);
        }
        return list;
    }

    public List<Element> getNazvy() {
        return getNodes(NsesssV4.NAZEV);
    }

    public List<Element> getIdentifikatory() {
        return getNodes(NsesssV4.IDENTIFIKATOR);
    }

    public List<Element> getKrizoveOdkazyPevnyAno() {
        return getNodes(PEVNY_KRIZOVY_ODKAZ);
    }

    public NodeList getElementsByTagName(String name) {
        return document.getElementsByTagName(name);
    }
}
