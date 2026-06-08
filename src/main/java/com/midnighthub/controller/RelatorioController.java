package com.midnighthub.controller;

import com.midnighthub.entity.PlanTipo;
import com.midnighthub.entity.Usuario;
import com.midnighthub.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/relatorios")
@RequiredArgsConstructor
public class RelatorioController {

    private final UsuarioRepository usuarioRepository;

    @GetMapping("/exportar-pdf")
    public ResponseEntity<byte[]> exportarPdf(@AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = getUsuarioLogado(userDetails);
        
        if (usuario.getPlano() == PlanTipo.STANDARD) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // Lógica do OpenPDF viria aqui
        byte[] pdfContent = "Conteúdo PDF Simulado".getBytes();
        
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header("Content-Disposition", "attachment; filename=relatorio.pdf")
                .body(pdfContent);
    }

    @GetMapping("/exportar-excel")
    public ResponseEntity<byte[]> exportarExcel(@AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = getUsuarioLogado(userDetails);

        if (usuario.getPlano() == PlanTipo.STANDARD) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // Lógica do Apache POI viria aqui
        byte[] excelContent = "Conteúdo Excel Simulado".getBytes();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header("Content-Disposition", "attachment; filename=relatorio.xlsx")
                .body(excelContent);
    }

    private Usuario getUsuarioLogado(UserDetails userDetails) {
        return usuarioRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }
}
