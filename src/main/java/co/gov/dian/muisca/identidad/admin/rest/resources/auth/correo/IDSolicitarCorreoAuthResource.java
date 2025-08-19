package co.gov.dian.muisca.identidad.admin.rest.resources.auth.correo;

import org.restlet.representation.Representation;
import org.restlet.resource.Post;

public interface IDSolicitarCorreoAuthResource {
	@Post
	Representation solicitarCorreo(Representation contenido) throws Exception;
}
