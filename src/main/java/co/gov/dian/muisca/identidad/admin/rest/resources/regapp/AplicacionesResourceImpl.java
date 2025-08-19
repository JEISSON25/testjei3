package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;



import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRespuesta;
import co.gov.dian.muisca.arquitectura.web.buses.DContextoSeguridad;
import co.gov.dian.muisca.identidad.acciones.DCmdAccActRegistroApp;
import co.gov.dian.muisca.identidad.acciones.DCmdAccConsRegistroApp;
import co.gov.dian.muisca.identidad.admin.rest.helper.IConstantesWebIdentidad;
import co.gov.dian.muisca.identidad.general.helper.DTokenUtil;
import co.gov.dian.muisca.identidad.general.to.DRegistroappAttTO;
import co.gov.dian.muisca.identidad.general.to.DRegistroappPKTO;
import co.gov.dian.muisca.identidad.general.to.DRegistroappTO;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.regapp.to.DApp;


public class AplicacionesResourceImpl extends DRecurso implements AplicacionesResource {

	private static Logger LOGGER = Logger.getLogger(AplicacionesResourceImpl.class);

	static {
		System.setProperty(DTokenUtil.propiedadesIdentidad.getString("LLAVE_PROPIEDAD_KEY_STORE_IDENTITY_SERVER"),
				DTokenUtil.propiedadesIdentidad.getString("VALOR_PROPIEDAD_KEY_STORE_IDENTITY_SERVER"));
		System.setProperty(DTokenUtil.propiedadesIdentidad.getString("LLAVE_PROPIEDAD_PASSW_KEY_STORE_IDENTITY_SERVER"),
				DTokenUtil.propiedadesIdentidad.getString("VALOR_PROPIEDAD_PASSW_KEY_STORE_IDENTITY_SERVER"));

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

	/**
	 * Consulta las aplicaciones para una organización epecífica
	 */
	public Representation represent() throws Exception {
		getResponse().setAccessControlAllowOrigin("*");
		List<DApp> aplicaciones;
		try {
			DContextoSeguridad miContextoSeguridad = getContextoSeguridad();
			if (miContextoSeguridad.getOrganizacion() != 0) {
				DRegistroappAttTO attTO = new DRegistroappAttTO((long) miContextoSeguridad.getOrganizacion());
				DCmdAccConsRegistroApp accConsRegistroApp = (DCmdAccConsRegistroApp) getAccion(
						IConstantesWebIdentidad.CMD_CONS_REG_APP);
				accConsRegistroApp.inicializar(attTO);
				accConsRegistroApp.ejecutar();
				List<co.gov.dian.muisca.identidad.general.to.DRegistroappTO> registrosAppregistros = accConsRegistroApp
						.getRegistrosApp();
				if (accConsRegistroApp.isOk()) {
					aplicaciones = new ArrayList<>();
					if (registrosAppregistros != null && registrosAppregistros.isEmpty()) {
						definirStatusExcepcion(Status.SUCCESS_NO_CONTENT);
						return toJsonRepresentation(new DRESTErrorResponse(Status.SUCCESS_NO_CONTENT.getCode(),
								IConstantesWebIdentidad.MSG_SIN_RESULTADOS.toString(),
								IConstantesWebIdentidad.MSG_SIN_RESULTADOS_DETALLE));
					}

					Consumer<DRegistroappTO> carga = c -> {
						Optional<DRegistroappPKTO> optRegistro = Optional.ofNullable(c.getPK());
						Optional<DRegistroappAttTO> optRegistroaTT = Optional.ofNullable(c.getAtt());

						DApp dApp = new DApp();
						dApp.setClientId(optRegistro.isPresent() ? optRegistro.get().getClientId() : "");
						dApp.setClientSecret(optRegistroaTT.isPresent() ? optRegistroaTT.get().getClientSecret() : "");
						dApp.setNombre(optRegistroaTT.isPresent() ? optRegistroaTT.get().getNombre() : "");

						LocalDate fechaInicialStampa = optRegistroaTT.isPresent()
								? optRegistroaTT.get().getFecDesde().toLocalDateTime().toLocalDate()
								: null;
						LocalDate fechaFinalStampa = optRegistroaTT.isPresent()
								? optRegistroaTT.get().getFecHasta().toLocalDateTime().toLocalDate()
								: null;
						dApp.setFechaFinal(fechaFinalStampa.toString());
						dApp.setEstado(optRegistroaTT.isPresent() ? optRegistroaTT.get().getEstado() : "");
						dApp.setEncriptionKey(
								optRegistroaTT.isPresent() ? optRegistroaTT.get().getEncriptionKey() : "");
						dApp.setDescripcion(optRegistroaTT.isPresent() ? optRegistroaTT.get().getDescripcion() : "");
						dApp.setIp(optRegistroaTT.isPresent() ? optRegistroaTT.get().getIp() : "");
						dApp.setCallBack(optRegistroaTT.isPresent() ? optRegistroaTT.get().getCallback() : "");
						dApp.setPrivateKeyDian(
								optRegistroaTT.isPresent() ? optRegistroaTT.get().getPrivateKeyDian() : "");
						dApp.setPublicKeyOrg(
								optRegistroaTT.isPresent() ? optRegistroaTT.get().getPublicKeyOrg() : "");
						dApp.setPublicKeyDian(
								optRegistroaTT.isPresent() ? optRegistroaTT.get().getPublicKeyDian() : "");
						dApp.setFechaInicial(fechaInicialStampa.toString());
						aplicaciones.add(dApp);
					};
					registrosAppregistros.forEach(carga);
					return toJsonRepresentation(aplicaciones);
				} else {
					definirStatusExcepcion(Status.CLIENT_ERROR_UNAUTHORIZED);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_UNAUTHORIZED.getCode(),
							IConstantesWebIdentidad.MSG_DATOS_AUTENTICA, IConstantesWebIdentidad.MSG_DATOS_INVALIDOS));
				}

			}
		} catch (DExcepcion e) {
			LOGGER.error(e);
			definirStatusExcepcion(Status.CLIENT_ERROR_UNAUTHORIZED);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_UNAUTHORIZED.getCode(),
					IConstantesWebIdentidad.MSG_DATOS_AUTENTICA, IConstantesWebIdentidad.MSG_DATOS_INVALIDOS));

		} catch (Exception e) {
			LOGGER.error(e);
			definirStatusExcepcion(Status.CLIENT_ERROR_UNAUTHORIZED);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_UNAUTHORIZED.getCode(),
					IConstantesWebIdentidad.MSG_DATOS_AUTENTICA, IConstantesWebIdentidad.MSG_DATOS_INVALIDOS));
		}

		return null;
	}

	public Representation store(Representation rep) throws Exception {

		try {
			DApp dApp;
			DCmdAccActRegistroApp accActRegistroApp;
			try {
				dApp = fromJSON(rep.getText(), DApp.class);

			} catch (Exception e) {
				LOGGER.error(e);
				definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);

				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
						IConstantesWebIdentidad.MSG_PARAM_OPER_FALL,
						"Formato de Objeto no válido. Error al ejecutar la actualización de aplicación."));
			}
			// Se consulta la aplicacion existente atada al clienteId enviado
			DRegistroappPKTO pkRegistroappQuery = new DRegistroappPKTO();
			pkRegistroappQuery.setClientId(dApp.getClientId());
			//
			DCmdAccConsRegistroApp accConsRegistroApp = (DCmdAccConsRegistroApp) getAccion(
					IConstantesWebIdentidad.CMD_CONS_REG_APP);
			accConsRegistroApp.inicializar(pkRegistroappQuery);
			accConsRegistroApp.ejecutar();
			DRegistroappTO registroappExist = accConsRegistroApp.getRegistroapp();
			// Se valida si el NIT y/o Organizacion a actualizar es el mismo NIT y/o
			// organizacion de quien esta Logueado
			if (validarOrgReportada(registroappExist)) {
				//
				String clientIdPeticion = getClientIdFromHeader();
				LOGGER.info("ClientId: " + clientIdPeticion);
				DRegistroappTO toRegistroapp = new DRegistroappTO();
				toRegistroapp.setAtt(new DRegistroappAttTO());
				toRegistroapp.setPK(new DRegistroappPKTO());
				toRegistroapp.getAtt().setCallback(dApp.getCallBack());
				toRegistroapp.getAtt().setNombre(dApp.getNombre());
				toRegistroapp.getAtt().setDescripcion(dApp.getDescripcion());
				toRegistroapp.getAtt().setIp(dApp.getIp());
				toRegistroapp.getAtt().setPublicKeyOrg(dApp.getPublicKeyOrg());
				// toRegistroapp.getPK().setClientId(clientIdPeticion);
				toRegistroapp.getPK().setClientId(dApp.getClientId());
				toRegistroapp.getAtt().setEstado(dApp.getEstado());
				// Se modifica el registro
				accActRegistroApp = (DCmdAccActRegistroApp) getAccion("identidad.DCmdAccActRegistroApp");
				accActRegistroApp.inicializar(toRegistroapp);
				accActRegistroApp.ejecutar();

				return toJsonRepresentation(new DRespuesta(200, "El registro se ha modificado correctamente"));
			} else {
				throw new DExcepcion("ERROR",
						"El nit de la organziacion a modificiar es diferente de quien esta Logueado");
			}
		} catch (DExcepcion e) {
			LOGGER.error(e);
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);

			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					IConstantesWebIdentidad.MSG_PARAM_OPER_FALL, "Error al ejecutar la actualización de aplicación"));

		} catch (Exception e) {
			LOGGER.error(e);
			if (e.getCause() instanceof UnrecognizedPropertyException) {
				definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
						"Error al ejecutar la actualización de aplicación",
						IConstantesWebIdentidad.MSG_DATOS_INVALIDOS));
			}

			definirStatusExcepcion(Status.CLIENT_ERROR_UNAUTHORIZED);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_UNAUTHORIZED.getCode(),
					IConstantesWebIdentidad.MSG_DATOS_AUTENTICA, IConstantesWebIdentidad.MSG_DATOS_INVALIDOS));
		}

	}
	
	/**
	 * Valida el Nit reportado
	 * 
	 * @param nitStr
	 * @return
	 * @throws DExcepcion
	 */
	private boolean validarOrgReportada(DRegistroappTO registroappExist) throws DExcepcion {
		boolean resultado = false;
		DContextoSeguridad miContextoSeguridad;
		try {
			if (registroappExist != null && registroappExist.getAtt() != null
					&& registroappExist.getAtt().getIdeOrganizacion() != null) {
				Long ideOrganizacionApp = registroappExist.getAtt().getIdeOrganizacion();
				miContextoSeguridad = getContextoSeguridad();
				Integer ideOrganizacion = Integer.valueOf(miContextoSeguridad.getOrganizacion());
				if (ideOrganizacion.equals(Integer.valueOf(ideOrganizacionApp.intValue()))) {
					resultado = true;
				} else {
					LOGGER.error(
							"Error al comparar Nit en obtener usuario sistema apps B2B, NIT diferentes. ide organizacion: "
									+ ideOrganizacionApp);
				}
			}
		} catch (Exception e) {
			LOGGER.error("Error en comparar Nit en obtener usuario sistema apps B2B", e);
			throw new DExcepcion("ERROR", "El nit de la organziacion a modificiar es diferente de quien esta Logueado");
		}
		return resultado;
	}

}
