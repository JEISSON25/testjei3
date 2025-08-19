package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Collection;
import java.util.stream.Collectors;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;

import org.restlet.data.CharacterSet;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.identidad.acciones.administracion.DCmdAccGestionAplicaciones;
import co.gov.dian.muisca.identidad.admin.rest.helper.IConstantesWebIdentidad;
import co.gov.dian.muisca.identidad.admin.rest.util.DMapeador;
import co.gov.dian.muisca.identidad.admin.rest.util.DValidadorRol;
import co.gov.dian.muisca.identidad.general.administracion.to.DAplicacionesPKTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DAplicacionesTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DRegistroappTO;
import co.gov.dian.muisca.identidad.general.helper.DTokenUtil;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.regapp.to.DRegistroAplicacion;
import co.gov.dian.muisca.rut.general.to.DRegistroRutTO;

public class RegistroAdministradorAplicacionesResourceImpl extends DRecurso implements RegistroAdministradorAplicacionesResource {

	String content = DTokenUtil.propiedadesArquitectura.getProperty("CONTENT_WSO2");
	String key = DTokenUtil.propiedadesArquitectura.getProperty("KEY_WSO2");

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
	public Representation consultarAplicacionPorNit() throws Exception{		
		
		try {
			if(!DValidadorRol.validarRolUsuario(IConstantesWebIdentidad.PARAM_ROLES_REGISTRO_APP, getContextoSeguridad())) {
				definirStatusExcepcion(Status.CLIENT_ERROR_FORBIDDEN);
				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_FORBIDDEN.getCode(),
						IConstantesWebIdentidad.MSG_ERROR_PRIVILEGIO, 
						IConstantesWebIdentidad.MSG_ERROR_DETALLE_PRIVILEGIO));
			}
		}catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					e.getMessage(),IConstantesWebIdentidad.MSG_ERROR_NO_CONTEXTO_SEGURIDAD));
		}
		
		Long nit;		
		try {
			nit = Long.parseLong(getAttribute("nit"));			
		}catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					IConstantesWebIdentidad.MSG_ERROR_FORMATO_NIT,
					IConstantesWebIdentidad.MSG_ERROR_DETALLE_FORMATO_NIT));
		}
		
		if(!DValidadorRol.validarNit(nit, getContextoSeguridad())) {
			definirStatusExcepcion(Status.CLIENT_ERROR_FORBIDDEN);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_FORBIDDEN.getCode(),
					IConstantesWebIdentidad.MSG_ERROR_PRIVILEGIO,
					IConstantesWebIdentidad.MSG_ERROR_DETALLE_PRIVILEGIO));
		}
		
		DCmdAccGestionAplicaciones accion = (DCmdAccGestionAplicaciones)getAccion(IConstantesWebIdentidad.CMD_GESTION_APLICACIONES);
		try {
			accion.inicializarConsultaRegistroAplicaciones(nit);
		} catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					IConstantesWebIdentidad.MSG_PARAM_OPER_FALL,
					"Formato de NIT no válido. Error al ejecutar la consulta de aplicación."));
		}
		
		try {
			accion.ejecutar();
		}catch(DExcepcion e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					e.getMessage(), e.getMensajeDetallado()));
		}
		
		Collection<DRegistroappTO> registros = accion.getRegistrosAppTO();
		
		if(registros==null || registros.isEmpty()) {
			definirStatusRespuesta(Status.SUCCESS_NO_CONTENT);
		}
		
		
		return toJsonRepresentation(registros.stream().map(registro->{			
			DRegistroAplicacion regApp = DMapeador.mapearRegToReg(registro);
			regApp.setNitTercero(nit);
			
			DAplicacionesPKTO pk = new DAplicacionesPKTO();
			pk.setIdeAplicacion(registro.getAtt().getIdeAplicacion());
			DAplicacionesTO app = new DAplicacionesTO(pk, null);
			accion.inicializarConsultaAplicacionGestion(app);
			try{
				accion.ejecutar();
				app = accion.getAplicacionTO();
				regApp.setNombreApp(app.getAtt().getNomAplicacion());
			}catch(DExcepcion e) {
				
			}
			
			accion.inicializarConsultaRUT(nit);
			try{
				accion.ejecutar();
				DRegistroRutTO rut = accion.getRegistroRutTO();
				regApp.setNombreTercero(rut.getAtt().getNomRazonSocial());
			}catch(DExcepcion e) {				
			}
			
			accion.inicializarConsultaHabilitarAplicaciones(nit);
			try {
				accion.ejecutar();
				regApp.setAccesoEncriptado(
				accion.getTercerosAplicacionTO().stream()
				.filter(tercero -> {
					return regApp.getIdApp().equals(tercero.getPK().getIdeAplicacion());
				})
				.findFirst().get().getAtt().getValAccesoEncriptado());
			}catch(Exception e) {
				
			}
			
			accion.inicializarConsultaPersona(registro.getAtt().getIdePersonaRut());
			try {
				accion.ejecutar();
				regApp.setUsuarioSistema(accion.getPersonaRutTO().getAtt().getNumIdentVigente());
			}catch(Exception e) {
				
			}
			
			return regApp;
		}).collect(Collectors.toList()));
	}

	@Override
	public Representation registrarAplicacionPorNit(Representation rep) throws Exception {
		rep.setCharacterSet(CharacterSet.UTF_8);	
		
		try {
			if(!DValidadorRol.validarRolUsuario(IConstantesWebIdentidad.PARAM_ROLES_REGISTRO_APP, getContextoSeguridad())) {
				definirStatusExcepcion(Status.CLIENT_ERROR_FORBIDDEN);
				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_FORBIDDEN.getCode(),
						IConstantesWebIdentidad.MSG_ERROR_PRIVILEGIO, 
						IConstantesWebIdentidad.MSG_ERROR_DETALLE_PRIVILEGIO));
			}
		}catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					e.getMessage(),IConstantesWebIdentidad.MSG_ERROR_NO_CONTEXTO_SEGURIDAD));
		}
		
		DRegistroAplicacion aplicacion = null;
		
		try {
			aplicacion = fromJSON(rep.getText(), DRegistroAplicacion.class);
		} catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					IConstantesWebIdentidad.MSG_PARAM_OPER_FALL,
					"Formato de Objeto no válido. Error al ejecutar el registro de aplicación."));
		}
	
		DCmdAccGestionAplicaciones accion = (DCmdAccGestionAplicaciones)getAccion(IConstantesWebIdentidad.CMD_GESTION_APLICACIONES);
		
		try {
			accion.inicializarRegistrarRegistroAplicaciones(DMapeador.mapearRegToApp(aplicacion),
															DMapeador.mapearRegToTercero(aplicacion),
															DMapeador.mapearRegToReg(aplicacion));
		} catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					IConstantesWebIdentidad.MSG_PARAM_OPER_FALL,
					"Formato de fecha no válido (yyyy-MM-dd). Error al ejecutar el registro de aplicación."));
		}
		
		try {
			accion.ejecutar();	
		}catch(DExcepcion e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					e.getMessage(), e.getMensajeDetallado()));
		}
		
		return toJsonRepresentation(aplicacion);
		
	}

	@Override
	public Representation actualizarAplicacionPorNit(Representation rep) throws Exception {
		rep.setCharacterSet(CharacterSet.UTF_8);
		
		try {
			if(!DValidadorRol.validarRolUsuario(IConstantesWebIdentidad.PARAM_ROLES_REGISTRO_APP, getContextoSeguridad())) {
				definirStatusExcepcion(Status.CLIENT_ERROR_FORBIDDEN);
				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_FORBIDDEN.getCode(),
						IConstantesWebIdentidad.MSG_ERROR_PRIVILEGIO, 
						IConstantesWebIdentidad.MSG_ERROR_DETALLE_PRIVILEGIO));
			}
		}catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					e.getMessage(), IConstantesWebIdentidad.MSG_ERROR_NO_CONTEXTO_SEGURIDAD));
		}
		
		DRegistroAplicacion aplicacion = null;
		
		try {
			aplicacion = fromJSON(rep.getText(), DRegistroAplicacion.class);
		} catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					IConstantesWebIdentidad.MSG_PARAM_OPER_FALL,
					"Formato de Objeto no válido. Error al ejecutar el registro de aplicación."));
		}
	
		DCmdAccGestionAplicaciones accion = (DCmdAccGestionAplicaciones)getAccion(IConstantesWebIdentidad.CMD_GESTION_APLICACIONES);
		
		try {
			accion.inicializarActualizarRegistroAplicaciones(DMapeador.mapearRegToApp(aplicacion),
															 DMapeador.mapearRegToTercero(aplicacion),
															 DMapeador.mapearRegToReg(aplicacion));
		} catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					IConstantesWebIdentidad.MSG_PARAM_OPER_FALL,
					"Formato de fecha no válido (yyyy-MM-dd). Error al ejecutar el registro de aplicación."));
		}
		
		try {
			accion.ejecutar();	
		}catch(DExcepcion e) {
			definirStatusExcepcion(Status.SERVER_ERROR_INTERNAL);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					e.getMessage(), e.getMensajeDetallado()));
		}
		return toJsonRepresentation(DMapeador.mapear( accion.getAplicacionTO()));
	}
	
	
}
