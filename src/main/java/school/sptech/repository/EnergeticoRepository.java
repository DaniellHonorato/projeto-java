package school.sptech.repository;

import school.sptech.config.ConnectionFactory;
import school.sptech.model.Energetico;
import school.sptech.model.EnergeticoZero;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Camada de persistência responsável pelo acesso à tabela 'energeticos' via JDBC.
 */
public class EnergeticoRepository {

    private static final String SQL_INSERT = """
            INSERT INTO energeticos
                (tipo, marca, sabor, volume_ml, cafeina_mg, preco, tipo_adocante, calorias_por_lata)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_SELECT_BASE = """
            SELECT id, tipo, marca, sabor, volume_ml, cafeina_mg, preco, tipo_adocante, calorias_por_lata
            FROM energeticos
            """;

    /**
     * Persiste um novo energético (tradicional ou zero) e preenche o ID gerado pelo banco.
     */
    public Energetico inserir(Energetico energetico) throws SQLException {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            if (energetico instanceof EnergeticoZero zero) {
                ps.setString(1, "ZERO");
                ps.setString(7, zero.getTipoAdocante());
                ps.setInt(8, zero.getCaloriasPorLata());
            } else {
                ps.setString(1, "PADRAO");
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
            }

            ps.setString(2, energetico.getMarca());
            ps.setString(3, energetico.getSabor());
            ps.setInt(4, energetico.getVolumeMl());
            ps.setDouble(5, energetico.getCafeinaMg());
            ps.setDouble(6, energetico.getPreco());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    energetico.setId(keys.getInt(1));
                }
            }

            return energetico;
        }
    }

    /**
     * Retorna todos os energéticos cadastrados ordenados por ID.
     */
    public List<Energetico> listarTodos() throws SQLException {
        List<Energetico> lista = new ArrayList<>();
        String sql = SQL_SELECT_BASE + " ORDER BY id";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearResultSet(rs));
            }
        }

        return lista;
    }

    /**
     * Busca energéticos filtrando opcionalmente por termo (marca/sabor) e tipo ('PADRAO' ou 'ZERO').
     */
    public List<Energetico> buscar(String termo, String tipoFiltro) throws SQLException {
        StringBuilder sql = new StringBuilder(SQL_SELECT_BASE).append(" WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();

        if (termo != null && !termo.isBlank()) {
            sql.append(" AND (LOWER(marca) LIKE ? OR LOWER(sabor) LIKE ?)");
            String padrao = "%" + termo.trim().toLowerCase() + "%";
            parametros.add(padrao);
            parametros.add(padrao);
        }

        if ("PADRAO".equalsIgnoreCase(tipoFiltro) || "ZERO".equalsIgnoreCase(tipoFiltro)) {
            sql.append(" AND tipo = ?");
            parametros.add(tipoFiltro.toUpperCase());
        }

        sql.append(" ORDER BY id");

        List<Energetico> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearResultSet(rs));
                }
            }
        }

        return lista;
    }

    private Energetico mapearResultSet(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String tipo = rs.getString("tipo");
        String marca = rs.getString("marca");
        String sabor = rs.getString("sabor");
        int volumeMl = rs.getInt("volume_ml");
        double cafeinaMg = rs.getDouble("cafeina_mg");
        double preco = rs.getDouble("preco");

        if ("ZERO".equalsIgnoreCase(tipo)) {
            String tipoAdocante = rs.getString("tipo_adocante");
            int caloriasPorLata = rs.getInt("calorias_por_lata");
            return new EnergeticoZero(id, marca, sabor, volumeMl, cafeinaMg, preco, tipoAdocante, caloriasPorLata);
        }

        return new Energetico(id, marca, sabor, volumeMl, cafeinaMg, preco);
    }
}
