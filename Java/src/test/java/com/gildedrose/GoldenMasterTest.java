package com.gildedrose;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GoldenMasterTest {
    private static final int DAY_BLOCKS = 31;
    private static final String GOLDEN_MASTER_RESOURCE = "/golden-master/thirty-days.txt";

    @Test
    void thirtyDaysOutputMatchesApprovedGoldenMaster() throws IOException {
        String expected = readResource(GOLDEN_MASTER_RESOURCE);
        String actual = TexttestFixture.renderOutput(DAY_BLOCKS);

        assertEquals(normalizeLineEndings(expected), normalizeLineEndings(actual));
    }

    private static String readResource(String resourcePath) throws IOException {
        try (InputStream input = GoldenMasterTest.class.getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IOException("Missing test resource: " + resourcePath);
            }

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static String normalizeLineEndings(String text) {
        return text.replace("\r\n", "\n").replace('\r', '\n');
    }
}
