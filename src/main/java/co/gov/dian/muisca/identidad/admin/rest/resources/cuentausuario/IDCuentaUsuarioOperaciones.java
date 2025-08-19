/**
 * 
 */
package co.gov.dian.muisca.identidad.admin.rest.resources.cuentausuario;

import org.restlet.representation.Representation;
import org.restlet.resource.Post;

/**
 * <p>
 * Title: Proyecto MUISCA
 * </p>
 * <p>
 * Company: DIAN
 * </p>
 * <p>
 * Description:
 * </p>
 * <p>
 * Copyright: Copyright (c) 2019
 * </p>
 * 13/11/2019
 * 
 * @author rsuarezc
 *
 */
public interface IDCuentaUsuarioOperaciones {

	@Post
	public Representation cuentaUsuario(Representation rep) throws Exception;

}
