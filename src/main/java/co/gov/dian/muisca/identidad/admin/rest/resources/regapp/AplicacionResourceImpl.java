package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.time.LocalDate;
import java.util.Optional;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.identidad.acciones.DCmdAccConsRegistroApp;
import co.gov.dian.muisca.identidad.admin.rest.helper.IConstantesWebIdentidad;
import co.gov.dian.muisca.identidad.admin.rest.util.DTokenUtil;
import co.gov.dian.muisca.identidad.general.to.DRegistroappAttTO;
import co.gov.dian.muisca.identidad.general.to.DRegistroappPKTO;
import co.gov.dian.muisca.identidad.general.to.DRegistroappTO;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.regapp.to.DApp;

public class AplicacionResourceImpl extends DRecurso implements AplicacionResource {

	private static Logger LOGGER = Logger.getLogger(AplicacionResourceImpl.class);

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

		try {
			String clientId = getAttribute(IConstantesWebIdentidad.PARAMETER_CLIENT_ID_APP);
			LOGGER.info("clientId consulta aplicacion : " + clientId);
			DRegistroappPKTO pkRegistroapp = new DRegistroappPKTO();
			pkRegistroapp.setClientId(clientId);
			
			DCmdAccConsRegistroApp accConsRegistroApp = (DCmdAccConsRegistroApp) getAccion(IConstantesWebIdentidad.CMD_CONS_REG_APP);
			accConsRegistroApp.inicializar(pkRegistroapp);
			accConsRegistroApp.ejecutar();
			DRegistroappTO aplicacion = accConsRegistroApp.getRegistroapp();
			if (aplicacion != null) {
			Optional<DRegistroappPKTO> optRegistro = Optional.ofNullable(aplicacion.getPK());
			Optional<DRegistroappAttTO> optRegistroaTT = Optional.ofNullable(aplicacion.getAtt());
			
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
		
			
				return toJsonRepresentation(dApp);
			} else {
				LOGGER.info("clientId : " + clientId);
				definirStatusExcepcion(Status.SUCCESS_NO_CONTENT);
				return toJsonRepresentation(new DRESTErrorResponse(Status.SUCCESS_NO_CONTENT.getCode(),
						IConstantesWebIdentidad.MSG_SIN_RESULTADOS, IConstantesWebIdentidad.MSG_SIN_RESULTADOS_DETALLE));
			}
		} catch (DExcepcion e) {
			LOGGER.error(e.getMensajeDetallado());
			definirStatusExcepcion(Status.SERVER_ERROR_INTERNAL);
			return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(), e.getMessage(),
					e.getMensajeDetallado()));
		} catch (Exception e) {
			LOGGER.error(e.getMessage());
			definirStatusExcepcion(Status.SERVER_ERROR_INTERNAL);
			return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(), e.getMessage(),
					"La petición no ha sido procesada con éxito"));
		}
	}

}
