/**
 * 
 */
package co.gov.dian.muisca.identidad.admin.rest.resources.ubicacion;

import org.restlet.representation.Representation;
import org.restlet.resource.Get;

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
 * Copyright: Copyright (c) 2020
 * </p>
 * 18/11/2020
 * 
 * @author rsuarezc
 *
 */
public interface IDEstablecimientosResource {
	@Get
    Representation represent() throws Exception;
}
