import java.io.*;
import java.util.*;

public class AFD {
    // 5-tupla formal
    private Set<String> Q;
    private Set<Character> alfabeto;
    private Map<String, Map<Character, String>> delta;
    private String estadoInicial;
    private Set<String> estadosAceitacao;
    
    private List<String> ultimoRastro;
    
    public AFD() {
        this.Q = new HashSet<>();
        this.alfabeto = new HashSet<>();
        this.delta = new HashMap<>();
        this.estadoInicial = "";
        this.estadosAceitacao = new HashSet<>();
        this.ultimoRastro = new ArrayList<>();
    }
    
    // Getters
    public Set<String> getQ() { return Q; }
    public Set<Character> getAlfabeto() { return alfabeto; }
    public String getEstadoInicial() { return estadoInicial; }
    public Set<String> getEstadosAceitacao() { return estadosAceitacao; }
    public List<String> getUltimoRastro() { return ultimoRastro; }
    
    // Setters
    public void setQ(Set<String> Q) { this.Q = Q; }
    public void setAlfabeto(Set<Character> alfabeto) { this.alfabeto = alfabeto; }
    public void setEstadoInicial(String estadoInicial) { this.estadoInicial = estadoInicial; }
    public void setEstadosAceitacao(Set<String> estadosAceitacao) { this.estadosAceitacao = estadosAceitacao; }
    
    /**
     * Adiciona uma transicao delta(estado, simbolo) = destino
     */
    public void adicionarTransicao(String estado, char simbolo, String destino) {
        delta.putIfAbsent(estado, new HashMap<>());
        delta.get(estado).put(simbolo, destino);
    }
    
    /**
     * Obtem delta(estado, simbolo) ou null se nao existir
     */
    public String getTransicao(String estado, char simbolo) {
        if (!delta.containsKey(estado)) return null;
        return delta.get(estado).get(simbolo);
    }
    
    /**
     * Valida o AFD
     */
    public void validar() throws Exception {
        if (!Q.contains(estadoInicial)) {
            throw new Exception("Estado inicial nao pertence a Q");
        }
        
        for (String estado : estadosAceitacao) {
            if (!Q.contains(estado)) {
                throw new Exception("Estado de aceitacao " + estado + " nao pertence a Q");
            }
        }
        
        for (String estado : delta.keySet()) {
            if (!Q.contains(estado)) {
                throw new Exception("Estado " + estado + " na delta nao pertence a Q");
            }
        }
    }
    
    /**
     * Simula uma cadeia. Retorna true se aceita.
     */
    public boolean aceitar(String cadeia) {
        ultimoRastro.clear();
        String estadoAtual = estadoInicial;
        ultimoRastro.add(estadoAtual);
        
        for (int i = 0; i < cadeia.length(); i++) {
            char simbolo = cadeia.charAt(i);
            
            // Simbolo fora do alfabeto
            if (!alfabeto.contains(simbolo)) {
                return false;
            }
            
            // Transicao inexistente
            String proximo = getTransicao(estadoAtual, simbolo);
            if (proximo == null) {
                return false;
            }
            
            estadoAtual = proximo;
            ultimoRastro.add(estadoAtual);
        }
        
        return estadosAceitacao.contains(estadoAtual);
    }
    
    /**
     * Exibe a tabela de transicoes
     */
    public void exibirDiagrama() {
        System.out.println("\n=== TABELA DE TRANSICOES ===\n");
        
        // Ordena os estados e alfabeto para exibicao
        List<String> estadosOrdenados = new ArrayList<>(Q);
        Collections.sort(estadosOrdenados);
        List<Character> alfabetoOrdenado = new ArrayList<>(alfabeto);
        Collections.sort(alfabetoOrdenado);
        
        // Cabecalho
        System.out.print("     ");
        for (char sim : alfabetoOrdenado) {
            System.out.print("  " + sim + "  ");
        }
        System.out.println();
        System.out.print("     ");
        for (int i = 0; i < alfabetoOrdenado.size(); i++) {
            System.out.print("----");
        }
        System.out.println();
        
        // Linhas
        for (String estado : estadosOrdenados) {
            System.out.print(estado + " | ");
            for (char sim : alfabetoOrdenado) {
                String dest = getTransicao(estado, sim);
                if (dest != null) {
                    System.out.print(dest + "  ");
                } else {
                    System.out.print("-   ");
                }
            }
            System.out.println();
        }
        
        System.out.println("\nEstado inicial: " + estadoInicial);
        System.out.println("Estados de aceitacao: " + estadosAceitacao);
        System.out.println("===================================\n");
    }
    
    /**
     * Le arquivo de entrada e processa todas as cadeias
     */
    public void processarArquivo(String caminho) throws IOException {
        File arquivo = new File(caminho);
        if (!arquivo.exists()) {
            System.out.println("Arquivo " + caminho + " nao encontrado!");
            return;
        }
        
        BufferedReader reader = new BufferedReader(new FileReader(arquivo));
        String linha;
        
        System.out.println("\n=== RESULTADOS ===\n");
        
        while ((linha = reader.readLine()) != null) {
            String cadeia = linha.trim();
            boolean aceito = aceitar(cadeia);
            
            System.out.println("Cadeia: \"" + cadeia + "\"");
            System.out.println("Rastro: " + String.join(" -> ", ultimoRastro));
            System.out.println("Resultado: " + (aceito ? "ACEITA" : "REJEITA"));
            System.out.println("----------------------------------------");
        }
        
        reader.close();
    }
    
    /**
     * Carrega AFD de um arquivo de texto simples (alternativa ao JSON)
     * FORMATO DO ARQUIVO (afd.txt):
     * 
     * estados: q0,q1,q2
     * alfabeto: a,b
     * inicial: q0
     * aceitacao: q2
     * transicoes:
     * q0,a,q1
     * q0,b,q0
     * q1,a,q1
     * q1,b,q2
     * q2,a,q1
     * q2,b,q0
     */
    public static AFD carregarDeArquivoTexto(String caminho) throws Exception {
        AFD afd = new AFD();
        BufferedReader reader = new BufferedReader(new FileReader(caminho));
        String linha;
        boolean lendoTransicoes = false;
        
        while ((linha = reader.readLine()) != null) {
            linha = linha.trim();
            if (linha.isEmpty() || linha.startsWith("#")) continue;
            
            if (linha.equals("transicoes:")) {
                lendoTransicoes = true;
                continue;
            }
            
            if (!lendoTransicoes) {
                String[] parts = linha.split(":");
                if (parts.length < 2) continue;
                
                String chave = parts[0].trim();
                String valor = parts[1].trim();
                
                switch (chave) {
                    case "estados":
                        for (String e : valor.split(",")) {
                            afd.Q.add(e.trim());
                        }
                        break;
                    case "alfabeto":
                        for (String s : valor.split(",")) {
                            afd.alfabeto.add(s.trim().charAt(0));
                        }
                        break;
                    case "inicial":
                        afd.estadoInicial = valor;
                        break;
                    case "aceitacao":
                        for (String e : valor.split(",")) {
                            afd.estadosAceitacao.add(e.trim());
                        }
                        break;
                }
            } else {
                // Le transicoes: origem,simbolo,destino
                String[] partes = linha.split(",");
                if (partes.length == 3) {
                    String origem = partes[0].trim();
                    char simbolo = partes[1].trim().charAt(0);
                    String destino = partes[2].trim();
                    afd.adicionarTransicao(origem, simbolo, destino);
                }
            }
        }
        
        reader.close();
        afd.validar();
        return afd;
    }
}