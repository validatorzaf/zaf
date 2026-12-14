package cz.zaf.sipvalidator.nsesss2017.pravidla02.kod00_09;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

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
        
        Path cestaMets = ctx.getSip().getCestaMets();
        // prazdny soubor nema XML deklaraci ani znaky, z nichz by slo kodovani zjistit (#98)
        try {
            if (Files.size(cestaMets) == 0) {
                throw new ZafException(BaseCode.CHYBA, "Soubor mets.xml je prázdný.");
            }
            if (obsahujeJenBileZnaky(cestaMets)) {
                throw new ZafException(BaseCode.CHYBA, "Soubor mets.xml obsahuje jen bílé znaky (mezery, tabulátory, konce řádků).");
            }
        } catch (IOException e) {
            throw new ZafException(BaseCode.CHYBA, "Chyba při čtení souboru: " + e.toString(), e);
        }

        Result detected;
        try {
        	detected = EncodingDetector.detect(cestaMets, false);
        } catch(Exception e) {
            String chybaKodovani = "Chyba při detekci kódování: " + e.toString();
            throw new ZafException(BaseCode.CHYBA, chybaKodovani, e);        	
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
            		detected.getSchemaEncoding() + ".";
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

    /**
     * Zjisti, zda soubor obsahuje jen bile znaky XML (mezera, tabulator, konec radku).
     */
    private static boolean obsahujeJenBileZnaky(Path soubor) throws IOException {
        try (InputStream is = new BufferedInputStream(Files.newInputStream(soubor))) {
            int b;
            while ((b = is.read()) != -1) {
                if (b != ' ' && b != '\t' && b != '\r' && b != '\n') {
                    return false;
                }
            }
        }
        return true;
    }

}
