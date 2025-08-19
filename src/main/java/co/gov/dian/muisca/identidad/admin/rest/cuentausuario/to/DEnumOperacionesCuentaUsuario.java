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
public enum DEnumOperacionesCuentaUsuario {
	VALIDAR_ACTIVAR_CUENTA("1", "Validar activar cuenta"),

	CAMBIAR_PSW_ACTIVCUENTA("2", "Cambiar contrasenia activar cuenta");

	private String codigo;
	private String descripcion;

	private DEnumOperacionesCuentaUsuario(String codigo, String descripcion) {
		this.codigo = codigo;
		this.descripcion = descripcion;
	}

	public String getCodigo() {
		return codigo;
	}

	public String getDescripcion() {
		return descripcion;
	}

}
