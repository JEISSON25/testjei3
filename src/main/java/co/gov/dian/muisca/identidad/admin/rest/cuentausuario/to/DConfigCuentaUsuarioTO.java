package co.gov.dian.muisca.identidad.admin.rest.cuentausuario.to;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DConfigCuentaUsuarioTO {
	private DOperCtaUsuarioTO operacion = null;
	private DUsuarioCuentaTO usuariocuenta = null;
	private String otp;
	/**
	 **/
	@JsonProperty("operacion")
	public DOperCtaUsuarioTO getOperacion() {
		return operacion;
	}

	public void setOperacion(DOperCtaUsuarioTO operacion) {
		this.operacion = operacion;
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
		DConfigCuentaUsuarioTO dconfigCuentaUsuarioTO = (DConfigCuentaUsuarioTO) o;
		return Objects.equals(operacion, dconfigCuentaUsuarioTO.operacion)
				&& Objects.equals(usuariocuenta, dconfigCuentaUsuarioTO.usuariocuenta);
	}

	@Override
	public int hashCode() {
		return Objects.hash(operacion, usuariocuenta);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("class DConfigCuentaUsuarioTO {\n");

		sb.append("    operacion: ").append(toIndentedString(operacion)).append("\n");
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

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}
	
}
