package br.com.suxberger.duartecatraca.infrastructure.web.controller;


import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import br.com.suxberger.duartecatraca.application.service.UsuarioService;
import br.com.suxberger.duartecatraca.domain.usuario.Usuario;
import br.com.suxberger.duartecatraca.domain.usuario.UsuarioRepository;

@Controller
@RequestMapping(path = "/auth")
public class UsuarioController {
	
	@Autowired
	private UsuarioService usuarioService;
	
	@Autowired
	private UsuarioRepository usuarioRepository;
	
	
	@GetMapping(path ="/home")
	public String home(Model model) {
		Map<String, String[]> map = usuarioService.getTabelaResumo();
		LocalDate hoje = LocalDate.now();
		model.addAttribute("hoje", hoje.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
		model.addAttribute("map", map);
		return "usuario-home";
	}
	
	@GetMapping("/empresa/{empresa}")
	public String relatorioEmpresa(@PathVariable("empresa") String empresa, Model model) {
		Map<String, String[]> map = usuarioService.getTabelaResumoEmpresaFuncao(empresa);
		model.addAttribute("map", map);
		model.addAttribute("empresa", empresa);
		return "resumo-empresa";
	}
	
	@PostMapping("/analitico")
	public String relatorioAnalitico(@RequestParam("inicialAnalitico") String inicialAnalitico,
			@RequestParam("finalAnalitico") String finalAnalitico, Model model) {
		LocalDate inicial = LocalDate.parse(inicialAnalitico);
		LocalDate fim = LocalDate.parse(finalAnalitico);
		List<String[]> logs = usuarioRepository.getLogDoDiaGeral(inicial, fim);
		for (String[] log : logs) {
			log[1] = log[1].substring(0,10);
		}
		
		model.addAttribute("logs", logs);
		return "relatorio-analitico";
	}
	
	@GetMapping("/analitico/hoje")
	public String relatorioAnaliticoDoDia(Model model) {
		LocalDate hoje = LocalDate.now();
		LocalDate amanha = hoje.plusDays(1);
		List<String[]> logs = usuarioRepository.getLogDoDiaGeral(hoje, amanha);
		for (String[] log : logs) {
			log[1] = log[1].substring(0,10);
		}
		
		model.addAttribute("logs", logs);
		return "relatorio-analitico";
	}
	
	@PostMapping("/sintetico")
	public String relatorioSintetico(@RequestParam("inicialSintetico") String inicialSintetico, 
			@RequestParam("finalSintetico") String finalSintetico, Model model) {
		LocalDate hoje = LocalDate.now();
		//Map<String, Map<String, String[]>> map = usuarioService.getListaSinteticaFuncao(inicialSintetico, finalSintetico);
		Map<String, Map<String, String>> map = usuarioService.getListaSinteticaFuncao(inicialSintetico, finalSintetico);
		
		
		Set<String> keys = map.keySet();
		Map<String, String> mapLista = new TreeMap<String, String>();
		int somatorioTotal = 0;
		for(String key : keys) {
			List<String[]> lista = usuarioRepository.getLogTotalPorEmpresa(inicialSintetico, finalSintetico, key);
			String entrada = "";
			String saida = "";
			if (lista.size() > 1) {
				if (lista.get(0)[0].equals("Entrada")) {
					entrada = lista.get(0)[1];
					saida = lista.get(1)[1];
				}
			} else {
				if(lista.size() == 1) {
					if (lista.get(0)[0].equals("Entrada")) {
						entrada = lista.get(0)[1];
						saida = ""+0;
					} else {
						entrada = ""+ 0;
						saida = lista.get(0)[1];
					}
				}	
			}
			String total = "" + (Integer.parseInt(entrada) - Integer.parseInt(saida));
			mapLista.put(key, entrada);
			somatorioTotal = somatorioTotal + Integer.parseInt(entrada);
		}
		model.addAttribute("hoje", hoje.format(DateTimeFormatter.ofPattern("dd-MMM-yyyy")));
		model.addAttribute("somatorioTotal", somatorioTotal);
		model.addAttribute("mapLista", mapLista);
		model.addAttribute("map", map);
		return "relatorio-sintetico";
	}
	
	@GetMapping("/sintetico/pdf")
	public ByteArrayInputStream exportPDF(@RequestParam("d1") String d1, @RequestParam("d2") String d2) {
		Document document = new Document();
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		
		try {
			PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(60);
            table.setWidths(new int[]{1, 3, 3});

            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);

            PdfPCell hcell;
            hcell = new PdfPCell(new Phrase("Id", headFont));
            hcell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(hcell);

            hcell = new PdfPCell(new Phrase("Name", headFont));
            hcell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(hcell);

            hcell = new PdfPCell(new Phrase("Population", headFont));
            hcell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(hcell);
            
            PdfWriter.getInstance(document, out);
            document.open();
            document.add(table);
            
            document.close();
            
		}catch (DocumentException ex) {
			System.out.println(ex);
            //logger.error("Error occurred: {0}", ex);
        }
		
		return new ByteArrayInputStream(out.toByteArray());
	}
	
	
	
	
	
	
	@PostMapping("/usuario/save")
	public String saveUsuario(@ModelAttribute("user") @Valid Usuario u, Errors errors, Model model) {
		if (!errors.hasErrors()) {
			usuarioService.saveUsuario(u);
			model.addAttribute("msg", "Usuário gravado com sucesso!");
		}
		ControllerHelper.setEditMode(model, false);
		return "cadastro-usuario";
	}
	@GetMapping("/usuario/new")
	public String newUsuario(Model model) {
		Usuario u = new Usuario();
		model.addAttribute("user", u);
		ControllerHelper.setEditMode(model, false);
		return "cadastro-usuario";
	}
	
}
