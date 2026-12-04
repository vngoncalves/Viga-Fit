import java.util.List;

public class Login {
    private static final int MAX_TENTATIVAS = 3;

    private final List<Alunos> alunos;
    private int tentativas;

    public Login(List<Alunos> alunos) {
        this.alunos = alunos;
    }

    // RN-05: consulta a lista de Alunos pelo e-mail e confere a senha
    public Alunos entrar(String email, String senha) {
        if (estaBloqueado())
            throw new IllegalStateException("Login bloqueado. Reinicie o sistema.");

        for (Alunos aluno : alunos) {
            if (aluno.getEmail().equalsIgnoreCase(email) && aluno.verificarSenha(senha)) {
                tentativas = 0;
                return aluno;
            }
        }

        tentativas++;
        throw new IllegalArgumentException("E-mail ou senha inválidos. Tentativa "
                + tentativas + " de " + MAX_TENTATIVAS + ".");
    }

    public boolean estaBloqueado() {
        return tentativas >= MAX_TENTATIVAS;
    }
}
