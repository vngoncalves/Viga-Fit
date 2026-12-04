import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Alunos {
    public static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final int id;
    private final String nome;
    private final String cpf;
    private final String email;
    private final String senha;
    private Planos plano;          // null até assinar (RN-04)
    private boolean ativo;         // false no cadastro
    private LocalDate vencimento;

    public Alunos(int id, String nome, String cpf, String email, String senha) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.email = email;
        this.senha = senha;
    }

    public boolean verificarSenha(String senha) {
        return this.senha.equals(senha);
    }

    // RN-09: ativo = true e vencimento = hoje + meses do plano
    public void assinarPlano(Planos plano) {
        if (temPlanoAtivo()) // RN-10
            throw new IllegalStateException("Você já tem plano ativo até " + vencimento.format(DATA) + ".");
        this.plano = plano;
        this.ativo = true;
        this.vencimento = LocalDate.now().plusMonths(plano.getMeses());
    }

    public boolean temPlanoAtivo() {
        return ativo && !vencimento.isBefore(LocalDate.now());
    }

    public String getSituacao() {
        return temPlanoAtivo() ? "ATIVO" : "PENDENTE";
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getCpf() { return cpf; }
    public String getEmail() { return email; }
    public Planos getPlano() { return plano; }
    public LocalDate getVencimento() { return vencimento; }

    // RNF-06: a senha nunca é exibida
    @Override
    public String toString() {
        return "Matrícula: " + id
                + "\nNome:      " + nome
                + "\nE-mail:    " + email
                + "\nPlano:     " + (plano == null ? "-" : plano.getNome())
                + "\nSituação:  " + getSituacao()
                + "\nVence em:  " + (vencimento == null ? "-" : vencimento.format(DATA));
    }
}
