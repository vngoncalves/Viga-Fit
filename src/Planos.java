import java.util.List;

public class Planos {
    private final String nome;
    private final double valorMensal;
    private final int meses;

    public Planos(String nome, double valorMensal, int meses) {
        this.nome = nome;
        this.valorMensal = valorMensal;
        this.meses = meses;
    }

    public double getValorTotal() {
        return valorMensal * meses;
    }

    // RN-08: Mensal em 1x, Anual em até 12x
    public int getMaxParcelas() {
        return meses;
    }

    // RN-06: só existem 2 planos
    public static List<Planos> listarPlanos() {
        return List.of(
                new Planos("MENSAL", 99.90, 1),
                new Planos("ANUAL", 79.90, 12));
    }

    public String getNome() { return nome; }
    public double getValorMensal() { return valorMensal; }
    public int getMeses() { return meses; }

    @Override
    public String toString() {
        return String.format("%-6s  R$ %.2f/mês · %d %s · total R$ %.2f",
                nome, valorMensal, meses, meses == 1 ? "mês" : "meses", getValorTotal());
    }
}
