package co.gov.dian.muisca.identidad.admin.rest.mfa.to;

import co.gov.dian.muisca.arquitectura.general.to.IDTO;

public class DConsumirMFA implements IDTO {
		
	/**
	 * 
	 */
	private static final long serialVersionUID = -5957706133615349513L;
	private String idTransaccion;
	private String codigoOTP;
	private String fechaSolicitud;
	
	public String getIdTransaccion() {
		return idTransaccion;
	}
	public void setIdTransaccion(String idTransacción) {
		this.idTransaccion = idTransacción;
	}
	public String getCodigoOTP() {
		return codigoOTP;
	}
	public void setCodigoOTP(String codigoOTP) {
		this.codigoOTP = codigoOTP;
	}
	public String getFechaSolicitud() {
		return fechaSolicitud;
	}
	public void setFechaSolicitud(String fechaSolicitud) {
		this.fechaSolicitud = fechaSolicitud;
	}	
    
}
