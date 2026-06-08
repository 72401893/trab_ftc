package ftc;

import java.io.*;
import java.util.*;

public class MaquinaTuring {
    private Map<Integer, Character> fita;
    private int cabecote;
    private String estado;
    private Map<String, Map<Character, String[]>> delta;
    private int passos;
    private static final int LIMITE = 200;
    
    public MaquinaTuring() {
        this.fita = new HashMap<>();
        this.delta = new HashMap<>();
    }
    
    public void adicionarTransicao(String estado, char le, String novoEstado, char escreve, char direcao) {
        delta.putIfAbsent(estado, new HashMap<>());
        delta.get(estado).put(le, new String[]{novoEstado, String.valueOf(escreve), String.valueOf(direcao)});
    }
    
    public boolean executar(String entrada) {
        fita.clear();
        for (int i = 0; i < entrada.length(); i++) {
            fita.put(i, entrada.charAt(i));
        }
        cabecote = 0;
        estado = "q0";
        passos = 0;
        
        while (passos < LIMITE) {
            exibirConfiguracao();
            
            if (estado.equals("qaccept")) return true;
            if (estado.equals("qreject")) return false;
            
            char le = fita.getOrDefault(cabecote, '_');
            
            if (!delta.containsKey(estado) || !delta.get(estado).containsKey(le)) {
                return false;
            }
            
            String[] trans = delta.get(estado).get(le);
            estado = trans[0];
            char escreve = trans[1].charAt(0);
            char direcao = trans[2].charAt(0);
            
            if (escreve == '_') fita.remove(cabecote);
            else fita.put(cabecote, escreve);
            
            if (direcao == 'R') cabecote++;
            else if (direcao == 'L') cabecote--;
            
            passos++;
        }
        return false;
    }
    
    private void exibirConfiguracao() {
        System.out.print("Passo " + passos + " | Estado: " + estado + " | Fita: ");
        if (fita.isEmpty()) {
            System.out.println("[_]");
            return;
        }
        int min = fita.keySet().stream().min(Integer::compare).orElse(0);
        int max = fita.keySet().stream().max(Integer::compare).orElse(0);
        for (int i = min; i <= max; i++) {
            char c = fita.getOrDefault(i, '_');
            if (i == cabecote) System.out.print("[" + c + "]");
            else System.out.print(" " + c + " ");
        }
        System.out.println();
    }
    
    public static MaquinaTuring criarMT() {
        MaquinaTuring mt = new MaquinaTuring();
        
        // q0: marca primeiro a como X
        mt.adicionarTransicao("q0", 'a', "q1", 'X', 'R');
        mt.adicionarTransicao("q0", 'X', "q4", 'X', 'R');
        mt.adicionarTransicao("q0", '_', "qreject", '_', 'R');
        
        // q1: procura b
        mt.adicionarTransicao("q1", 'a', "q1", 'a', 'R');
        mt.adicionarTransicao("q1", 'Y', "q1", 'Y', 'R');
        mt.adicionarTransicao("q1", 'b', "q2", 'Y', 'R');
        
        // q2: procura c
        mt.adicionarTransicao("q2", 'b', "q2", 'b', 'R');
        mt.adicionarTransicao("q2", 'Z', "q2", 'Z', 'R');
        mt.adicionarTransicao("q2", 'c', "q3", 'Z', 'L');
        
        // q3: volta
        mt.adicionarTransicao("q3", 'a', "q3", 'a', 'L');
        mt.adicionarTransicao("q3", 'b', "q3", 'b', 'L');
        mt.adicionarTransicao("q3", 'Y', "q3", 'Y', 'L');
        mt.adicionarTransicao("q3", 'Z', "q3", 'Z', 'L');
        mt.adicionarTransicao("q3", 'X', "q0", 'X', 'R');
        
        // q4: verifica fim
        mt.adicionarTransicao("q4", 'Y', "q4", 'Y', 'R');
        mt.adicionarTransicao("q4", 'Z', "q4", 'Z', 'R');
        mt.adicionarTransicao("q4", '_', "qaccept", '_', 'R');
        
        return mt;
    }
    
    public void processarArquivo(String caminho) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(caminho));
        String linha;
        while ((linha = reader.readLine()) != null) {
            System.out.println("\n>>> Testando: \"" + linha + "\"");
            boolean ok = executar(linha.trim());
            System.out.println(">>> Resultado: " + (ok ? "ACEITA" : "REJEITA"));
            System.out.println("-----------------------------");
        }
        reader.close();
    }
}