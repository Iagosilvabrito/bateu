# Bateu

Conciliação automática de Pix com IA.

Empresas que recebem por Pix perdem horas conferindo o extrato com as cobranças em aberto.
O Bateu faz isso sozinho: regras resolvem os casos fáceis, um agente de IA investiga os
ambíguos e explica a decisão, e o que tiver dúvida vai para um humano confirmar.

> 🚧 Em construção. Acompanhe o progresso pelos commits e pelo meu LinkedIn.

## Stack planejada
Java 21 · Spring Boot · PostgreSQL · Spring AI · Next.js · Docker · GitHub Actions

## Estrutura
- `backend/`: API em Spring Boot
- `frontend/`: painel em Next.js
- `evals/`: dados de teste com gabarito e medição de acerto da IA
- `docs/`: decisões (ADRs) e especificações

## Aviso
Todos os dados do projeto são fictícios.