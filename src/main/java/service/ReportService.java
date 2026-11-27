package service;

import java.time.LocalDate;
import model.ReportResult;
import repository.ReportRepository;

public final class ReportService {
    private final ReportRepository repository = new ReportRepository();

    public ReportResult filmesCadastrados() { return repository.filmesCadastrados(); }
    public ReportResult filmesDisponiveis() { return repository.filmesDisponiveis(); }
    public ReportResult filmesAlugados() { return repository.filmesAlugados(); }
    public ReportResult locacoes(LocalDate inicio, LocalDate fim) { return repository.locacoes(inicio, fim); }
    public ReportResult devolucoes(LocalDate inicio, LocalDate fim) { return repository.devolucoes(inicio, fim); }
    public ReportResult atrasos() { return repository.atrasos(); }
    public ReportResult clientes() { return repository.clientes(); }
    public ReportResult inadimplencia() { return repository.inadimplencia(); }
    public ReportResult faturamento(LocalDate inicio, LocalDate fim) { return repository.faturamento(inicio, fim); }
    public ReportResult despesas(LocalDate inicio, LocalDate fim) { return repository.despesas(inicio, fim); }
    public ReportResult multas() { return repository.multas(); }
    public ReportResult movimentacoes(LocalDate inicio, LocalDate fim) { return repository.movimentacoes(inicio, fim); }
    public ReportResult historicoFuncionarios() { return repository.historicoFuncionarios(); }
}
