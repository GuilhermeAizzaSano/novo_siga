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
import com.novosiga.novosiga.entity.Professor;
import com.novosiga.novosiga.service.ProfessorService;

@Controller
@RequestMapping("/professores")
public class ProfessorController {
    
    @Autowired
    private ProfessorService professorService;

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Professor professor) {
        professorService.save(professor);
        return "redirect:/professores/listar";
    }

    @GetMapping("/listar")
    public String listar(@RequestParam(required = false) String termo,
                         @RequestParam(required = false) String graduacao,
                         Model model) {
        boolean temFiltroAtivo = (termo != null && !termo.isBlank())
                || (graduacao != null && !graduacao.isBlank());

        List<Professor> professores = professorService.buscarComFiltros(termo, graduacao);
        model.addAttribute("professores", professores);
        model.addAttribute("graduacoes", professorService.listarGraduacoes());
        model.addAttribute("termo", termo);
        model.addAttribute("graduacaoSelecionada", graduacao);
        model.addAttribute("temFiltroAtivo", temFiltroAtivo);
        return "professor/listarProfessores";
    }

    @GetMapping("/sugestoes")
    @ResponseBody
    public List<SugestaoDTO> sugestoes(@RequestParam(defaultValue = "") String termo) {
        return professorService.buscarSugestoes(termo);
    }

    @GetMapping("/criar")
    public String criarForm(Model model) {
        model.addAttribute("professor", new Professor());
        return "professor/formularioProfessor";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id, org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            professorService.deleteById(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Professor excluído com sucesso!");
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Não é possível excluir o professor pois ele está vinculado a uma ou mais disciplinas ativas.");
        }
        return "redirect:/professores/listar";
    }

    @GetMapping("/editar/{id}")
    public String editarForm(@PathVariable Integer id, Model model) {
        Professor professor = professorService.findByIdProfessor(id);
        model.addAttribute("professor", professor);
        return "professor/formularioProfessor";
    }
}
