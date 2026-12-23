package com.college.complaintmanagement;

import com.college.complaintmanagement.exception.FileStorageException;
import com.college.complaintmanagement.util.CsvExportUtil;
import com.college.complaintmanagement.util.FileValidationUtil;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;

class FileAndCsvSecurityTest {

    @Test
    void rejectsExecutableDisguisedAsJpeg() {
        MockMultipartFile fakeJpg = new MockMultipartFile(
            "images", "malware.jpg", "image/jpeg", "MZ_EXECUTABLE_HEADER".getBytes()
        );
        assertThrows(FileStorageException.class, () -> FileValidationUtil.validateImage(fakeJpg));
    }

    @Test
    void rejectsPathTraversalFilename() {
        MockMultipartFile traversal = new MockMultipartFile(
            "images", "../../evil.png", "image/png", new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A}
        );
        assertThrows(FileStorageException.class, () -> FileValidationUtil.validateImage(traversal));
    }

    @Test
    void neutralizesCsvFormulaInjection() {
        assertEquals("\"'=CMD('calc')\"", CsvExportUtil.escape("=CMD('calc')"));
        assertEquals("\"'+1+1\"", CsvExportUtil.escape("+1+1"));
        assertEquals("\"'-2+3\"", CsvExportUtil.escape("-2+3"));
        assertEquals("\"'@SUM(A1:A2)\"", CsvExportUtil.escape("@SUM(A1:A2)"));
        assertEquals("\"Normal text\"", CsvExportUtil.escape("Normal text"));
    }
}
