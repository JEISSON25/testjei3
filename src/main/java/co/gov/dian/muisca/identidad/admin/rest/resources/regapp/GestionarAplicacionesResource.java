package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

import org.restlet.representation.Representation;
import org.restlet.resource.Get;
import org.restlet.resource.Post;
import org.restlet.resource.Put;

public interface GestionarAplicacionesResource {

	@Get
	Representation consultarAplicacion() throws Exception;
	
	@Post
	Representation registrarAplicacion(Representation rep) throws Exception;
	
	@Put
	Representation actualizarAplicacion(Representation rep) throws Exception;
	
}
