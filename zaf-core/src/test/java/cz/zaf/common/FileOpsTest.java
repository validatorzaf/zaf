package cz.zaf.common;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class FileOpsTest {

	private static final long KB = 1024L;
	private static final long MB = KB * 1024L;
	private static final long GB = MB * 1024L;
	private static final long TB = GB * 1024L;

	@Test
	void testFormatSize() {
		assertEquals("0 B", FileOps.formatSize(0));
		assertEquals("1023 B", FileOps.formatSize(1023));
		assertEquals("1 KB", FileOps.formatSize(KB));
		assertEquals("100 MB", FileOps.formatSize(100 * MB));
		assertEquals("1023 MB", FileOps.formatSize(GB - 1));
		assertEquals("1 GB", FileOps.formatSize(GB));
		assertEquals("10 GB", FileOps.formatSize(10 * GB));
		assertEquals("12 GB", FileOps.formatSize(12 * GB));
		assertEquals("1023 GB", FileOps.formatSize(TB - 1));
		assertEquals("2 TB", FileOps.formatSize(2 * TB));
	}

	@Test
	void testParseSize() {
		assertEquals(0, FileOps.parseSize(null));
		assertEquals(100, FileOps.parseSize("100"));
		assertEquals(100, FileOps.parseSize("100B"));
		assertEquals(KB, FileOps.parseSize("1KB"));
		assertEquals(10 * MB, FileOps.parseSize("10MB"));
		assertEquals(10 * GB, FileOps.parseSize("10GB"));
		assertEquals(2 * TB, FileOps.parseSize("2TB"));
		// units with spaces and lower case
		assertEquals(20 * GB, FileOps.parseSize("20 GB"));
		assertEquals(20 * GB, FileOps.parseSize("20gb"));
		assertEquals(5 * MB, FileOps.parseSize(" 5 Mb "));
		// unknown units
		assertEquals(0, FileOps.parseSize("5 XB"));
	}
}
