package ARVTRIE;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Collections;
import java.util.Random;

/** Fachada que mantem sincronizadas a Trie de palavras e a BST de frequencias. */
public class Dicionario {
    
    private Trie trie;
    private BSTWordRanking ranking;
    private Map<String, List<String>> cache;

    public Dicionario() {
        trie = new Trie();
        ranking = new BSTWordRanking();
        cache = new HashMap<>();
    }

    /** Cria as duas estruturas usadas pelo dicionario. */
    public void carregar(String arquivo) {

        List<String> palavras = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(arquivo))) {

            String linha;

            while ((linha = br.readLine()) != null) {
                linha = linha.trim().toLowerCase();

                if (!linha.isEmpty()) {
                    palavras.add(linha);
                }
            }
            // Embaralhar recebidas
            Collections.shuffle(palavras, new Random(42));
            
            for (String palavra : palavras) {
            	// A Trie atende buscas e a BST mantem o mesmo vocabulario para o ranking.
                trie.inserir(palavra);
                ranking.addOrUpdate(palavra, 0);
                invalidateCacheFor(palavra);
            }

            System.out.println("Dicionario carregado com sucesso");

        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo: " + e.getMessage());
        }
    }

    public boolean buscar(String palavra) {
        return trie.buscar(palavra);
    }

    /** Registra um uso e atualiza a frequencia nas duas estruturas. */
    public void registrarUso(String palavra) {
        palavra = palavra.toLowerCase();
        
        // 1. Descobre a frequencia atual (a partir da Trie)
        int freqAtual = trie.getFrequency(palavra);
        
        // 2. Se a palavra nao existe, insere com frequencia 0
        if (freqAtual == 0 && !trie.buscar(palavra)) {
            trie.inserir(palavra);
        }
        
        // 3. Incrementa e propaga para as duas estruturas
        int novaFreq = freqAtual + 1;
        trie.updateFrequency(palavra, novaFreq);
        ranking.addOrUpdate(palavra, novaFreq);
        invalidateCacheFor(palavra);
    }

    public List<String> sugerir(String prefixo) {
        // Pega todas as sugestões da Trie (neste ponto, estão em ordem alfabética)
        List<String> sugestoes = trie.sugerir(prefixo);
        
        // Ordena a lista de sugestões com base na frequência usando a BST
        sugestoes.sort((p1, p2) -> {
            int freq1 = ranking.getFrequency(p1);
            int freq2 = ranking.getFrequency(p2);
            // Ordem decrescente (do mais frequente para o menos frequente)
            return Integer.compare(freq2, freq1);
        });
        
        return sugestoes;
    }

    /** Retorna sugestoes em cache ou calcula e armazena o resultado do prefixo. */
    public List<String> sugerirComCache(String prefixo) {
        if (prefixo == null) {
            return sugerir(null);
        }

        String chave = prefixo.toLowerCase(Locale.ROOT);
        List<String> sugestoes = cache.get(chave);
        if (sugestoes == null) {
            sugestoes = sugerir(chave);
            cache.put(chave, new ArrayList<>(sugestoes));
        }
        return new ArrayList<>(sugestoes);
    }

    /** Retorna a palavra mais proxima do vocabulario; falha se ele estiver vazio. */
    public String corrigir(String palavra) {
        return sugerirCorrecao(palavra).orElseThrow(
                () -> new IllegalStateException("Nao ha palavras no dicionario para corrigir a consulta"));
    }

    /** Retorna a palavra do vocabulario mais proxima da consulta, se houver. */
    public Optional<String> sugerirCorrecao(String palavra) {
        return Levenshtein.encontrarMaisSemelhante(palavra, trie.listarPalavras());
    }

    /** Remove do cache os prefixos afetados por uma inclusao ou mudanca de frequencia. */
    private void invalidateCacheFor(String palavra) {
        String normalizada = palavra.toLowerCase(Locale.ROOT);
        cache.remove("");
        for (int i = 1; i <= normalizada.length(); i++) {
            cache.remove(normalizada.substring(0, i));
        }
    }
}