package dev.cezar.javaweb.api;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertTrue;

public final class RelatorioTestSupport {

    private RelatorioTestSupport() {
    }

    public static RequestPostProcessor jwtComPermissoes(String... permissoes) {
        var authorities = Arrays.stream(permissoes)
                .map(SimpleGrantedAuthority::new)
                .toArray(org.springframework.security.core.GrantedAuthority[]::new);
        return SecurityMockMvcRequestPostProcessors.jwt().authorities(authorities);
    }

    public static String extrairTextoPdf(byte[] pdfBytes) throws IOException {
        assertTrue(pdfBytes.length > 4, "PDF gerado está vazio");
        var header = new String(pdfBytes, 0, 5, StandardCharsets.US_ASCII);
        assertTrue(header.startsWith("%PDF-"), "Conteúdo retornado não possui cabeçalho PDF válido");

        try (var document = Loader.loadPDF(pdfBytes)) {
            assertTrue(document.getNumberOfPages() >= 1, "PDF deve possuir ao menos uma página");
            return new PDFTextStripper().getText(document);
        }
    }
}
