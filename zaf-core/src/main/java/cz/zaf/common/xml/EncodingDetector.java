package cz.zaf.common.xml;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.xml.stream.FactoryConfigurationError;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

import org.apache.commons.io.input.BOMInputStream;
import org.apache.commons.lang3.StringUtils;

import com.ibm.icu.text.CharsetDetector;
import com.ibm.icu.text.CharsetMatch;

public class EncodingDetector {
	
	public static class Result {
		
		boolean bom = false;
		private boolean emptyFile = false;
		private boolean onlyWhitespace = false;
		private String schemaEncoding;
		private String detectedEncoding;

		/**
		 * Soubor nema zadny obsah (velikost 0 bajtu), kodovani se nezjistuje.
		 */
		public boolean isEmptyFile() {
			return emptyFile;
		}

		/**
		 * Soubor obsahuje jen bile znaky XML (mezera, tabulator, konec radku),
		 * kodovani se nezjistuje.
		 */
		public boolean isOnlyWhitespace() {
			return onlyWhitespace;
		}

		public boolean hasBom() {
			return bom;
		}

		public void setBOM(final boolean bom) {
			this.bom = bom;
		}

		public void setSchemaEncoding(final String encoding) {
			this.schemaEncoding = encoding;
		}
		
		public String getSchemaEncoding() {
			return schemaEncoding;
		}

		public void setDetectedEncoding(final String detectedEncoding) {
			this.detectedEncoding = detectedEncoding;
			
		}

		public String getDetectedEncoding() {
			return detectedEncoding;
		}
	};

	public static Result detect(Path inputFile, boolean allowBom) throws IOException, XMLStreamException, FactoryConfigurationError {
		Result result = new Result();
		// prazdny soubor nema XML deklaraci ani znaky, z nichz by slo kodovani zjistit (#98, #99)
		if (Files.size(inputFile) == 0) {
			result.emptyFile = true;
			return result;
		}
		if (containsOnlyWhitespace(inputFile)) {
			result.onlyWhitespace = true;
			return result;
		}
		
		try (InputStream is = Files.newInputStream(inputFile)) {

			// lib commons-io-2.4
			BOMInputStream bomIn = BOMInputStream.builder().setInputStream(is).get();
			result.setBOM(bomIn.hasBOM());
			if(!allowBom&&bomIn.hasBOM()) {
				return result;
			}
			
			// detection if not failed
			final XMLStreamReader xmlStreamReader = XMLInputFactory.newInstance().createXMLStreamReader(bomIn);
			result.setSchemaEncoding(xmlStreamReader.getCharacterEncodingScheme());
		}
		
		// detect encoding from text
        // lib ucu4j-56.jar
        CharsetDetector det = new CharsetDetector();
        try (InputStream is = Files.newInputStream(inputFile)) {

            BufferedInputStream buf = new BufferedInputStream(is);
            CharsetDetector setText = det.setText(buf);

            // lib ucu4j-56.jar
            CharsetMatch matchedCharsets[] = setText.detectAll();
            
            if(matchedCharsets!=null&&matchedCharsets.length>0) {
            	var detected = matchedCharsets[0];
            	// overeni, zda je mozne najit deklarovane schema
            	if(StringUtils.isNotBlank(result.getSchemaEncoding())) {
            		var declared = result.getSchemaEncoding().toLowerCase();
            		for(var d: matchedCharsets) {
            			if(d.getName().toLowerCase().equals(declared)) {
            				detected = d; 
            				break;
            			}
            		}
            	}

            	// kvůli upřesnění
            	result.setDetectedEncoding(detected.getName().toLowerCase());
            }
        }
		
        return result;		
	}

	/**
	 * Zjisti, zda soubor obsahuje jen bile znaky XML (mezera, tabulator, konec radku).
	 */
	private static boolean containsOnlyWhitespace(Path inputFile) throws IOException {
		try (InputStream is = new BufferedInputStream(Files.newInputStream(inputFile))) {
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
