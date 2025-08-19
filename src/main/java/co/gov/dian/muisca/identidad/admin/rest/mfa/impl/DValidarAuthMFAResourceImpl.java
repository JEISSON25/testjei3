package co.gov.dian.muisca.identidad.admin.rest.mfa.impl;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Collection;
import java.util.Date;
import java.util.Map;
import java.util.Properties;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import com.fasterxml.jackson.databind.ObjectMapper;

import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccConsUsuarios;
import co.gov.dian.muisca.arquitectura.general.delegados.DBusDelegateFactory;
import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.mensajes.IDParametro;
import co.gov.dian.muisca.arquitectura.general.to.gestionhumana.DFuncionarioAttTO;
import co.gov.dian.muisca.arquitectura.general.to.gestionhumana.DFuncionarioPKTO;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DUsuarioPKTO;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DUsuarioTO;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.IRESTScriptlet;
import co.gov.dian.muisca.arquitectura.interfaces.IDBusAccionesDelegate;
import co.gov.dian.muisca.arquitectura.interfaces.IDBusDelegateFactory;
import co.gov.dian.muisca.arquitectura.interfaces.IDPolitica;
import co.gov.dian.muisca.arquitectura.interfaces.implgenerica.buses.DContexto;
import co.gov.dian.muisca.arquitectura.interfaces.implgenerica.comandos.DComandoAccion;
import co.gov.dian.muisca.arquitectura.interfaces.implgenerica.politicas.DLocalizadorPolitica;
import co.gov.dian.muisca.arquitectura.util.DFechaUtils;
import co.gov.dian.muisca.arquitectura.web.buses.DContextoSeguridad;
import co.gov.dian.muisca.identidad.acciones.administracion.DCmdAccCrearLogAutenticacion;
import co.gov.dian.muisca.identidad.admin.rest.api.auth.DRecursoIdentidadAuth;
import co.gov.dian.muisca.identidad.admin.rest.helper.IConstantesWebIdentidad;
import co.gov.dian.muisca.identidad.admin.rest.mfa.IDValidarAuthMFAResource;
import co.gov.dian.muisca.identidad.admin.rest.mfa.constantes.IDConstantesEstadoAuthMFA;
import co.gov.dian.muisca.identidad.admin.rest.mfa.constantes.IDConstantesMedioEnvioMFA;
import co.gov.dian.muisca.identidad.admin.rest.mfa.helper.DAuthMFAOTPUtils;
import co.gov.dian.muisca.identidad.admin.rest.mfa.helper.DAuthMFAUtils;
import co.gov.dian.muisca.identidad.admin.rest.mfa.to.DAcuseRebicoMFA;
import co.gov.dian.muisca.identidad.admin.rest.mfa.to.DAuthMFA;
import co.gov.dian.muisca.identidad.admin.rest.mfa.to.DLogAutenticacion;
import co.gov.dian.muisca.identidad.admin.rest.util.DEnumTipoDocumento;
import co.gov.dian.muisca.identidad.admin.rest.util.DRequestUtil;
import co.gov.dian.muisca.identidad.general.administracion.to.DLogAutenticacionAttTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DLogAutenticacionPKTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DLogAutenticacionTO;
import co.gov.dian.muisca.identidad.acciones.administracion.DCmdAccConsFuncionario;
import co.gov.dian.muisca.arquitectura.interfaces.implgenerica.comandos.DComandoAPI;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.constantes.DConstantesPolitica;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.DCmdApiAccAzureOtp;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DAzureOtpGenerar;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DAzureOtpUsuario;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DRespuestaSuccess;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.helper.impl.DUtilAuth;
import co.gov.dian.muisca.inventario.acciones.api.identidad.general.to.DAppTokenb2b;
import co.gov.dian.muisca.inventario.acciones.api.identidad.general.to.DToken;
import co.gov.dian.muisca.identidad.general.administracion.util.*;
import co.gov.dian.muisca.inventario.acciones.api.identidad.metodos.DCmdApiObtenerTokenb2b;
import co.gov.dian.muisca.rut.acciones.DCmdAccConsLstUbicacion;
import co.gov.dian.muisca.rut.acciones.DCmdAccConsPersonaRut;
import co.gov.dian.muisca.rut.general.to.DUbicacionTO;

public class DValidarAuthMFAResourceImpl extends DRecursoIdentidadAuth implements IDValidarAuthMFAResource {

	private static final Logger logger = Logger.getLogger(DValidarAuthMFAResourceImpl.class);

	@Override
	public Representation validarYGenerarOTPUsuario(Representation contenido) throws Exception {
		return ejecutarScriptlet(new IRESTScriptlet() {

			@Override
			public Representation ejecutar(DRecurso recurso) throws Exception {
				logger.info("Inicio de autenticación para MFA.");
				recurso.getResponse().setAccessControlAllowOrigin("*");
				DAuthMFA documento = null;
				int idEstado = IDConstantesEstadoAuthMFA.EN_PROCESO;				
				String ip = DRequestUtil.getIPRequestClient(getRequest());
				DLogAutenticacion dLog = new DLogAutenticacion();
				dLog.setIp(ip);				
				dLog.setIdEstado(idEstado);

				if (contenido == null) {
					String msg = "No cumple las validaciones";
					logger.error(msg);
					definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg, msg));												
				}

				try {
					String valIdentificacion = contenido.getText();
					documento = fromJSON(valIdentificacion, DAuthMFA.class);
					dLog.setDatosRequest(documento);
				} catch (Exception e) {
					String msg = "No cumple las validaciones";
					logger.error(msg);
					definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg, msg));
				}

				if (documento == null) {
					String msg = "No cumple las validaciones";
					logger.error(msg);
					definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg, msg));
				}
				
				//Validar la politica si esta habilitado el ingreso por MFA
				if (!estaHabilitadoMFA()) {
					// Objeto de respuesta
					Date fechaRespuesta = new Date();
					DAcuseRebicoMFA respuesta = new DAcuseRebicoMFA();
					respuesta.setIdTransaccion("");
					respuesta.setFechaRespuesta(DRequestUtil.convertirDateAISO(fechaRespuesta));								
					respuesta.setEmailEnvio("");
					respuesta.setHabilitadoMFA(false);

					definirStatusRespuesta(Status.SUCCESS_ACCEPTED);
					return toJsonRepresentation(respuesta);	
				}

				DEnumTipoDocumento tipoDoc = DEnumTipoDocumento.getEnumTipoDocumento(documento.getTipoDocumento());			

				if (tipoDoc == null) {
					String msg = "No cumple las validaciones";
					logger.error(msg);
					definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg, msg));							
				}
				
				// Generacion de token de usuario de sistema (Se coloca aca para poder obtener el token de consumo del comando)
				DAppTokenb2b authUsuarioSistemab2b = DAuthMFAUtils.generarTokenUsuarioSistema(logger);
				DToken authUsuarioSistema = obtenerToken(authUsuarioSistemab2b);
				
				if (authUsuarioSistema != null) {
					dLog.setUsuarioSistema(authUsuarioSistema);						
				} else {
					String msg = "No autorizado";
					idEstado = IDConstantesEstadoAuthMFA.AUTENTICACION_FALLIDA;
					dLog.setIdEstado(idEstado);
					crearLog(dLog);
											
					logger.error(msg + " - No se pudo obtener el token de usuario de sistema");
					definirStatusExcepcion(Status.CLIENT_ERROR_UNAUTHORIZED);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_UNAUTHORIZED.getCode(), msg, msg));												
				}

				// Obtener idePersonaRut para consultar email
				try {
					DCmdAccConsPersonaRut cmdAccConsPersonaRut = getAccion("rut.DCmdAccConsPersonaRut");
					cmdAccConsPersonaRut.inicializarConsPersoMasConfi(tipoDoc.codInterno,
							documento.getNumeroDocumento());
					cmdAccConsPersonaRut.ejecutar();
					Long idePersonaRut = cmdAccConsPersonaRut.getPersonaRut().getPk().getIdeMascaraRut();
					
					if (idePersonaRut == null) {
						String msg = "Datos inconsistentes, no autorizado";
						logger.error("Ocurrió un error obteniendo el id persona rut");
						
						definirStatusExcepcion(Status.CLIENT_ERROR_NOT_FOUND);
						return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_NOT_FOUND.getCode(), msg, msg));
					}
					
					dLog.setTipoDocCodInterno(tipoDoc.codInterno);
					dLog.setIdUsuario(idePersonaRut);
					dLog.setIdUsuarioCambio(idePersonaRut);
				} catch (Exception e) {
					String msg = "No autorizado";
					logger.error("No autorizado, Ocurrió un error obteniendo el idPersonaRut", e);
					idEstado = IDConstantesEstadoAuthMFA.AUTENTICACION_FALLIDA;
					dLog.setFechaTokenRespuesta(new Date());
					dLog.setIdEstado(idEstado);
					crearLog(dLog);
					
					definirStatusExcepcion(Status.CLIENT_ERROR_UNAUTHORIZED);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_UNAUTHORIZED.getCode(), msg, msg));														
				}

				// Consulta email
				try {
					String email = null;
					
					//Hum funcionarios
					DCmdAccConsFuncionario cmdAccConsFuncionario = getAccion("identidad.administracion.DCmdAccConsFuncionario");
					cmdAccConsFuncionario.inicializarConsultaPorPersonaRut(dLog.getIdUsuario().toString());
					cmdAccConsFuncionario.ejecutar();
					
					if (cmdAccConsFuncionario != null && cmdAccConsFuncionario.getFuncionario() != null) 
						email = cmdAccConsFuncionario.getFuncionario().getAtt().getValCorreoElectronico();
					/*else {
						//Mas ubicaciones
						DCmdAccConsLstUbicacion cmdAccConsLstUbicacion = getAccion("rut.DCmdAccConsLstUbicacion");
						cmdAccConsLstUbicacion.inicializarConsultarPorIdePersonaRUT(dLog.getIdUsuario(),
								DFechaUtils.getFechaNegocio(new Date()));
						cmdAccConsLstUbicacion.ejecutar();
						
						DUbicacionTO ubicacion =  cmdAccConsLstUbicacion.getUbicaciones().stream().findFirst().orElse(null);
						
						if (ubicacion != null) 
							email = cmdAccConsLstUbicacion.getUbicaciones().stream().findFirst().get().getAtt().getNomCorreoElectronico();
						else {
							Long ideUsuario = getContextoSeguridad().getIdeUsuario();
							DCmdAccConsUsuarios cmdAccConsUsuarios = getAccion("arquitectura.seguridad.DCmdAccConsUsuarios");
							DUsuarioTO usuario = new DUsuarioTO(new DUsuarioPKTO(ideUsuario), null);
							cmdAccConsUsuarios.iniciar(usuario);							
							cmdAccConsUsuarios.ejecutar();
														
							if (cmdAccConsUsuarios.getUsuarios().size() != 0)
								email = ((Collection<DUsuarioTO>) cmdAccConsUsuarios.getUsuarios()).stream().findFirst().get().getUsuarioAtt().getCuentaCorreo();
							else {
								String msg = "Se requiere actualizar datos por favor contacte a soporte técnico.";
								logger.error(msg + " - No se pudo obtener la información del email del usuario");
								definirStatusExcepcion(Status.SERVER_ERROR_INTERNAL);
								return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(), msg, msg));						
							}
						}
					}*/			
					
					if (email == null || email.isEmpty()) {
						String msg = "El usuario no tiene un correo DIAN asociado, contacte con soporte.";
						logger.error(msg + " - No se pudo obtener la información del email del usuario");
						definirStatusExcepcion(Status.CLIENT_ERROR_NOT_FOUND);
						return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_NOT_FOUND.getCode(), msg, msg));															
					}
					
					dLog.setEmail(email);					
										
				} catch (Exception e) {
					String msg = "Se ha producido un error interno inesperado en el servidor. Por favor, repórtelo a la DIAN.";
					logger.error(msg + " - Consultando datos del usuario", e);
					definirStatusExcepcion(Status.SERVER_ERROR_INTERNAL);
					return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(), msg, msg));						
				}							

				// Generacion de token de usuario
				try {
					dLog.setFechaTokenSolicitud(new Date());
					String tipoAuth = String.valueOf(documento.getTipoAutenticacion());
			
					DAppTokenb2b authClienteb2b = DAuthMFAUtils.generarTokenCliente(logger, tipoAuth, documento.getTipoDocumento(),
							documento.getNumeroDocumento(), documento.getClaveAcceso());
					DToken authCliente = obtenerToken(authClienteb2b);
					
					if (authCliente == null) {
						String msg = "Datos ingresados no válidos, intente nuevamente.";
						idEstado = IDConstantesEstadoAuthMFA.AUTENTICACION_FALLIDA;					
												
						logger.error(msg + " - El auth del cliente es nulo, no se pudo generar el token del usuario.");
						definirStatusExcepcion(Status.CLIENT_ERROR_UNAUTHORIZED);
						return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_UNAUTHORIZED.getCode(), "No autorizado", msg));												
					}					
					
					dLog.setCliente(authCliente);
					dLog.setFechaTokenRespuesta(new Date());					
				} catch (Exception e) {
					String msg = "Se ha producido un error interno inesperado en el servidor. Por favor, repórtelo a la DIAN.";
					idEstado = IDConstantesEstadoAuthMFA.AUTENTICACION_FALLIDA;
					dLog.setFechaTokenRespuesta(new Date());
					dLog.setIdEstado(idEstado);
					crearLog(dLog);					
					
					logger.error(msg + " - Generación de token", e);
					definirStatusExcepcion(Status.SERVER_ERROR_INTERNAL);
					return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(), msg, msg));													
				}				

				// Generar OTP
				try {
					dLog.setFechaSolicitudOTP(new Date());
					String tipoAuth = String.valueOf(documento.getTipoAutenticacion());					
					DAzureOtpGenerar otpGenerar = DAuthMFAOTPUtils.getModelOtpGenerar(tipoAuth, documento.getTipoDocumento(), documento.getNumeroDocumento());
					String idToken = dLog.getCliente().getIdToken();
					String clientId = dLog.getCliente().getClientId();
					
					DCmdApiAccAzureOtp cmdApiAccAzureOtp = (DCmdApiAccAzureOtp) getAPI("inventario.api.identidad.admin.general.otp.DCmdApiAccAzureOtp", dLog.getUsuarioSistema().getIdToken());
					cmdApiAccAzureOtp.inicializarGenerar(idToken, clientId, otpGenerar);
					cmdApiAccAzureOtp.ejecutar();					

					DRespuestaSuccess respuestaAzure = cmdApiAccAzureOtp.getdRespuesta();
					Date fechaRespuesta = new Date();					
					dLog.setFechaRespuestaOTP(fechaRespuesta);
					
					if (respuestaAzure == null || respuestaAzure.getCodigo() != 200) {
						idEstado = IDConstantesEstadoAuthMFA.AUTENTICACION_FALLIDA;
						dLog.setIdEstado(idEstado);
						crearLog(dLog);
						
						String msg = "Se ha producido un error interno inesperado en el servidor. Por favor, repórtelo a la DIAN.";
						logger.error(msg + " - La respuesta del servicio de Azure es null o respondio con error");
						definirStatusExcepcion(Status.SERVER_ERROR_INTERNAL);
						return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(), msg, msg));												
					} else {
						ObjectMapper objectMapper = new ObjectMapper();
						String jsonPayload = objectMapper.writeValueAsString(respuestaAzure);
						dLog.setRespuestaServicio(jsonPayload);
						String idTransaccion = crearLog(dLog);			
						
						if (idTransaccion == null) {
							String msg = "Se ha producido un error interno inesperado en el servidor. Por favor, repórtelo a la DIAN.";
							logger.error(msg + "Ocurrió un error, obteniendo el id de transacción");
							definirStatusExcepcion(Status.SERVER_ERROR_INTERNAL);
							return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(), msg, msg));													
						}
						
						// Objeto de respuesta
						DAcuseRebicoMFA respuesta = new DAcuseRebicoMFA();
						respuesta.setIdTransaccion(idTransaccion);
						respuesta.setFechaRespuesta(DRequestUtil.convertirDateAISO(fechaRespuesta));								
						respuesta.setEmailEnvio(DUtilAuth.ocultarCorreo(dLog.getEmail()));
						respuesta.setHabilitadoMFA(true);

						definirStatusRespuesta(Status.SUCCESS_ACCEPTED);
						return toJsonRepresentation(respuesta);	
					}									
				} catch (Exception e) {
					String msg = "Se ha producido un error interno inesperado en el servidor. Por favor, repórtelo a la DIAN.";
					logger.error(msg + " - Ocurrio un error en la generación del OTP en Azure", e);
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
	
	private boolean estaHabilitadoMFA() {
		DLocalizadorPolitica localizadorPolitica = new DLocalizadorPolitica();
		IDPolitica politica = null;

		try {
			politica = localizadorPolitica.getPolitica(IConstantesWebIdentidad.IDE_POLITICA_MFA_HABILITADO);	
			
			if (politica == null) {
				logger.error("Politica " + IConstantesWebIdentidad.IDE_POLITICA_MFA_HABILITADO + " no encontrada");			
				return false;
			}
				
			logger.info("Politica " + IConstantesWebIdentidad.IDE_POLITICA_MFA_HABILITADO + " encontrada");
			
			IDParametro param = politica.getParametro(IConstantesWebIdentidad.PARAM_MFA_HABILITADO);			
			
			if (param == null) {				
				logger.info("Valor para parametro habilitarMFA no encontrado");
				return false;
			}
			
			logger.info("Valor para parametro habilitarMFA" + param.getValor().toString());
			return "true".equals(String.valueOf(param.getValor()));					
		} catch (DExcepcion e) {
			return false;
		}
	}

	private String crearLog(DLogAutenticacion log) {
		
		try {
			DLogAutenticacionAttTO dLogAuth = new DLogAutenticacionAttTO();	
			dLogAuth.setIdeUsuario(log.getIdUsuario());
			dLogAuth.setIdeUsuarioCambio(log.getIdUsuarioCambio());
			dLogAuth.setIdeTipoAutenticacion(log.getDatosRequest().getTipoAutenticacion());
			dLogAuth.setIdeTipoDocumento(log.getTipoDocCodInterno());
			dLogAuth.setValNumeroDocumento(log.getDatosRequest().getNumeroDocumento());
			dLogAuth.setIdeMedioEnvio(IDConstantesMedioEnvioMFA.CORREO_ELECTRONICO);
			dLogAuth.setValMedioEnvio(log.getEmail());
			dLogAuth.setValNumeroOrganizacion(Long.valueOf(log.getDatosRequest().getNumeroOrganizacion()));
			dLogAuth.setIdeRequest(log.getDatosRequest().getIdRequest());
			dLogAuth.setFecSolicitudAuthn(log.getFechaTokenSolicitud());
			dLogAuth.setFecRespuestaAuthn(log.getFechaTokenRespuesta());
			
			if (log.getCliente() != null)
				dLogAuth.setValAutenticacion(log.getCliente().toString());
			else
				dLogAuth.setValAutenticacion("");
			
			dLogAuth.setFecSolicitudValotp(log.getFechaSolicitudOTP());
			dLogAuth.setFecRespuestaValotp(log.getFechaRespuestaOTP());	
			
			String respuesta = log.getRespuestaServicio();	
			dLogAuth.setValGeneracionOtp(respuesta != null ? respuesta : "");
			dLogAuth.setIdeEstado(log.getIdEstado());
			dLogAuth.setValReintentos(0);
			dLogAuth.setValIpCliente(log.getIp());
			dLogAuth.setFecCambio(new Date());
			
			DLogAutenticacionTO dLog = new DLogAutenticacionTO();			
			dLog.setAtt(dLogAuth);			
			
			DCmdAccCrearLogAutenticacion dLogAutenticacion = (DCmdAccCrearLogAutenticacion) getAccion(
					"identidad.administracion.DCmdAccCrearLogAutenticacion",
					log.getUsuarioSistema().getIdToken());			
			dLogAutenticacion.inicializar(dLog);
			dLogAutenticacion.ejecutar();
			
			String ideTransaccion = dLogAutenticacion.getIdeTransaccion();
			
			if (ideTransaccion == null) {
				logger.error("El comando de log no pudo crear el registro");
				return null;
			}
			
			return ideTransaccion;
		} catch (DExcepcion e) {
			e.printStackTrace();
			logger.error("Ocurrió un error ejecutando el comando DCmdAccCrearLogAutenticacion para crear el log", e);
			return null;
		}			
	}	
	
	protected <T extends DComandoAPI> T getAPI(String nombreComando, String idToken) throws DExcepcion {
		IDBusDelegateFactory fac = DBusDelegateFactory.getInstance();

		try {
			IDBusAccionesDelegate miDelegado = fac.getDelegadoAcciones(nombreComando);
			DContextoSeguridad miContextoSeguridad = DContextoSeguridadUtils.getContextoSeguridad(idToken);
			miDelegado.setContextoSeguridad(miContextoSeguridad);
			T miComando = (T) miDelegado.getComando(nombreComando);
			return miComando;
		} catch (DExcepcion var5) {
			logger.error("Error..getAPI", var5);
			throw var5;
		} catch (Exception var6) {
			logger.error("Error..getAPI", var6);
			throw new DExcepcion(var6);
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
