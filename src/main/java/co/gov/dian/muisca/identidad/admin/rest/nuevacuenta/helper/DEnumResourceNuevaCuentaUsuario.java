package co.gov.dian.muisca.identidad.admin.rest.nuevacuenta.helper;

public enum DEnumResourceNuevaCuentaUsuario {
	NUEVA_CUENTA_USUARIO("/v2/nuevacuentausuario");

	private String route;

	private DEnumResourceNuevaCuentaUsuario(String route) {
		this.route = route;

	}

	public String getRoute() {
		return route;
	}
}
