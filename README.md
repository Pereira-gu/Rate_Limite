# 🛡️ Projeto Guarda — API Rate Limiter com Redis

<div align="center">
  <img src="https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring_Boot-3.x-brightgreen?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Redis-⚡-red?style=for-the-badge&logo=redis&logoColor=white" alt="Redis">
  <img src="https://img.shields.io/badge/Docker-🐳-blue?style=for-the-badge&logo=docker&logoColor=white" alt="Docker">
</div>

---

## 💻 O Cenário do Problema
Imagine um script de força bruta ou robô disparando milhares de requisições simultâneas contra um endpoint pesado do seu ecossistema. Se esse tráfego bater diretamente no seu banco de dados relacional, a aplicação cai.

## 🚀 A Solução: Algoritmo Token Bucket Distribuído
O **Guarda** é um middleware de alta performance (Handler Interceptor) que barra conexões abusivas **na porta de entrada** da aplicação, antes que elas consumam threads do servidor ou conexões com o banco.

### ⚙️ Como funciona a arquitetura:
1. **Identificação Segura:** Captura o IP do cliente tratando proxies/load balancers via cabeçalho `X-Forwarded-For`.
2. **Controle em Memória RAM:** Valida a contagem e expiração (TTL) das requisições direto no **Redis**, respondendo em microsegundos.
3. **Bloqueio Elegante:** Usuários legítimos navegam normalmente. Usuários abusivos (limite de 5 req/min no ambiente de teste) são interrompidos imediatamente com um HTTP Status `429 Too Many Requests`.

---

## 🛠️ Demonstração Prática

### Terminal em Cascata (Resultado Real)
Ao executar testes de carga ou disparos repetidos via **Postman Collection Runner**, o console do Spring Boot exibe o monitoramento em tempo real:

```text
[Guarda] 🟢 IP 127.0.0.1 iniciou novo ciclo de acesso.
[Guarda] 🟢 IP 127.0.0.1 liberado. Acessos: 2/5
[Guarda] 🟢 IP 127.0.0.1 liberado. Acessos: 3/5
[Guarda] 🟢 IP 127.0.0.1 liberado. Acessos: 4/5
[Guarda] 🟢 IP 127.0.0.1 liberado. Acessos: 5/5
[Guarda - 🔴 BLOQUEADO] IP 127.0.0.1 atingiu o limite de acessos!
[Guarda - 🔴 BLOQUEADO] IP 127.0.0.1 atingiu o limite de acessos!