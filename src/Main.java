import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.function.Consumer;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Cadastro cadastro = new Cadastro();
    private static final Login login = new Login(cadastro.getAlunos());
    private static String aviso = ""; // mensagem mostrada no topo da próxima tela

    public static void main(String[] args) {
        Locale.setDefault(Locale.forLanguageTag("pt-BR")); // R$ 99,90
        menuPrincipal();
    }

    // ============================ MENU PRINCIPAL ============================
    private static void menuPrincipal() {
        while (true) {
            cabecalho("INÍCIO");
            System.out.println(" 1 - Cadastrar");
            System.out.println(" 2 - Entrar");
            System.out.println(" 3 - Ver planos");
            System.out.println(" 0 - Sair");

            switch (lerInt("\nEscolha: ")) {
                case 1 -> telaCadastro();
                case 2 -> telaLogin();
                case 3 -> telaPlanos();
                case 0 -> {
                    limparTela();
                    System.out.println("Obrigado por usar o VigaFit. Até logo!");
                    return;
                }
                default -> aviso = "[ERRO] Opção inválida. Escolha 1, 2, 3 ou 0.";
            }
        }
    }

    // cada campo é pedido de novo até ficar correto
    private static void telaCadastro() {
        cabecalho("INÍCIO > CADASTRO");
        System.out.println("(digite 0 para cancelar)\n");

        String nome = lerValido("Nome:   ", cadastro::validarNome);
        if (nome == null) { aviso = "Cadastro cancelado."; return; }
        String cpf = lerValido("CPF:    ", cadastro::validarCpf);
        if (cpf == null) { aviso = "Cadastro cancelado."; return; }
        String email = lerValido("E-mail: ", cadastro::validarEmail);
        if (email == null) { aviso = "Cadastro cancelado."; return; }
        String senha = lerValido("Senha:  ", cadastro::validarSenha);
        if (senha == null) { aviso = "Cadastro cancelado."; return; }

        Alunos aluno = cadastro.cadastrar(nome, cpf, email, senha);
        cabecalho("INÍCIO > CADASTRO");
        System.out.println("[OK] Cadastro concluído!\n");
        System.out.println(" Matrícula nº " + aluno.getId() + " · " + aluno.getNome());
        System.out.println(" Situação: PENDENTE");
        System.out.println("\n Próximo passo: assine um plano na sua área.");
        pausar();
        areaDoAluno(aluno);
    }

    // continua pedindo e-mail e senha até acertar ou bloquear (RN-05)
    private static void telaLogin() {
        cabecalho("INÍCIO > ENTRAR");
        if (!login.estaBloqueado()) {
            System.out.println("(digite 0 para cancelar)\n");
            while (!login.estaBloqueado()) {
                String email = lerTexto("E-mail: ");
                if (email.equals("0")) return;
                String senha = lerTexto("Senha:  ");
                if (senha.equals("0")) return;

                try {
                    Alunos aluno = login.entrar(email, senha);
                    aviso = "[OK] Login realizado com sucesso.";
                    areaDoAluno(aluno);
                    return;
                } catch (IllegalArgumentException e) {
                    System.out.println("[ERRO] " + e.getMessage() + "\n");
                }
            }
        }
        System.out.println("[BLOQUEADO] Muitas tentativas erradas. Reinicie o sistema para tentar de novo.");
        pausar();
    }

    private static void telaPlanos() {
        cabecalho("INÍCIO > PLANOS");
        for (Planos p : Planos.listarPlanos()) System.out.println(" " + p);
        System.out.println("\n Pix: 5% de desconto");
        System.out.println(" Cartão: Mensal 1x · Anual até 12x sem juros");
        pausar();
    }

    // ============================ ÁREA DO ALUNO =============================
    private static void areaDoAluno(Alunos aluno) {
        while (true) {
            cabecalho("ÁREA DO ALUNO");
            System.out.println(" Olá, " + aluno.getNome() + "!  ·  Matrícula nº " + aluno.getId());
            if (aluno.temPlanoAtivo())
                System.out.println(" Situação: ATIVO · plano " + aluno.getPlano().getNome()
                        + " até " + aluno.getVencimento().format(Alunos.DATA));
            else
                System.out.println(" Situação: PENDENTE · assine um plano para começar");
            System.out.println();
            System.out.println(" 1 - Assinar plano");
            System.out.println(" 2 - Meus dados");
            System.out.println(" 0 - Sair da conta");

            switch (lerInt("\nEscolha: ")) {
                case 1 -> assinarPlano(aluno);
                case 2 -> telaMeusDados(aluno);
                case 0 -> {
                    aviso = "Você saiu da conta.";
                    return;
                }
                default -> aviso = "[ERRO] Opção inválida. Escolha 1, 2 ou 0.";
            }
        }
    }

    private static void telaMeusDados(Alunos aluno) {
        cabecalho("ÁREA DO ALUNO > MEUS DADOS");
        System.out.println(aluno);
        pausar();
    }

    private static void assinarPlano(Alunos aluno) {
        if (aluno.temPlanoAtivo()) { // RN-10
            aviso = "[AVISO] Você já tem plano ativo até " + aluno.getVencimento().format(Alunos.DATA) + ".";
            return;
        }

        // 1) escolher o plano
        List<Planos> planos = Planos.listarPlanos();
        cabecalho("ÁREA DO ALUNO > ASSINAR PLANO");
        for (int i = 0; i < planos.size(); i++) System.out.println(" " + (i + 1) + " - " + planos.get(i));
        System.out.println(" 0 - Voltar");
        int escolha = lerOpcao("\nPlano: ", 0, planos.size());
        if (escolha == 0) return;
        Planos plano = planos.get(escolha - 1);

        // 2) pagar: se não for aprovado, volta para a forma de pagamento
        String pagamento = null;
        while (pagamento == null) {
            cabecalho("ASSINAR PLANO > PAGAMENTO");
            System.out.printf(" Plano %s · total R$ %.2f%n%n", plano.getNome(), plano.getValorTotal());
            System.out.println(" 1 - Pix (5% de desconto)");
            System.out.println(" 2 - Cartão de crédito (até " + plano.getMaxParcelas() + "x sem juros)");
            System.out.println(" 0 - Voltar");

            switch (lerInt("\nEscolha: ")) {
                case 1 -> pagamento = pagarComPix(plano);
                case 2 -> pagamento = pagarComCartao(plano);
                case 0 -> { return; }
                default -> aviso = "[ERRO] Opção inválida. Escolha 1, 2 ou 0.";
            }
        }

        // 3) ativar o plano (RN-09) e mostrar o comprovante
        aluno.assinarPlano(plano);
        cabecalho("COMPROVANTE DE ASSINATURA");
        System.out.println("[OK] Pagamento aprovado!\n");
        System.out.println(" Aluno:      " + aluno.getNome() + " (matrícula nº " + aluno.getId() + ")");
        System.out.println(" Plano:      " + plano.getNome() + " · " + plano.getMeses() + (plano.getMeses() == 1 ? " mês" : " meses"));
        System.out.println(" Pagamento:  " + pagamento);
        System.out.println(" Situação:   ATIVO");
        System.out.println(" Vence em:   " + aluno.getVencimento().format(Alunos.DATA));
        System.out.println("\n Bons treinos!");
        pausar();
    }

    // devolve a descrição do pagamento, ou null se não foi concluído
    private static String pagarComPix(Planos plano) {
        Pix pix = new Pix();
        double total = pix.calcularTotal(plano.getValorTotal());
        cabecalho("PAGAMENTO > PIX");
        System.out.printf(" Total do plano:   R$ %.2f%n", plano.getValorTotal());
        System.out.printf(" Desconto (5%%):   -R$ %.2f%n", plano.getValorTotal() - total);
        System.out.printf(" A pagar:          R$ %.2f%n%n", total);
        System.out.println(" Código Pix (copia e cola):");
        System.out.println(" " + pix.gerarCodigo(total));

        while (true) {
            String resposta = lerTexto("\nConfirmar pagamento? (S/N): ");
            if (resposta.equalsIgnoreCase("S") && pix.pagar(total))
                return String.format("Pix · R$ %.2f (5%% de desconto)", total);
            if (resposta.equalsIgnoreCase("N")) {
                aviso = "Pagamento via Pix não confirmado.";
                return null;
            }
            System.out.println("[ERRO] Digite S para confirmar ou N para voltar.");
        }
    }

    private static String pagarComCartao(Planos plano) {
        cabecalho("PAGAMENTO > CARTÃO DE CRÉDITO");
        System.out.printf(" Total do plano: R$ %.2f%n", plano.getValorTotal());
        System.out.println("(digite 0 para cancelar)\n");

        String numero = lerValido("Número (16 dígitos): ", CartaoCredito::validarNumero);
        if (numero == null) { aviso = "Pagamento com cartão cancelado."; return null; }
        String titular = lerValido("Titular:  ", CartaoCredito::validarTitular);
        if (titular == null) { aviso = "Pagamento com cartão cancelado."; return null; }
        String validade = lerValido("Validade (MM/AA): ", CartaoCredito::validarValidade);
        if (validade == null) { aviso = "Pagamento com cartão cancelado."; return null; }
        String cvv = lerValido("CVV:      ", CartaoCredito::validarCvv);
        if (cvv == null) { aviso = "Pagamento com cartão cancelado."; return null; }
        int parcelas = lerOpcao("Parcelas (1 a " + plano.getMaxParcelas() + "): ", 1, plano.getMaxParcelas()); // RN-08

        CartaoCredito cartao = new CartaoCredito(numero, titular, validade, cvv, parcelas);
        if (!cartao.pagar(plano.getValorTotal())) return null;
        return String.format("Cartão %s · %dx de R$ %.2f sem juros",
                cartao.getFinal(), parcelas, cartao.valorParcela(plano.getValorTotal()));
    }

    // ============================== TELA ==============================
    // limpa o terminal e desenha o topo de todas as telas
    private static void cabecalho(String caminho) {
        limparTela();
        System.out.println("========================================");
        System.out.println("     VIGAFIT · Estrutura pra evoluir");
        System.out.println("========================================");
        System.out.println(" " + caminho);
        System.out.println("----------------------------------------");
        if (!aviso.isEmpty()) {
            System.out.println(aviso + "\n");
            aviso = "";
        }
    }

    private static void limparTela() {
        try {
            if (System.getProperty("os.name").toLowerCase().contains("win"))
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor(); // Windows
            else
                System.out.print("\033[H\033[2J"); // Linux e macOS
        } catch (Exception e) {
            System.out.println("\n".repeat(40)); // se não der para limpar, empurra o texto para cima
        }
        System.out.flush();
    }

    private static void pausar() {
        System.out.print("\nPressione ENTER para continuar...");
        scanner.nextLine();
    }

    // =========================== LEITURA ===========================
    private static String lerTexto(String msg) {
        System.out.print(msg);
        return scanner.nextLine().trim();
    }

    private static int lerInt(String msg) {
        try {
            return Integer.parseInt(lerTexto(msg));
        } catch (NumberFormatException e) {
            return -1; // letra no lugar de número vira opção inválida
        }
    }

    // pede um número até ele estar entre min e max
    private static int lerOpcao(String msg, int min, int max) {
        int valor = lerInt(msg);
        while (valor < min || valor > max) {
            System.out.println("[ERRO] Digite um número de " + min + " a " + max + ".");
            valor = lerInt(msg);
        }
        return valor;
    }

    // pede o campo até a validação aceitar; digitar 0 cancela (retorna null)
    private static String lerValido(String msg, Consumer<String> validacao) {
        while (true) {
            String valor = lerTexto(msg);
            if (valor.equals("0")) return null;
            try {
                validacao.accept(valor);
                return valor;
            } catch (IllegalArgumentException e) {
                System.out.println("[ERRO] " + e.getMessage() + " Tente novamente.");
            }
        }
    }
}
