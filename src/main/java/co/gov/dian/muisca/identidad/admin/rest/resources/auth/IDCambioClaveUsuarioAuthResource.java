package co.gov.dian.muisca.identidad.admin.rest.resources.auth;

import org.restlet.representation.Representation;
import org.restlet.resource.Post;

public interface IDCambioClaveUsuarioAuthResource {

	@Post
	Representation cambioContrasena(Representation contenido) throws Exception;
}
