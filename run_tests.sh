#!/bin/bash

# Compila o projeto e executa todos os testes.
# Execute na raiz do projeto: bash run_tests.sh
# Retorna codigo 0 somente se todos os testes passarem.

cd "$(dirname "$0")" || exit 1

if ! command -v javac >/dev/null 2>&1 || ! command -v java >/dev/null 2>&1; then
    echo "Erro: javac/java nao encontrados no PATH."
    echo "Instale o JDK 21 ou superior."
    exit 1
fi

echo "========================================="
echo " VERSOES DO JAVA"
echo "========================================="

java -version
javac -version

echo "========================================="
echo " COMPILANDO O PROJETO DE ESTRUTURA DE DADOS II"
echo "========================================="

# Remove arquivos compilados anteriormente.
rm -rf bin || exit 1
mkdir -p bin || exit 1

# Compila utilizando Java 21 como versao alvo.
if ! javac --release 21 -encoding UTF-8 -d bin src/*.java; then
    echo "Erro na compilacao!"
    exit 1
fi

echo "Compilacao bem-sucedida!"

status=0

echo "========================================="
echo " EXECUTANDO SUITE DE TESTES AUTOMATIZADOS (MainTest)"
echo "========================================="

java -cp bin MainTest || status=1

echo "========================================="
echo " EXECUTANDO data/testes.txt (java Dicionario)"
echo "========================================="

java -cp bin Dicionario data/testes.txt data/palavras_og.txt || status=1

echo "========================================="
echo " EXECUTANDO TESTES CONTROLADOS"
echo "========================================="

java -cp bin Dicionario data/teste_controlado.txt data/palavras_controlado.txt || status=1

echo "========================================="

if [ "$status" -eq 0 ]; then
    echo " TODOS OS TESTES PASSARAM"
else
    echo " HA TESTES FALHANDO (codigo de saida $status)"
fi

echo "========================================="
echo

read -n 1 -s -r -p "Pressione qualquer tecla para continuar..."

echo

exit "$status"