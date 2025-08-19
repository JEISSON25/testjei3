package co.gov.dian.muisca.identidad.admin.rest.resources.nuevacuenta;

import org.restlet.representation.Representation;
import org.restlet.resource.Get;
import org.restlet.resource.Post;

public interface IDCuentaNoObligadoRutOperaciones {
//	@Get
	@Post
	Representation nuevacuenta(Representation contenido) throws Exception;
}
