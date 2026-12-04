import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class CartaoCredito {
    private static final DateTimeFormatter MM_AA = DateTimeFormatter.ofPattern("MM/yy");

    private final String numero;
    private final String titular;
    private final String validade;   // MM/AA
    private String cvv;
    private final int parcelas;

    public CartaoCredito(String numero, String titular, String validade, String cvv, int parcelas) {
        this.numero = numero;
        this.titular = titular;
        this.validade = validade;
        this.cvv = cvv;
        this.parcelas = parcelas;
    }

    // RN-08: 16 dígitos, CVV com 3 dígitos e validade não vencida
    public boolean validar() {
        try {
            validarNumero(numero);
            validarTitular(titular);
            validarValidade(validade);
            validarCvv(cvv);
            return parcelas >= 1;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public double valorParcela(double valor) {
        return valor / parcelas;
    }

    public boolean pagar(double valor) {
        if (!validar()) throw new IllegalArgumentException("Dados do cartão inválidos.");
        cvv = null; // RNF-06: o CVV não fica salvo
        return true;
    }

    // mostra só o final do cartão: **** 1234
    public String getFinal() {
        return "**** " + numero.substring(numero.length() - 4);
    }

    // ---- validações de cada campo (o Main usa para pedir o campo de novo) ----
    public static void validarNumero(String numero) {
        if (numero == null || !numero.matches("\\d{16}"))
            throw new IllegalArgumentException("O número do cartão deve ter 16 dígitos.");
    }

    public static void validarTitular(String titular) {
        if (titular == null || titular.isBlank())
            throw new IllegalArgumentException("Informe o nome do titular.");
    }

    public static void validarValidade(String validade) {
        YearMonth mes;
        try {
            mes = YearMonth.parse(validade, MM_AA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Use o formato MM/AA. Ex.: 08/29.");
        }
        if (mes.isBefore(YearMonth.now()))
            throw new IllegalArgumentException("Cartão vencido.");
    }

    public static void validarCvv(String cvv) {
        if (cvv == null || !cvv.matches("\\d{3}"))
            throw new IllegalArgumentException("O CVV deve ter 3 dígitos.");
    }
}
