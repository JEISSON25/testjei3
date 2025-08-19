package co.gov.dian.muisca.identidad.admin.rest.mfa.to;

import co.gov.dian.muisca.arquitectura.general.to.IDTO;

public class DAcuseRebicoMFA implements IDTO {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3059499429318789279L;
	private String idTransaccion;
	private String fechaRespuesta;
	private String emailEnvio;
	private boolean habilitadoMFA;
	
	public String getIdTransaccion() {
		return idTransaccion;
	}
	public void setIdTransaccion(String idTransaccion) {
		this.idTransaccion = idTransaccion;
	}
	public String getFechaRespuesta() {
		return fechaRespuesta;
	}
	public void setFechaRespuesta(String fechaRespuesta) {
		this.fechaRespuesta = fechaRespuesta;
	}
	public String getEmailEnvio() {
		return emailEnvio;
	}
	public void setEmailEnvio(String emailEnvio) {
		this.emailEnvio = emailEnvio;
	}
	public boolean isHabilitadoMFA() {
		return habilitadoMFA;
	}
	public void setHabilitadoMFA(boolean habilitadoMFA) {
		this.habilitadoMFA = habilitadoMFA;
	}	
		
}
