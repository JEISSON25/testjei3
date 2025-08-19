package co.gov.dian.muisca.identidad.admin.rest.resources.auth.correo;

import org.restlet.representation.Representation;
import org.restlet.resource.Get;

public interface IDConsultarCorreoAuthResource {
	@Get
	Representation consultarCorreo(Representation contenido) throws Exception;
}
