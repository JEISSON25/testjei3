package co.gov.dian.muisca.identidad.admin.rest.regapp.to;

import java.io.Serializable;

public class DTipoDocumentoTO implements Serializable {

	/**
	 * Serial version
	 */
	private static final long serialVersionUID = 5623361911039259802L;

	private DCodigoTipoDocumento codigo;
	private String nombre;

	public DCodigoTipoDocumento getCodigo() {
		return codigo;
	}

	public void setCodigo(DCodigoTipoDocumento codigo) {
		this.codigo = codigo;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

}
