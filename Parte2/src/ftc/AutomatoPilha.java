package ftc;

import java.io.*;
import java.util.*;

public class AutomatoPilha {
    private Stack<Character> pilha;
    private String estadoAtual;
    private Map<String, Map<Character, Map<Character, String>>> delta;
    
    public AutomatoPilha() {
        this.pilha = new Stack<>();
        this.delta = new HashMap<>();
    }
    
    public void adicionarTransicao(String estado, Character simbolo, char topo, String novoEstado, String empilhar) {
        delta.putIfAbsent(estado, new HashMap<>());
        Character chaveSimbolo = (simbolo == null) ? '\0' : simbolo;
        delta.get(estado).putIfAbsent(chaveSimbolo, new HashMap<>());
        delta.get(estado).get(chaveSimbolo).put(topo, novoEstado + "," + empilhar);
    }
    
    public boolean aceitar(String cadeia) {
        pilha.clear();
        pilha.push('Z');
        estadoAtual = "q0";
        
        return executar(cadeia, 0, estadoAtual, pilha);
    }
    
    private boolean executar(String cadeia, int pos, String estado, Stack<Character> pilhaAtual) {
        if (pos == cadeia.length() && pilhaAtual.isEmpty()) return true;
        if (pilhaAtual.isEmpty()) return false;
        
        char topo = pilhaAtual.peek();
        Character simbolo = (pos < cadeia.length()) ? cadeia.charAt(pos) : null;
        
        // Tentar lambda
        if (delta.containsKey(estado) && delta.get(estado).containsKey('\0')) {
            Map<Character, String> transLambda = delta.get(estado).get('\0');
            if (transLambda.containsKey(topo)) {
                String[] partes = transLambda.get(topo).split(",");
                Stack<Character> novaPilha = copiarPilha(pilhaAtual);
                novaPilha.pop();
                for (int i = partes[1].length() - 1; i >= 0; i--) {
                    if (partes[1].charAt(i) != 'ε')
                        novaPilha.push(partes[1].charAt(i));
                }
                if (executar(cadeia, pos, partes[0], novaPilha)) return true;
            }
        }
        
        // Tentar com simbolo
        if (simbolo != null && delta.containsKey(estado) && delta.get(estado).containsKey(simbolo)) {
            Map<Character, String> transSimbolo = delta.get(estado).get(simbolo);
            if (transSimbolo.containsKey(topo)) {
                String[] partes = transSimbolo.get(topo).split(",");
                Stack<Character> novaPilha = copiarPilha(pilhaAtual);
                novaPilha.pop();
                for (int i = partes[1].length() - 1; i >= 0; i--) {
                    if (partes[1].charAt(i) != 'ε')
                        novaPilha.push(partes[1].charAt(i));
                }
                if (executar(cadeia, pos + 1, partes[0], novaPilha)) return true;
            }
        }
        return false;
    }
    
    private Stack<Character> copiarPilha(Stack<Character> original) {
        Stack<Character> copia = new Stack<>();
        Stack<Character> aux = new Stack<>();
        while (!original.isEmpty()) aux.push(original.pop());
        while (!aux.isEmpty()) {
            char c = aux.pop();
            copia.push(c);
            original.push(c);
        }
        return copia;
    }
    
    public static AutomatoPilha criarAP() {
        AutomatoPilha ap = new AutomatoPilha();
        // aⁿbⁿ
        ap.adicionarTransicao("q0", 'a', 'Z', "q0", "AZ");
        ap.adicionarTransicao("q0", 'a', 'A', "q0", "AA");
        ap.adicionarTransicao("q0", 'b', 'A', "q1", "ε");
        ap.adicionarTransicao("q1", 'b', 'A', "q1", "ε");
        ap.adicionarTransicao("q1", null, 'Z', "q1", "ε");
        return ap;
    }
    
    public void processarArquivo(String caminho) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(caminho));
        String linha;
        while ((linha = reader.readLine()) != null) {
            boolean aceito = aceitar(linha.trim());
            System.out.println("\"" + linha.trim() + "\" -> " + (aceito ? "ACEITA" : "REJEITA"));
        }
        reader.close();
    }
}