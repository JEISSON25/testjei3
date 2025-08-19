package co.gov.dian.muisca.identidad.admin.rest.cuentausuario.to;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DPersonaTO {
	private String tipoDocumento = null;
	private String numDocumento = null;
	private String fechaExpedicionDoc = null;

	/**
	 **/
	@JsonProperty("tipoDocumento")
	public String getTipoDocumento() {
		return tipoDocumento;
	}

	public void setTipoDocumento(String tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}

	/**
	 **/
	@JsonProperty("numDocumento")
	public String getNumDocumento() {
		return numDocumento;
	}

	public void setNumDocumento(String numDocumento) {
		this.numDocumento = numDocumento;
	}

	/**
	 **/
	@JsonProperty("fechaExpedicionDoc")
	public String getFechaExpedicionDoc() {
		return fechaExpedicionDoc;
	}

	public void setFechaExpedicionDoc(String fechaExpedicionDoc) {
		this.fechaExpedicionDoc = fechaExpedicionDoc;
	}

	@Override
	public boolean equals(java.lang.Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		DPersonaTO dpersonaTO = (DPersonaTO) o;
		return Objects.equals(tipoDocumento, dpersonaTO.tipoDocumento)
				&& Objects.equals(numDocumento, dpersonaTO.numDocumento)
				&& Objects.equals(fechaExpedicionDoc, dpersonaTO.fechaExpedicionDoc);
	}

	@Override
	public int hashCode() {
		return Objects.hash(tipoDocumento, numDocumento, fechaExpedicionDoc);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("class DPersonaTO {\n");

		sb.append("    tipoDocumento: ").append(toIndentedString(tipoDocumento)).append("\n");
		sb.append("    numDocumento: ").append(toIndentedString(numDocumento)).append("\n");
		sb.append("    fechaExpedicionDoc: ").append(toIndentedString(fechaExpedicionDoc)).append("\n");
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
