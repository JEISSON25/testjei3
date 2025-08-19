/**
 * 
 */
package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

import org.restlet.representation.Representation;
import org.restlet.resource.Get;

/**
 * @author rsuarezc
 *
 */
public interface ObtenerUsuariosSistemaOrganizacion {

	@Get
	public Representation obtenerUsuariosSistemaOrg() throws Exception;

}
