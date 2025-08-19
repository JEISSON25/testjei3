/**
 * 
 */
package co.gov.dian.muisca.identidad.admin.rest.resources.ubicacion;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Collection;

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
import co.gov.dian.muisca.identidad.acciones.usuariosubicacion.DCmdAccObtenerUnidadesAdm;
import co.gov.dian.muisca.identidad.admin.rest.DRecursoIdentidadAdminBase;
import co.gov.dian.muisca.identidad.admin.rest.helper.IConstantesWebIdentidad;
import co.gov.dian.muisca.identidad.general.helper.DTokenUtil;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.to.DUnidadAdm;

/**
 * <p>
 * Title: Proyecto MUISCA
 * </p>
 * <p>
 * Company: DIAN
 * </p>
 * <p>
 * Description:
 * </p>
 * <p>
 * Copyright: Copyright (c) 2020
 * </p>
 * 18/11/2020
 * 
 * @author rsuarezc
 *
 */
public class DUnidadesAdmResourceImpl extends DRecursoIdentidadAdminBase implements IDUnidadesAdmResource {
	/**
	 * Logger
	 */
	private static Logger LOGGER = Logger.getLogger(DEstablecimientosResourceImpl.class);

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
					//
				}

				@Override
				public void checkServerTrusted(X509Certificate[] paramArrayOfX509Certificate, String paramString)
						throws CertificateException {
					//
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
					//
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
	 * Consulta las unidades administrativas
	 */
	public Representation represent() throws Exception {
		getResponse().setAccessControlAllowOrigin("*");
		Collection<DUnidadAdm> colUnidadesAdm = null;
		try {
			Integer codTipoUndAdm = null;
			//
			String codTipoUndAdmStr = getQueryValue(IConstantesWebIdentidad.PARAMETER_CODTIPO_UNDADM) != null
					? getQueryValue(IConstantesWebIdentidad.PARAMETER_CODTIPO_UNDADM).trim()
					: null;
			LOGGER.info("Consultando unidades adm para cod tipo und adm:" + codTipoUndAdmStr);
			if (codTipoUndAdmStr == null || codTipoUndAdmStr.isEmpty()) {
				LOGGER.error("No se encuentre el parametro de cod tipo und adm. " + codTipoUndAdmStr);
				definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
						"No se encuentre el parametro de cod tipo und adm. " + codTipoUndAdmStr,
						"No se encuentre el parametro de cod tipo und adm. " + codTipoUndAdmStr));
			}
			codTipoUndAdm = Integer.valueOf(codTipoUndAdmStr);
			//
			DCmdAccObtenerUnidadesAdm acc = getAccion("identidad.usuariosubicacion.DCmdAccObtenerUnidadesAdm", false);
			acc.inicializar(codTipoUndAdm);
			acc.ejecutar();

			colUnidadesAdm = acc.getColUnidadesAdm();
			if (colUnidadesAdm != null && !colUnidadesAdm.isEmpty()) {
				definirStatusRespuesta(Status.SUCCESS_OK);
				return toJsonRepresentation(colUnidadesAdm);
			} else {
				LOGGER.warn("No se encontraron unidades administrativas para el cod tipo und adm: " + codTipoUndAdm);
				throw new DExcepcion(
						"No se encontraron unidades administrativas para el cod tipo und adm: " + codTipoUndAdm,
						"No se encontraron unidades administrativas para el cod tipo und adm: " + codTipoUndAdm);
			}

		} catch (DExcepcion e) {
			LOGGER.error("Error DExcepcion,", e);
			definirStatusExcepcion(Status.SERVER_ERROR_INTERNAL);
			return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(),
					e.getMensajeDetallado(), e.getMensajeDetallado()));

		} catch (Exception e) {
			LOGGER.error("Error Exception,", e);
			definirStatusExcepcion(Status.SERVER_ERROR_INTERNAL);
			return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(),
					"Ha ocurrido un error al consultar las unidades administrativas",
					"Ha ocurrido un error al consultar las unidades administrativas"));
		}
	}

}
