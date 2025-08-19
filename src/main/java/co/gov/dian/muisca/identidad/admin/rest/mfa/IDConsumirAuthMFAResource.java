package co.gov.dian.muisca.identidad.admin.rest.mfa;

import org.restlet.representation.Representation;
import org.restlet.resource.Post;

public interface IDConsumirAuthMFAResource {

	@Post
	Representation consumirOTPAuth(Representation contenido) throws Exception;
}
