import java.util.ArrayList;
import java.util.List;

public class Cadastro {
    private final List<Alunos> alunos = new ArrayList<>();
    private int proximoId = 1;

    public Alunos cadastrar(String nome, String cpf, String email, String senha) {
        // confere tudo de novo antes de salvar (RN-01 a RN-03)
        validarNome(nome);
        validarCpf(cpf);
        validarEmail(email);
        validarSenha(senha);

        Alunos aluno = new Alunos(proximoId++, nome.trim(), cpf, email.trim(), senha);
        alunos.add(aluno);
        return aluno;
    }

    // a mesma lista é usada pelo Login
    public List<Alunos> getAlunos() {
        return alunos;
    }

    // ---- validações de cada campo (o Main usa para pedir o campo de novo) ----
    public void validarNome(String nome) {
        if (nome == null || nome.trim().length() < 3)
            throw new IllegalArgumentException("O nome deve ter no mínimo 3 caracteres.");
    }

    public void validarCpf(String cpf) {
        if (cpf == null || !cpf.matches("\\d{11}"))
            throw new IllegalArgumentException("CPF deve ter 11 números.");
        if (cpfExiste(cpf))
            throw new IllegalArgumentException("CPF já cadastrado.");
    }

    public void validarEmail(String email) {
        if (email == null || !email.contains("@") || !email.contains("."))
            throw new IllegalArgumentException("E-mail inválido.");
        if (emailExiste(email))
            throw new IllegalArgumentException("E-mail já cadastrado.");
    }

    public void validarSenha(String senha) {
        if (senha == null || senha.length() < 6)
            throw new IllegalArgumentException("A senha deve ter no mínimo 6 caracteres.");
    }

    private boolean cpfExiste(String cpf) {
        for (Alunos a : alunos)
            if (a.getCpf().equals(cpf)) return true;
        return false;
    }

    private boolean emailExiste(String email) {
        for (Alunos a : alunos)
            if (a.getEmail().equalsIgnoreCase(email.trim())) return true;
        return false;
    }
}
