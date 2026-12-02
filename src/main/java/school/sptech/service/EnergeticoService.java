package school.sptech.service;

import school.sptech.exception.EnergeticoInvalidoException;
import school.sptech.exception.EnergeticoNaoEncontradoException;
import school.sptech.model.Energetico;
import school.sptech.model.EnergeticoZero;
import school.sptech.repository.EnergeticoRepository;

import java.sql.SQLException;
import java.util.List;

/**
 * Camada de regras de negócio responsável por validar dados e intermediar o acesso ao repositório.
 */
public class EnergeticoService {

    private final EnergeticoRepository repository;

    public EnergeticoService() {
        this(new EnergeticoRepository());
    }

    public EnergeticoService(EnergeticoRepository repository) {
        this.repository = repository;
    }

    /**
     * Valida os atributos do energético e realiza a persistência no banco de dados.
     */
    public Energetico cadastrar(Energetico energetico) throws SQLException {
        validarEnergetico(energetico);
        return repository.inserir(energetico);
    }

    /**
     * Lista todos os energéticos cadastrados.
     */
    public List<Energetico> listarTodos() throws SQLException {
        return repository.listarTodos();
    }

    /**
     * Busca energéticos por termo (marca ou sabor) e filtro de tipo ('TODOS', 'TRADICIONAL' ou 'ZERO').
     * Dispara EnergeticoNaoEncontradoException quando nenhum registro satisfaz os critérios.
     */
    public List<Energetico> buscar(String termo, String tipoFiltro) throws SQLException {
        String tipoNormalizado = normalizarTipoFiltro(tipoFiltro);
        List<Energetico> encontrados = repository.buscar(termo, tipoNormalizado);

        if (encontrados.isEmpty()) {
            throw new EnergeticoNaoEncontradoException("Nenhum energético encontrado para os critérios informados.");
        }

        return encontrados;
    }

    private void validarEnergetico(Energetico energetico) {
        if (energetico == null) {
            throw new EnergeticoInvalidoException("O energético não pode ser nulo.");
        }
        if (energetico.getMarca() == null || energetico.getMarca().trim().isEmpty()) {
            throw new EnergeticoInvalidoException("A marca do energético é obrigatória.");
        }
        if (energetico.getSabor() == null || energetico.getSabor().trim().isEmpty()) {
            throw new EnergeticoInvalidoException("O sabor do energético é obrigatório.");
        }
        if (energetico.getVolumeMl() <= 0) {
            throw new EnergeticoInvalidoException("O volume (ml) deve ser maior que zero.");
        }
        if (energetico.getCafeinaMg() < 0) {
            throw new EnergeticoInvalidoException("A cafeína (mg) não pode ser negativa.");
        }
        if (energetico.getPreco() <= 0) {
            throw new EnergeticoInvalidoException("O preço deve ser maior que zero.");
        }

        if (energetico instanceof EnergeticoZero zero) {
            if (zero.getTipoAdocante() == null || zero.getTipoAdocante().trim().isEmpty()) {
                throw new EnergeticoInvalidoException("O tipo de adoçante é obrigatório para energéticos Zero.");
            }
            if (zero.getCaloriasPorLata() < 0) {
                throw new EnergeticoInvalidoException("As calorias por lata não podem ser negativas.");
            }
        }
    }

    private String normalizarTipoFiltro(String tipoFiltro) {
        if (tipoFiltro == null || tipoFiltro.isBlank() || "TODOS".equalsIgnoreCase(tipoFiltro)) {
            return null;
        }
        if ("TRADICIONAL".equalsIgnoreCase(tipoFiltro) || "PADRAO".equalsIgnoreCase(tipoFiltro)) {
            return "PADRAO";
        }
        if ("ZERO".equalsIgnoreCase(tipoFiltro)) {
            return "ZERO";
        }
        throw new EnergeticoInvalidoException("Filtro de tipo inválido: " + tipoFiltro);
    }
}
