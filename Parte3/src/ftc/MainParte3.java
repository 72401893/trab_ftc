package ftc;

import java.io.*;

public class MainParte3 {
    public static void main(String[] args) throws IOException {
        MaquinaTuring mt = MaquinaTuring.criarMT();
        
        BufferedWriter writer = new BufferedWriter(new FileWriter("entradas_mt.txt"));
        String[] testes = {"abc", "aabbcc", "aaabbbccc", "aabbc", "ab"};
        for (String t : testes) {
            writer.write(t);
            writer.newLine();
        }
        writer.close();
        
        mt.processarArquivo("entradas_mt.txt");
    }
}