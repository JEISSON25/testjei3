/**
 * 
 */
package co.gov.dian.muisca.identidad.admin.rest.cuentausuario.helper;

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
public enum DEnumResourceCuentaUsuario {
	ACTIVACION_CUENTA_USUARIO("/v1/cuentausuarios");

	private String route;

	private DEnumResourceCuentaUsuario(String route) {
		this.route = route;

	}

	public String getRoute() {
		return route;
	}
}
