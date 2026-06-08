import java.io.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== AFD PARA L1: palavras que terminam com 'ab' ===\n");
        
        // Criar o AFD manualmente
        AFD afd = new AFD();
        
        // Q = {q0, q1, q2}
        afd.getQ().add("q0");
        afd.getQ().add("q1");
        afd.getQ().add("q2");
        
        // Alfabeto = {a, b}
        afd.getAlfabeto().add('a');
        afd.getAlfabeto().add('b');
        
        // Estado inicial
        afd.setEstadoInicial("q0");
        
        // Estados de aceitacao
        afd.getEstadosAceitacao().add("q2");
        
        // Transicoes
        afd.adicionarTransicao("q0", 'a', "q1");
        afd.adicionarTransicao("q0", 'b', "q0");
        afd.adicionarTransicao("q1", 'a', "q1");
        afd.adicionarTransicao("q1", 'b', "q2");
        afd.adicionarTransicao("q2", 'a', "q1");
        afd.adicionarTransicao("q2", 'b', "q0");
        
        try {
            afd.validar();
            afd.exibirDiagrama();
            
            // Criar arquivo de entradas
            criarArquivoEntradas();
            
            // Processar
            afd.processarArquivo("entradas.txt");
            
            // ===== DESAFIO: Carregar de arquivo texto =====
            System.out.println("\n\n=== DESAFIO: Carregando AFD de arquivo texto ===\n");
            
            criarArquivoAFDTexto();
            
            AFD afdCarregado = AFD.carregarDeArquivoTexto("afd.txt");
            afdCarregado.exibirDiagrama();
            
            // Testar o AFD carregado
            String[] testes = {"ab", "aab", "bab", ""};
            for (String teste : testes) {
                boolean ok = afdCarregado.aceitar(teste);
                System.out.println("Cadeia: \"" + teste + "\" -> " + 
                                   (ok ? "ACEITA" : "REJEITA"));
            }
            
        } catch (Exception e) {
            System.err.println("Erro: " + e.getMessage());
        }
    }
    
    static void criarArquivoEntradas() throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter("entradas.txt"));
        String[] casos = {"ab", "aab", "bab", "ababab", "ba", "", "b"};
        for (String caso : casos) {
            writer.write(caso);
            writer.newLine();
        }
        writer.close();
        System.out.println("Arquivo entradas.txt criado com " + casos.length + " casos.\n");
    }
    
    static void criarArquivoAFDTexto() throws IOException {
        String conteudo = 
            "# AFD para L1: palavras que terminam com ab\n" +
            "estados: q0,q1,q2\n" +
            "alfabeto: a,b\n" +
            "inicial: q0\n" +
            "aceitacao: q2\n" +
            "transicoes:\n" +
            "q0,a,q1\n" +
            "q0,b,q0\n" +
            "q1,a,q1\n" +
            "q1,b,q2\n" +
            "q2,a,q1\n" +
            "q2,b,q0\n";
        
        BufferedWriter writer = new BufferedWriter(new FileWriter("afd.txt"));
        writer.write(conteudo);
        writer.close();
        System.out.println("Arquivo afd.txt criado para o desafio.\n");
    }
}