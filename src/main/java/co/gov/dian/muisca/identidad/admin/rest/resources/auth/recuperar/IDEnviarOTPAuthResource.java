package co.gov.dian.muisca.identidad.admin.rest.resources.auth.recuperar;

import org.restlet.representation.Representation;
import org.restlet.resource.Post;

public interface IDEnviarOTPAuthResource {
	@Post
	Representation generarOtp(Representation contenido) throws Exception;
}
