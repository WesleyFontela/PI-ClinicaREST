package br.com.clinicarest.controller;

import br.com.clinicarest.enums.StatusConsulta;
import br.com.clinicarest.model.Consulta;
import br.com.clinicarest.service.RelatorioService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioRestController {

    private final RelatorioService relatorioService;

    public RelatorioRestController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/status/{status}")
    public List<Consulta> porStatus(@PathVariable StatusConsulta status) {
        return relatorioService.filtrarPorStatus(status);
    }

    @GetMapping("/periodo")
    public List<Consulta> porPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return relatorioService.filtrarPorPeriodo(inicio, fim);
    }
}
