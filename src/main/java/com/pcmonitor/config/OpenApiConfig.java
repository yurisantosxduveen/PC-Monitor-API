package com.pcmonitor.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentacaoApi() {

        return new OpenAPI()

                .info(new Info()

                        .title("PC Monitor API")

                        .version("1.0.0")

                        .description("""
                                ## Sobre o projeto

                                API REST para monitoramento de computadores,
                                desenvolvida com Java e Spring Boot.

                                ### Funcionalidades

                                - Monitoramento de CPU.
                                - Monitoramento de memória RAM.
                                - Monitoramento de armazenamento.
                                - Monitoramento de interfaces de rede.
                                - Cálculo de download e upload.
                                - Cadastro de computadores.
                                - Comunicação automática com o Agent.
                                - Autenticação JWT.
                                - Controle de acesso por usuário.
                                - Proteção contra tentativas excessivas de login.

                                ### Arquitetura

                                O PC Monitor Agent coleta informações do
                                computador e envia os dados para a API.

                                A API recebe e disponibiliza as informações
                                para os usuários autenticados.

                                ### Segurança

                                Os endpoints protegidos exigem um token JWT
                                válido, obtido através de POST /auth/login.

                                ### Armazenamento

                                Atualmente, os dados de monitoramento
                                são armazenados em memória.

                                ### Documentação pública

                                A documentação está disponível no GitHub Pages.
                                A execução de requisições está desabilitada
                                na página pública.
                                """)

                        .contact(new Contact()

                                .name("Yuri Oliveira Santos")

                                .url("https://github.com/yurisantosxduveen")

                        )
                )

                .servers(List.of(

                        new Server()

                                .url("http://localhost:2026")

                                .description("Ambiente de desenvolvimento local")

                ))

                .components(new Components()

                        .addSecuritySchemes(

                                "BearerAuth",

                                new SecurityScheme()

                                        .type(SecurityScheme.Type.HTTP)

                                        .scheme("bearer")

                                        .bearerFormat("JWT")

                                        .description("""
                                                Token JWT obtido através
                                                do endpoint /auth/login.
                                                """)

                        )
                )

                .addSecurityItem(

                        new SecurityRequirement()
                                .addList("BearerAuth")

                )

                .tags(List.of(

                        new Tag()
                                .name("Autenticação")
                                .description("Login e autenticação JWT."),

                        new Tag()
                                .name("Computadores")
                                .description("Gerenciamento de computadores cadastrados."),

                        new Tag()
                                .name("Monitoramento local")
                                .description("Informações do computador que executa a API."),

                        new Tag()
                                .name("Comunicação Agent")
                                .description("Recebimento de informações coletadas pelo Agent."),

                        new Tag()
                                .name("Administração")
                                .description("Operações administrativas."),

                        new Tag()
                                .name("Documentação")
                                .description("Documentação dos endpoints.")

                ));
    }
}