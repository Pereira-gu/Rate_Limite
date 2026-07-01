package com.api.guarda.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Duration;

@Component
public class RateLimiterInterceptor implements HandlerInterceptor {

    @Autowired
    private StringRedisTemplate redisTemplate;

    // Definição das regras de negócio do nosso limitador
    private static final int MAX_REQUISICOES = 5;
    private static final long TEMPO_EXPIRACAO_SEGUNDOS = 60;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. Captura o IP do cliente de forma segura
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        // Padroniza o IP do cliente para criar a chave única no Redis
        String chaveRedis = "rate:limiter:" + ip.replace(":", "_");

        // 2. Busca o valor atual de requisições no Redis
        String valorAtual = redisTemplate.opsForValue().get(chaveRedis);

        if (valorAtual == null) {
            // Cenário A: Primeira requisição do minuto. Criamos a chave com valor 1 e definimos o TTL.
            redisTemplate.opsForValue().set(chaveRedis, "1", Duration.ofSeconds(TEMPO_EXPIRACAO_SEGUNDOS));
            System.out.println("\u001B[32m[Guarda] 🟢 IP " + ip + " iniciou novo ciclo de acesso.\u001B[00m");
            return true;
        }

        int requisicoesFeitas = Integer.parseInt(valorAtual);

        if (requisicoesFeitas >= MAX_REQUISICOES) {
            // Cenário B: Usuário abusou do limite. Bloqueamos sem tocar na API ou no Banco de Dados.
            System.out.println("\u001B[31m[Guarda - 🔴 BLOQUEADO] IP " + ip + " atingiu o limite de acessos!\u001B[00m");

            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"erro\": \"Too Many Requests\", \"mensagem\": \"Limite de requisicoes excedido. Tente novamente mais tarde.\"}");
            return false; // Interrompe o fluxo da requisição aqui
        }

        // Cenário C: Usuário está dentro do limite. Incrementamos 1 de forma atômica no Redis.
        redisTemplate.opsForValue().increment(chaveRedis);
        System.out.println("\u001B[32m[Guarda] 🟢 IP " + ip + " liberado. Acessos: " + (requisicoesFeitas + 1) + "/" + MAX_REQUISICOES + "\u001B[00m");
        return true;
    }
}