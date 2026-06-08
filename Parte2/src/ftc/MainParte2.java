package ftc;

import java.io.*;

public class MainParte2 {
    public static void main(String[] args) throws IOException {
        AutomatoPilha ap = AutomatoPilha.criarAP();
        
        BufferedWriter writer = new BufferedWriter(new FileWriter("entradas_ap.txt"));
        String[] testes = {"ab", "aabb", "aaabbb", "aab", "abb", "ba", "abab"};
        for (String t : testes) {
            writer.write(t);
            writer.newLine();
        }
        writer.close();
        
        ap.processarArquivo("entradas_ap.txt");
    }
}