/**
 * 
 */
package co.gov.dian.muisca.identidad.admin.rest.helper.noobligadosrut;

/**
 * @author hbarraganb
 *
 */
public enum DPathServiciosEnum {
	
	RUTA_SERVICIO_ORGANIZACIONES_NO_OBLIGADAS_A_RUT("/v1/organizaciones/noobligadosrut"),
	RUTA_SERVICIO_ORGANIZACION_NO_OBLIGADA_A_RUT("/v1/organizaciones/noobligadosrut/{numero-identificacion}");
	
	private DPathServiciosEnum(String route) {
		this.route = route;
	}

	private String route;

	/**
	 * @return the route
	 */
	public String getRoute() {
		return route;
	}

	/**
	 * @param route the route to set
	 */
	public void setRoute(String route) {
		this.route = route;
	}
}
