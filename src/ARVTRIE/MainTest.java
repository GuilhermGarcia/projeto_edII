package ARVTRIE;

import java.util.List;

public class MainTest {

    private static int aprovados = 0;
    private static int reprovados = 0;

    public static void main(String[] args) {

        System.out.println("=== INICIANDO TESTES AUTOMATIZADOS ===");

        testFase1BuscaEoleitura();
        testFase1PrefixoESugestao();
        testFase2RankingFrequencia();
        testCorrecaoOrtografica();
        testCacheSugestoes();

        System.out.println("\n=== FIM DOS TESTES ===");
        System.out.println("Aprovados: " + aprovados);
        System.out.println("Reprovados: " + reprovados);
    }

    private static void verificar(String descricao, boolean resultado) {

        if (resultado) {
            aprovados++;
            System.out.println("  [PASSED] " + descricao);
        } else {
            reprovados++;
            System.out.println("  [ERROR] " + descricao);
        }
    }

    private static void testFase1BuscaEoleitura() {

        System.out.println("\n[TESTE] Fase 1: Insercao e Busca");

        Trie trie = new Trie();

        trie.inserir("casa");
        trie.inserir("carro");
        trie.inserir("cachorro");
        trie.inserir("cadeira");
        trie.inserir("computador");
        trie.inserir("compra");

        verificar("Busca por casa", trie.buscar("casa"));
        verificar("Busca por carro", trie.buscar("carro"));
        verificar("Palavra inexistente", !trie.buscar("xyz"));
        verificar("Prefixo nao e uma palavra", !trie.buscar("ca"));
    }

    private static void testFase1PrefixoESugestao() {

        System.out.println("\n[TESTE] Fase 1: Prefixo e Sugestoes");

        Trie trie = new Trie();

        trie.inserir("casa");
        trie.inserir("carro");
        trie.inserir("cachorro");
        trie.inserir("cadeira");

        List<String> esperado = List.of(
                "cachorro", "cadeira", "carro", "casa"
        );

        verificar("Prefixo existente", trie.comecaCom("cade"));
        verificar("Prefixo inexistente", !trie.comecaCom("xyz"));
        verificar("Sugestoes em ordem alfabetica",
                trie.sugerir("ca").equals(esperado));
        verificar("Sugestoes inexistentes",
                trie.sugerir("xyz").isEmpty());
    }

    private static void testFase2RankingFrequencia() {

        System.out.println("\n[TESTE] Fase 2: Ranking por Frequencia");

        Dicionario dic = new Dicionario();

        dic.registrarUso("computador");
        dic.registrarUso("computador");
        dic.registrarUso("compra");
        dic.registrarUso("casa");

        verificar("Palavra registrada no dicionario",
                dic.buscar("computador"));

        verificar("Ranking inicial",
                dic.sugerir("comp").equals(
                        List.of("computador", "compra")));

        dic.registrarUso("compra");
        dic.registrarUso("compra");

        verificar("Ranking atualizado",
                dic.sugerir("comp").equals(
                        List.of("compra", "computador")));
    }

    private static void testCorrecaoOrtografica() {

        System.out.println("\n[TESTE] Fase 3: Levenshtein");

        verificar("Insercao",
                Levenshtein.calcularDistancia("casa", "casas") == 1);

        verificar("Remocao",
                Levenshtein.calcularDistancia("casa", "csa") == 1);

        verificar("Substituicao",
                Levenshtein.calcularDistancia("casa", "cama") == 1);

        verificar("Palavras identicas",
                Levenshtein.calcularDistancia("casa", "casa") == 0);

        verificar("Maiusculas e minusculas",
                Levenshtein.calcularDistancia("Casa", "casa") == 0);

        verificar("Multiplas operacoes",
                Levenshtein.calcularDistancia("kitten", "sitting") == 3);

        verificar("String vazia",
                Levenshtein.calcularDistancia("", "casa") == 4);

        Dicionario dic = new Dicionario();

        dic.registrarUso("casa");
        dic.registrarUso("computador");
        dic.registrarUso("carro");

        verificar("Correcao ortografica",
                dic.sugerirCorrecao("csa").equals(
                        java.util.Optional.of("casa")));

        verificar("Vocabulario vazio",
                new Dicionario().sugerirCorrecao("csa").isEmpty());
    }

    // Permite contar quantas vezes o metodo sugerir e chamado.
    private static class DicionarioTeste extends Dicionario {

        private int consultas = 0;

        @Override
        public List<String> sugerir(String prefixo) {
            consultas++;
            return super.sugerir(prefixo);
        }
    }

    private static void testCacheSugestoes() {

        System.out.println("\n[TESTE] Fase 3: Cache de Sugestoes");

        DicionarioTeste dic = new DicionarioTeste();

        dic.registrarUso("computador");
        dic.registrarUso("computador");
        dic.registrarUso("compra");
        dic.registrarUso("casa");

        List<String> esperado = List.of("computador", "compra");

        // Cache miss
        List<String> primeiraConsulta = dic.sugerirComCache("comp");

        verificar("Resultado da primeira consulta",
                primeiraConsulta.equals(esperado));

        verificar("Cache miss", dic.consultas == 1);

        // Cache hit
        verificar("Resultado da segunda consulta",
                dic.sugerirComCache("comp").equals(esperado));

        verificar("Cache hit", dic.consultas == 1);

        // Copia defensiva
        primeiraConsulta.clear();

        verificar("Copia defensiva",
                dic.sugerirComCache("comp").equals(esperado));

        // Normalizacao
        dic.sugerirComCache("COMP");

        verificar("Normalizacao da chave", dic.consultas == 1);

        // Armazena outro prefixo
        dic.sugerirComCache("ca");

        // Atualiza o ranking
        dic.registrarUso("compra");
        dic.registrarUso("compra");

        int consultasAntes = dic.consultas;

        verificar("Invalidacao por frequencia",
                dic.sugerirComCache("comp").equals(
                        List.of("compra", "computador")));

        verificar("Recalculo apos invalidacao",
                dic.consultas == consultasAntes + 1);

        // Prefixos nao afetados devem permanecer no cache
        consultasAntes = dic.consultas;

        dic.sugerirComCache("ca");

        verificar("Invalidacao seletiva",
                dic.consultas == consultasAntes);

        // Resultados vazios tambem devem ser armazenados
        consultasAntes = dic.consultas;

        verificar("Prefixo sem resultados",
                dic.sugerirComCache("nova").isEmpty());

        dic.sugerirComCache("nova");

        verificar("Cache de lista vazia",
                dic.consultas == consultasAntes + 1);

        // Inclusao de uma nova palavra
        dic.registrarUso("novapalavra");

        verificar("Invalidacao por inclusao",
                dic.sugerirComCache("nova").equals(
                        List.of("novapalavra")));
    }
}