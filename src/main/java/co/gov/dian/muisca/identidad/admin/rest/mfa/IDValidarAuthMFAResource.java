package co.gov.dian.muisca.identidad.admin.rest.mfa;

import org.restlet.representation.Representation;
import org.restlet.resource.Post;

public interface IDValidarAuthMFAResource {

	@Post
	Representation validarYGenerarOTPUsuario(Representation contenido) throws Exception;
}
