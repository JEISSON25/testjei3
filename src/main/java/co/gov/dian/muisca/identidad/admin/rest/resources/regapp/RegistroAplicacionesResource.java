package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

import org.restlet.representation.Representation;
import org.restlet.resource.Post;

public interface RegistroAplicacionesResource {

	@Post
	 Representation store(Representation rep) throws Exception;
	
	
}
