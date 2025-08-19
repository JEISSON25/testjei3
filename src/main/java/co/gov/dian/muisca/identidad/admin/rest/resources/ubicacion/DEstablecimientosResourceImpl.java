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
import co.gov.dian.muisca.arquitectura.web.buses.DContextoSeguridad;
import co.gov.dian.muisca.identidad.acciones.usuariosubicacion.DCmdAccObtenerEstablecimientosOrg;
import co.gov.dian.muisca.identidad.admin.rest.DRecursoIdentidadAdminBase;
import co.gov.dian.muisca.identidad.admin.rest.helper.IConstantesWebIdentidad;
import co.gov.dian.muisca.identidad.general.helper.DTokenUtil;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.to.DEstablecimiento;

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
public class DEstablecimientosResourceImpl extends DRecursoIdentidadAdminBase implements IDEstablecimientosResource {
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
	 * Consulta los establecimientos de la organizacion para ese tipo de
	 * organizacion
	 */
	public Representation represent() throws Exception {
		getResponse().setAccessControlAllowOrigin("*");
		Collection<DEstablecimiento> colEstablecimientosOrg = null;
		try {
			DContextoSeguridad miContextoSeguridad = getContextoSeguridad();
			Long nit = null;
			Integer tipoOrganizacion = null;
			//
			Long nitCtx = (miContextoSeguridad.getNitOrganizacion() != null) ? miContextoSeguridad.getNitOrganizacion()
					: miContextoSeguridad.getNitUsuario();
			//
			String nitStr = getQueryValue(IConstantesWebIdentidad.PARAMETER_NIT) != null
					? getQueryValue(IConstantesWebIdentidad.PARAMETER_NIT).trim()
					: null;
			String tipoOrgStr = getQueryValue(IConstantesWebIdentidad.PARAMETER_TIPO_ORGANIZACION) != null
					? getQueryValue(IConstantesWebIdentidad.PARAMETER_TIPO_ORGANIZACION).trim()
					: null;
			LOGGER.info("Verificando Nits, Nit contexto seg:" + nitCtx + " Nit query param:" + nitStr + " tipoOrg:"
					+ tipoOrgStr);
			if (nitStr != null) {
				nit = Long.valueOf(nitStr);
				if (!nitCtx.equals(nit)) {
					LOGGER.error("No es permitido consultar el NIT: " + nit);
					throw new DExcepcion("No es permitido consultar el NIT: " + nit,
							"No es permitido consultar el NIT: " + nit);
				}
			} else {
				nit = nitCtx;
			}
			if (tipoOrgStr != null) {
				tipoOrganizacion = Integer.valueOf(tipoOrgStr);
			}
			//
			DCmdAccObtenerEstablecimientosOrg acc = getAccion("identidad.usuariosubicacion.DCmdAccObtenerEstablecimientosOrg", false);
			acc.inicializar(nit, tipoOrganizacion);
			acc.ejecutar();

			colEstablecimientosOrg = acc.getColEstablecimientosOrg();
			if (colEstablecimientosOrg != null && !colEstablecimientosOrg.isEmpty()) {
				definirStatusRespuesta(Status.SUCCESS_OK);
				return toJsonRepresentation(colEstablecimientosOrg);
			} else {
				LOGGER.warn("No se encontraron establecimientos asociados a la organizacion " + nit);
				throw new DExcepcion("No se encontraron establecimientos asociados a la organizacion " + nit,
						"No se encontraron establecimientos asociados a la organizacion " + nit);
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
					"Ha ocurrido un error al consultar los establecimientos de la organizacion",
					"Ha ocurrido un error al consultar los establecimientos de la organizacion"));
		}
	}
}
