package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

import org.restlet.representation.Representation;
import org.restlet.resource.Get;
import org.restlet.resource.Post;
import org.restlet.resource.Put;

public interface RegistroAdministradorAplicacionesResource {
	
	@Get
	Representation consultarAplicacionPorNit() throws Exception;
	
	@Post
	Representation registrarAplicacionPorNit(Representation rep) throws Exception;
	
	@Put
	Representation actualizarAplicacionPorNit(Representation rep) throws Exception;
	
}
