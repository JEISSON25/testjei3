package co.gov.dian.muisca.identidad.admin.rest.regapp.to;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class DPersonaTO implements Serializable {

	/**
	 * Serial version
	 */
	private static final long serialVersionUID = -5786890861535136580L;
	
	private DTipoDocumentoTO tipoDocumento;
	private String numeroDocumento;
	private String primerApellido;
	private String segundoApellido;
	private String primerNombre;
	private String otrosNombres;
	@JsonIgnore
	private Boolean isContribuyente;

	public DTipoDocumentoTO getTipoDocumento() {
		return tipoDocumento;
	}

	public void setTipoDocumento(DTipoDocumentoTO tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}

	public String getNumeroDocumento() {
		return numeroDocumento;
	}

	public void setNumeroDocumento(String numeroDocumento) {
		this.numeroDocumento = numeroDocumento;
	}

	public String getPrimerApellido() {
		return primerApellido;
	}

	public void setPrimerApellido(String primerApellido) {
		this.primerApellido = primerApellido;
	}

	public String getSegundoApellido() {
		return segundoApellido;
	}

	public void setSegundoApellido(String segundoApellido) {
		this.segundoApellido = segundoApellido;
	}

	public String getPrimerNombre() {
		return primerNombre;
	}

	public void setPrimerNombre(String primerNombre) {
		this.primerNombre = primerNombre;
	}

	public String getOtrosNombres() {
		return otrosNombres;
	}

	public void setOtrosNombres(String otrosNombres) {
		this.otrosNombres = otrosNombres;
	}

	public Boolean isContribuyente() {
		return isContribuyente;
	}

	public void setContribuyente(Boolean isContribuyente) {
		this.isContribuyente = isContribuyente;
	}

	@Override
	public String toString() {
		return "DPersonaTO [tipoDocumento=" + tipoDocumento + ", numeroDocumento=" + numeroDocumento
				+ ", primerApellido=" + primerApellido + ", segundoApellido=" + segundoApellido + ", primerNombre="
				+ primerNombre + ", otrosNombres=" + otrosNombres + ", isContribuyente=" + isContribuyente + "]";
	}

}
