package com.pcmonitor.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.util.HtmlUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Tag(name = "Documentação")
@RestController
public class EndpointsController {

    private final RequestMappingHandlerMapping handlerMapping;

    public EndpointsController(
            @Qualifier("requestMappingHandlerMapping")
            RequestMappingHandlerMapping handlerMapping) {

        this.handlerMapping = handlerMapping;
    }

    private record Endpoint(
            String controller,
            String metodo,
            String rota,
            String categoria
    ) {}

    @GetMapping(
            value = "/pc/endpoints",
            produces = MediaType.TEXT_HTML_VALUE
    )
    public String listarEndpoints() {

        List<Endpoint> endpoints = new ArrayList<>();

        handlerMapping.getHandlerMethods().forEach((info, metodo) -> {

            String controller = metodo.getBeanType().getSimpleName();

            if (!metodo.getBeanType().getPackageName()
                    .startsWith("com.pcmonitor.")) {
                return;
            }

            List<String> metodosHttp = info.getMethodsCondition()
                    .getMethods()
                    .stream()
                    .map(RequestMethod::name)
                    .toList();

            if (metodosHttp.isEmpty()) {
                metodosHttp = List.of("TODOS");
            }

            for (String rota : info.getPatternValues()) {

                for (String metodoHttp : metodosHttp) {

                    endpoints.add(new Endpoint(
                            controller,
                            metodoHttp,
                            rota,
                            identificarCategoria(rota)
                    ));
                }
            }
        });

        endpoints.sort(
                Comparator.comparing(Endpoint::categoria)
                        .thenComparing(Endpoint::rota)
                        .thenComparing(Endpoint::metodo)
        );

        long totalGet = contarMetodos(endpoints, "GET");
        long totalPost = contarMetodos(endpoints, "POST");
        long totalDelete = contarMetodos(endpoints, "DELETE");
        long totalPut = contarMetodos(endpoints, "PUT");

        StringBuilder html = new StringBuilder();

        html.append("""
                <!DOCTYPE html>
                <html lang="pt-BR">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport"
                          content="width=device-width, initial-scale=1.0">

                    <title>PC Monitor API | Endpoints</title>

                    <style>

                        * {
                            box-sizing: border-box;
                            margin: 0;
                            padding: 0;
                        }

                        body {
                            background: #0b1120;
                            color: #e2e8f0;
                            font-family: Arial, sans-serif;
                            padding: 35px;
                        }

                        .container {
                            max-width: 1500px;
                            margin: auto;
                        }

                        header {
                            margin-bottom: 35px;
                            border-bottom: 1px solid #334155;
                            padding-bottom: 25px;
                        }

                        h1 {
                            font-size: 32px;
                            color: #f8fafc;
                            margin-bottom: 10px;
                        }

                        .subtitle {
                            color: #94a3b8;
                            font-size: 15px;
                            line-height: 1.6;
                        }

                        .status {
                            display: inline-block;
                            margin-top: 18px;
                            background: #052e16;
                            color: #4ade80;
                            padding: 8px 14px;
                            border-radius: 20px;
                            font-size: 12px;
                            border: 1px solid #166534;
                        }

                        .cards {
                            display: grid;
                            grid-template-columns:
                                repeat(auto-fit, minmax(160px, 1fr));
                            gap: 16px;
                            margin-bottom: 30px;
                        }

                        .card {
                            background: #111827;
                            border: 1px solid #334155;
                            border-radius: 12px;
                            padding: 24px;
                        }

                        .card p {
                            color: #94a3b8;
                            font-size: 13px;
                            margin-bottom: 12px;
                        }

                        .card h2 {
                            font-size: 32px;
                        }

                        .total-color { color: #60a5fa; }
                        .get-color { color: #4ade80; }
                        .post-color { color: #60a5fa; }
                        .put-color { color: #fbbf24; }
                        .delete-color { color: #f87171; }

                        .filters {
                            display: flex;
                            flex-wrap: wrap;
                            gap: 12px;
                            margin-bottom: 22px;
                        }

                        input, select {
                            background: #111827;
                            border: 1px solid #334155;
                            color: #e2e8f0;
                            padding: 13px;
                            border-radius: 8px;
                            font-size: 14px;
                            outline: none;
                        }

                        input {
                            flex: 1;
                            min-width: 220px;
                        }

                        input:focus, select:focus {
                            border-color: #60a5fa;
                        }

                        .table-container {
                            overflow-x: auto;
                            background: #111827;
                            border: 1px solid #334155;
                            border-radius: 12px;
                        }

                        table {
                            width: 100%;
                            border-collapse: collapse;
                            text-align: left;
                        }

                        th {
                            background: #1e293b;
                            color: #94a3b8;
                            padding: 18px;
                            font-size: 12px;
                            text-transform: uppercase;
                            letter-spacing: 1px;
                        }

                        td {
                            padding: 18px;
                            border-bottom: 1px solid #1e293b;
                            font-size: 14px;
                        }

                        tr:hover td {
                            background: #172033;
                        }

                        .route {
                            font-family: Consolas, monospace;
                            color: #cbd5e1;
                            white-space: nowrap;
                        }

                        .controller {
                            color: #94a3b8;
                        }

                        .category {
                            color: #a5b4fc;
                            font-size: 13px;
                        }

                        .badge {
                            display: inline-block;
                            min-width: 75px;
                            padding: 7px 12px;
                            border-radius: 6px;
                            text-align: center;
                            font-size: 12px;
                            font-weight: bold;
                        }

                        .GET {
                            background: #052e16;
                            color: #4ade80;
                        }

                        .POST {
                            background: #172554;
                            color: #60a5fa;
                        }

                        .PUT {
                            background: #422006;
                            color: #fbbf24;
                        }

                        .DELETE {
                            background: #450a0a;
                            color: #f87171;
                        }

                        .PATCH {
                            background: #3b0764;
                            color: #c084fc;
                        }

                        .TODOS, .HEAD, .OPTIONS, .TRACE {
                            background: #334155;
                            color: #e2e8f0;
                        }

                        .results {
                            color: #94a3b8;
                            font-size: 13px;
                            margin-bottom: 15px;
                        }

                        footer {
                            margin-top: 35px;
                            text-align: center;
                            color: #64748b;
                            font-size: 13px;
                            line-height: 1.8;
                        }

                        @media (max-width: 600px) {

                            body {
                                padding: 15px;
                            }

                            h1 {
                                font-size: 24px;
                            }

                            td, th {
                                padding: 12px;
                            }

                            select, input {
                                width: 100%;
                            }
                        }

                    </style>
                </head>

                <body>

                <div class="container">

                    <header>
                        <h1>PC Monitor API</h1>

                        <p class="subtitle">
                            Painel de documentação e gerenciamento
                            dos endpoints da API REST.
                        </p>

                        <span class="status">
                            ● API Online
                        </span>
                    </header>

                    <div class="cards">
                """);

        adicionarCard(html, "Total de endpoints",
                endpoints.size(), "total-color");

        adicionarCard(html, "GET",
                totalGet, "get-color");

        adicionarCard(html, "POST",
                totalPost, "post-color");

        adicionarCard(html, "PUT",
                totalPut, "put-color");

        adicionarCard(html, "DELETE",
                totalDelete, "delete-color");

        html.append("""
                    </div>

                    <div class="filters">

                        <input
                            type="text"
                            id="pesquisa"
                            placeholder="Pesquisar rota, controller ou categoria..."
                            oninput="filtrarEndpoints()">

                        <select id="filtroMetodo"
                                onchange="filtrarEndpoints()">

                            <option value="">Todos os métodos</option>
                            <option value="GET">GET</option>
                            <option value="POST">POST</option>
                            <option value="PUT">PUT</option>
                            <option value="DELETE">DELETE</option>
                            <option value="PATCH">PATCH</option>
                            <option value="HEAD">HEAD</option>
                            <option value="OPTIONS">OPTIONS</option>
                            <option value="TRACE">TRACE</option>
                            <option value="TODOS">TODOS</option>

                        </select>

                        <select id="filtroCategoria"
                                onchange="filtrarEndpoints()">

                            <option value="">Todas as categorias</option>
                            <option value="Autenticação">Autenticação</option>
                            <option value="Computadores">Computadores</option>
                            <option value="Monitoramento local">
                                Monitoramento local
                            </option>
                            <option value="Comunicação Agent">
                                Comunicação Agent
                            </option>
                            <option value="Administração">
                                Administração
                            </option>
                            <option value="Documentação">
                                Documentação
                            </option>
                            <option value="Outros">Outros</option>

                        </select>

                    </div>

                    <p class="results" id="resultados"></p>

                    <div class="table-container">

                        <table id="tabelaEndpoints">

                            <thead>
                                <tr>
                                    <th>Método HTTP</th>
                                    <th>Endpoint</th>
                                    <th>Controller</th>
                                    <th>Categoria</th>
                                </tr>
                            </thead>

                            <tbody>
                """);

        for (Endpoint endpoint : endpoints) {

            String metodo = HtmlUtils.htmlEscape(endpoint.metodo());
            String rota = HtmlUtils.htmlEscape(endpoint.rota());
            String controller = HtmlUtils.htmlEscape(endpoint.controller());
            String categoria = HtmlUtils.htmlEscape(endpoint.categoria());

            html.append("<tr data-metodo=\"")
                    .append(metodo)
                    .append("\" data-categoria=\"")
                    .append(categoria)
                    .append("\">");

            html.append("<td><span class=\"badge ")
                    .append(metodo)
                    .append("\">")
                    .append(metodo)
                    .append("</span></td>");

            html.append("<td class=\"route\">")
                    .append(rota)
                    .append("</td>");

            html.append("<td class=\"controller\">")
                    .append(controller)
                    .append("</td>");

            html.append("<td class=\"category\">")
                    .append(categoria)
                    .append("</td>");

            html.append("</tr>");
        }

        html.append("""
                            </tbody>

                        </table>

                    </div>

                    <footer>
                        <p>PC Monitor API</p>
                        <p>Desenvolvido por Yuri Oliveira Santos</p>
                        <p>Java • Spring Boot • Spring Security • REST API</p>
                    </footer>

                </div>

                <script>

                    function filtrarEndpoints() {

                        const pesquisa = document
                            .getElementById("pesquisa")
                            .value.toLowerCase();

                        const metodo = document
                            .getElementById("filtroMetodo")
                            .value;

                        const categoria = document
                            .getElementById("filtroCategoria")
                            .value;

                        const linhas = document.querySelectorAll(
                            "#tabelaEndpoints tbody tr"
                        );

                        let visiveis = 0;

                        linhas.forEach(linha => {

                            const texto = linha.textContent.toLowerCase();

                            const correspondePesquisa =
                                texto.includes(pesquisa);

                            const correspondeMetodo =
                                metodo === "" ||
                                linha.dataset.metodo === metodo;

                            const correspondeCategoria =
                                categoria === "" ||
                                linha.dataset.categoria === categoria;

                            const exibir =
                                correspondePesquisa &&
                                correspondeMetodo &&
                                correspondeCategoria;

                            linha.style.display = exibir ? "" : "none";

                            if (exibir) {
                                visiveis++;
                            }
                        });

                        document.getElementById("resultados")
                            .textContent =
                                "Exibindo " + visiveis +
                                " de " + linhas.length +
                                " endpoints";
                    }

                    filtrarEndpoints();

                </script>

                </body>
                </html>
                """);

        return html.toString();
    }

    private long contarMetodos(
            List<Endpoint> endpoints,
            String metodo
    ) {

        return endpoints.stream()
                .filter(endpoint -> endpoint.metodo().equals(metodo))
                .count();
    }

    private void adicionarCard(
            StringBuilder html,
            String titulo,
            long quantidade,
            String classe
    ) {

        html.append("<div class=\"card\">")
                .append("<p>")
                .append(HtmlUtils.htmlEscape(titulo))
                .append("</p>")
                .append("<h2 class=\"")
                .append(HtmlUtils.htmlEscape(classe))
                .append("\">")
                .append(quantidade)
                .append("</h2>")
                .append("</div>");
    }

    private String identificarCategoria(String rota) {

        if (rota.startsWith("/auth/")) {
            return "Autenticação";
        }

        if (rota.startsWith("/pc/computadores")) {
            return "Computadores";
        }

        if (rota.startsWith("/agent/")) {
            return "Comunicação Agent";
        }

        if (rota.startsWith("/pc/desligar")) {
            return "Administração";
        }

        if (rota.equals("/pc/endpoints")) {
            return "Documentação";
        }

        if (rota.startsWith("/pc/")) {
            return "Monitoramento local";
        }

        return "Outros";
    }
}