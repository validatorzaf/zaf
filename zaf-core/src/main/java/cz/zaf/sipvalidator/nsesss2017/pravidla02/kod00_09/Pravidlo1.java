package cz.zaf.sipvalidator.nsesss2017.pravidla02.kod00_09;

import org.apache.commons.lang3.StringUtils;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.common.xml.EncodingDetector;
import cz.zaf.common.xml.EncodingDetector.Result;
import cz.zaf.sipvalidator.nsesss2017.PravidloBase;

// Znakovou sadou souboru je Unicode/UCS v kódování UTF-8 bez BOM (Byte order mark).
public class Pravidlo1 extends PravidloBase {

    static final public String KOD = "kod1";
    
    public Pravidlo1() {
        super(KOD,
                "Znakovou sadou souboru je Unicode/UCS v kódování UTF-8 bez BOM (Byte order mark).",
                "Znaková sada datového balíčku SIP není Unicode/UCS v kódování UTF-8 bez BOM (Byte order mark).",
                "Požadavek 11.2.7 NSESSS.");
    }

    @Override
    protected void kontrola() {
        
        if (!ctx.maMetsXml()) {
            throw new ZafException(BaseCode.CHYBA, "Soubor mets.xml neexistuje.");
        }
        
        Result detected;
        try {
        	detected = EncodingDetector.detect(ctx.getSip().getCestaMets(), false);
        } catch(Exception e) {
            String chybaKodovani = "Chyba při detekci kódování: " + e.toString();
            throw new ZafException(BaseCode.CHYBA, chybaKodovani, e);        	
        }
        // prazdny soubor nema XML deklaraci, z niz by slo kodovani zjistit (#98, #99)
        if (detected.isEmptyFile()) {
            throw new ZafException(BaseCode.CHYBA, "Soubor mets.xml je prázdný.");
        }
        if (detected.isOnlyWhitespace()) {
            throw new ZafException(BaseCode.CHYBA, "Soubor mets.xml obsahuje jen bílé znaky (mezery, tabulátory, konce řádků).");
        }
        if(detected.hasBom()) {
            String chybaKodovani = "Soubor obsahuje chybně BOM prefix.";
            throw new ZafException(BaseCode.CHYBA, chybaKodovani);        	
        }
        
        if(detected.getDetectedEncoding() == null) {
            throw new ZafException(BaseCode.CHYBA, "Kódování souboru se nepodařilo zjistit.");
        }

        if(!detected.getDetectedEncoding().equals("utf-8")) {
            String chybaKodovani = "Kódování souboru: " + detected.getDetectedEncoding() + ". Deklarované kódování: " + 
            		StringUtils.defaultIfBlank(detected.getSchemaEncoding(), "neuvedeno") + ".";
            throw new ZafException(BaseCode.CHYBA, chybaKodovani);        	
        }

        // kodovani musi byt uvedeno v XML deklaraci, shodne s AP2023 a DAAIP2024 (#83, #98)
        if (StringUtils.isBlank(detected.getSchemaEncoding())) {
            throw new ZafException(BaseCode.CHYBA, "XML deklarace neuvádí kódování (atribut encoding). Kódování souboru: "
                    + detected.getDetectedEncoding() + ".");
        }

        if (!detected.getSchemaEncoding().toLowerCase().equals(detected.getDetectedEncoding())) {
            String chybaKodovani = "Kódování souboru: " + detected.getDetectedEncoding() + ". Deklarované kódování: " + 
            		detected.getSchemaEncoding() + ".";
            throw new ZafException(BaseCode.CHYBA, chybaKodovani);
        }
    }

}
