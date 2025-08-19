package co.gov.dian.muisca.identidad.admin.rest.mfa.impl;

import java.util.Date;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import com.fasterxml.jackson.databind.ObjectMapper;

import co.gov.dian.muisca.arquitectura.general.delegados.DBusDelegateFactory;
import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.IRESTScriptlet;
import co.gov.dian.muisca.arquitectura.interfaces.IDBusAccionesDelegate;
import co.gov.dian.muisca.arquitectura.interfaces.IDBusDelegateFactory;
import co.gov.dian.muisca.arquitectura.interfaces.implgenerica.comandos.DComandoAPI;
import co.gov.dian.muisca.arquitectura.interfaces.implgenerica.comandos.DComandoAccion;
import co.gov.dian.muisca.arquitectura.web.buses.DContextoSeguridad;
import co.gov.dian.muisca.identidad.acciones.administracion.DCmdAccActLogAutenticacion;
import co.gov.dian.muisca.identidad.acciones.administracion.DCmdAccConsLogAutenticacion;
import co.gov.dian.muisca.identidad.admin.rest.api.auth.DRecursoIdentidadAuth;
import co.gov.dian.muisca.identidad.admin.rest.mfa.IDConsumirAuthMFAResource;
import co.gov.dian.muisca.identidad.admin.rest.mfa.constantes.IDConstantesEstadoAuthMFA;
import co.gov.dian.muisca.identidad.admin.rest.mfa.helper.DAuthMFAOTPUtils;
import co.gov.dian.muisca.identidad.admin.rest.mfa.helper.DAuthMFAUtils;
import co.gov.dian.muisca.identidad.admin.rest.mfa.to.DConsumirMFA;
import co.gov.dian.muisca.identidad.admin.rest.util.DEnumTipoDocumento;
import co.gov.dian.muisca.identidad.general.administracion.util.*;
import co.gov.dian.muisca.identidad.general.administracion.to.DLogAutenticacionPKTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DLogAutenticacionTO;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.DCmdApiAccAzureOtp;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DAzureOtpConsumo;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DRespuestaSuccess;
import co.gov.dian.muisca.inventario.acciones.api.identidad.general.to.DAppTokenb2b;
import co.gov.dian.muisca.inventario.acciones.api.identidad.general.to.DToken;
import co.gov.dian.muisca.inventario.acciones.api.identidad.metodos.DCmdApiObtenerTokenb2b;

public class DConsumirAuthMFAResourceImpl extends DRecursoIdentidadAuth implements IDConsumirAuthMFAResource {

	private static final Logger logger = Logger.getLogger(DConsumirAuthMFAResourceImpl.class);

	@Override
	public Representation consumirOTPAuth(Representation contenido) throws Exception {
		return ejecutarScriptlet(new IRESTScriptlet() {

			@Override
			public Representation ejecutar(DRecurso recurso) throws Exception {
				logger.info("Inicio de consumo de OTP para MFA.");
				recurso.getResponse().setAccessControlAllowOrigin("*");
				DConsumirMFA documento = null;
				DLogAutenticacionTO dLog = null;

				if (contenido == null) {
					String msg = "No cumple las validaciones";
					logger.error(msg);
					definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg, msg));
				}

				try {
					String valIdentificacion = contenido.getText();
					documento = fromJSON(valIdentificacion, DConsumirMFA.class);
				} catch (Exception e) {
					String msg = "No cumple las validaciones";
					logger.error(msg, e);
					definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg, msg));
				}

				if (documento == null) {
					String msg = "No cumple las validaciones";
					logger.error(msg);
					definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg, msg));
				}
				
				DAppTokenb2b authUsuarioSistemab2b = DAuthMFAUtils.generarTokenUsuarioSistema(logger);
				DToken authUsuarioSistema = obtenerToken(authUsuarioSistemab2b);
				
				if (authUsuarioSistema == null || authUsuarioSistema.getIdToken() == null) {
					String msg = "No tiene permisos";
					logger.error(msg + " - No se pudo obtener el token para usuario de sistema");
					definirStatusExcepcion(Status.CLIENT_ERROR_FORBIDDEN);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_FORBIDDEN.getCode(), msg, msg));
				}

				try {
					DCmdAccConsLogAutenticacion dLogConst = (DCmdAccConsLogAutenticacion) getAccion("identidad.administracion.DCmdAccConsLogAutenticacion", authUsuarioSistema.getIdToken());
					DLogAutenticacionPKTO pk = new DLogAutenticacionPKTO();
					pk.setIdeTransaccion(documento.getIdTransaccion());
					dLogConst.inicializar(pk);
					dLogConst.ejecutar();
					
					dLog = dLogConst.getLogAutenticacion();	
					
					if (dLog == null) {
						String msg = "No cumple las validaciones";
						logger.error(msg + " - El id de transacción no fue encontrado");
						definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
						return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg,
								"No se pudo consultar la transacción, Los datos no son correctos"));
					}	
				} catch (Exception e) {
					String msg = "No cumple las validaciones";
					logger.error(msg + " - No se encontro el log de transacción");
					definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg,
							"No se pudo consultar la transacción, Los datos no son correctos"));
				}										

				// Consumir OTP
				try {
					DToken token = DAuthMFAUtils.tokenFromString(dLog.getAtt().getValAutenticacion());									
					String tipoDocumento = DEnumTipoDocumento.getNombrePorCodigoInterno(dLog.getAtt().getIdeTipoDocumento());
					DAzureOtpConsumo otpConsumo = DAuthMFAOTPUtils.getModelOtpConsumo(tipoDocumento, dLog.getAtt().getValNumeroDocumento(), documento.getCodigoOTP());
					
					String idToken = token.getIdToken();
					String clientId = token.getClientId();
					
					DCmdApiAccAzureOtp cmdApiAccAzureOtp = (DCmdApiAccAzureOtp) getAPI("inventario.api.identidad.admin.general.otp.DCmdApiAccAzureOtp", token.getIdToken());									
					cmdApiAccAzureOtp.inicializarConsumir(idToken, clientId, otpConsumo);
					cmdApiAccAzureOtp.ejecutar();

					DRespuestaSuccess respuesta = cmdApiAccAzureOtp.getdRespuesta();
					if (respuesta == null || respuesta.getCodigo() != 200) {
						DRESTErrorResponse dRespuestaError = cmdApiAccAzureOtp.getdRespuestaError();
						String titulo = "Ingreso no válido. Intente nuevamente.";
						String msg = "Valida tu clave dinámica e inténtalo de nuevo. Si ya expiró, genérala nuevamente.";						
						logger.error(titulo, dRespuestaError.getExcepcion());							
						definirStatusExcepcion(Status.CLIENT_ERROR_NOT_FOUND);
						return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_NOT_FOUND.getCode(), titulo, msg));												
					}
					
					ObjectMapper objectMapper = new ObjectMapper();
					String jsonPayload = objectMapper.writeValueAsString(respuesta);							
					dLog.getAtt().setValValidacionOtp(jsonPayload != null ? jsonPayload : "");
					dLog.getAtt().setIdeEstado(IDConstantesEstadoAuthMFA.AUTENTICADO);
					dLog.getAtt().setValOtp(documento.getCodigoOTP());	
					actualizarLog(dLog, authUsuarioSistema);
					
					definirStatusRespuesta(Status.SUCCESS_ACCEPTED);
					return toJsonRepresentation(respuesta);
				} catch (Exception e) {
					dLog.getAtt().setIdeEstado(IDConstantesEstadoAuthMFA.VALIDACION_OTP_FALLIDA);						
					actualizarLog(dLog, authUsuarioSistema);
					logger.error("Ocurrió un error, No fue posible conectar el servicio de generación de OPT para consumirlo", e);
					
					String msg = "Se ha producido un error interno inesperado en el servidor. Por favor, repórtelo a la DIAN.";
					definirStatusExcepcion(Status.SERVER_ERROR_INTERNAL);
					return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(), msg, msg));
				}
			}
		});
	}

	private DToken obtenerToken(DAppTokenb2b appTokenb2b) {
		try {
			DCmdApiObtenerTokenb2b cmdApiObtenerTokenb2b = (DCmdApiObtenerTokenb2b) this
					.getAPI("inventario.api.identidad.metodos.DCmdApiObtenerTokenb2b");
			cmdApiObtenerTokenb2b.inicializar(appTokenb2b);
			cmdApiObtenerTokenb2b.ejecutar();

			if (cmdApiObtenerTokenb2b.getDtoken() == null)
				return null;			

			return cmdApiObtenerTokenb2b.getDtoken();
		} catch (Exception e) {
			logger.error("Ocurrió un error ejecutando el comando para obtener el token", e);
			return null;
		}				
	}
	
	private void actualizarLog(DLogAutenticacionTO dLog, DToken authUsuarioSistema) {
		try {
			if (dLog.getAtt().getValOtp() == null)
				dLog.getAtt().setValOtp("");
			if (dLog.getAtt().getValGeneracionOtp() == null)
				dLog.getAtt().setValGeneracionOtp("");
			if (dLog.getAtt().getValValidacionOtp() == null)
				dLog.getAtt().setValValidacionOtp("");
							
			dLog.getAtt().setFecCambio(new Date());						
			DCmdAccActLogAutenticacion dLogAutenticacion = (DCmdAccActLogAutenticacion)	getAccion("identidad.administracion.DCmdAccActLogAutenticacion", authUsuarioSistema.getIdToken());
			dLogAutenticacion.inicializar(dLog);
			dLogAutenticacion.ejecutar();			
		} catch (DExcepcion e) {
			e.printStackTrace();
			logger.error("Ocurrió un error actualizando el log", e);
		}
	}
	
	protected <T extends DComandoAccion> T getAccion(String nombreComando, String idToken) throws DExcepcion {
		IDBusDelegateFactory fac = DBusDelegateFactory.getInstance();

		try {
			IDBusAccionesDelegate miDelegado = fac.getDelegadoAcciones(nombreComando);
			DContextoSeguridad miContextoSeguridad = DContextoSeguridadUtils.getContextoSeguridad(idToken);
			miDelegado.setContextoSeguridad(miContextoSeguridad);
			T miComando = (T) miDelegado.getComando(nombreComando);
			miComando.addEmisorComando(this.getNombreCmdProtector());
			return miComando;
		} catch (DExcepcion var5) {
			logger.error("Error..getAccion", var5);
			throw var5;
		} catch (Exception var6) {
			logger.error("Error..getAccion", var6);
			throw new DExcepcion(var6);
		}
	}

}
