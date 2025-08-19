package co.gov.dian.muisca.identidad.admin.rest.cuentausuario.to;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;

import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.to.nuevacuenta.DCodigoRespuestaTO;

public class DRtaCuentaUsuarioTO {
	private DCodigoRespuestaTO codigoRta = null;
	private DUsuarioCuentaTO usuariocuenta = null;

	/**
	 **/
	@JsonProperty("codigoRta")
	public DCodigoRespuestaTO getCodigoRta() {
		return codigoRta;
	}

	public void setCodigoRta(DCodigoRespuestaTO codigoRta) {
		this.codigoRta = codigoRta;
	}

	/**
	 **/
	@JsonProperty("usuariocuenta")
	public DUsuarioCuentaTO getUsuariocuenta() {
		return usuariocuenta;
	}

	public void setUsuariocuenta(DUsuarioCuentaTO usuariocuenta) {
		this.usuariocuenta = usuariocuenta;
	}

	@Override
	public boolean equals(java.lang.Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		DRtaCuentaUsuarioTO drtaCuentaUsuarioTO = (DRtaCuentaUsuarioTO) o;
		return Objects.equals(codigoRta, drtaCuentaUsuarioTO.codigoRta)
				&& Objects.equals(usuariocuenta, drtaCuentaUsuarioTO.usuariocuenta);
	}

	@Override
	public int hashCode() {
		return Objects.hash(codigoRta, usuariocuenta);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("class DRtaCuentaUsuarioTO {\n");

		sb.append("    codigoRta: ").append(toIndentedString(codigoRta)).append("\n");
		sb.append("    usuariocuenta: ").append(toIndentedString(usuariocuenta)).append("\n");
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
