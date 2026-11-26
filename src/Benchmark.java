import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.Optional;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Benchmark {

    public static void main(String[] args) throws IOException {
        testeTempoSugestao();
        testeCache();
        testeCorrecao();
    }

    public static void testeTempoSugestao() throws IOException {

        System.out.println("\n=== TESTE 1: TEMPO DE SUGESTAO ===");

        List<String> palavras = new ArrayList<>();

        BufferedReader br = new BufferedReader(
                new FileReader("data/palavras_benchmark.txt"));

        String linha;

        while ((linha = br.readLine()) != null) {
            if (!linha.trim().isEmpty()) {
                palavras.add(linha.trim().toLowerCase());
            }
        }

        br.close();

        Collections.shuffle(palavras, new Random(42));

        int[] tamanhos = {1000, 10000, 50000, 100000};
        String[] prefixos = {"a", "ab", "c", "ca", "z"};

        for (int tamanho : tamanhos) {

            if (palavras.size() < tamanho) {
                System.out.println("Palavras insuficientes");
                continue;
            }

            Dicionario dic = new Dicionario();

            for (int i = 0; i < tamanho; i++) {
                dic.registrarUso(palavras.get(i));
            }

            System.out.println("\nDicionario: " + tamanho);

            for (String prefixo : prefixos) {

                // Aquecimento
                for (int i = 0; i < 10; i++) {
                    dic.sugerir(prefixo);
                }

                long inicio = System.nanoTime();

                for (int i = 0; i < 100; i++) {
                    dic.sugerir(prefixo);
                }

                long fim = System.nanoTime();

                double tempo = (fim - inicio) / 1000000.0 / 100;

                System.out.printf("%s: %.6f ms%n", prefixo, tempo);
            }
        }
    }

    public static void testeCache() {

        System.out.println("\n=== TESTE 2: CACHE ===");

        Dicionario dic = new Dicionario();
        dic.carregar("data/palavras.txt");

        String[] prefixos = {"a", "c", "ca", "comp", "z"};

        double ganhoTotal = 0;

        for (String prefixo : prefixos) {

            // Aquecimento e preenchimento do cache
            for (int i = 0; i < 10; i++) {
                dic.sugerir(prefixo);
                dic.sugerirComCache(prefixo);
            }

            // Sem cache
            long inicio = System.nanoTime();

            for (int i = 0; i < 100; i++) {
                dic.sugerir(prefixo);
            }

            long fim = System.nanoTime();

            double semCache = (fim - inicio) / 1000000.0 / 100;

            // Com cache
            inicio = System.nanoTime();

            for (int i = 0; i < 100; i++) {
                dic.sugerirComCache(prefixo);
            }

            fim = System.nanoTime();

            double comCache = (fim - inicio) / 1000000.0 / 100;

            double ganho = (semCache - comCache) / semCache * 100;

            ganhoTotal += ganho;

            System.out.println("\nPrefixo: " + prefixo);
            System.out.printf("Sem cache: %.6f ms%n", semCache);
            System.out.printf("Com cache: %.6f ms%n", comCache);
            System.out.printf("Ganho: %.2f%%%n", ganho);
        }

        System.out.printf("\nGanho medio: %.2f%%%n",
                ganhoTotal / prefixos.length);
    }

    public static void testeCorrecao() {

        System.out.println("\n=== TESTE 3: CORRECAO ORTOGRAFICA ===");

        Dicionario dic = new Dicionario();

        dic.registrarUso("computador");
        dic.registrarUso("casa");
        dic.registrarUso("cadeira");
        dic.registrarUso("carro");

        String[] palavras = {
            "computadro", "caza", "cadiera", "caro", "xyz"
        };

        for (String palavra : palavras) {

            dic.corrigir(palavra);

            long inicio = System.nanoTime();

            for (int i = 0; i < 100; i++) {
                dic.corrigir(palavra);
            }

            long fim = System.nanoTime();

            double tempo = (fim - inicio) / 1000000.0 / 100;

            String correcao = dic.corrigir(palavra);
            if (correcao == null) {
            	correcao = "nenhuma";
            }

            System.out.println("\nPalavra: " + palavra);
            System.out.println("Correcao: " + correcao);

            if (!correcao.equals("nenhuma")) {
                int distancia = Levenshtein.calcularDistancia(
                        palavra, correcao);

                System.out.println("Distancia: " + distancia);
            } else {
                System.out.println("Distancia: -");
            }

            System.out.printf("Tempo: %.6f ms%n", tempo);
        }
    }
}