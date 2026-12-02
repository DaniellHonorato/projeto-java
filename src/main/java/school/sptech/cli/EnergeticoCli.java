package school.sptech.cli;

import school.sptech.exception.EnergeticoInvalidoException;
import school.sptech.exception.EnergeticoNaoEncontradoException;
import school.sptech.model.Energetico;
import school.sptech.model.EnergeticoZero;
import school.sptech.service.EnergeticoService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Interface de linha de comando (CLI) para consulta e cadastro simplificado de energéticos.
 * Não contém código SQL direto: comunica-se exclusivamente com EnergeticoService.
 */
public class EnergeticoCli {

    private static final int VOLUME_PADRAO_ML = 473;
    private static final double CAFEINA_PADRAO_MG = 150.0;
    private static final String ADOCANTE_PADRAO = "Sucralose";
    private static final int CALORIAS_ZERO_PADRAO = 0;

    private final EnergeticoService service;
    private final Scanner scanner;

    public EnergeticoCli() {
        this(new EnergeticoService(), new Scanner(System.in));
    }

    public EnergeticoCli(EnergeticoService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    /**
     * Inicia o loop interativo do menu no terminal.
     */
    public void iniciar() {
        System.out.println("====================================================");
        System.out.println("       CATÁLOGO DE ENERGÉTICOS - MODO CLI           ");
        System.out.println("====================================================");

        boolean executando = true;
        while (executando) {
            exibirMenuPrincipal();
            String opcao = scanner.nextLine().trim();

            switch (opcao) {
                case "1" -> listarTodos();
                case "2" -> consultarPorMarcaOuTermo();
                case "3" -> filtrarPorTipo();
                case "4" -> cadastrarSimples();
                case "0" -> {
                    executando = false;
                    System.out.println("Encerrando o sistema. Até mais!");
                }
                default -> System.out.println("Opção inválida. Escolha entre 0 e 4.");
            }
        }
    }

    private void exibirMenuPrincipal() {
        System.out.println();
        System.out.println("--- MENU PRINCIPAL ---");
        System.out.println("1 - Listar todos os energéticos");
        System.out.println("2 - Consultar por marca (Baly, Dane-se, Monster, RedBull) ou termo");
        System.out.println("3 - Filtrar por tipo (TODOS, TRADICIONAL, ZERO)");
        System.out.println("4 - Cadastrar novo energético (rápido)");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opção: ");
    }

    private void listarTodos() {
        try {
            List<Energetico> lista = service.listarTodos();
            if (lista.isEmpty()) {
                System.out.println("Nenhum energético cadastrado no momento.");
                return;
            }
            imprimirTabela(lista);
        } catch (SQLException ex) {
            System.out.println("Erro ao consultar o banco MySQL: " + ex.getMessage());
        }
    }

    private void consultarPorMarcaOuTermo() {
        System.out.println();
        System.out.println("--- CONSULTA POR MARCA ---");
        System.out.println("1 - Baly");
        System.out.println("2 - Dane-se");
        System.out.println("3 - Monster");
        System.out.println("4 - RedBull");
        System.out.println("5 - Digitar outro termo (marca ou sabor)");
        System.out.print("Escolha uma opção: ");

        String escolha = scanner.nextLine().trim();
        String termo;

        switch (escolha) {
            case "1" -> termo = "Baly";
            case "2" -> termo = "Dane-se";
            case "3" -> termo = "Monster";
            case "4" -> termo = "RedBull";
            case "5" -> {
                System.out.print("Digite a marca ou sabor desejado: ");
                termo = scanner.nextLine().trim();
            }
            default -> {
                System.out.println("Opção inválida na consulta por marca.");
                return;
            }
        }

        try {
            List<Energetico> encontrados = service.buscar(termo, "TODOS");
            imprimirTabela(encontrados);
        } catch (EnergeticoNaoEncontradoException | EnergeticoInvalidoException ex) {
            System.out.println(ex.getMessage());
        } catch (SQLException ex) {
            System.out.println("Erro ao buscar energéticos no MySQL: " + ex.getMessage());
        }
    }

    private void filtrarPorTipo() {
        System.out.println();
        System.out.println("--- FILTRAR POR TIPO ---");
        System.out.println("1 - TODOS");
        System.out.println("2 - TRADICIONAL");
        System.out.println("3 - ZERO");
        System.out.print("Escolha o filtro: ");

        String escolha = scanner.nextLine().trim();
        try {
            List<Energetico> resultado;
            switch (escolha) {
                case "1" -> resultado = service.listarTodos();
                case "2" -> resultado = service.buscar("", "TRADICIONAL");
                case "3" -> resultado = service.buscar("", "ZERO");
                default -> {
                    System.out.println("Opção inválida de filtro.");
                    return;
                }
            }

            if (resultado.isEmpty()) {
                System.out.println("Nenhum energético encontrado para o filtro selecionado.");
                return;
            }
            imprimirTabela(resultado);
        } catch (EnergeticoNaoEncontradoException | EnergeticoInvalidoException ex) {
            System.out.println(ex.getMessage());
        } catch (SQLException ex) {
            System.out.println("Erro ao filtrar energéticos no MySQL: " + ex.getMessage());
        }
    }

    private void cadastrarSimples() {
        System.out.println();
        System.out.println("--- CADASTRO RÁPIDO DE ENERGÉTICO ---");
        try {
            System.out.print("Marca (ex: Baly, Dane-se, Monster, RedBull): ");
            String marca = scanner.nextLine();

            System.out.print("Sabor: ");
            String sabor = scanner.nextLine();

            System.out.print("Preço (R$): ");
            double preco = parseDoubleFlexivel(scanner.nextLine());

            System.out.print("É Zero Açúcar? (S/N): ");
            String respostaZero = scanner.nextLine().trim();

            Energetico novo;
            if (respostaZero.equalsIgnoreCase("S") || respostaZero.equalsIgnoreCase("SIM")) {
                novo = new EnergeticoZero(
                        marca,
                        sabor,
                        VOLUME_PADRAO_ML,
                        CAFEINA_PADRAO_MG,
                        preco,
                        ADOCANTE_PADRAO,
                        CALORIAS_ZERO_PADRAO
                );
            } else {
                novo = new Energetico(
                        marca,
                        sabor,
                        VOLUME_PADRAO_ML,
                        CAFEINA_PADRAO_MG,
                        preco
                );
            }

            Energetico salvo = service.cadastrar(novo);
            System.out.println("Cadastrado com sucesso! ID: " + salvo.getId());
            System.out.println("Resumo: " + salvo.obterResumo());
        } catch (NumberFormatException ex) {
            System.out.println("Preço inválido. Informe um valor numérico (ex: 8,90).");
        } catch (EnergeticoInvalidoException ex) {
            System.out.println("Dados inválidos: " + ex.getMessage());
        } catch (SQLException ex) {
            System.out.println("Erro ao cadastrar no MySQL: " + ex.getMessage());
        }
    }

    private void imprimirTabela(List<Energetico> lista) {
        System.out.println();
        String linhaSeparadora = "+----+-------------+--------------+--------------------+----------+----------+---------------------------------------------+";
        System.out.println(linhaSeparadora);
        System.out.printf("| %-2s | %-11s | %-12s | %-18s | %-8s | %-8s | %-43s |%n",
                "ID", "TIPO", "MARCA", "SABOR", "PREÇO", "PERFIL", "EXTRAS");
        System.out.println(linhaSeparadora);

        for (Energetico e : lista) {
            String tipoExibicao = (e instanceof EnergeticoZero) ? "ZERO" : "TRADICIONAL";
            String extras = "-";
            if (e instanceof EnergeticoZero zero) {
                extras = String.format("Adoçante: %s (%d kcal)", zero.getTipoAdocante(), zero.getCaloriasPorLata());
            }

            System.out.printf("| %-2s | %-11s | %-12s | %-18s | R$ %5.2f | %-8s | %-43s |%n",
                    e.getId() != null ? e.getId() : "-",
                    tipoExibicao,
                    limitarTexto(e.getMarca(), 12),
                    limitarTexto(e.getSabor(), 18),
                    e.getPreco(),
                    limitarTexto(e.classificarEstimulante(), 8),
                    limitarTexto(extras, 43));
        }

        System.out.println(linhaSeparadora);
        System.out.println("Total exibido: " + lista.size() + " registro(s).");
    }

    private double parseDoubleFlexivel(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new NumberFormatException("Valor vazio");
        }
        return Double.parseDouble(texto.trim().replace(',', '.'));
    }

    private String limitarTexto(String texto, int max) {
        if (texto == null) {
            return "-";
        }
        if (texto.length() <= max) {
            return texto;
        }
        return texto.substring(0, max - 3) + "...";
    }
}
