package ARVTRIE;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/** Calcula distancias de edicao e encontra sugestoes em um vocabulario. */
public final class Levenshtein {

    private Levenshtein() {
    }

    /** Retorna o numero minimo de insercoes, remocoes e substituicoes. */
    public static int calcularDistancia(String primeira, String segunda) {
        Objects.requireNonNull(primeira, "A primeira palavra nao pode ser nula");
        Objects.requireNonNull(segunda, "A segunda palavra nao pode ser nula");

        String menor = primeira.toLowerCase(Locale.ROOT);
        String maior = segunda.toLowerCase(Locale.ROOT);
        if (menor.length() > maior.length()) {
            String temporaria = menor;
            menor = maior;
            maior = temporaria;
        }

        int[] linhaAnterior = new int[menor.length() + 1];
        int[] linhaAtual = new int[menor.length() + 1];
        for (int coluna = 0; coluna <= menor.length(); coluna++) {
            linhaAnterior[coluna] = coluna;
        }

        for (int linha = 1; linha <= maior.length(); linha++) {
            linhaAtual[0] = linha;
            for (int coluna = 1; coluna <= menor.length(); coluna++) {
                int custoSubstituicao = menor.charAt(coluna - 1) == maior.charAt(linha - 1) ? 0 : 1;
                linhaAtual[coluna] = Math.min(
                        Math.min(linhaAtual[coluna - 1] + 1, linhaAnterior[coluna] + 1),
                        linhaAnterior[coluna - 1] + custoSubstituicao);
            }

            int[] temporaria = linhaAnterior;
            linhaAnterior = linhaAtual;
            linhaAtual = temporaria;
        }

        return linhaAnterior[menor.length()];
    }

    /** Nome alternativo usado na especificacao da Fase 3. */
    public static int levenshtein(String primeira, String segunda) {
        return calcularDistancia(primeira, segunda);
    }

    /**
     * Retorna a palavra de menor distancia, desempatando pela ordem alfabetica.
     * Um vocabulario vazio nao possui sugestao.
     */
    public static Optional<String> encontrarMaisSemelhante(String palavra, List<String> vocabulario) {
        Objects.requireNonNull(palavra, "A palavra consultada nao pode ser nula");
        Objects.requireNonNull(vocabulario, "O vocabulario nao pode ser nulo");

        String consulta = palavra.toLowerCase(Locale.ROOT);
        String melhor = null;
        int menorDistancia = Integer.MAX_VALUE;

        for (String candidata : vocabulario) {
            Objects.requireNonNull(candidata, "O vocabulario nao pode conter palavras nulas");
            String normalizada = candidata.toLowerCase(Locale.ROOT);
            int distancia = calcularDistancia(consulta, normalizada);
            if (distancia < menorDistancia
                    || (distancia == menorDistancia && (melhor == null || normalizada.compareTo(melhor) < 0))) {
                menorDistancia = distancia;
                melhor = normalizada;
            }
        }

        return Optional.ofNullable(melhor);
    }
}
