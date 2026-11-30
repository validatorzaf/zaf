package cz.zaf.earkvalidator.layers.fls.fls00_09;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.HashSet;
import java.util.Set;

import cz.zaf.common.exceptions.ZafException;
import cz.zaf.common.exceptions.codes.BaseCode;
import cz.zaf.earkvalidator.AipRule;
import cz.zaf.earkvalidator.eark.EarkConstants;

public class Rule02 extends AipRule {
	public static final String CODE = "fls02";
	public static final String RULE_TEXT = "V balíčku neexistují soubory, které nejsou uvedené v METS.xml.";
	public static final String RULE_ERROR = "V balíčku jsou nedeklarované soubory.";
	public static final String RULE_SOURCE = "CZDAX-PPR0307";

	public Rule02() {
		super(CODE, RULE_TEXT, RULE_ERROR, RULE_SOURCE);
	}
	
	@Override
	public void evalImpl() {
		// create list of expected files
		Set<String> expectedFiles = getExpectedFiles();
		
		// create list of files	from the package
		Path aipPath = ctx.getLoader().getAipPath();
		// depth first search
		try {
			Files.walkFileTree(aipPath, new SimpleFileVisitor<Path>(){

			    @Override
			    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
			    	Path relativePath = aipPath.relativize(file);			    	
			    	String filePath = relativePath.toString().replace('\\', '/');
			    	if(!expectedFiles.contains(filePath)) {
				    	throw new ZafException(BaseCode.CHYBNA_KOMPONENTA, "Nalezen nedeklarovaný soubor: "+filePath, ctx.formatMetsPosition(ctx.getMets()));
			    	}
			    	return FileVisitResult.CONTINUE;
			    }
			});
		} catch (IOException e) {
			throw new ZafException(BaseCode.CHYBA, "Chyba IO, cesta: "+aipPath, e);
		}		
	}

	private Set<String> getExpectedFiles() {
		Set<String> result = new HashSet<>();
		result.add(EarkConstants.METS_FILE_NAME);
		for (MetsFileRef fileRef : MetsFileRef.collect(ctx)) {
			result.add(fileRef.href());
		}
		return result;
	}

}
