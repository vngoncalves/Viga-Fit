import java.util.Locale;

public class Pix {
    private static final String CHAVE = "pix@vigafit.com.br";
    private static final double DESCONTO = 0.05;

    // RN-07: 5% de desconto sobre o total
    public double calcularTotal(double valor) {
        return Math.round(valor * (1 - DESCONTO) * 100) / 100.0; // arredonda para centavos
    }

    // código copia e cola simulado
    public String gerarCodigo(double valor) {
        return "00020126VIGAFIT5204" + CHAVE + "5406" + String.format(Locale.US, "%.2f", valor);
    }

    // aprovado quando o aluno confirma (a confirmação é feita no Main)
    public boolean pagar(double valor) {
        return valor > 0;
    }
}
