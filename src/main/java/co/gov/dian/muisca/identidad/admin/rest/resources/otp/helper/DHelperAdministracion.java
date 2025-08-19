package co.gov.dian.muisca.identidad.admin.rest.resources.otp.helper;

import java.util.Collection;
import java.util.List;

import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccConsPersona;
import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccConsUsuarios;
import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DPersonaAttTO;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DPersonaTO;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.identidad.admin.rest.util.DEnumTipoDocumento;

public class DHelperAdministracion extends DRecurso {

	public static DEnumTipoDocumento consultarTipoDocumento(String tipoDocumento) {
		return  DEnumTipoDocumento.getEnumTipoDocumento(tipoDocumento);
	}
	

	public List consultarUsuario(Integer ideTipoDocumento, String numIdentVigente,int ideOrganizacion) throws DExcepcion {
		DPersonaAttTO attTO = new DPersonaAttTO();
		attTO.setIdeTipoDocumento(ideTipoDocumento);
		attTO.setNumIdentVigente(numIdentVigente);
//		DCmdAccConsUsuarios cmdAccConsUsuarios = (DCmdAccConsUsuarios) getAccion("arquitectura.seguridad.DCmdAccConsUsuarios");
//		cmdAccConsUsuarios.inicializarConsultaPorDocumentoPersona(attTO);
//		cmdAccConsUsuarios.ejecutar();
		
		DCmdAccConsPersona accConsPersona=(DCmdAccConsPersona) getAccion("arquitectura.seguridad.DCmdAccConsPersona");
		DPersonaTO dPersonaTO= new DPersonaTO();
		dPersonaTO.setPersonaAtt(new DPersonaAttTO());
		dPersonaTO.getPersonaAtt().setIdeOrganizacion(ideOrganizacion);
		dPersonaTO.getPersonaAtt().setNumIdentVigente(numIdentVigente);
		dPersonaTO.getPersonaAtt().setIdeTipoDocumento(ideTipoDocumento);
		accConsPersona.inicializar(dPersonaTO);
		Collection collection=accConsPersona.getPersonasTO();
		
		return null;
	}

	
}
