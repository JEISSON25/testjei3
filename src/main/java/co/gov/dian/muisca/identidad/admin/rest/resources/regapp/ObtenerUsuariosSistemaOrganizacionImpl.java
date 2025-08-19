/**
 * 
 */
package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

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
import org.restlet.ext.servlet.ServletUtils;
import org.restlet.representation.Representation;

import co.gov.dian.muisca.arquitectura.general.delegados.DBusDelegateFactory;
import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DUsuarioRolTO;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.interfaces.IDBusAccionesDelegate;
import co.gov.dian.muisca.arquitectura.interfaces.IDBusDelegateFactory;
import co.gov.dian.muisca.arquitectura.interfaces.implgenerica.comandos.DComandoAccion;
import co.gov.dian.muisca.arquitectura.web.buses.DContextoSeguridad;
import co.gov.dian.muisca.identidad.acciones.DCmdAccObtenerUsuariosSistemaOrg;
import co.gov.dian.muisca.identidad.general.excepciones.DIdentidadExcepcion;
import co.gov.dian.muisca.identidad.general.excepciones.DInvalidAuthExcepcion;
import co.gov.dian.muisca.identidad.admin.rest.helper.IConstantesWebIdentidad;
import co.gov.dian.muisca.identidad.admin.rest.regapp.to.DCodigoTipoDocumento;
import co.gov.dian.muisca.identidad.admin.rest.regapp.to.DPersonaTO;
import co.gov.dian.muisca.identidad.admin.rest.regapp.to.DTipoDocumentoTO;
import co.gov.dian.muisca.identidad.admin.rest.util.DTokenUtil;

/**
 * @author rsuarezc
 *
 */
public class ObtenerUsuariosSistemaOrganizacionImpl extends DRecurso implements ObtenerUsuariosSistemaOrganizacion {

	private static Logger LOGGER = Logger.getLogger(ObtenerUsuariosSistemaOrganizacionImpl.class);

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

	@Override
	public Representation obtenerUsuariosSistemaOrg() throws Exception {
		getResponse().setAccessControlAllowOrigin("*");
		String nitStr = getQueryValue(IConstantesWebIdentidad.PARAMETER_NIT) != null
				? getQueryValue(IConstantesWebIdentidad.PARAMETER_NIT).trim()
				: null;
		String ip = ServletUtils.getRequest(getRequest()).getRemoteAddr();
		//
		try {
			if (nitStr != null) {
				Long nit = Long.valueOf(nitStr);
				//
				DCmdAccObtenerUsuariosSistemaOrg cmdObtUsu = getAccion("identidad.DCmdAccObtenerUsuariosSistemaOrg",
						false);
				cmdObtUsu.inicializarConsultaPorNitAppB2B(nit, ip);
				cmdObtUsu.ejecutar();
				Collection<DUsuarioRolTO> colUsuarios = cmdObtUsu.getColUsuarios();
				if (colUsuarios != null && !colUsuarios.isEmpty()) {
					DUsuarioRolTO usuarioRolTO = colUsuarios.iterator().next();
					//
					DPersonaTO usuSistemaTO = new DPersonaTO();
					//
					DTipoDocumentoTO tipoDocumento = new DTipoDocumentoTO();
					tipoDocumento.setCodigo(DCodigoTipoDocumento.US);
					//
					usuSistemaTO.setTipoDocumento(tipoDocumento);
					usuSistemaTO.setNumeroDocumento(usuarioRolTO.getUsuarioRolAtt().getNumIdentVigente());
					usuSistemaTO.setPrimerApellido(usuarioRolTO.getUsuarioRolAtt().getPrimerAppellido());
					usuSistemaTO.setSegundoApellido(usuarioRolTO.getUsuarioRolAtt().getSegundoApellido());
					usuSistemaTO.setPrimerNombre(usuarioRolTO.getUsuarioRolAtt().getPrimerNombre());
					usuSistemaTO.setOtrosNombres(usuarioRolTO.getUsuarioRolAtt().getOtrosNombres());

					return toJsonRepresentation(usuSistemaTO);
				} else {
					LOGGER.error("No hay datos de usuarios de sistema apps . " + nitStr);
					throw new DIdentidadExcepcion(IConstantesWebIdentidad.MSG_DATOS_USUARIOAPPS,
							IConstantesWebIdentidad.MSG_DATOS_INVALIDOS_USUARIOAPPS);
				}

			} else {
				LOGGER.error("Nit no válido . " + nitStr);
				throw new DIdentidadExcepcion(IConstantesWebIdentidad.MSG_DATOS_USUARIOAPPS,
						IConstantesWebIdentidad.MSG_DATOS_INVALIDOS_USUARIOAPPS);
			}
		} catch (DInvalidAuthExcepcion d) {// Es un no autorizado desde validaciones iniciales y con BD
			LOGGER.error("Error en datos de autenticación . " + nitStr + ip + d);

			definirStatusExcepcion(Status.CLIENT_ERROR_UNAUTHORIZED);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_UNAUTHORIZED.getCode(),
					d.getMessage(), d.getMensajeDetallado()));
		} catch (DExcepcion d) {
			LOGGER.error("Error token DException. " + nitStr + ip + d);

			definirStatusExcepcion(Status.SERVER_ERROR_INTERNAL);
			return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(),
					(d.getMessage() != null ? d.getMessage() : "Error Interno del servidor").toString(),
					d.getMensajeDetallado() != null ? d.getMensajeDetallado() : "Error en la obtencion usuario apps"));
		} catch (Exception e) {
			LOGGER.error("Error token Exception . " + nitStr + ip + e);

			definirStatusExcepcion(Status.SERVER_ERROR_INTERNAL);
			return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(),
					"Error al obtener datos usuario sistema", e.getMessage()));
		}

	}

	/**
	 * Metodo que permite obtener un comando de Accion
	 * 
	 * @param nombreComando   el nombre del comando a obtener
	 * @param esTransaccional indica si el comando se obtiene en un contexto
	 *                        transaccional
	 * @return El objeto del comando invocado
	 * @throws DExcepcion
	 */
	@SuppressWarnings("unchecked")
	protected <T extends DComandoAccion> T getAccion(String nombreComando, boolean esTransaccional) throws DExcepcion {
		T miComando;
		IDBusDelegateFactory fac = DBusDelegateFactory.getInstance();

		try {
			IDBusAccionesDelegate miDelegado = fac.getDelegadoAcciones(nombreComando);
			DContextoSeguridad miContextoSeguridad = getContextoSeguridad();
			miDelegado.setContextoSeguridad(miContextoSeguridad);
			miComando = (T) miDelegado.getComando(nombreComando, esTransaccional);
			miComando.addEmisorComando(this.getNombreCmdProtector());
		} catch (DExcepcion ex) {
			LOGGER.error("Error..getAccion", ex);
			throw ex;
		} catch (Exception ex) {
			LOGGER.error("Error..getAccion", ex);
			throw new DExcepcion(ex);
		}

		return miComando;
	}

}
