package co.gov.dian.muisca.identidad.admin.rest.resources.auth.recuperar;

import java.util.List;

import co.gov.dian.muisca.arquitectura.general.to.IDTO;

public class DRespuestaEnvioOpt implements IDTO {

	/**
	 * 
	 */
	private static final long serialVersionUID = -8389041974361627114L;

	private String status;
	private String mensaje;

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getMensaje() {
		return mensaje;
	}

	public void setMensaje(String mensaje) {
		this.mensaje = mensaje;
	}

	@Override
	public String toString() {
		String string= "DRespuestaEnvioOpt [status=" + status + ", mensaje=" + mensaje+"]";
				return string;
	}
	
}
