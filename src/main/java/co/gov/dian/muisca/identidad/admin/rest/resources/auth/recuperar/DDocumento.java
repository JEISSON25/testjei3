package co.gov.dian.muisca.identidad.admin.rest.resources.auth.recuperar;

import java.util.List;

import co.gov.dian.muisca.arquitectura.general.to.IDTO;

public class DDocumento implements IDTO {

	/**
	 * 
	 */
	private static final long serialVersionUID = -8389041974361627114L;

	private String documento;
	
	private DMedioRecuperacion medioRecuperacion;
	
	
	public String getDocumento() {
		return documento;
	}

	public void setDocumento(String documento) {
		this.documento = documento;
	}

	public DMedioRecuperacion getMedioRecuperacion() {
		return medioRecuperacion;
	}

	public void setMedioRecuperacion(DMedioRecuperacion medioRecuperacion) {
		this.medioRecuperacion = medioRecuperacion;
	}
	
}
