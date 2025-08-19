package co.gov.dian.muisca.identidad.admin.rest.mfa.to;

import java.util.Date;

import co.gov.dian.muisca.arquitectura.general.to.IDTO;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRespuesta;
import co.gov.dian.muisca.inventario.acciones.api.identidad.general.to.DToken;

public class DLogAutenticacion implements IDTO {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1727777725013899817L;
	private DToken usuarioSistema;
	private DToken cliente;
	private DAuthMFA datosRequest;
	private Long idUsuario;
	private Long idUsuarioCambio;
	private String email;
	private String ip;
	private Date fechaTokenSolicitud;
	private Date fechaTokenRespuesta;
	private Date fechaSolicitudOTP;
	private Date fechaRespuestaOTP;	
	private int tipoDocCodInterno;
	private int idEstado;
	private String respuestaServicio;
	
	public DToken getUsuarioSistema() {
		return usuarioSistema;
	}
	public void setUsuarioSistema(DToken usuarioSistema) {
		this.usuarioSistema = usuarioSistema;
	}
	public DToken getCliente() {
		return cliente;
	}
	public void setCliente(DToken cliente) {
		this.cliente = cliente;
	}
	public DAuthMFA getDatosRequest() {
		return datosRequest;
	}
	public void setDatosRequest(DAuthMFA datosRequest) {
		this.datosRequest = datosRequest;
	}
	public Long getIdUsuario() {
		return idUsuario;
	}
	public void setIdUsuario(Long idUsuario) {
		this.idUsuario = idUsuario;
	}
	public Long getIdUsuarioCambio() {
		return idUsuarioCambio;
	}
	public void setIdUsuarioCambio(Long idUsuarioCambio) {
		this.idUsuarioCambio = idUsuarioCambio;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getIp() {
		return ip;
	}
	public void setIp(String ip) {
		this.ip = ip;
	}
	public Date getFechaTokenSolicitud() {
		return fechaTokenSolicitud;
	}
	public void setFechaTokenSolicitud(Date fechaTokenSolicitud) {
		this.fechaTokenSolicitud = fechaTokenSolicitud;
	}
	public Date getFechaTokenRespuesta() {
		return fechaTokenRespuesta;
	}
	public void setFechaTokenRespuesta(Date fechaTokenRespuesta) {
		this.fechaTokenRespuesta = fechaTokenRespuesta;
	}
	public Date getFechaSolicitudOTP() {
		return fechaSolicitudOTP;
	}
	public void setFechaSolicitudOTP(Date fechaSolicitudOTP) {
		this.fechaSolicitudOTP = fechaSolicitudOTP;
	}
	public Date getFechaRespuestaOTP() {
		return fechaRespuestaOTP;
	}
	public void setFechaRespuestaOTP(Date fechaRespuestaOTP) {
		this.fechaRespuestaOTP = fechaRespuestaOTP;
	}
	public int getTipoDocCodInterno() {
		return tipoDocCodInterno;
	}
	public void setTipoDocCodInterno(int tipoDocCodInterno) {
		this.tipoDocCodInterno = tipoDocCodInterno;
	}
	public int getIdEstado() {
		return idEstado;
	}
	public void setIdEstado(int idEstado) {
		this.idEstado = idEstado;
	}
	public String getRespuestaServicio() {
		return respuestaServicio;
	}
	public void setRespuestaServicio(String respuestaServicio) {
		this.respuestaServicio = respuestaServicio;
	}
		
}
