/**
 * 
 */
package co.gov.dian.muisca.identidad.admin.rest.resources.noobligadosrut;

import org.restlet.representation.Representation;
import org.restlet.resource.Get;
import org.restlet.resource.Post;

/**
 * @author hbarraganb
 *
 */
public interface IDRegistroOrganizacionesNoObligadasRutResource {
	@Post
	Representation registrar(Representation representation) throws Exception;
	
	@Get
	Representation consultar(Representation representaion) throws Exception;
}
