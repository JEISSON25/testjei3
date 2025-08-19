package co.gov.dian.muisca.identidad.admin.rest.cuentausuario.to;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DUsuarioCuentaTO {
	private String id = null;
	private String esFuncionario = null;
	private DDatosPwdTO datosPwd = null;
	private String codUsuario = null;
	private String estado = null;
	private String tieneCertificado = null;
	private String fecExpiracion = null;
	private DPersonaTO persona = null;
	private String cuentacorreo = null;

	/**
	 **/
	@JsonProperty("id")
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	/**
	 **/
	@JsonProperty("esFuncionario")
	public String getEsFuncionario() {
		return esFuncionario;
	}

	public void setEsFuncionario(String esFuncionario) {
		this.esFuncionario = esFuncionario;
	}

	/**
	 **/
	@JsonProperty("datosPwd")
	public DDatosPwdTO getDatosPwd() {
		return datosPwd;
	}

	public void setDatosPwd(DDatosPwdTO datosPwd) {
		this.datosPwd = datosPwd;
	}

	/**
	 **/
	@JsonProperty("codUsuario")
	public String getCodUsuario() {
		return codUsuario;
	}

	public void setCodUsuario(String codUsuario) {
		this.codUsuario = codUsuario;
	}

	/**
	 **/
	@JsonProperty("estado")
	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	/**
	 **/
	@JsonProperty("tieneCertificado")
	public String getTieneCertificado() {
		return tieneCertificado;
	}

	public void setTieneCertificado(String tieneCertificado) {
		this.tieneCertificado = tieneCertificado;
	}

	/**
	 **/
	@JsonProperty("fecExpiracion")
	public String getFecExpiracion() {
		return fecExpiracion;
	}

	public void setFecExpiracion(String fecExpiracion) {
		this.fecExpiracion = fecExpiracion;
	}

	/**
	 **/
	@JsonProperty("persona")
	public DPersonaTO getPersona() {
		return persona;
	}

	public void setPersona(DPersonaTO persona) {
		this.persona = persona;
	}

	/**
	 **/
	@JsonProperty("cuentacorreo")
	public String getCuentacorreo() {
		return cuentacorreo;
	}

	public void setCuentacorreo(String cuentacorreo) {
		this.cuentacorreo = cuentacorreo;
	}

	@Override
	public boolean equals(java.lang.Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		DUsuarioCuentaTO dusuarioCuentaTO = (DUsuarioCuentaTO) o;
		return Objects.equals(id, dusuarioCuentaTO.id) && Objects.equals(esFuncionario, dusuarioCuentaTO.esFuncionario)
				&& Objects.equals(datosPwd, dusuarioCuentaTO.datosPwd)
				&& Objects.equals(codUsuario, dusuarioCuentaTO.codUsuario)
				&& Objects.equals(estado, dusuarioCuentaTO.estado)
				&& Objects.equals(tieneCertificado, dusuarioCuentaTO.tieneCertificado)
				&& Objects.equals(fecExpiracion, dusuarioCuentaTO.fecExpiracion)
				&& Objects.equals(persona, dusuarioCuentaTO.persona)
				&& Objects.equals(cuentacorreo, dusuarioCuentaTO.cuentacorreo);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, esFuncionario, datosPwd, codUsuario, estado, tieneCertificado, fecExpiracion, persona,
				cuentacorreo);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("class DUsuarioCuentaTO {\n");

		sb.append("    id: ").append(toIndentedString(id)).append("\n");
		sb.append("    esFuncionario: ").append(toIndentedString(esFuncionario)).append("\n");
		sb.append("    datosPwd: ").append(toIndentedString(datosPwd)).append("\n");
		sb.append("    codUsuario: ").append(toIndentedString(codUsuario)).append("\n");
		sb.append("    estado: ").append(toIndentedString(estado)).append("\n");
		sb.append("    tieneCertificado: ").append(toIndentedString(tieneCertificado)).append("\n");
		sb.append("    fecExpiracion: ").append(toIndentedString(fecExpiracion)).append("\n");
		sb.append("    persona: ").append(toIndentedString(persona)).append("\n");
		sb.append("    cuentacorreo: ").append(toIndentedString(cuentacorreo)).append("\n");
		sb.append("}");
		return sb.toString();
	}

	/**
	 * Convert the given object to string with each line indented by 4 spaces
	 * (except the first line).
	 */
	private String toIndentedString(java.lang.Object o) {
		if (o == null) {
			return "null";
		}
		return o.toString().replace("\n", "\n    ");
	}
}
