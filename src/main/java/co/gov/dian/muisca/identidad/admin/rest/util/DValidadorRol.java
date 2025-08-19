package co.gov.dian.muisca.identidad.admin.rest.util;

import java.util.Arrays;
import java.util.stream.Collectors;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.interfaces.IDPolitica;
import co.gov.dian.muisca.arquitectura.interfaces.implgenerica.politicas.DLocalizadorPolitica;
import co.gov.dian.muisca.arquitectura.web.buses.DContextoSeguridad;
import co.gov.dian.muisca.identidad.admin.rest.helper.IConstantesWebIdentidad;

public class DValidadorRol {

	public  static boolean validarRolUsuario(String nombreParametro, DContextoSeguridad ctx) throws Exception   {
		if (!ctx.isPersonaUsuarioDIAN()) {
			return true;
		} else {
			return true;
		}
		
//		DLocalizadorPolitica localizadorPolitica = new DLocalizadorPolitica();
//		IDPolitica politica = null;
//		
//		try {
//			politica = localizadorPolitica.getPolitica(IConstantesWebIdentidad.IDE_POLITICA_ROLES_GESTION_APLICACIONES);
//		    if (politica == null){
//		    	 return true;	    	 
//		    }
//		}catch (DExcepcion e) {
//			return true;
//		}
//		
//	     
//	    if(politica.getParametro(nombreParametro) == null || 
//    			 politica.getParametro(nombreParametro).getValor() == null) {
//	    	 return true;
//	    }
//	    	    
//	    String roles = politica.getParametro(nombreParametro).getValor().toString();
//	    return ctx.isRol(Arrays.asList(roles.split(",")).stream().map(strRol -> Long.parseLong(strRol.trim())).collect(Collectors.toList()));
	}
	
	public static boolean validarNit(Long nit, DContextoSeguridad ctx) {
		if(!ctx.isPersonaUsuarioDIAN()) {
			return nit.equals(ctx.getNitOrganizacion());
		}
		return true;
	}
}
