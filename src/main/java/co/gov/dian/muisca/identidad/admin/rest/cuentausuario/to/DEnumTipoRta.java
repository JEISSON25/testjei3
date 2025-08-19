/**
 * 
 */
package co.gov.dian.muisca.identidad.admin.rest.cuentausuario.to;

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
public enum DEnumTipoRta {
	RTA_EXITOSA("1"),

	RTA_NO_EXITOSA("2"),
	
	RTA_CUENTA_YA_HABILITADA("3");
	
	
	private String value;

	DEnumTipoRta(String value) {
		this.value = value;
	}

	public String getValue() {
		return value;
	}

}
