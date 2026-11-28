package com.novosiga.novosiga.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.novosiga.novosiga.dto.SugestaoDTO;
import com.novosiga.novosiga.entity.Curso;
import com.novosiga.novosiga.service.CursoService;

@Controller
@RequestMapping("/cursos")
public class CursoController {
    
    @Autowired
    private CursoService cursoService;

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Curso curso) {
        cursoService.save(curso);
        return "redirect:/cursos/listar";
    }

    @GetMapping("/listar")
    public String listar(@RequestParam(required = false) String termo,
                         @RequestParam(required = false) Integer minCarga,
                         @RequestParam(required = false) Integer maxCarga,
                         Model model) {
        boolean temFiltroAtivo = (termo != null && !termo.isBlank())
                || minCarga != null
                || maxCarga != null;

        List<Curso> cursos = cursoService.buscarComFiltros(termo, minCarga, maxCarga);
        model.addAttribute("cursos", cursos);
        model.addAttribute("termo", termo);
        model.addAttribute("minCarga", minCarga);
        model.addAttribute("maxCarga", maxCarga);
        model.addAttribute("temFiltroAtivo", temFiltroAtivo);
        return "curso/listarCursos";
    }

    @GetMapping("/sugestoes")
    @ResponseBody
    public List<SugestaoDTO> sugestoes(@RequestParam(defaultValue = "") String termo) {
        return cursoService.buscarSugestoes(termo);
    }

    @GetMapping("/criar")
    public String criarForm(Model model) {
        model.addAttribute("curso", new Curso());
        return "curso/formularioCurso";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id) {
        cursoService.deleteById(id);
        return "redirect:/cursos/listar";
    }

    @GetMapping("/editar/{id}")
    public String editarForm(@PathVariable Integer id, Model model) {
        Curso curso = cursoService.findByIdCurso(id);
        model.addAttribute("curso", curso);
        return "curso/formularioCurso";
    }
}
