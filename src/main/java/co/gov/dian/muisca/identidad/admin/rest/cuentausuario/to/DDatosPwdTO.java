package co.gov.dian.muisca.identidad.admin.rest.cuentausuario.to;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DDatosPwdTO {
	private String contrasenaUsuario = null;
	private String contrasenaNuevaUsuario = null;
	private String contrasenaConfirmacionUsuario = null;

	/**
	 **/
	@JsonProperty("contrasenaUsuario")
	public String getContrasenaUsuario() {
		return contrasenaUsuario;
	}

	public void setContrasenaUsuario(String contrasenaUsuario) {
		this.contrasenaUsuario = contrasenaUsuario;
	}

	/**
	 **/
	@JsonProperty("contrasenaNuevaUsuario")
	public String getContrasenaNuevaUsuario() {
		return contrasenaNuevaUsuario;
	}

	public void setContrasenaNuevaUsuario(String contrasenaNuevaUsuario) {
		this.contrasenaNuevaUsuario = contrasenaNuevaUsuario;
	}

	/**
	 **/
	@JsonProperty("contrasenaConfirmacionUsuario")
	public String getContrasenaConfirmacionUsuario() {
		return contrasenaConfirmacionUsuario;
	}

	public void setContrasenaConfirmacionUsuario(String contrasenaConfirmacionUsuario) {
		this.contrasenaConfirmacionUsuario = contrasenaConfirmacionUsuario;
	}

	@Override
	public boolean equals(java.lang.Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		DDatosPwdTO ddatosPwdTO = (DDatosPwdTO) o;
		return Objects.equals(contrasenaUsuario, ddatosPwdTO.contrasenaUsuario)
				&& Objects.equals(contrasenaNuevaUsuario, ddatosPwdTO.contrasenaNuevaUsuario)
				&& Objects.equals(contrasenaConfirmacionUsuario, ddatosPwdTO.contrasenaConfirmacionUsuario);
	}

	@Override
	public int hashCode() {
		return Objects.hash(contrasenaUsuario, contrasenaNuevaUsuario, contrasenaConfirmacionUsuario);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("class DDatosPwdTO {\n");

		sb.append("    contrasenaUsuario: ").append(toIndentedString(contrasenaUsuario)).append("\n");
		sb.append("    contrasenaNuevaUsuario: ").append(toIndentedString(contrasenaNuevaUsuario)).append("\n");
		sb.append("    contrasenaConfirmacionUsuario: ").append(toIndentedString(contrasenaConfirmacionUsuario))
				.append("\n");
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
