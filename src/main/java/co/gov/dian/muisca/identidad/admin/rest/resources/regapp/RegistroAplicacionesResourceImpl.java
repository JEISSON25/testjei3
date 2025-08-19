package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DUsuarioAttTO;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DUsuarioPKTO;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DUsuarioTO;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.web.buses.DContextoSeguridad;
import co.gov.dian.muisca.identidad.acciones.DCmdAccConsUsuarioApp;
import co.gov.dian.muisca.identidad.acciones.DCmdAccCrearRegistroApp;
import co.gov.dian.muisca.identidad.admin.rest.helper.IConstantesWebIdentidad;
import co.gov.dian.muisca.identidad.general.helper.DTokenUtil;
import co.gov.dian.muisca.identidad.general.to.DRegistroappAttTO;
import co.gov.dian.muisca.identidad.general.to.DRegistroappPKTO;
import co.gov.dian.muisca.identidad.general.to.DRegistroappTO;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.regapp.to.DApp;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.regapp.to.DEnrolamientoApp;



public class RegistroAplicacionesResourceImpl extends DRecurso implements RegistroAplicacionesResource {

	private static final String ESTADO_APP = "ACTIVO";
	private static Logger LOGGER = Logger.getLogger(RegistroAplicacionesResourceImpl.class);

	String content = DTokenUtil.propiedadesArquitectura.getProperty("CONTENT_WSO2");
	String key = DTokenUtil.propiedadesArquitectura.getProperty("KEY_WSO2");

	static {
		System.setProperty(DTokenUtil.propiedadesIdentidad.getString("LLAVE_PROPIEDAD_KEY_STORE_IDENTITY_SERVER"),
				DTokenUtil.propiedadesIdentidad.getString("VALOR_PROPIEDAD_KEY_STORE_IDENTITY_SERVER"));
		System.setProperty(DTokenUtil.propiedadesIdentidad.getString("LLAVE_PROPIEDAD_PASSW_KEY_STORE_IDENTITY_SERVER"),
				DTokenUtil.propiedadesIdentidad.getString("VALOR_PROPIEDAD_PASSW_KEY_STORE_IDENTITY_SERVER"));

		// String clientIdMuiscab2b =
		// DTokenUtil.propiedadesArquitectura.getProperty("LLAVE_CLIENT_ID_IDENTITY_SERVE_INTERN");
		// String clientSecretMuiscab2b =
		// DTokenUtil.propiedadesArquitectura.getProperty("LLAVE_CLIENT_SECRET_IDENTITY_SERVER_INTERN");
		disableSslVerification();
	}

	private static void disableSslVerification() {
		try {
			// Create a trust manager that does not validate certificate chains
			TrustManager[] trustAllCerts = new TrustManager[] { new javax.net.ssl.X509TrustManager() {
				public java.security.cert.X509Certificate[] getAcceptedIssuers() {
					return null;
				}

				@Override
				public void checkClientTrusted(X509Certificate[] paramArrayOfX509Certificate, String paramString)
						throws CertificateException {
					// TODO Auto-generated method stub

				}

				@Override
				public void checkServerTrusted(X509Certificate[] paramArrayOfX509Certificate, String paramString)
						throws CertificateException {
					// TODO Auto-generated method stub

				}
			} };

			// Install the all-trusting trust manager
			SSLContext sc = SSLContext.getInstance("SSL");
			sc.init(null, trustAllCerts, new java.security.SecureRandom());
			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

			// Create all-trusting host name verifier
			HostnameVerifier allHostsValid = new HostnameVerifier() {

				@Override
				public boolean verify(String paramString, SSLSession paramSSLSession) {
					// TODO Auto-generated method stub
					return true;
				}
			};

			// Install the all-trusting host verifier
			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		} catch (KeyManagementException e) {
			e.printStackTrace();
		}
	}

	@Override
	public Representation store(Representation rep) throws Exception {
		final String validacionNombre = "^[a-zA-Z0-9._-]*$";
		getResponse().setAccessControlAllowOrigin("*");
		DEnrolamientoApp dEnrolamientoApp = null;
		DApp dApp = null;
		DCmdAccCrearRegistroApp cmdAccCrearRegistroApp;
		try {

			DRegistroappTO dRegistroappTO = new DRegistroappTO();
			dRegistroappTO.setAtt(new DRegistroappAttTO());
			dRegistroappTO.setPK(new DRegistroappPKTO());
			 cmdAccCrearRegistroApp = (DCmdAccCrearRegistroApp) getAccion(
					IConstantesWebIdentidad.CMD_CREAR_REGIS_APP);
			// **Inicia validación de usuario autorizado para recibir token

			DUsuarioTO dUsuarioTO = new DUsuarioTO();
			dUsuarioTO.setUsuarioAtt(new DUsuarioAttTO());
			dUsuarioTO.setUsuarioPK(new DUsuarioPKTO());
			try {
				dEnrolamientoApp = fromJSON(rep.getText(), DEnrolamientoApp.class);
			} catch (Exception e) {
				LOGGER.error("La aplicación  no se registró exitosamente " + e.getMessage());
				definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
						"El registro de la aplicación no se ejecutado.",
						"Error en el registro de la aplicación, verificar datos en la petición ."));
			}

			// Valida que el usuario pertenezca a la organizacion que este registrando
			boolean valNitUsuarioOrg = validarNitReportado(dEnrolamientoApp != null ? dEnrolamientoApp.getNit() : null);
			if (dEnrolamientoApp != null && valNitUsuarioOrg && dEnrolamientoApp.getNombreAplicacion() != null
					&& !dEnrolamientoApp.getNombreAplicacion().isEmpty()
					&& dEnrolamientoApp.getNombreAplicacion().trim().matches(validacionNombre)) {
				dUsuarioTO = cargarRegistroApp(dEnrolamientoApp, dUsuarioTO, dRegistroappTO);
				cmdAccCrearRegistroApp.inicializar(dRegistroappTO);
				cmdAccCrearRegistroApp.ejecutar();
				dApp = cmdAccCrearRegistroApp.getdApp();

				LOGGER.info(" ----Ejecuta crear registro y autorización PersonaRUT: "
						+ dRegistroappTO.getAtt().getIdePersonaRut());

				// DCmdAccConsRegistroApp accConsRegistroApp = (DCmdAccConsRegistroApp)
				// getAccion(
				// IConstantesWebIdentidad.CMD_CONS_REG_APP);
				// dRegistroappTO.getPK().setClientId(dApp.getClientId());
				// dRegistroappTO.getAtt().setIdePersonaRut(dUsuarioTO.getUsuarioAtt().getIdePersonaRut());
				//
				// accConsRegistroApp.inicializar(dRegistroappTO.getPK());
				// accConsRegistroApp.ejecutar();
				LOGGER.info(
						" ----Ejecuta consulta de registro ClientId: " + dRegistroappTO.getAtt().getIdePersonaRut());
				// if(!dRegistroappTO.getAtt().getIdeOrganizacion().equals(DIAN)) {
				// dApp.setEncriptionKey(accConsRegistroApp.getRegistroapp().getAtt().getEncriptionKey().substring(0,
				// IConstantesWebIdentidad.CANTIDAD_VAL_KEY));
				// }else {
				// dApp.setEncriptionKey("");
				// }
			} else {
				definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
						"El registro de la aplicación no se ejecutado.",
						"Error en el registro de la aplicación, verificar nombre (sin espacio o caracteres especiales) y datos en la petición."));
			}

		} catch (DExcepcion d) {
			if (dEnrolamientoApp != null)
				LOGGER.error("La aplicación :" + dEnrolamientoApp.getNombreAplicacion()
						+ " No se registro exitosamente " + d.getMensajeDetallado());
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					"El registro de la aplicación no se ejecutado.",
					d.getMensajeDetallado()));
		} catch (Exception e) {
			LOGGER.error("Excepción en la aplicación :" + dEnrolamientoApp.getNombreAplicacion() + e.getMessage());
			definirStatusExcepcion(Status.SERVER_ERROR_BAD_GATEWAY);
			return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_BAD_GATEWAY.getCode(),
					"Error en el registro de la aplicación", "Error en el registro de la aplicación."));
		}

		return toJsonRepresentation(dApp);
	}

	/**
	 * Cargar To para registro de aplicación
	 * 
	 * @param dUsuarioTO
	 * @throws Exception
	 */
	public DUsuarioTO cargarRegistroApp(DEnrolamientoApp dEnrolamientoApp, DUsuarioTO dUsuarioTO,
			DRegistroappTO dRegistroappTO) throws Exception {

		// Consulta de usuario
		DCmdAccConsUsuarioApp dCmdAccConsUsuarioApp = (DCmdAccConsUsuarioApp) getAccion(
				IConstantesWebIdentidad.CMD_CONS_USUARIO_APP);
		dUsuarioTO.getUsuarioAtt().setNitOrganizacion(dEnrolamientoApp.getNit());
		dUsuarioTO.getUsuarioAtt().setValorIdent(dEnrolamientoApp.getNroDocumento());
		dCmdAccConsUsuarioApp.inicializarNroDoc(dUsuarioTO);
		dCmdAccConsUsuarioApp.ejecutar();

		dUsuarioTO = dCmdAccConsUsuarioApp.getusuario();
		// Carga datos de registro
		dRegistroappTO.setAtt(new DRegistroappAttTO());
		dRegistroappTO.getAtt().setIdePersonaRut(dUsuarioTO.getUsuarioAtt().getIdePersonaRut());
		dRegistroappTO.getAtt()
				.setIdeOrganizacion(new Long(dUsuarioTO.getUsuarioAtt().getIdeOrganizacion().toString()));
		dRegistroappTO.getAtt().setNombre(dEnrolamientoApp.getNombreAplicacion());
		dRegistroappTO.getAtt().setCodigoUsuario(dUsuarioTO.getUsuarioAtt().getCodigo());
		dRegistroappTO.getAtt().setDescripcion(dEnrolamientoApp.getDescripcion());
		dRegistroappTO.getAtt().setCallback(dEnrolamientoApp.getCallBack());
		dRegistroappTO.getAtt().setEstado(ESTADO_APP);
		dRegistroappTO.getAtt().setNitOrganizacion(new Long(dEnrolamientoApp.getNit()));
		dRegistroappTO.getAtt().setIp(dEnrolamientoApp.getIp());
		return dUsuarioTO;
	}

	/**
	 * Valida el Nit reportado
	 * 
	 * @param nitStr
	 * @return
	 */
	private boolean validarNitReportado(String nitStr) {
		boolean resultado = false;
		DContextoSeguridad miContextoSeguridad;
		try {
			if (nitStr != null) {
				Long nit = Long.valueOf(nitStr);
				miContextoSeguridad = getContextoSeguridad();
				Long nitOrganizacion = miContextoSeguridad.getNitOrganizacion();
				if (nitOrganizacion.equals(nit)) {
					resultado = true;
				} else {
					LOGGER.error(
							"Error al comparar Nit en obtener usuario sistema apps B2B, NIT diferentes. Nit Reportado: "
									+ nitStr);
				}
			}
		} catch (Exception e) {
			LOGGER.error("Error en comparar Nit en obtener usuario sistema apps B2B", e);
		}
		return resultado;
	}

}
