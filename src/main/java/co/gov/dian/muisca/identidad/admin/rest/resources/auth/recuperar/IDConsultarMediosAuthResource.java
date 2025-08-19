package co.gov.dian.muisca.identidad.admin.rest.resources.auth.recuperar;

import org.restlet.representation.Representation;
import org.restlet.resource.Get;
import org.restlet.resource.Post;

public interface IDConsultarMediosAuthResource {
	
	@Post
	Representation consultarMedios(Representation contenido) throws Exception;
}
