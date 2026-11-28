package com.novosiga.novosiga.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
public class NovoSigaController {

    private static final List<String> ROTAS_PUBLICAS = List.of(
            "/novosiga",
            "/produtos/listar",
            "/produtos/criar",
            "/pedidos/listar",
            "/pedidos/criar",
            "/alunos/listar",
            "/alunos/criar",
            "/alunos/por-curso",
            "/professores/listar",
            "/professores/criar",
            "/cursos/listar",
            "/cursos/criar",
            "/disciplinas/listar",
            "/disciplinas/criar",
            "/relatorios/alunos",
            "/sitemap"
    );

    @GetMapping("/")
    public String rootRedirect() {
        return "redirect:/novosiga";
    }

    @GetMapping("/novosiga")
    public String index(Model model) {
        return "novosiga/index";
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/sitemap")
    public String sitemap() {
        return "novosiga/sitemap";
    }

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    @ResponseBody
    public String sitemapXml(HttpServletRequest request) {
        String baseUrl = request.getScheme() + "://" + request.getServerName()
                + ((request.getServerPort() == 80 || request.getServerPort() == 443) ? "" : ":" + request.getServerPort());

        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        for (String rota : ROTAS_PUBLICAS) {
            xml.append("  <url><loc>").append(baseUrl).append(rota).append("</loc></url>\n");
        }
        xml.append("</urlset>");
        return xml.toString();
    }
}
