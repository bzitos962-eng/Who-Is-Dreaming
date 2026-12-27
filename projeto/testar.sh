#!/bin/bash
# joga as partes pedidas ao mesmo tempo: ./testar.sh 1 2 3 4 5   (5 = sair no meio do flashback e voltar; rode as partes de 3 em 3)
cd "$(dirname "$0")"
# .gradle_teste: sem isso o Gradle apaga a pasta build do jogo que a pessoa esta jogando (27/12: o jogo caiu no menu)
gr() { timeout ${T:-150} powershell -NoProfile -ExecutionPolicy Bypass -Command ".\\gradle.ps1 $1,-Ppasta=build_teste,--project-cache-dir,.gradle_teste" > "$2" 2>&1 < /dev/null; }
gr classes,fotosClasses saida.log; grep -E 'error:|FAILED' saida.log && { grep -A6 "went wrong" saida.log; exit 1; }
parte() {
  rm -rf run_fotos/$1/fotos; gr runFotos,-Pparte=$1 run_fotos/$1.log
  if [ $1 = 5 ]; then cp run_fotos/volta.txt run_fotos/5/roteiro.txt; gr runFotos,-Pparte=5 run_fotos/5b.log; cat run_fotos/5b.log >> run_fotos/5.log; fi
}
for n in "$@"; do parte $n & sleep 3; done; wait
for n in "$@"; do echo "== parte $n: $(ls run_fotos/$n/fotos 2>/dev/null | wc -l) fotos"; grep -hE 'FALHOU|Exception|CHEGOU|PRESO|PERTO|Caused|FAILED|went wrong|EU \(' run_fotos/$n.log | cut -c1-200 | tail -${L:-12}; done
