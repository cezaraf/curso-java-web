package dev.cezar.javaweb.api.base;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import dev.cezar.javaweb.api.paciente.PacienteEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RelatorioPdfGenerator {

    private static final Locale PT_BR = Locale.of("pt", "BR");
    private static final FormatadorRelatorio FORMATADOR = new FormatadorRelatorio();

    private final TemplateEngine templateEngine;

    public byte[] gerar(String template, Map<String, Object> variaveis) {
        var context = new Context(PT_BR);
        context.setVariable("dataGeracao", LocalDateTime.now());
        context.setVariable("formatador", FORMATADOR);
        context.setVariables(variaveis);

        var html = this.templateEngine.process(template, context);

        try (var outputStream = new ByteArrayOutputStream()) {
            var builder = new PdfRendererBuilder();
            builder.withHtmlContent(html, null);
            builder.toStream(outputStream);
            builder.run();
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao gerar relatório PDF a partir do template " + template, e);
        }
    }

    public static ResponseEntity<byte[]> pdfResponse(byte[] pdf, String nomeArquivo) {
        var contentDisposition = ContentDisposition.inline()
                .filename(nomeArquivo)
                .build()
                .toString();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                .body(pdf);
    }

    public static final class FormatadorRelatorio {

        public String cpf(String cpf) {
            if (cpf == null || cpf.length() != 11) {
                return cpf != null ? cpf : "";
            }
            return "%s.%s.%s-%s".formatted(
                    cpf.substring(0, 3),
                    cpf.substring(3, 6),
                    cpf.substring(6, 9),
                    cpf.substring(9, 11)
            );
        }

        public String sexo(PacienteEntity.Sexo sexo) {
            if (sexo == null) {
                return "—";
            }
            return switch (sexo) {
                case MASCULINO -> "Masculino";
                case FEMININO -> "Feminino";
            };
        }
    }
}
