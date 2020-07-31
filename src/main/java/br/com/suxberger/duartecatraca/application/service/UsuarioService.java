package br.com.suxberger.duartecatraca.application.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.MethodInvocationRecorder.Recorded.ToMapConverter;
import org.springframework.stereotype.Service;

import br.com.suxberger.duartecatraca.domain.usuario.Usuario;
import br.com.suxberger.duartecatraca.domain.usuario.UsuarioRepository;

@Service
public class UsuarioService {
	
	@Autowired
	private UsuarioRepository repository;
	
	public Map<String, String[]> getTabelaResumo() {
		List<String> empresas = repository.getTodasEmpresas();
		Map<String, String[]> map = new TreeMap<String, String[]>();
		LocalDate hoje = LocalDate.now();
		LocalDate amanha = hoje.plusDays(1);
		
		for (int i = 0; i < empresas.size(); i++) {
			String[] array = new String[3];
			array[0] = repository.getTotalEntradasporEmpresa(hoje, amanha, empresas.get(i));
			if(array[0] == null) {
				array[0] = ""+0;
			}
			array[1] = repository.getTotalSaidasporEmpresa(hoje, amanha, empresas.get(i));
			if(array[1] == null) {
				array[1] = ""+0;
			}
			array[2] = ""+(Integer.parseInt(array[0]) - Integer.parseInt(array[1]));
			map.put(empresas.get(i), array);
		}	
		return map;		
	}
	
	
	public Map<String, String[]> getTabelaResumoEmpresaFuncao(String empresa) {
		LocalDate hoje = LocalDate.now();
		LocalDate amanha = hoje.plusDays(1);
		Map<String, String[]> map = new TreeMap<String, String[]>();
		
		List<String> listaCargos = repository.getTodasFuncoesDaEmpresa(empresa);
		for (String cargo : listaCargos) {
			
			String[] array = new String[3];
			
			List<String[]> listaLogSaidaPorCargo;
			
			//Entradas
			List<String[]> listaLogEntradaPorCargo;
			// VERIFICA SE CARGO ESTÁ EM BRANCO
			if(cargo == null) {
				//Entradas
				cargo = " ";
				listaLogEntradaPorCargo = repository.getEntradasPorFuncoesNULL(hoje, amanha, empresa);
				if(listaLogEntradaPorCargo.isEmpty()) {
					array[0] = "0";
				}else {
					listaLogEntradaPorCargo.get(0)[1] = " ";
				}
				
				
				//Saídas
				listaLogSaidaPorCargo = repository.getSaidasPorFuncoesNULL(hoje, amanha, empresa);
				if(listaLogSaidaPorCargo.isEmpty()) {
					array[1] = "0";
				}else {
					listaLogSaidaPorCargo.get(0)[1] = " ";
				}
			}else {
				listaLogEntradaPorCargo = repository.getEntradasPorFuncoes(hoje, amanha, empresa, cargo);
			}
			if (listaLogEntradaPorCargo.isEmpty()) {
				array[0] = "0";
			} else {
				for (String[] logEntradaPorCargo : listaLogEntradaPorCargo) {
					array[0] = logEntradaPorCargo[0];
				}
			}
			
			//Saídas
			listaLogSaidaPorCargo = repository.getSaidasPorFuncoes(hoje, amanha, empresa, cargo);
			if (listaLogSaidaPorCargo.isEmpty()) {
				array[1] = "0";
			} else {
				for (String[] logSaidaPorCargo : listaLogSaidaPorCargo) {
					array[1] = logSaidaPorCargo[0];
				}
			}
			
			//Monta o Map
			if (array[0].equals("0") && array[1] == "0") {
				
			} else {
				array[2] = ""+ (Integer.parseInt(array[0]) - Integer.parseInt(array[1]));
				map.put(cargo, array);
			}
		}
		return map;
	}
	
	public Map<String, Map<String, String>> getListaSinteticaFuncao(String hoje, String amanha){
		//public Map<String, Map<String, String[]>> getListaSinteticaFuncao(String hoje, String amanha){
		LocalDate inicial = LocalDate.parse(hoje);
		LocalDate fim = LocalDate.parse(amanha);
		
		//Map<String, Map<String, String[]>> map = new TreeMap<String, Map<String, String[]>>();
		Map<String, Map<String, String>> map = new TreeMap<String, Map<String, String>>();
		
		List<String> empresas = repository.getTodasEmpresas();
		//String[] array = null;
		for (String empresa : empresas) {

			//Map<String, String[]> mapa = new TreeMap<String, String[]>();
			Map<String, String> mapa = new TreeMap<String, String>();
			List<String> listaCargos = repository.getTodasFuncoesDaEmpresa(empresa);
			for (String cargo : listaCargos) {
				//array = new String[2];
				String array = null;
				//Entradas
				List<String[]> listaLogEntradaPorCargo = repository.getEntradasPorFuncoes(inicial, fim, empresa, cargo);
				if (listaLogEntradaPorCargo.isEmpty()) {
					array = "0";
					//array[0] = "0";
				} else {
					for (String[] logEntradaPorCargo : listaLogEntradaPorCargo) {
						array = logEntradaPorCargo[0];
						//array[0] = logEntradaPorCargo[0];
					}
				}
				//Saídas
				/*List<String[]> listaLogSaidaPorCargo = repository.getSaidasPorFuncoes(inicial, fim, empresa, cargo);
				if (listaLogSaidaPorCargo.isEmpty()) {
					array[1] = "0";
				} else {
					for (String[] logSaidaPorCargo : listaLogSaidaPorCargo) {
						array[1] = logSaidaPorCargo[0];
					}
				}
				*/
				//if (array[0].equals("0") && array[1].equals("0")) {
				if (array.equals("0")) {
					
				} else {
					mapa.put(cargo, array);
				}
				
			}
			if(mapa.isEmpty()) {
				
			} else {
				map.put(empresa, mapa);
			}
		}
		return map;
	}
	
	

	public void saveUsuario(Usuario u) {
		u.encryptPassword();
		repository.save(u);
	}
	
}
