package school.sptech.model;

import school.sptech.exception.EnergeticoInvalidoException;

/**
 * Subclasse que representa um energético na versão Zero Açúcar.
 */
public class EnergeticoZero extends Energetico {

    private String tipoAdocante;
    private int caloriasPorLata;

    public EnergeticoZero() {
        super();
    }

    public EnergeticoZero(String marca, String sabor, int volumeMl, double cafeinaMg, double preco,
                          String tipoAdocante, int caloriasPorLata) {
        this(null, marca, sabor, volumeMl, cafeinaMg, preco, tipoAdocante, caloriasPorLata);
    }

    public EnergeticoZero(Integer id, String marca, String sabor, int volumeMl, double cafeinaMg, double preco,
                          String tipoAdocante, int caloriasPorLata) {
        super(id, marca, sabor, volumeMl, cafeinaMg, preco);
        setTipoAdocante(tipoAdocante);
        setCaloriasPorLata(caloriasPorLata);
    }

    @Override
    public String getTipo() {
        return "ZERO";
    }

    @Override
    public String obterResumo() {
        return super.obterResumo()
                + String.format(" | ZERO Açúcar (Adoçante: %s, %d kcal/lata)", tipoAdocante, caloriasPorLata);
    }

    public String getTipoAdocante() {
        return tipoAdocante;
    }

    public void setTipoAdocante(String tipoAdocante) {
        if (tipoAdocante == null || tipoAdocante.trim().isEmpty()) {
            throw new EnergeticoInvalidoException("O tipo de adoçante é obrigatório para energéticos Zero.");
        }
        this.tipoAdocante = tipoAdocante.trim();
    }

    public int getCaloriasPorLata() {
        return caloriasPorLata;
    }

    public void setCaloriasPorLata(int caloriasPorLata) {
        if (caloriasPorLata < 0) {
            throw new EnergeticoInvalidoException("As calorias por lata não podem ser negativas.");
        }
        this.caloriasPorLata = caloriasPorLata;
    }
}
