package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

import org.restlet.representation.Representation;
import org.restlet.resource.Get;

public interface RegistroAdministradorUnaAplicacionResource {
	
	@Get
	Representation consultarAplicacionPorNit() throws Exception;
	
}
