package school.sptech.model;

import school.sptech.exception.EnergeticoInvalidoException;

/**
 * Superclasse que representa um energético tradicional cadastrado no sistema.
 */
public class Energetico {

    private Integer id;
    private String marca;
    private String sabor;
    private int volumeMl;
    private double cafeinaMg;
    private double preco;

    public Energetico() {
    }

    public Energetico(String marca, String sabor, int volumeMl, double cafeinaMg, double preco) {
        this(null, marca, sabor, volumeMl, cafeinaMg, preco);
    }

    public Energetico(Integer id, String marca, String sabor, int volumeMl, double cafeinaMg, double preco) {
        setId(id);
        setMarca(marca);
        setSabor(sabor);
        setVolumeMl(volumeMl);
        setCafeinaMg(cafeinaMg);
        setPreco(preco);
    }

    /**
     * Calcula a concentração de cafeína em miligramas para cada 100 ml da bebida.
     */
    public double calcularCafeinaPor100Ml() {
        if (volumeMl <= 0) {
            return 0.0;
        }
        return (cafeinaMg / volumeMl) * 100.0;
    }

    /**
     * Classifica o perfil estimulante de acordo com a concentração de cafeína por 100 ml.
     */
    public String classificarEstimulante() {
        double concentracao = calcularCafeinaPor100Ml();
        if (concentracao < 25.0) {
            return "Leve";
        }
        if (concentracao <= 35.0) {
            return "Moderado";
        }
        return "Intenso";
    }

    public String getTipo() {
        return "PADRAO";
    }

    /**
     * Retorna um resumo descritivo do energético para exibição na interface e logs.
     */
    public String obterResumo() {
        return String.format(
                "%s - %s (%d ml | %.1f mg cafeína | %s | R$ %.2f)",
                marca, sabor, volumeMl, cafeinaMg, classificarEstimulante(), preco
        );
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        if (id != null && id <= 0) {
            throw new EnergeticoInvalidoException("O ID do energético deve ser positivo.");
        }
        this.id = id;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new EnergeticoInvalidoException("A marca do energético é obrigatória.");
        }
        this.marca = marca.trim();
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        if (sabor == null || sabor.trim().isEmpty()) {
            throw new EnergeticoInvalidoException("O sabor do energético é obrigatório.");
        }
        this.sabor = sabor.trim();
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    public void setVolumeMl(int volumeMl) {
        if (volumeMl <= 0) {
            throw new EnergeticoInvalidoException("O volume (ml) deve ser maior que zero.");
        }
        this.volumeMl = volumeMl;
    }

    public double getCafeinaMg() {
        return cafeinaMg;
    }

    public void setCafeinaMg(double cafeinaMg) {
        if (cafeinaMg < 0) {
            throw new EnergeticoInvalidoException("A quantidade de cafeína (mg) não pode ser negativa.");
        }
        this.cafeinaMg = cafeinaMg;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        if (preco <= 0) {
            throw new EnergeticoInvalidoException("O preço deve ser maior que zero.");
        }
        this.preco = preco;
    }

    @Override
    public String toString() {
        return obterResumo();
    }
}
