# Contexto do projeto para assistentes de IA

## O que é
Bateu: concilia Pix recebidos (extrato CSV/OFX) com faturas em aberto.

## Regras do projeto
- Dinheiro sempre em BigDecimal, nunca double.
- Importação idempotente: importar o mesmo extrato 2 vezes não duplica.
- Toda tabela de negócio tem empresa_id (multiempresa).
- O LLM nunca grava no banco; só sugere. Quem grava é o código.
- Nunca enviar CPF completo para o LLM.
- Dados reais nunca entram no repositório.

## Como eu quero ajuda
- Explique o porquê antes do código.
- Tarefas pequenas, uma por vez.
- Sempre com teste.