package br.com.suxberger.duartecatraca.domain.usuario;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

	public Usuario findByUsuario(String usuario);
	
	@Query(value="SELECT cfg.FieldText, l.time, l.info, l.deviceName, u.name, u.cargo FROM acesso.logs l \r\n" + 
			"    JOIN acesso.users u on l.idUser = u.id \r\n" + 
			"    JOIN acesso.configfieldsvalues cfg on l.idUser = cfg.idRecord\r\n" + 
			"    WHERE (time between :hoje AND :amanha) \r\n" + 
			"        AND (deviceName = 'Catraca 1' OR deviceName = 'Catraca 2' OR deviceName = 'Catraca 3' OR deviceName = 'Catraca 4')\r\n" + 
			"        AND ((l.info ='Entrada') OR (l.info = 'Saída'))\r\n" + 
			"		 AND (cfg.FieldText = :empresa);\r\n" +
			"		 AND cfg.IdConfigField = 1;"	, nativeQuery=true)
	List<String[]> getLogDoDia(@Param("hoje") LocalDate hoje, @Param("amanha") LocalDate amanha, @Param("empresa") String empresa);

	

	@Query(value="SELECT cfg.FieldText, l.time, l.info, l.deviceName, u.name, u.cargo FROM acesso.logs l \r\n" + 
			"    JOIN acesso.users u on l.idUser = u.id \r\n" + 
			"    JOIN acesso.configfieldsvalues cfg on l.idUser = cfg.idRecord\r\n" + 
			"    WHERE (time between :hoje AND :amanha) \r\n" + 
			"        AND (deviceName = 'Catraca 1' OR deviceName = 'Catraca 2' OR deviceName = 'Catraca 3' OR deviceName = 'Catraca 4')\r\n" + 
			"        AND ((l.info ='Entrada') OR (l.info = 'Saída'))\r\n" +
			"		 AND cfg.IdConfigField = 1;", nativeQuery=true)
	List<String[]> getLogDoDiaGeral(@Param("hoje") LocalDate hoje, @Param("amanha") LocalDate amanha);
	
	
	@Query(value="SELECT distinct cfg.FieldText FROM acesso.users u\r\n" + 
			"	JOIN acesso.configfieldsvalues cfg ON u.id = cfg.IdRecord\r\n" + 
			"    WHERE u.deleted = 0\r\n" + 
			"    ORDER BY cfg.FieldText ASC;", nativeQuery = true)
	List<String> getTodasEmpresas();
	
	
	@Query(value = "SELECT u.cargo FROM acesso.users u\r\n" + 
			"	JOIN acesso.configfieldsvalues cfg on u.id = cfg.idRecord\r\n" + 
			"    WHERE FieldText = :empresa \r\n" + 
			"    GROUP BY u.cargo\r\n" + 
			"    ORDER BY u.cargo ASC;", nativeQuery = true)
	List<String> getTodasFuncoesDaEmpresa(@Param("empresa") String empresa);
	
	
	@Query(value = "SELECT count(l.area) qtd FROM acesso.logs l \r\n" + 
			"	JOIN acesso.users u on l.idUser = u.id \r\n" + 
			"	JOIN acesso.configfieldsvalues cfg on l.idUser = cfg.idRecord\r\n" + 
			"	WHERE (time between :hoje AND :amanha) \r\n" + 
			"	AND (deviceName = 'Catraca 1' OR deviceName = 'Catraca 2' OR deviceName = 'Catraca 3' OR deviceName = 'Catraca 4') \r\n" + 
			"    AND ((l.info ='Entrada'))\r\n" + 
			"    AND (cfg.FieldText = :empresa)\r\n " +
			"    AND cfg.IdConfigField = 1 group by info;", nativeQuery = true)
	String getTotalEntradasporEmpresa(@Param("hoje") LocalDate hoje, @Param("amanha") LocalDate amanha, @Param("empresa") String empresa);
	
	
	@Query(value = "SELECT count(l.area) qtd FROM acesso.logs l \r\n" + 
			"	JOIN acesso.users u on l.idUser = u.id \r\n" + 
			"	JOIN acesso.configfieldsvalues cfg on l.idUser = cfg.idRecord\r\n" + 
			"	WHERE (time between :hoje AND :amanha) \r\n" + 
			"	AND (deviceName = 'Catraca 1' OR deviceName = 'Catraca 2' OR deviceName = 'Catraca 3' OR deviceName = 'Catraca 4') \r\n" + 
			"    AND ((l.info ='Saída'))\r\n" + 
			"    AND (cfg.FieldText = :empresa) "
			+ " AND cfg.IdConfigField = 1 group by info;", nativeQuery = true)
	String getTotalSaidasporEmpresa(@Param("hoje") LocalDate hoje, @Param("amanha") LocalDate amanha, @Param("empresa") String empresa);
	
	
	@Query(value = "SELECT count(distinct(l.idUser)) qtd, u.cargo FROM acesso.logs l \r\n" + 
			"	JOIN acesso.users u on l.idUser = u.id \r\n" +
			"	JOIN acesso.configfieldsvalues cfg on l.idUser = cfg.idRecord \r\n" +
			"	WHERE (time between :hoje AND :amanha) \r\n" +
			"	AND (deviceName = 'Catraca 1' OR deviceName = 'Catraca 2' OR deviceName = 'Catraca 3' OR deviceName = 'Catraca 4') \r\n" +
			"	AND (l.info = 'Entrada') \r\n" +
			"	AND (cfg.FieldText = :empresa) \r\n" +
			"	AND (u.cargo = :cargo) \r\n" +
			"	AND cfg.IdConfigField = 1 \r\n" + 
			"	group by u.cargo, l.info;", nativeQuery = true)
	List<String[]> getEntradasPorFuncoes(@Param("hoje") LocalDate hoje, @Param("amanha") LocalDate amanha, @Param("empresa") String empresa, @Param("cargo") String cargo);
	
	@Query(value = "SELECT count(distinct(l.idUser)) qtd, u.cargo FROM acesso.logs l \r\n" + 
			"	JOIN acesso.users u on l.idUser = u.id \r\n" +
			"	JOIN acesso.configfieldsvalues cfg on l.idUser = cfg.idRecord \r\n" +
			"	WHERE (time between :hoje AND :amanha) \r\n" +
			"	AND (deviceName = 'Catraca 1' OR deviceName = 'Catraca 2' OR deviceName = 'Catraca 3' OR deviceName = 'Catraca 4') \r\n" +
			"	AND (l.info = 'Entrada') \r\n" +
			"	AND (cfg.FieldText = :empresa) \r\n" +
			"	AND (u.cargo is null) \r\n" +
			"	AND cfg.IdConfigField = 1 \r\n" + 
			"	group by u.cargo, l.info;", nativeQuery = true)
	List<String[]> getEntradasPorFuncoesNULL(@Param("hoje") LocalDate hoje, @Param("amanha") LocalDate amanha, @Param("empresa") String empresa);
	
	
	@Query(value = "SELECT count(distinct(l.idUser)) qtd, u.cargo FROM acesso.logs l \r\n" + 
			"	JOIN acesso.users u on l.idUser = u.id \r\n" +
			"	JOIN acesso.configfieldsvalues cfg on l.idUser = cfg.idRecord \r\n" +
			"	WHERE (time between :hoje AND :amanha) \r\n" +
			"	AND (deviceName = 'Catraca 1' OR deviceName = 'Catraca 2' OR deviceName = 'Catraca 3' OR deviceName = 'Catraca 4') \r\n" +
			"	AND (l.info = 'Saída') \r\n" +
			"	AND (cfg.FieldText = :empresa) \r\n" +
			"	AND (u.cargo = :cargo) \r\n" +
			"	AND cfg.IdConfigField = 1 \r\n" + 
			"	group by u.cargo, l.info;", nativeQuery = true)
	List<String[]> getSaidasPorFuncoes(@Param("hoje") LocalDate hoje, @Param("amanha") LocalDate amanha, @Param("empresa") String empresa, @Param("cargo") String cargo);
	
	@Query(value = "SELECT count(distinct(l.idUser)) qtd, u.cargo FROM acesso.logs l \r\n" + 
			"	JOIN acesso.users u on l.idUser = u.id \r\n" +
			"	JOIN acesso.configfieldsvalues cfg on l.idUser = cfg.idRecord \r\n" +
			"	WHERE (time between :hoje AND :amanha) \r\n" +
			"	AND (deviceName = 'Catraca 1' OR deviceName = 'Catraca 2' OR deviceName = 'Catraca 3' OR deviceName = 'Catraca 4') \r\n" +
			"	AND (l.info = 'Saída') \r\n" +
			"	AND (cfg.FieldText = :empresa) \r\n" +
			"	AND (u.cargo is null) \r\n" +
			"	AND cfg.IdConfigField = 1 \r\n" + 
			"	group by u.cargo, l.info;", nativeQuery = true)
	List<String[]> getSaidasPorFuncoesNULL(@Param("hoje") LocalDate hoje, @Param("amanha") LocalDate amanha, @Param("empresa") String empresa);
	
	
	@Query(value = "SELECT COUNT(distinct(l.idUser)), u.cargo FROM acesso.logs l  \r\n" + 
			"			JOIN acesso.users u on l.idUser = u.id \r\n" + 
			"			JOIN acesso.configfieldsvalues cfg on l.idUser = cfg.idRecord \r\n" + 
			"			WHERE (time between :hoje AND :amanha) \r\n" + 
			"			AND (deviceName = 'Catraca 1' OR deviceName = 'Catraca 2' OR deviceName = 'Catraca 3' OR deviceName = 'Catraca 4') \r\n" + 
			"			AND (l.info = 'Entrada') AND (cfg.FieldText = :empresa) AND cfg.IdConfigField = 1 group by u.cargo order by cargo ASC;", nativeQuery = true)
	List<String[]> getListaSinteticaFuncaoEntradas(@Param("hoje") String hoje, @Param("amanha") String amanha, @Param("empresa") String empresa);

	
	@Query(value = "SELECT l.info, count(distinct(l.idUser)) FROM acesso.logs l \r\n" + 
			"	join configfieldsvalues cfg on l.idUser = cfg.IdRecord\r\n" + 
			"    join users u on l.idUser = u.id\r\n" + 
			"	 where (time between :hoje and :amanha)\r\n" + 
			"    and (cfg.FieldText = :empresa)\r\n" + 
			"    and (l.info = 'Entrada' OR l.info = 'Saída')\r\n" + 
			"    and (deviceName = 'Catraca 1' or deviceName = 'Catraca 2' or deviceName = 'Catraca 3' or deviceName = 'Catraca 4')\r\n" + 
			"	AND cfg.IdConfigField = 1 \r\n" + 
			"    group by l.info order by FieldText, l.info ASC;", nativeQuery = true)
	List<String[]> getLogTotalPorEmpresa(@Param("hoje") String hoje, @Param("amanha") String amanha, @Param("empresa") String empresa);

}


