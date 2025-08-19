package co.gov.dian.muisca.identidad.admin.rest.cuentausuario.to;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DOperCtaUsuarioTO {
	private String codigo = null;
	private String nombre = null;

	/**
	 **/
	@JsonProperty("codigo")
	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	/**
	 **/
	@JsonProperty("nombre")
	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	@Override
	public boolean equals(java.lang.Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		DOperCtaUsuarioTO doperCtaUsuarioTO = (DOperCtaUsuarioTO) o;
		return Objects.equals(codigo, doperCtaUsuarioTO.codigo) && Objects.equals(nombre, doperCtaUsuarioTO.nombre);
	}

	@Override
	public int hashCode() {
		return Objects.hash(codigo, nombre);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("class DOperCtaUsuarioTO {\n");

		sb.append("    codigo: ").append(toIndentedString(codigo)).append("\n");
		sb.append("    nombre: ").append(toIndentedString(nombre)).append("\n");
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
