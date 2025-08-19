package co.gov.dian.muisca.identidad.admin.rest.mfa.to;

import co.gov.dian.muisca.arquitectura.general.to.IDTO;

public class DAuthMFA implements IDTO {

	/**
	 * 
	 */
	private static final long serialVersionUID = -3135725172780518607L;
	private int tipoAutenticacion;
    private String tipoDocumento;
    private String numeroDocumento;
    private String claveAcceso;
    private int numeroOrganizacion;
    private String idRequest;
    private String fechaSolicitud;
    
	public int getTipoAutenticacion() {
		return tipoAutenticacion;
	}
	public void setTipoAutenticacion(int tipoAutenticacion) {
		this.tipoAutenticacion = tipoAutenticacion;
	}
	public String getTipoDocumento() {
		return tipoDocumento;
	}
	public void setTipoDocumento(String tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}
	public String getNumeroDocumento() {
		return numeroDocumento;
	}
	public void setNumeroDocumento(String numeroDocumento) {
		this.numeroDocumento = numeroDocumento;
	}
	public String getClaveAcceso() {
		return claveAcceso;
	}
	public void setClaveAcceso(String claveAcceso) {
		this.claveAcceso = claveAcceso;
	}
	public int getNumeroOrganizacion() {
		return numeroOrganizacion;
	}
	public void setNumeroOrganizacion(int numeroOrganizacion) {
		this.numeroOrganizacion = numeroOrganizacion;
	}
	public String getIdRequest() {
		return idRequest;
	}
	public void setIdRequest(String idRequest) {
		this.idRequest = idRequest;
	}
	public String getFechaSolicitud() {
		return fechaSolicitud;
	}
	public void setFechaSolicitud(String fechaSolicitud) {
		this.fechaSolicitud = fechaSolicitud;
	}         
      
}
