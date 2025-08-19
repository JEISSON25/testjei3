/**
 * 
 */
package co.gov.dian.muisca.identidad.admin.rest.resources.cuentausuario;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.text.MessageFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.ssl.TrustStrategy;
import org.apache.http.util.EntityUtils;
import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.ext.servlet.ServletUtils;
import org.restlet.representation.Representation;

import com.fasterxml.jackson.databind.ObjectMapper;

import co.gov.dian.muisca.arquitectura.acciones.gestionhumana.DCmdAccConsFuncionario;
import co.gov.dian.muisca.arquitectura.acciones.logs.DCmdAccCrearLogContrasenaUsuario;
import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccCambiarClaveUsuario;
import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccConsPersona;
import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccConsUsuarios;
import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccCrearCuentaUsuario;
import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccCrearUsuarioEnLDAP;
import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccCuentaUsuarioActivaLDAP;
import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccExisteUsuarioEnLDAP;
import co.gov.dian.muisca.arquitectura.acciones.tablasbasicas.DCmdAccConsCatalogoOrganizaciones;
import co.gov.dian.muisca.arquitectura.acciones.valoresdominio.DCmdAccConsValorDominio;
import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.excepcion.DSeguridadExcepcion;
import co.gov.dian.muisca.arquitectura.general.formateador.implgenerica.DFechaHora;
import co.gov.dian.muisca.arquitectura.general.to.gestionhumana.DFuncionarioAttTO;
import co.gov.dian.muisca.arquitectura.general.to.gestionhumana.DFuncionarioTO;
import co.gov.dian.muisca.arquitectura.general.to.logs.DLogContrasenaUsuarioAttTO;
import co.gov.dian.muisca.arquitectura.general.to.logs.DLogContrasenaUsuarioTO;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DPersonaAttTO;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DPersonaTO;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DUsuarioAttTO;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DUsuarioTO;
import co.gov.dian.muisca.arquitectura.general.to.tablasbasicas.DOrganizacionAttTO;
import co.gov.dian.muisca.arquitectura.general.to.tablasbasicas.DOrganizacionTO;
import co.gov.dian.muisca.arquitectura.general.to.tablasbasicas.DValorDominioAttTO;
import co.gov.dian.muisca.arquitectura.general.to.tablasbasicas.DValorDominioTO;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.singlesign.DSingleSignFiltro;
import co.gov.dian.muisca.arquitectura.mensajes.IDConstantesAplicacion;
import co.gov.dian.muisca.arquitectura.util.DCrearAtributosUsuario;
import co.gov.dian.muisca.arquitectura.util.DFechaUtils;
import co.gov.dian.muisca.arquitectura.web.buses.DBusAccionesDelegateArq;
import co.gov.dian.muisca.arquitectura.web.buses.DContextoSeguridad;
import co.gov.dian.muisca.identidad.acciones.administracion.cambioClave.DCmdAccCambiarClaveGenerarFirma;
import co.gov.dian.muisca.identidad.admin.rest.cuentausuario.constantes.IDConstantesCuentaUsuario;
import co.gov.dian.muisca.identidad.admin.rest.cuentausuario.helper.DRecursoIdentidadAdminCtaUsu;
import co.gov.dian.muisca.identidad.admin.rest.cuentausuario.to.DConfigCuentaUsuarioTO;
import co.gov.dian.muisca.identidad.admin.rest.cuentausuario.to.DEnumOperacionesCuentaUsuario;
import co.gov.dian.muisca.identidad.admin.rest.cuentausuario.to.DEnumTipoRta;
import co.gov.dian.muisca.identidad.admin.rest.cuentausuario.to.DOperCtaUsuarioTO;
import co.gov.dian.muisca.identidad.admin.rest.cuentausuario.to.DRtaCuentaUsuarioTO;
import co.gov.dian.muisca.identidad.admin.rest.cuentausuario.to.DUsuarioCuentaTO;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.constantes.DPathServiciosOtp;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.enumeraciones.DCodigoTipoDocumento;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.enumeraciones.DTipoMedio;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.constantes.IDConstantesIdentidad;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.recuperacion.to.DDatos;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.recuperacion.to.DGenerarFirma;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.recuperacion.to.DMedioRecuperacion;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.recuperacion.to.DSolicitudGenerarFirma;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.to.nuevacuenta.DCodigoRespuestaTO;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.helper.impl.DRecursoURLAzure;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.helper.impl.DUtilAuth;
import co.gov.dian.muisca.inventario.acciones.api.identidad.general.DAccesoSeguridadREST;
import co.gov.dian.muisca.inventario.acciones.api.identidad.general.to.DToken;
import co.gov.dian.muisca.rut.acciones.DCmdAccConsIdentificacion;
import co.gov.dian.muisca.rut.acciones.DCmdAccConsPersonaRut;
import co.gov.dian.muisca.rut.acciones.DCmdAccConsRegistroRut;
import co.gov.dian.muisca.rut.acciones.DCmdAccConsUbicacion;
import co.gov.dian.muisca.rut.general.to.DIdentificacionTO;
import co.gov.dian.muisca.rut.general.to.DMascaraRutTO;
import co.gov.dian.muisca.rut.general.to.DPersonaRutTO;
import co.gov.dian.muisca.rut.general.to.DRegistroRutPKTO;
import co.gov.dian.muisca.rut.general.to.DRegistroRutTO;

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
 * Copyright: Copyright (c) 2019
 * </p>
 * 13/11/2019
 * 
 * @author rsuarezc
 *
 */
public class DCuentaUsuarioOperacionesImpl extends DRecursoIdentidadAdminCtaUsu implements IDCuentaUsuarioOperaciones {

	/**
	 * Logger
	 */
	private static Logger LOGGER = Logger.getLogger(DCuentaUsuarioOperacionesImpl.class);

	/**
	 * Dominio tipos de documento
	 */
	private static final Integer COD_DOMINIO_TIPO_DOCUMENTO = new Integer(109);
	private static final Integer FECHA_HASTA = new Integer(99991231);

	static {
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
				public void checkClientTrusted(X509Certificate[] paramArrayOfX509Certificate, String paramString) throws CertificateException {
					//
				}

				@Override
				public void checkServerTrusted(X509Certificate[] paramArrayOfX509Certificate, String paramString) throws CertificateException {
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
	 * Operacion sobre activar la cuenta de usuario
	 */
	@Override
	public Representation cuentaUsuario(Representation rep) throws Exception {
		//
		getResponse().setAccessControlAllowOrigin("*");
		DConfigCuentaUsuarioTO toConfigCuenta = null;
		//
		String valConfigCuenta = rep.getText();
		LOGGER.info("valConfigCuenta : " + valConfigCuenta);
		try {
			toConfigCuenta = fromJSON(valConfigCuenta, DConfigCuentaUsuarioTO.class);
			if (toConfigCuenta == null || toConfigCuenta.getOperacion() == null) {
				throw new DExcepcion("ERROR DATOS CONSULTA", "Error en los datos enviados para configuracion de cuenta");
			}
		} catch (Exception e) {
			LOGGER.error(e);
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), "Operaci\\u00F3n fallida", "Error en el proceso de validacion Informacion No valida transmitida."));
		}
		//
		DOperCtaUsuarioTO operacion = toConfigCuenta.getOperacion();
		String codigoOper = operacion.getCodigo();
		//
		if (DEnumOperacionesCuentaUsuario.VALIDAR_ACTIVAR_CUENTA.getCodigo().equals(codigoOper)) {
			return procesarHabilitarCuenta(toConfigCuenta);
		} else if (DEnumOperacionesCuentaUsuario.CAMBIAR_PSW_ACTIVCUENTA.getCodigo().equals(codigoOper)) {
			return procesarCambPswActivCuenta(toConfigCuenta);
		} else {
			LOGGER.error("Error en el proceso de validacion Informacion No valida transmitida - Operacion no valida, codigoOper:" + codigoOper);
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), "Operaci\\u00F3n fallida", "Error en el proceso de validacion Informacion No valida transmitida - Operacion no valida."));
		}
	}

	/**
	 * Cambiar psw
	 * 
	 * @param toConfigCuenta
	 * @return
	 * @throws Exception
	 */
	private Representation procesarCambPswActivCuenta(DConfigCuentaUsuarioTO toConfigCuenta) throws Exception {
		Representation representacion = null;
		LOGGER.info("Ingresa activar contraseña");
		String mensajeError = "";
		String mensajeExitoso = "";
		DRtaCuentaUsuarioTO rtaUsuarioCta = null;
		DCodigoRespuestaTO codigoRta = null;
		byte[] contrasenaUsuario;
		byte[] contrasenaNuevaUsuario;
		DLogContrasenaUsuarioAttTO attLogContrasena = new DLogContrasenaUsuarioAttTO();
		attLogContrasena.setCodEstado(DLogContrasenaUsuarioTO.COD_ESTADO_FALLIDO);
		//
		DUsuarioCuentaTO usuarioCuentaTO = toConfigCuenta.getUsuariocuenta();
		boolean continuarProcesoCambPsw = validarCambioPsw(toConfigCuenta);
		if (!continuarProcesoCambPsw) {
			mensajeError = IDConstantesCuentaUsuario.RESOURCE_BUNDLE_CUENTA_USUARIO.getString("detalle_mensaje_error_habilitar_cuenta_datosinconsistentes");
			codigoRta = new DCodigoRespuestaTO();
//				codigoRta.setCodigo(codigo);
			codigoRta.setTipoRta(DEnumTipoRta.RTA_NO_EXITOSA.getValue());
			codigoRta.setMensaje(mensajeError);
			rtaUsuarioCta = new DRtaCuentaUsuarioTO();
			rtaUsuarioCta.setCodigoRta(codigoRta);
			rtaUsuarioCta.setUsuariocuenta(usuarioCuentaTO);
			//
			definirStatusExcepcion(Status.SUCCESS_OK);
			return toJsonRepresentation(rtaUsuarioCta);
		}

		Integer tipoDocumento;
		try {
			tipoDocumento = Integer.valueOf(usuarioCuentaTO.getPersona().getTipoDocumento().trim());
		} catch (Exception e) {
			LOGGER.info("No fue posible obtener el tipo de documento numerico, se obtiene como cadena");
			tipoDocumento = DCodigoTipoDocumento.valueOf(usuarioCuentaTO.getPersona().getTipoDocumento().trim()).getCodTipoDoc();
		}
		String numDocumento = usuarioCuentaTO.getPersona().getNumDocumento().trim();
		String codUsuario = generarCodigoUsuario(tipoDocumento.toString(), numDocumento);
		boolean esFuncionario = habilitarParaFuncionario(tipoDocumento, numDocumento);
		boolean habilitarComoFuncionario = false;// Se agrega para evitar habilitar cuenta como funcionario, se debe verificar el
													// alcance de esta funcionalidad 2023-07-31
		try {
			// Datos psw
			String pswNuevo = usuarioCuentaTO.getDatosPwd().getContrasenaNuevaUsuario().trim();
//			String pswNuevoConfirm = usuarioCuentaTO.getDatosPwd().getContrasenaConfirmacionUsuario().trim();
			String pswUsuarioFuncionario = usuarioCuentaTO.getDatosPwd().getContrasenaUsuario();
			//
			contrasenaUsuario = null;
			if (pswUsuarioFuncionario != null && pswUsuarioFuncionario.trim().length() > 0) {
				contrasenaUsuario = Base64.getDecoder().decode(pswUsuarioFuncionario.trim().getBytes(StandardCharsets.UTF_8));
			}
			contrasenaNuevaUsuario = Base64.getDecoder().decode(pswNuevo.trim().getBytes(StandardCharsets.UTF_8));
			// byte[] contrasenaConfirmacionUsuario = pswNuevoConfirm.getBytes();
			//
			//
			boolean generarFirma = toConfigCuenta.getOtp() != null && !toConfigCuenta.getOtp().isEmpty();
			DRegistroRutTO regRut = obtenerDatosregistroRut(tipoDocumento, numDocumento);
			if (!generarFirma && regRut != null) {// Si no llega OTP y tiene rut debe generar error
				mensajeError = IDConstantesCuentaUsuario.RESOURCE_BUNDLE_CUENTA_USUARIO.getString("detalle_mensaje_error_habilitar_cuenta_datosinconsistentes");
				codigoRta = new DCodigoRespuestaTO();
//					codigoRta.setCodigo(codigo);
				codigoRta.setTipoRta(DEnumTipoRta.RTA_NO_EXITOSA.getValue());
				codigoRta.setMensaje(mensajeError);
				rtaUsuarioCta = new DRtaCuentaUsuarioTO();
				rtaUsuarioCta.setCodigoRta(codigoRta);
				rtaUsuarioCta.setUsuariocuenta(usuarioCuentaTO);
				//
				definirStatusExcepcion(Status.SUCCESS_OK);
				return toJsonRepresentation(rtaUsuarioCta);
			}
			DToken token = new DToken();
			token.setClientId(getClientIdFromHeader());
			token.setIdToken(getTokenFromHeader());
			if (generarFirma && regRut != null) {
				try {
					LOGGER.info("Ingresa a habilitar cuenta y generar firma");
					DSolicitudGenerarFirma solicitudGenerarFirma = new DSolicitudGenerarFirma();
					solicitudGenerarFirma.setIdentificacion(numDocumento);
					solicitudGenerarFirma.setOtp(toConfigCuenta.getOtp());
					solicitudGenerarFirma.setPassword(contrasenaNuevaUsuario);
					solicitudGenerarFirma.setTipoIdentificacion(DCodigoTipoDocumento.getEnum(tipoDocumento).name());
					solicitudGenerarFirma.setCodigoUsuario(codUsuario);
					DCmdAccCambiarClaveGenerarFirma cmdAccCambiarClaveGenerarFirma = getAccion("identidad.administracion.cambioClave.DCmdAccCambiarClaveGenerarFirma");
					cmdAccCambiarClaveGenerarFirma.inicializarHabilitarCuenta(solicitudGenerarFirma);
					cmdAccCambiarClaveGenerarFirma.ejecutar();
					String mensaje = cmdAccCambiarClaveGenerarFirma.getMensaje();
					if (cmdAccCambiarClaveGenerarFirma.getdRespuestaError() != null) {
						throw new DExcepcion(cmdAccCambiarClaveGenerarFirma.getdRespuestaError().getMensaje(), cmdAccCambiarClaveGenerarFirma.getdRespuestaError().getDescripcion());
					}

					attLogContrasena.setCodEstado(DLogContrasenaUsuarioTO.COD_ESTADO_EXITOSO);
					mensajeExitoso = IDConstantesCuentaUsuario.RESOURCE_BUNDLE_CUENTA_USUARIO.getString("detalle_mensaje_cambio_contrasena_correcto");
					// se coloca por defecto por problema en el front pra mostra mensaje de
					// habilitacion (Se debe revisar y ajustar para que funcione correctamente)
					esFuncionario = false;
					usuarioCuentaTO.setEsFuncionario(Boolean.valueOf(esFuncionario).toString());
					codigoRta = new DCodigoRespuestaTO();
//					codigoRta.setCodigo(codigo);
					codigoRta.setTipoRta(DEnumTipoRta.RTA_EXITOSA.getValue());
					codigoRta.setMensaje(mensaje);
					rtaUsuarioCta = new DRtaCuentaUsuarioTO();
					rtaUsuarioCta.setCodigoRta(codigoRta);
					rtaUsuarioCta.setUsuariocuenta(usuarioCuentaTO);
					//
					definirStatusExcepcion(Status.SUCCESS_CREATED);
					LOGGER.info("Termino habilitar cuenta y generar firma");
					return toJsonRepresentation(rtaUsuarioCta);
				} catch (DExcepcion e) {
					LOGGER.error("Error al habilitar cuenta para el usuario: " + tipoDocumento + "-" + numDocumento, e);
					co.gov.dian.muisca.inventario.acciones.api.identidad.admin.metodos.otp.DCmdAccCambiarClaveGenerarFirma cmdApiAccGenerarFirma = getAccion("inventario.api.identidad.admin.metodos.otp.DCmdAccCambiarClaveGenerarFirma");
					try {
						DSolicitudGenerarFirma solicitudGenerarFirma = new DSolicitudGenerarFirma();
						solicitudGenerarFirma.setIdentificacion(numDocumento);
						solicitudGenerarFirma.setOtp(toConfigCuenta.getOtp());
						solicitudGenerarFirma.setPassword(contrasenaNuevaUsuario);
						solicitudGenerarFirma.setTipoIdentificacion(DCodigoTipoDocumento.getEnum(tipoDocumento).name());
						solicitudGenerarFirma.setCodigoUsuario(codUsuario);
						cmdApiAccGenerarFirma.inicializarResetearCuenta(solicitudGenerarFirma);
						cmdApiAccGenerarFirma.ejecutar();
					} catch (DExcepcion e1) {
						LOGGER.info("Fallo inhabilitar cuenta", e1);
					}
					// String titulo = unaExcepcion.getMessage();
					Status status = Status.SERVER_ERROR_INTERNAL;
					String detalle = e.getMensajeDetallado();
					if (detalle.trim().endsWith("No cumple con las políticas de contraseñas.")) {
						detalle = "La nueva contraseña corresponde a una empleada previamente por usted para esta cuenta. Por favor verificar y corregir.";
					}
					if (detalle.startsWith("Error al obtener token")) {
						status = Status.CLIENT_ERROR_UNAUTHORIZED;
					}

					if (cmdApiAccGenerarFirma != null && cmdApiAccGenerarFirma.getdRespuestaError() != null) {
						status = Status.valueOf(cmdApiAccGenerarFirma.getdRespuestaError().getCodigo());
					}

					attLogContrasena.setCodEstado(DLogContrasenaUsuarioTO.COD_ESTADO_FALLIDO);
					definirStatusExcepcion(status);
					return toJsonRepresentation(new DRESTErrorResponse(status.getCode(), "Operaci\\u00F3n fallida", "Error en el procesamiento de la habilitacion de cuenta - cambio de contrasenia:" + detalle));

				} finally {
					crearLogCambioContrasena(attLogContrasena, tipoDocumento, numDocumento, esFuncionario);
				}
			} else {// Para el caso en que no genera firma

				DCmdAccCambiarClaveUsuario miComando = null;
				if (codUsuario != null && numDocumento != null) {
					miComando = (DCmdAccCambiarClaveUsuario) getAccion("arquitectura.seguridad.DCmdAccCambiarClaveUsuario");

					if (esFuncionario && habilitarComoFuncionario) {
						LOGGER.info("Habilitar cuenta como funcionario");
						if (contrasenaUsuario != null && contrasenaUsuario.length > 1) {
							miComando.inicializar(codUsuario, contrasenaUsuario, contrasenaNuevaUsuario);
						} else {
							// Lanzar mensaje error
							mensajeError = IDConstantesCuentaUsuario.RESOURCE_BUNDLE_CUENTA_USUARIO.getString("detalle_mensaje_cambio_contrasena_vacio_actual");
							codigoRta = new DCodigoRespuestaTO();
//							codigoRta.setCodigo(codigo);
							codigoRta.setTipoRta(DEnumTipoRta.RTA_NO_EXITOSA.getValue());
							codigoRta.setMensaje(mensajeError);
							rtaUsuarioCta = new DRtaCuentaUsuarioTO();
							rtaUsuarioCta.setCodigoRta(codigoRta);
							rtaUsuarioCta.setUsuariocuenta(usuarioCuentaTO);
							//
							definirStatusExcepcion(Status.SUCCESS_OK);
							return toJsonRepresentation(rtaUsuarioCta);
						}
					} else {
						LOGGER.info("Habilitar cuenta normal. Es funcionario: " + esFuncionario);
						miComando.inicializarEstablecerContrasena(codUsuario, contrasenaNuevaUsuario);
					}
					//
					miComando.ejecutar();
					//
					attLogContrasena.setCodEstado(DLogContrasenaUsuarioTO.COD_ESTADO_EXITOSO);
					//
					mensajeExitoso = IDConstantesCuentaUsuario.RESOURCE_BUNDLE_CUENTA_USUARIO.getString("detalle_mensaje_cambio_contrasena_correcto");
					//
//				if(toConfigCuenta.getOtp()!=null && !toConfigCuenta.getOtp().isEmpty()) {
//					aca;
//				}
					esFuncionario = false;// se coloca por defecto por problema en el front pra mostra mensaje de
											// habilitacion (Se debe revisar y ajustar para que funcione correctamente)
					usuarioCuentaTO.setEsFuncionario(Boolean.valueOf(esFuncionario).toString());
					codigoRta = new DCodigoRespuestaTO();
//					codigoRta.setCodigo(codigo);
					codigoRta.setTipoRta(DEnumTipoRta.RTA_EXITOSA.getValue());
					codigoRta.setMensaje(mensajeExitoso);
					rtaUsuarioCta = new DRtaCuentaUsuarioTO();
					rtaUsuarioCta.setCodigoRta(codigoRta);
					rtaUsuarioCta.setUsuariocuenta(usuarioCuentaTO);
					//
					definirStatusExcepcion(Status.SUCCESS_CREATED);
					LOGGER.info("Termino habilitar cuenta");
					return toJsonRepresentation(rtaUsuarioCta);
				}
			}
		} catch (DExcepcion unaExcepcion) {

			// String titulo = unaExcepcion.getMessage();
			String detalle = unaExcepcion.getMensajeDetallado();
			if (detalle.trim().endsWith("No cumple con las políticas de contraseñas.")) {
				detalle = "La nueva contraseña corresponde a una empleada previamente por usted para esta cuenta. Por favor verificar y corregir.";
			} /* fin de if */
			attLogContrasena.setCodEstado(DLogContrasenaUsuarioTO.COD_ESTADO_FALLIDO);

			definirStatusExcepcion(Status.SERVER_ERROR_INTERNAL);
			return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(), "Operaci\\u00F3n fallida", "Error en el procesamiento de la habilitacion de cuenta - cambio de contrasenia:" + detalle));

		} finally {
			crearLogCambioContrasena(attLogContrasena, tipoDocumento, numDocumento, esFuncionario);
		}

		LOGGER.info("Cod Usuario generado:" + codUsuario);

		return representacion;
	}

	/**
	 * 
	 * @param toConfigCuenta
	 * @return
	 * @throws ParseException
	 */
	private boolean validarCambioPsw(DConfigCuentaUsuarioTO toConfigCuenta) throws ParseException {
		boolean resultado = false;
		try {
			DUsuarioCuentaTO usuarioCuentaTO = toConfigCuenta.getUsuariocuenta();
			if (usuarioCuentaTO != null && usuarioCuentaTO.getPersona() != null && usuarioCuentaTO.getPersona().getTipoDocumento() != null && usuarioCuentaTO.getPersona().getNumDocumento() != null
					&& usuarioCuentaTO.getPersona().getFechaExpedicionDoc() != null && usuarioCuentaTO.getPersona().getTipoDocumento().trim().length() > 0 && usuarioCuentaTO.getPersona().getNumDocumento().trim().length() > 0
					&& usuarioCuentaTO.getPersona().getFechaExpedicionDoc().trim().length() > 0 && usuarioCuentaTO.getDatosPwd() != null && usuarioCuentaTO.getDatosPwd().getContrasenaNuevaUsuario() != null
					&& usuarioCuentaTO.getDatosPwd().getContrasenaConfirmacionUsuario() != null && usuarioCuentaTO.getDatosPwd().getContrasenaNuevaUsuario().trim().length() > 0
					&& usuarioCuentaTO.getDatosPwd().getContrasenaConfirmacionUsuario().trim().length() > 0) {
				Integer tipoDocumento;
				try {
					tipoDocumento = Integer.valueOf(usuarioCuentaTO.getPersona().getTipoDocumento().trim());
				} catch (Exception e) {
					LOGGER.info("No fue posible obtener el tipo de documento numerico, se obtiene como cadena");
					tipoDocumento = DCodigoTipoDocumento.valueOf(usuarioCuentaTO.getPersona().getTipoDocumento().trim()).getCodTipoDoc();
				}
				String numDocumento = usuarioCuentaTO.getPersona().getNumDocumento().trim();
				String fechaExpedicion = usuarioCuentaTO.getPersona().getFechaExpedicionDoc().trim();
				Integer fecExpedicionDoc;
				try {
					fecExpedicionDoc = Integer.valueOf(fechaExpedicion);
				} catch (Exception e) {
					LOGGER.info("No fue posible obtener la fecha numerica, se obtiene como cadena");
					fecExpedicionDoc = DFechaUtils.getFechaNegocio(fechaExpedicion, "yyyy-MM-dd");
				}
				String codUsuario = generarCodigoUsuario(tipoDocumento.toString(), numDocumento);
				// Datos psw
				String pswNuevo;
				//
				String pswNuevoConfirm;
				try {
					pswNuevo = usuarioCuentaTO.getDatosPwd().getContrasenaNuevaUsuario().trim();
					byte[] pswNuevoByte = Base64.getDecoder().decode(pswNuevo.getBytes(StandardCharsets.UTF_8));
					pswNuevo = new String(pswNuevoByte, StandardCharsets.UTF_8);
					pswNuevoConfirm = usuarioCuentaTO.getDatosPwd().getContrasenaConfirmacionUsuario().trim();
					byte[] pswNuevoConfirmByte = Base64.getDecoder().decode(pswNuevoConfirm.getBytes(StandardCharsets.UTF_8));
					pswNuevoConfirm = new String(pswNuevoConfirmByte, StandardCharsets.UTF_8);
				} catch (Exception e) {
					LOGGER.error("Error validando el password para activar cuenta usuario...", e);
					return false;
				}
				//
				LOGGER.info("Cod Usuario generado:" + codUsuario);
				// valida que el usuario exista
				DUsuarioTO unUsuario = consultarUsuario(codUsuario);
				//
				if (unUsuario == null) {
					LOGGER.error("El usuario no existe para realizar el cambio de psw activacion cuenta, codUsuario:" + codUsuario);
					return false;
				}
				//
				if (validarFechaExpedicion(unUsuario.getUsuarioAtt().getIdePersonaRut(), darFormatoFecha(fecExpedicionDoc), tipoDocumento, numDocumento)) {
					// Validacion si la cuenta ya fue activada
					boolean validoLDAP = validarCuentaActivaEnLDAP(unUsuario, codUsuario);
					// validoLDAP = false;
					if (validoLDAP) {
						LOGGER.error("la cuenta del usuario ya se encuentra activada, codUsuario:" + codUsuario);
						return false;
					}
					//
					if (!pswNuevo.equals(pswNuevoConfirm)) {
						LOGGER.error("la contrasenias no coinciden, por favor verificar contrasenias" + codUsuario);
						return false;
					}
					//
					resultado = true;
					//
				} else {
					LOGGER.error("Los datos de identificacion no coinciden con el Usuario: " + codUsuario);
					return false;
				}
			}
		} catch (DExcepcion e) {
			//
			LOGGER.error("Error validando cambio de password activar cuenta usuario...", e);
		}
		return resultado;
	}

	/**
	 * Habilitar activar cuenta
	 * 
	 * @param toConfigCuenta
	 * @return
	 * @throws Exception
	 */
	private Representation procesarHabilitarCuenta(DConfigCuentaUsuarioTO toConfigCuenta) throws Exception {
		Representation representacion = null;
		String mensajeError = "";
		String mensajeExitoso = "";
		String keyMensajeError = "";
		DRtaCuentaUsuarioTO rtaUsuarioCta = null;
		DCodigoRespuestaTO codigoRta = null;
		try {
			DUsuarioCuentaTO usuarioCuentaTO = toConfigCuenta.getUsuariocuenta();
			if (usuarioCuentaTO != null && usuarioCuentaTO.getPersona() != null && usuarioCuentaTO.getPersona().getTipoDocumento() != null && usuarioCuentaTO.getPersona().getNumDocumento() != null
					&& usuarioCuentaTO.getPersona().getFechaExpedicionDoc() != null && usuarioCuentaTO.getPersona().getTipoDocumento().trim().length() > 0 && usuarioCuentaTO.getPersona().getNumDocumento().trim().length() > 0
					&& usuarioCuentaTO.getPersona().getFechaExpedicionDoc().trim().length() > 0) {
				Integer tipoDocumento;
				try {
					tipoDocumento = Integer.valueOf(usuarioCuentaTO.getPersona().getTipoDocumento().trim());
				} catch (Exception e) {
					LOGGER.info("No fue posible obtener el tipo de documento numerico, se obtiene como cadena");
					tipoDocumento = DCodigoTipoDocumento.valueOf(usuarioCuentaTO.getPersona().getTipoDocumento().trim()).getCodTipoDoc();
				}
				String numDocumento = usuarioCuentaTO.getPersona().getNumDocumento().trim();
				String fechaExpedicion = usuarioCuentaTO.getPersona().getFechaExpedicionDoc().trim();
				Integer fecExpedicionDoc;
				try {
					fecExpedicionDoc = Integer.valueOf(fechaExpedicion);
				} catch (Exception e) {
					LOGGER.info("No fue posible obtener la fecha numerica, se obtiene como cadena");
					fecExpedicionDoc = DFechaUtils.getFechaNegocio(fechaExpedicion, "yyyy-MM-dd");
				}
				String codUsuario = generarCodigoUsuario(tipoDocumento.toString(), numDocumento);
				LOGGER.info("Cod Usuario generado:" + codUsuario);
				// valida que el usuario exista
				DUsuarioTO unUsuario = consultarUsuario(codUsuario);
				Integer permiteCrearCuenta = null;
				if (unUsuario == null) {
					// Usuario no existe, se crea con la informacion encontrada en el RUT
					permiteCrearCuenta = crearUsuarioConRut(tipoDocumento, numDocumento);
					if (permiteCrearCuenta != null) {
						if (permiteCrearCuenta.intValue() == 0) {
							unUsuario = consultarUsuario(codUsuario);
						} else {
							// generar mensajes de error
							keyMensajeError = manejoMensajesError(permiteCrearCuenta);
							if (keyMensajeError != null) {
								mensajeError = IDConstantesCuentaUsuario.RESOURCE_BUNDLE_CUENTA_USUARIO.getString(keyMensajeError);
								codigoRta = new DCodigoRespuestaTO();
//								codigoRta.setCodigo(codigo);
								codigoRta.setTipoRta(DEnumTipoRta.RTA_NO_EXITOSA.getValue());
								codigoRta.setMensaje(mensajeError);
								rtaUsuarioCta = new DRtaCuentaUsuarioTO();
								rtaUsuarioCta.setCodigoRta(codigoRta);
								//
								definirStatusExcepcion(Status.SUCCESS_OK);
								return toJsonRepresentation(rtaUsuarioCta);
							}
						}
					}
				}
				//
				if (unUsuario == null) {
					// Lanzar mensaje error
					mensajeError = IDConstantesCuentaUsuario.RESOURCE_BUNDLE_CUENTA_USUARIO.getString("detalle_mensaje_error_habilitar_cuenta_no_hay_usuario");
					codigoRta = new DCodigoRespuestaTO();
//					codigoRta.setCodigo(codigo);
					codigoRta.setTipoRta(DEnumTipoRta.RTA_NO_EXITOSA.getValue());
					codigoRta.setMensaje(mensajeError);
					rtaUsuarioCta = new DRtaCuentaUsuarioTO();
					rtaUsuarioCta.setCodigoRta(codigoRta);
					//
					definirStatusExcepcion(Status.SUCCESS_OK);
					return toJsonRepresentation(rtaUsuarioCta);
				}

				//
				if (validarFechaExpedicion(unUsuario.getUsuarioAtt().getIdePersonaRut(), darFormatoFecha(fecExpedicionDoc), tipoDocumento, numDocumento)) {
					// Validacion si la cuenta ya fuï¿½ activada
//					boolean enProduccion = DPropiedadesMuisca.getInstance().getProperty("EN_PRODUCCION")
//							.equals("true");

					boolean validoLDAP = validarCuentaActivaEnLDAP(unUsuario, codUsuario);
					// validoLDAP = false;
					if (validoLDAP) {
						// Lanzar mensaje error
						mensajeError = IDConstantesCuentaUsuario.RESOURCE_BUNDLE_CUENTA_USUARIO.getString("detalle_mensaje_error_habilitar_cuenta_esta_activa");
						codigoRta = new DCodigoRespuestaTO();
//						codigoRta.setCodigo(codigo);
						codigoRta.setTipoRta(DEnumTipoRta.RTA_CUENTA_YA_HABILITADA.getValue());
						codigoRta.setMensaje(mensajeError);
						rtaUsuarioCta = new DRtaCuentaUsuarioTO();
						rtaUsuarioCta.setCodigoRta(codigoRta);
						//
						definirStatusExcepcion(Status.SUCCESS_OK);
						return toJsonRepresentation(rtaUsuarioCta);
					}
					//
					boolean esFuncionario = habilitarParaFuncionario(tipoDocumento, numDocumento);
					// Se valida si el usuario tiene rut
					Boolean tieneRut = false;
					DRegistroRutTO regRut = obtenerDatosregistroRut(tipoDocumento, numDocumento);
					List<DMedioRecuperacion> medios = new ArrayList<DMedioRecuperacion>(0);
					if (regRut != null) {// Si tiene rut se busca los medios de resuperacion
						tieneRut = true;
						medios = getMediosEnvio(unUsuario);
					}
					//
					mensajeExitoso = IDConstantesCuentaUsuario.RESOURCE_BUNDLE_CUENTA_USUARIO.getString("detalle_mensaje_titulo_crear_cuenta_usuario");
					//
					usuarioCuentaTO.setEsFuncionario(Boolean.valueOf(esFuncionario).toString());
					codigoRta = new DCodigoRespuestaTO();
					// Se agrega los medios para envio de OTP
					DDatos datos = new DDatos(medios);
//					codigoRta.setCodigo(codigo);
					datos.setTieneRut(tieneRut.toString());
					codigoRta.setDatos(datos);
					codigoRta.setTipoRta(DEnumTipoRta.RTA_EXITOSA.getValue());
					codigoRta.setMensaje(mensajeExitoso);
					rtaUsuarioCta = new DRtaCuentaUsuarioTO();
					rtaUsuarioCta.setCodigoRta(codigoRta);
					rtaUsuarioCta.setUsuariocuenta(usuarioCuentaTO);
					//
					definirStatusExcepcion(Status.SUCCESS_CREATED);
					return toJsonRepresentation(rtaUsuarioCta);
					//
				} else {
					mensajeError = IDConstantesCuentaUsuario.RESOURCE_BUNDLE_CUENTA_USUARIO.getString("detalle_mensaje_error_habilitar_cuenta_expedicion_invalida");
					codigoRta = new DCodigoRespuestaTO();
//					codigoRta.setCodigo(codigo);
					codigoRta.setTipoRta(DEnumTipoRta.RTA_NO_EXITOSA.getValue());
					codigoRta.setMensaje(mensajeError);
					rtaUsuarioCta = new DRtaCuentaUsuarioTO();
					rtaUsuarioCta.setCodigoRta(codigoRta);
					//
					definirStatusExcepcion(Status.SUCCESS_OK);
					return toJsonRepresentation(rtaUsuarioCta);
				}

			} else {
				// Lanzar error de datos transmitidos
				LOGGER.error("Debe diligenciar el tipo, numero de documento y fecha de expedicion del documento.");
				definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
				representacion = toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), "Operaci\\u00F3n fallida", "Debe diligenciar el tipo, numero de documento y fecha de expedicion del documento."));
			}

		} catch (Exception e) {
			LOGGER.error("Error Exception:", e);
			definirStatusExcepcion(Status.SERVER_ERROR_INTERNAL);
			return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(), "Operaci\\u00F3n fallida", "Error en el procesamiento de la habilitacion de cuenta:" + e.getMessage()));
		}
		//
		return representacion;
	}

	/**
	 * Se valida si la persona es un funcionario, en tal caso se devuelve true
	 * Adicionalmente se consulta la persona registrada y se obtiene el numero de
	 * documento RUT Esta pendiente confirmar el procesamiento en caso de ser un RUT
	 * migrado.
	 * 
	 * @return true si es funcionario, false de lo contrario
	 * @throws DExcepcion
	 */
	private boolean habilitarParaFuncionario(Integer tipoDocumento, String numDocumento) throws DExcepcion {
		// Se verifica si el usuario es funcionario o contribuyente
		boolean esFuncionario = consultarFuncionarioPorIdentificacion(tipoDocumento, numDocumento) != null;

		return esFuncionario;
	}

	/**
	 * Se consulta en la tabla hum_funcionarios por tipo de documento y numero de
	 * identificacion
	 * 
	 * @return DFuncionarioTO objeto con la informacion del funcionario, null si no
	 *         se recupera informacion
	 * @throws DExcepcion
	 */
	private DFuncionarioTO consultarFuncionarioPorIdentificacion(Integer tipoDocumento, String numDocumento) throws DExcepcion {
		DBusAccionesDelegateArq delegado = new DBusAccionesDelegateArq();

		DCmdAccConsFuncionario miComando = (DCmdAccConsFuncionario) delegado.getComando("arquitectura.gestionhumana.DCmdAccConsFuncionario");
		DFuncionarioAttTO attFuncionario = new DFuncionarioAttTO();
		Integer tipoDocumentoInterno = obtenerCodigoDominioInterno(tipoDocumento.toString());
		attFuncionario.setIdeTipoDocumento(tipoDocumentoInterno);
		attFuncionario.setNumDocumentoIdent(numDocumento);
		miComando.inicializar(attFuncionario);

		miComando.ejecutar();

		return miComando.getFuncionario();
	}

	/**
	 * Retorna el identificador del mensaje generado al momento de crear el usuario
	 * 
	 * @param permiteCrearCuenta
	 */
	private String manejoMensajesError(int permiteCrearCuenta) {
		String mensajeError = null;
		switch (permiteCrearCuenta) {
		case 1:
			mensajeError = "mensaje_error_nit_no_existe";

			break;
		case 2:
			mensajeError = "mensaje_error_persona_no_natural";
			break;
		case 3:
			mensajeError = "mensaje_error_ya_existe_registro";
			break;
		case 4:
			mensajeError = "mensaje_error_estado_invalido_rut";
			break;
		case 5:
			mensajeError = "mensaje_error_num_doc_rut_invalido";
			break;
		default:
			break;
		}

		return mensajeError;
	}

	/**
	 * Convierte la fecha de expedicion en formato FechaHoraNegocio yyyyMMdd
	 * 
	 * @param fecha Numero con la fecha de expedicion, el patron de fecha de entrada
	 *              debe ser ddMMyyyy
	 * @return fecha en formato negocio, null si ocurre error en la conversion
	 */
	private Integer darFormatoFecha(Integer fecha) {
		Integer fechaInteger = null;

		if (fecha != null && fecha > 0) {
			String strFecha = fecha.toString();
			try {
				if (strFecha.length() > 8 || strFecha.length() < 8) {
					throw new ParseException("Fecha Expedición menor de 7 digitos o mayor a 8 digitos", 0);
				}

				SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
				Date fechaFormatoInicial = sdf.parse(strFecha);
				fechaInteger = DFechaUtils.getFechaNegocio(fechaFormatoInicial);
			} catch (ParseException pe) {
				LOGGER.error("Fecha de expedicion invalida, no se pudo convertir a fecha de negocio", pe);
				fechaInteger = null;
			}
		}

		return fechaInteger;
	}

	/**
	 * Se valida si la cuenta existe en el LDAP, si no existe se crea la cuenta Con
	 * la cuenta consultada o creada, se valida si la cuenta se encuentra activa
	 * 
	 * @param unUsuario DUsuarioTO informacion del usuario consultado
	 * @return true si la cuenta esta activa en LDAP, false de lo contrario
	 * @throws DExcepcion
	 */
	private boolean validarCuentaActivaEnLDAP(DUsuarioTO unUsuario, String codUsuario) throws DExcepcion {
		DBusAccionesDelegateArq delegado = new DBusAccionesDelegateArq();
		/**
		 * Se verifica que la cuenta no este activa
		 * 
		 * @importante: La idea es que los usuarios ya esten en la base de datos y se
		 *              creen en demanda en ldap. Hay dos esquemas de creacion de
		 *              usuarios en ldap bajo demanda. La opcion de menu que crea todo,
		 *              desde RUT, y esta, que solo publica en ldap
		 */

		DCmdAccExisteUsuarioEnLDAP accionConsultaLDAP = (DCmdAccExisteUsuarioEnLDAP) delegado.getComando("arquitectura.seguridad.DCmdAccExisteUsuarioEnLDAP");

		accionConsultaLDAP.inicializar(codUsuario);
		accionConsultaLDAP.ejecutar();
		Boolean existe = accionConsultaLDAP.getExisteUsuario();
		if (existe != null && !existe.booleanValue()) {
			// crearlo
			DCmdAccCrearUsuarioEnLDAP accCrearUsuario = (DCmdAccCrearUsuarioEnLDAP) delegado.getComando("arquitectura.seguridad.DCmdAccCrearUsuarioEnLDAP", false);
			accCrearUsuario.inicializar(unUsuario);
			accCrearUsuario.ejecutar();
		}

		DCmdAccCuentaUsuarioActivaLDAP servicioConsultaCuentaActiva = (DCmdAccCuentaUsuarioActivaLDAP) getAccion("arquitectura.seguridad.DCmdAccCuentaUsuarioActivaLDAP");
		servicioConsultaCuentaActiva.inicializar(codUsuario);
		servicioConsultaCuentaActiva.ejecutar();
		return servicioConsultaCuentaActiva.isCuentaActivada();
	}

	/**
	 * Se consulta la informacion de la fecha de expedicion del documento en la
	 * tabla mas_identificaciones
	 * 
	 * @return true si es valida, false de lo contrario.
	 */
	private boolean validarFechaExpedicion(long idPersonaRut, Integer fechaExpedicion, Integer tipoDocumento, String numIdentif) throws DExcepcion {
		boolean fechaExpedicionValida = true;

		DCmdAccConsIdentificacion miComando = (DCmdAccConsIdentificacion) getAccion("rut.DCmdAccConsIdentificacion");
		miComando.inicializarConsultarPorIdePersonaFecHasta(idPersonaRut, FECHA_HASTA);
		miComando.ejecutar();

		DIdentificacionTO identificacion = miComando.getIdentificacion();
		if (identificacion != null) {
			Integer tipoDocInterno = obtenerCodigoDominioInterno(tipoDocumento.toString());

			if (identificacion.getPK().getNumIdentificacion() != null && identificacion.getPK().getNumIdentificacion().equals(numIdentif) && identificacion.getPK().getIdeTipoIdentificacion() != null
					&& identificacion.getPK().getIdeTipoIdentificacion().equals(tipoDocInterno) && identificacion.getAtt().getFecExpedicion() != null && identificacion.getAtt().getFecExpedicion() > 0) {

				fechaExpedicionValida = false;

				if (fechaExpedicion == null) {
					LOGGER.error("Error en el diligenciamiento de la activacion de la cuenta");
//	            	administrarMensaje(LOGGER, IDConstantesWeb.MSG_BUNDLE_ARQ,
//	            			"mensaje_error_habilitar_cuenta_expedicion_no_diligenciada", null, 
//	                        DMensajeFaces.COD_TIPO_ERROR);	
				} else if (identificacion.getAtt().getFecExpedicion().equals(fechaExpedicion)) {
					fechaExpedicionValida = true;
				}
			}
		}

		return fechaExpedicionValida;
	}

	/**
	 * Se encarga de crear el usuario con la informacion obtenida en las tablas
	 * mas_personas_rut y mas_registros_rut
	 * 
	 * @param tipoDocumento
	 * @param numIdentificacion
	 * @return
	 * @throws DExcepcion
	 */
	private Integer crearUsuarioConRut(Integer tipoDocumento, String numIdentificacion) throws DExcepcion {
		Integer permiteCrearCuenta = null;
		// Se consulta el registro de la persona para obtener el ide_persona_rut
		DPersonaTO toPersona = consultarPersona(tipoDocumento, numIdentificacion);

		if (toPersona != null && toPersona.getPersonaAtt() != null && toPersona.getPersonaAtt().getIdMasMascarasRut() != null) {

			// Se consulta el registro rut asociado a la persona
			DRegistroRutTO toRegistroRut = consultarRegistroRut(toPersona.getPersonaAtt().getIdMasMascarasRut());

			if (toRegistroRut != null && toRegistroRut.getAtt() != null && toRegistroRut.getAtt().getNumNit() != null && toRegistroRut.getAtt().getIdeDocumentoRut() != null) {

				DCmdAccCrearCuentaUsuario miComando = (DCmdAccCrearCuentaUsuario) getAccion("arquitectura.seguridad.DCmdAccCrearCuentaUsuario");
				miComando.inicializar(toRegistroRut.getAtt().getNumNit(), toRegistroRut.getAtt().getIdeDocumentoRut());
				miComando.ejecutar();
				//
				permiteCrearCuenta = miComando.getPermiteCrearCuenta();
			}
		}

		return permiteCrearCuenta;
	}

	/**
	 * 
	 * @param tipoDocumento
	 * @param numIdentificacion
	 * @return
	 * @throws DExcepcion
	 */
	private DRegistroRutTO obtenerDatosregistroRut(Integer tipoDocumento, String numIdentificacion) throws DExcepcion {
		// Se consulta el registro de la persona para obtener el ide_persona_rut
		Integer tipoDocumentoInterno = obtenerCodigoDominioInterno(tipoDocumento.toString());
		DPersonaRutTO toPersonaRut = consultarPersonaRut(tipoDocumentoInterno, numIdentificacion);
		if (toPersonaRut != null && toPersonaRut.getPk() != null && toPersonaRut.getPk().getIdeMascaraRut() != null) {
			// Se consulta el registro rut asociado a la persona
			DRegistroRutTO toRegistroRut = consultarRegistroRut(toPersonaRut.getPk().getIdeMascaraRut());

			if (toRegistroRut != null && toRegistroRut.getAtt() != null && toRegistroRut.getAtt().getNumNit() != null && toRegistroRut.getAtt().getIdeDocumentoRut() != null) {
				return toRegistroRut;
			}
		}
		return null;
	}

	/**
	 * Consulta el registro RUT utilizando el idePersonaRut
	 * 
	 * @param idePersonaRut long
	 * @return DRegistroRutTO
	 * @throws DExcepcion
	 */
	private final DRegistroRutTO consultarRegistroRut(long idePersonaRut) throws DExcepcion {
		DRegistroRutPKTO pkRegistroRut = new DRegistroRutPKTO();
		pkRegistroRut.setIdePersonaRut(idePersonaRut);
		DCmdAccConsRegistroRut comando = (DCmdAccConsRegistroRut) getAccion("rut.DCmdAccConsRegistroRut");
		comando.inicializarConsultarPorPK(pkRegistroRut);
		comando.ejecutar();

		return comando.getRegistroRut();
	}

	/**
	 * Consulta el TO de la Persona
	 * 
	 * @param tipoDocumento Integer
	 * @param numDocumento  String
	 * @return DPersonaTO
	 * @throws DExcepcion
	 */
	private DPersonaTO consultarPersona(Integer tipoDocumento, String numDocumento) throws DExcepcion {
		Integer tipoDocInterno = obtenerCodigoDominioInterno(tipoDocumento.toString());

		DCmdAccConsPersona comando = (DCmdAccConsPersona) getAccion("arquitectura.seguridad.DCmdAccConsPersona");
		DPersonaAttTO attPersona = new DPersonaAttTO();
		attPersona.setIdeTipoDocumento(tipoDocInterno);
		attPersona.setNumIdentVigente(numDocumento);

		DPersonaTO toPersona = new DPersonaTO(null, attPersona);
		comando.inicializar(toPersona);
		comando.setConsultaFuenteAutorizados(true);
		comando.ejecutar();
		return comando.getPersonaTO();
	}

	private DPersonaRutTO consultarPersonaRut(Integer tipoDocumento, String numDocumento) throws DExcepcion {
		DCmdAccConsPersonaRut comando = (DCmdAccConsPersonaRut) getAccion("rut.DCmdAccConsPersonaRut");
		comando.inicializarConsPersoMasConfi(tipoDocumento, numDocumento);
		comando.ejecutar();
		comando.getMascaraRut();
		return comando.getPersonaRut();
	}

	/**
	 * Obtiene el valor interno de un atributo de dominio para los tipos de
	 * documento
	 * 
	 * @param valorDominio
	 * @return
	 * @throws DExcepcion
	 */
	private Integer obtenerCodigoDominioInterno(String valorDominio) throws DExcepcion {
		Integer codDominioInterno = null;
		DValorDominioAttTO attValorDominio = new DValorDominioAttTO();
		attValorDominio.setCodDominio(COD_DOMINIO_TIPO_DOCUMENTO);
		attValorDominio.setValor(valorDominio);
		List<DValorDominioTO> valoresDominio = consultarValoresDominio(attValorDominio);
		DValorDominioTO toDominio = valoresDominio.get(0);
		if (toDominio != null) {
			codDominioInterno = toDominio.getValorDominioPK().getCodigo();
		}

		return codDominioInterno;
	}

	/**
	 * Consulta los valores de dominio utilizando los atributos de dominio
	 * 
	 * @param attValorDominio DValorDominioAttTO
	 * @return List
	 * @throws DExcepcion
	 */
	private final List<DValorDominioTO> consultarValoresDominio(DValorDominioAttTO attValorDominio) throws DExcepcion {
		DCmdAccConsValorDominio comandoDominio = (DCmdAccConsValorDominio) getAccion("arquitectura.valoresdominio.DCmdAccConsValorDominio");
		comandoDominio.inicializarConsultaPorATT(attValorDominio);
		comandoDominio.ejecutar();
		List<DValorDominioTO> valoresDominio = new ArrayList<DValorDominioTO>(comandoDominio.getValoresDominio());

		return valoresDominio;
	}

	/**
	 * Consulta la informacion del usuario en MAS_PERSONAS_RUT
	 * 
	 * @return DUsuarioTO objeto de transporte con la informacion del usuario creado
	 * @throws DExcepcion
	 */
	private DUsuarioTO consultarUsuario(String codUsuario) throws DExcepcion {
		DBusAccionesDelegateArq delegado = new DBusAccionesDelegateArq();

		DCmdAccConsUsuarios miComando = (DCmdAccConsUsuarios) delegado.getComando("arquitectura.seguridad.DCmdAccConsUsuarios");
		DUsuarioAttTO miUsuarioAtt = new DUsuarioAttTO();
		miUsuarioAtt.setCodigo(codUsuario);
		DUsuarioTO to = new DUsuarioTO(null, miUsuarioAtt);
		miComando.iniciar(to);

		miComando.ejecutar();

		return miComando.getUsuarioTO();
	}

	/**
	 * Crea un registro en la tabla de logs con el resultado del cambio de
	 * contraseï¿½a o activaciï¿½n de la cuenta
	 * 
	 * @param attLogContrasena DLogContrasenaUsuarioAttTO
	 */
	private void crearLogCambioContrasena(DLogContrasenaUsuarioAttTO attLogContrasena, Integer tipoDocumento, String numDocumento, boolean esFuncionario) {
		try {
			DOrganizacionAttTO attOrganizacion = new DOrganizacionAttTO();

			if (getContextoSeguridad().getUsuario().equals(DSingleSignFiltro.ID_USUARIO_INVITADO) && numDocumento != null) {
				attLogContrasena.setCodActividad(DLogContrasenaUsuarioTO.COD_ACTIVIDAD_ACTIVAR_CUENTA);

				/**
				 * Consultamos el IDE_PERSONA y IDE_ORGANIZACION para guardarlos en el Log.
				 * Consultamos el valor del dominio
				 */
				Integer tipoDocumentoInterno = obtenerCodigoDominioInterno(tipoDocumento.toString());
				DMascaraRutTO toMascaraRut = consultarPersonaPorDocumento(tipoDocumentoInterno, numDocumento);

				if (toMascaraRut != null) {
					attLogContrasena.setIdePersonaRut(toMascaraRut.getPK().getIdePersonaRut());
				}

				// Si es funcionario se asigna el ide organizacion de la DIAN
				if (esFuncionario) {
					attLogContrasena.setIdeOrganizacion(IDConstantesAplicacion.CODIGO_ORGANIZACION_DIAN);
				} else {
					DRegistroRutTO regRut = obtenerDatosregistroRut(tipoDocumento, numDocumento);
					if (regRut != null && regRut.getAtt() != null && regRut.getAtt().getNumNit() != null) {
						attOrganizacion.setNumNit(regRut.getAtt().getNumNit());
					} else {
						attLogContrasena.setIdeOrganizacion(IDConstantesAplicacion.CODIGO_ORGANIZACION_DECLARANTE);
					}
				}
			} else {
				// Lanzar excepcion porque no deberia ser algo normal
				throw new DExcepcion("Fallo al crear log cambio contraseña", "Existe un contexto de seguridad establecido diferente al de INVITADO, por favor cierre su sesión");
			}

			if (attOrganizacion.getIdePersona() != null || attOrganizacion.getNumNit() != null) {
				// Consultamos la organizacion
				DOrganizacionTO toOrganizacion = consultarOrganizacion(attOrganizacion);
				if (toOrganizacion != null) {
					attLogContrasena.setIdeOrganizacion(toOrganizacion.getOrganizacionPK().getCodigo());
				} else {
					attLogContrasena.setIdeOrganizacion(IDConstantesAplicacion.CODIGO_ORGANIZACION_DECLARANTE);
				}
			}
			// Comando de creaciï¿½n del log
			DCmdAccCrearLogContrasenaUsuario comandoLog = (DCmdAccCrearLogContrasenaUsuario) getAccion("arquitectura.logs.DCmdAccCrearLogContrasenaUsuario");
			attLogContrasena.setValFecha(new Date());
			comandoLog.inicializar(new DLogContrasenaUsuarioTO(attLogContrasena));
			comandoLog.ejecutar();

		} catch (DExcepcion dex) {
			LOGGER.error("DExcepcion Error creando el log de cambio de contraseña.");
			LOGGER.error(this, dex);
		} catch (Exception ex) {
			LOGGER.error("Exception Error creando el log de cambio de contraseña.");
			LOGGER.error(this, ex);
		}
	}

	/**
	 * Consulta las organizaciones por cï¿½digo
	 * 
	 * @param attOrganizacion DOrganizacionPKTO
	 * @return DOrganizacionTO
	 * @throws DExcepcion
	 */
	private final DOrganizacionTO consultarOrganizacion(DOrganizacionAttTO attOrganizacion) throws DExcepcion {
		DCmdAccConsCatalogoOrganizaciones comando = (DCmdAccConsCatalogoOrganizaciones) getAccion("arquitectura.tablasbasicas.DCmdAccConsCatalogoOrganizaciones");
		comando.inicializarConsultaGenerica(attOrganizacion);
		comando.ejecutar();
		List organizaciones = new ArrayList(comando.getOrganizaciones());

		if (organizaciones != null && !organizaciones.isEmpty()) {
			return (DOrganizacionTO) organizaciones.get(0);
		} else {
			return null;
		}
	}

	/**
	 * Consulta la persona RUT utilizando el nï¿½mero de documento
	 * 
	 * @return DMascaraRutTO
	 * @throws DExcepcion
	 * @param codigoTipoDocumento Integer
	 * @param numIdentVigente     String
	 */
	private final DMascaraRutTO consultarPersonaPorDocumento(Integer codigoTipoDocumento, String numIdentVigente) throws DExcepcion {
		DCmdAccConsPersonaRut comando = (DCmdAccConsPersonaRut) getAccion("rut.DCmdAccConsPersonaRut");
		comando.inicializarConsultaExtendida(codigoTipoDocumento.intValue(), numIdentVigente);
		comando.ejecutar();

		return comando.getMascaraRut();
	}

	/**
	 * Genera el codigo de usuario
	 */
	private String generarCodigoUsuario(String tipoDocumento, String numIdent) {
		DCrearAtributosUsuario utilUsuario = new DCrearAtributosUsuario();
		String codigoUsuario = "";

		if (numIdent.length() <= DCrearAtributosUsuario.LONGITUD_DEL_CODIGO_USUARIO - 2) {
			codigoUsuario = utilUsuario.formarCodigoDeUsuario(tipoDocumento.toString(), numIdent, DCrearAtributosUsuario.LONGITUD_DEL_CODIGO_USUARIO);
		} else {
			codigoUsuario = utilUsuario.formarCodigoDeUsuario(tipoDocumento.toString(), numIdent, DCrearAtributosUsuario.LONGITUD_DEL_CODIGO_USUARIO_2);
		}
		//
		return codigoUsuario;
	}

	/**
	 * 
	 */
	@Override
	protected DContextoSeguridad getContextoSeguridad() throws DSeguridadExcepcion, DExcepcion {
		String ipReal = obtenerDirIP(ServletUtils.getRequest(getRequest()));
		DAccesoSeguridadREST miAccesoSeguridad = new DAccesoSeguridadREST(ipReal);
		DContextoSeguridad ctx = miAccesoSeguridad.autenticarUsuario(IDConstantesIdentidad.USUARIO_INVITADO, IDConstantesIdentidad.CLAVE_USUARIO_INVITADO.getBytes(), IDConstantesIdentidad.ID_ORGANIZACION_INVITADO);
		// Asigna la IP del usuario logueado al contexto.
		ctx.setIpSolicitud(ipReal);
		return ctx;
	}

	private List<DMedioRecuperacion> getMediosEnvio(DUsuarioTO usuarioTo) {
		LOGGER.info("Inicia consulta de medios de envio para idePersonaRut: " + usuarioTo.getUsuarioAtt().getIdePersonaRut());
		List<DMedioRecuperacion> medios = new ArrayList<DMedioRecuperacion>(0);
		try {
			Integer fecha = (DFechaHora.convertirDateToInteger(new Date())).intValue();
			DCmdAccConsUbicacion cmdAccConsUbicacion = (DCmdAccConsUbicacion) getAccion("rut.DCmdAccConsUbicacion");
			cmdAccConsUbicacion.inicializarConsultarPorIdePersonaRUT(usuarioTo.getUsuarioAtt().getIdePersonaRut(), fecha.intValue());
			cmdAccConsUbicacion.ejecutar();
			if (cmdAccConsUbicacion.getUbicacion() != null && cmdAccConsUbicacion.getUbicacion().getAtt() != null) {
				LOGGER.info("Obtuvo ATT de ubicacion");
				if (cmdAccConsUbicacion.getUbicacion().getAtt().getNomCorreoElectronico() != null && !cmdAccConsUbicacion.getUbicacion().getAtt().getNomCorreoElectronico().isEmpty()) {
					DMedioRecuperacion medio = new DMedioRecuperacion(DTipoMedio.Correo.getTipoMedio(), DUtilAuth.ocultarCorreo(cmdAccConsUbicacion.getUbicacion().getAtt().getNomCorreoElectronico()));
					medios.add(medio);
				} else if (usuarioTo.getUsuarioAtt().getCuentaCorreo() != null && !usuarioTo.getUsuarioAtt().getCuentaCorreo().isEmpty()) {
					DMedioRecuperacion medio = new DMedioRecuperacion(DTipoMedio.Correo.getTipoMedio(), DUtilAuth.ocultarCorreo(usuarioTo.getUsuarioAtt().getCuentaCorreo()));
					medios.add(medio);
				}
				if (DUtilAuth.validarTelefono(cmdAccConsUbicacion.getUbicacion().getAtt().getNumTelefono())) {
					DMedioRecuperacion medio = new DMedioRecuperacion(DTipoMedio.Telefono1.getTipoMedio(), DUtilAuth.ocultarTelefono(cmdAccConsUbicacion.getUbicacion().getAtt().getNumTelefono() + ""));
					medios.add(medio);
					if (DUtilAuth.validarTelefono(cmdAccConsUbicacion.getUbicacion().getAtt().getNumTelefono1())) {
						medio = new DMedioRecuperacion(DTipoMedio.Telefono2.getTipoMedio(), DUtilAuth.ocultarTelefono(cmdAccConsUbicacion.getUbicacion().getAtt().getNumTelefono1() + ""));
						medios.add(medio);
					}
				} else if (DUtilAuth.validarTelefono(cmdAccConsUbicacion.getUbicacion().getAtt().getNumTelefono1())) {
					DMedioRecuperacion medio = new DMedioRecuperacion(DTipoMedio.Telefono1.getTipoMedio(), DUtilAuth.ocultarTelefono(cmdAccConsUbicacion.getUbicacion().getAtt().getNumTelefono1() + ""));
					medios.add(medio);
				}
			}
		} catch (DExcepcion e) {
			LOGGER.error("No fue posible obtener la ubicacion de la persona.", e);
		}
		return medios;
	}

	private void generarFirma(DToken token, byte[] decodePassword, String otp, String numDocumento, String tipoDocumento) throws Exception {
		Map<String, String> dRecursoMap = new HashMap<String, String>();
		dRecursoMap.put("identificacion", tipoDocumento + "-" + numDocumento);
		String url = DRecursoURLAzure.urlServicioFirmaRest(DPathServiciosOtp.RUTA_SERVICIO_NUBE_GENERAR_FIRMA, dRecursoMap);
		LOGGER.info("Inicia operación generar firma para el usuario: " + tipoDocumento + "-" + numDocumento);
		LOGGER.info("ClientID: " + token.getClientId());
		LOGGER.info("Token: " + token.getIdToken());
		LOGGER.info("URL: " + url);
		HttpClientBuilder clientBuilder = HttpClientBuilder.create();
		SSLConnectionSocketFactory sslConSocFactory = null;
		SSLContext sslContext = getSSLContext();
		if (sslContext != null) {
			sslConSocFactory = new SSLConnectionSocketFactory(sslContext, SSLConnectionSocketFactory.getDefaultHostnameVerifier());
			clientBuilder.setSSLSocketFactory(sslConSocFactory);
		}
		//
		String password = new String(decodePassword, StandardCharsets.UTF_8);
		DGenerarFirma generarFirma = new DGenerarFirma();
		generarFirma.setContrasena(getTextoCodificadoParaFirma(password));
		generarFirma.setOtp(otp);
		CloseableHttpClient httpClient2 = clientBuilder.build();
		ObjectMapper mapper = new ObjectMapper();
		String soli = mapper.writeValueAsString(generarFirma);
		HttpPost postRequest = new HttpPost(url);
		postRequest.addHeader("Authorization", MessageFormat.format("Bearer {0}", new Object[] { token.getIdToken() }));
		postRequest.addHeader("ClientId", token.getClientId());
		postRequest.addHeader("Content-Type", "application/json");
		StringEntity strEntity = new StringEntity(soli, ContentType.APPLICATION_FORM_URLENCODED);
		postRequest.setEntity((HttpEntity) strEntity);
		HttpResponse status = httpClient2.execute((HttpUriRequest) postRequest);
		HttpEntity entity = status.getEntity();
		String responseBody = EntityUtils.toString(entity);
		LOGGER.info("Respuesta a generar firma, usuario: " + tipoDocumento + "-" + numDocumento);
		LOGGER.info(responseBody);
		if (status.getStatusLine().getStatusCode() != 200) {
			String strMensaje = "Error\t" + status.getStatusLine().getStatusCode() + "\t" + status.getStatusLine().getReasonPhrase() + "\t" + responseBody;
			throw new DExcepcion(strMensaje, strMensaje);
		}
		LOGGER.info("Finaliza operación generar firma, usuario " + tipoDocumento + "-" + numDocumento);
	}

	public static SSLContext getSSLContext() throws Exception {
		FileInputStream fileInputStream = null;
		try {
			String keyStoreType = "JKS";
			String wsKeystoreRuta = DRecursoURLAzure.obtenerPathKeystore();
			String wsKeystorePsw = DRecursoURLAzure.obtenerPasswKeystore();

			String kesStorePswOfuscado = (wsKeystorePsw != null && !wsKeystorePsw.isEmpty()) ? String.valueOf("****").concat(wsKeystorePsw.substring(wsKeystorePsw.length() - 1)) : "";
			StringBuilder sb = new StringBuilder("keyStoreType:");
			sb.append(keyStoreType).append(" wsKeystoreRuta:").append(wsKeystoreRuta).append(" wsKeystorePsw").append(kesStorePswOfuscado);
			LOGGER.info("Datos configuracion SSL/TLS: " + sb.toString());

			KeyStore trustStore = KeyStore.getInstance(keyStoreType);
			File truststore2 = new File(wsKeystoreRuta);
			//
			fileInputStream = new FileInputStream(truststore2);
			trustStore.load(fileInputStream, wsKeystorePsw.toCharArray());
			// return SSLContexts.custom().loadTrustMaterial(trustStore, new
			// TrustSelfSignedStrategy()).build();
			return SSLContexts.custom().loadTrustMaterial(trustStore, new TrustStrategy() {
				public boolean isTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {
					//
					return true;
				}
			}).build();
			//
		} catch (KeyManagementException e) {
			LOGGER.error("Error en configuracion SSL/TLS KeyManagementException", e);
		} catch (KeyStoreException e) {
			LOGGER.error("Error en configuracion SSL/TLS KeyStoreException", e);
		} catch (FileNotFoundException e) {
			LOGGER.error("Error en configuracion SSL/TLS FileNotFoundException", e);
		} catch (NoSuchAlgorithmException e) {
			LOGGER.error("Error en configuracion SSL/TLS NoSuchAlgorithmException", e);
		} catch (CertificateException e) {
			LOGGER.error("Error en configuracion SSL/TLS CertificateException", e);
		} catch (IOException e) {
			LOGGER.error("Error en configuracion SSL/TLS IOException", e);
		} finally {
			if (fileInputStream != null) {
				try {
					fileInputStream.close();
				} catch (IOException e) {
					e.printStackTrace();
					LOGGER.error("Error en configuracion SSL/TLS close InputStream", e);
				}
			}
		}
		//
		return null;
	}

}
