package co.gov.dian.muisca.identidad.admin.rest.resources.auth;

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
import java.util.Date;

import javax.net.ssl.SSLContext;

import org.apache.http.ssl.SSLContexts;
import org.apache.http.ssl.TrustStrategy;
import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import com.fasterxml.jackson.databind.ObjectMapper;

import co.gov.dian.muisca.arquitectura.acciones.logs.DCmdAccCrearLogContrasenaUsuario;
import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccCambiarClaveUsuario;
import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccConsUsuarios;
import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.to.logs.DLogContrasenaUsuarioAttTO;
import co.gov.dian.muisca.arquitectura.general.to.logs.DLogContrasenaUsuarioTO;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DUsuarioAttTO;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DUsuarioTO;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.IRESTScriptlet;
import co.gov.dian.muisca.arquitectura.mensajes.IDConstantesAplicacion;
import co.gov.dian.muisca.identidad.acciones.administracion.cambioClave.DCmdAccCambiarClaveGenerarFirma;
import co.gov.dian.muisca.identidad.admin.rest.api.auth.DRecursoIdentidadAuth;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.enumeraciones.DCodigoTipoDocumento;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.recuperacion.to.DRespuestaRecuperacion;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.recuperacion.to.DSolicitudCambioClave;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.recuperacion.to.DSolicitudGenerarFirma;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.helper.impl.DRecursoURLAzure;
import co.gov.dian.muisca.inventario.acciones.api.identidad.general.to.DToken;
import co.gov.dian.muisca.rut.acciones.DCmdAccConsPersonaRut;
import co.gov.dian.muisca.rut.acciones.DCmdAccConsRegistroRut;
import co.gov.dian.muisca.rut.general.to.DPersonaRutTO;
import co.gov.dian.muisca.rut.general.to.DRegistroRutPKTO;
import co.gov.dian.muisca.rut.general.to.DRegistroRutTO;

public class DCambioClaveAuthResourceImpl extends DRecursoIdentidadAuth implements IDCambioClaveAuthResource {

	private static final Logger LOGGER = Logger.getLogger(DCambioClaveAuthResourceImpl.class);

	@Override
	public Representation cambioContrasena(Representation contenido) throws Exception {
		return ejecutarScriptlet(new IRESTScriptlet() {

			@Override
			public Representation ejecutar(DRecurso rs) throws Exception {
				LOGGER.debug("Iniciando ejecucion de cambio de contrasena.");

				rs.getResponse().setAccessControlAllowOrigin("*");

				if (contenido == null) {
					String msg = "No existe un contenido en la peticion";
					return crearErrorRest(msg, Status.CLIENT_ERROR_BAD_REQUEST);
				}

				String contenidoTxtPeticion = contenido.getText();

				if (contenidoTxtPeticion == null || contenidoTxtPeticion.isEmpty()) {
					String msg = "No existe un contenido en la peticion por que es nulo o vacio.";
					return crearErrorRest(msg, Status.CLIENT_ERROR_BAD_REQUEST);
				}
				LOGGER.debug(contenidoTxtPeticion);
				ObjectMapper objectMapper = new ObjectMapper();
				DSolicitudCambioClave cambioContrasenaTO = objectMapper.readValue(contenidoTxtPeticion, DSolicitudCambioClave.class);

				if (cambioContrasenaTO == null || cambioContrasenaTO.getPassword() == null || cambioContrasenaTO.getPassword().isEmpty()) {
					String msg = "La peticion no contiene los elementos requeridos para su procesamiento.";
					return crearErrorRest(msg, Status.CLIENT_ERROR_BAD_REQUEST);
				}

				try {
					cargarInformacionIdentificacionBase64(cambioContrasenaTO.getDocumento());
				} catch (Exception e) {
					String msg = "Error al momento de cargar la informacion de identificacion para el cambio de contrasena";
					return crearErrorRest(msg, Status.CLIENT_ERROR_BAD_REQUEST, e);
				}

				/**
				 * Validar opt
				 */

				DToken token = new DToken();
				token.setClientId(getClientIdFromHeader());
				token.setIdToken(getTokenFromHeader());
				try {
					boolean isOptValido = DCambioClaveAuthResourceImpl.this.consultarOtpAzure(cambioContrasenaTO.getOtp(), token);
					if (!isOptValido) {
						String titulo = "Ingreso no válido. Intente nuevamente.";
						String msg = "Valida tu clave dinámica e inténtalo de nuevo. Si ya expiró, genérala nuevamente.";
						definirStatusExcepcion(Status.CLIENT_ERROR_NOT_FOUND);
						return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_NOT_FOUND.getCode(), titulo, msg));
					}
				} catch (DExcepcion e) {
					String msg = "Error validando la petición.";
					LOGGER.error(msg, e);
					return crearErrorRest(msg, Status.CLIENT_ERROR_BAD_REQUEST, e);
				}

				String nuevaContrasenia = getTextoDecodificado(cambioContrasenaTO.getPassword());
				LOGGER.debug("Finalizando  ejecucion de cambio de contrasena.");
				String codigoUsuario = getCodigoUsuario();

				DUsuarioTO usuarioTO = obtenerUsuarioTO(codigoUsuario);

				if (usuarioTO == null || usuarioTO.getUsuarioAtt() == null) {
					String msg = "El usuario con codigo [" + codigoUsuario + "] no es valido.";
					LOGGER.error(msg);
					return crearErrorRest(msg, Status.CLIENT_ERROR_BAD_REQUEST);
				}

				boolean generarFirma = cambioContrasenaTO.getGenerarFirma() == null || cambioContrasenaTO.getGenerarFirma().equalsIgnoreCase("T") || cambioContrasenaTO.getGenerarFirma().equalsIgnoreCase("TRUE");
				LOGGER.info("Generar firma: " + generarFirma);
				LOGGER.info("tipoDocumento: " + tipoDocumento);
				if (generarFirma && (obtenerDatosregistroRut() != null || DCodigoTipoDocumento.obtenerPorCodigo(tipoDocumento).equals(DCodigoTipoDocumento.US))) {
					// Para el caso en que se genera firma
					LOGGER.info("Entra por generar firma....");
					DCmdAccCambiarClaveGenerarFirma cmdAccCambiarClaveGenerarFirma = getAccion("identidad.administracion.cambioClave.DCmdAccCambiarClaveGenerarFirma");
					try {
						LOGGER.info("Ingresa a cambiar clave y generar firma para el usuario " + tipoDocumento + "-" + numeroIdentificacion);
						DSolicitudGenerarFirma solicitudGenerarFirma = new DSolicitudGenerarFirma();
						solicitudGenerarFirma.setIdentificacion(getNumeroIdentificacion());
						solicitudGenerarFirma.setOtp(cambioContrasenaTO.getOtp());
						solicitudGenerarFirma.setPassword(nuevaContrasenia.trim().getBytes(StandardCharsets.UTF_8));
						solicitudGenerarFirma.setTipoIdentificacion(getTipoDocumento());
						solicitudGenerarFirma.setCodigoUsuario(codigoUsuario);
						cmdAccCambiarClaveGenerarFirma.inicializar(solicitudGenerarFirma, token);
						cmdAccCambiarClaveGenerarFirma.ejecutar();
						String mensaje = cmdAccCambiarClaveGenerarFirma.getMensaje();
						registrarLogCambioClave(usuarioTO, true);
						LOGGER.info("Termina cambiar clave y generar firma para el usuario " + tipoDocumento + "-" + numeroIdentificacion);
						return toJsonRepresentation(new DRespuestaRecuperacion(Status.SUCCESS_OK.getCode(), mensaje));
					} catch (DExcepcion e) {
						String msg = "Error en el llamado de accion para cambiar clave y generar firma usuario: ";
						registrarLogCambioClave(usuarioTO, false);
						LOGGER.error(msg + " " + tipoDocumento + "-" + numeroIdentificacion, e);
						if (cmdAccCambiarClaveGenerarFirma != null && cmdAccCambiarClaveGenerarFirma.getdRespuestaError() != null) {
							Status sta = Status.valueOf(cmdAccCambiarClaveGenerarFirma.getdRespuestaError().getCodigo());
							return crearErrorRest(msg, sta, cmdAccCambiarClaveGenerarFirma.getdRespuestaError().getExcepcion());
						}
						if (e.getMensajeDetallado().startsWith("Error al obtener token")) {
							return crearErrorRest(msg, Status.CLIENT_ERROR_UNAUTHORIZED, e);
						}
						return crearErrorRest(msg, Status.SERVER_ERROR_INTERNAL, e);
					}
				} else {
					// Para el caso en que no genera firma
					try {
						LOGGER.info("Entra por no generar firma....");
						DCmdAccCambiarClaveUsuario cmdAccCambiarClaveUsuario = getAccion("arquitectura.seguridad.DCmdAccCambiarClaveUsuario");
						LOGGER.info("Comienza cambiar clave para el usuario " + tipoDocumento + "-" + numeroIdentificacion);
						cmdAccCambiarClaveUsuario.inicializarEstablecerContrasena(codigoUsuario, nuevaContrasenia.getBytes());
						cmdAccCambiarClaveUsuario.ejecutar();
						registrarLogCambioClave(usuarioTO, true);
						String mensaje = "Cambio de contraseña exitoso";
						LOGGER.info("Termina cambiar clave para el usuario " + tipoDocumento + "-" + numeroIdentificacion);
						return toJsonRepresentation(new DRespuestaRecuperacion(Status.SUCCESS_OK.getCode(), mensaje));
					} catch (DExcepcion e) {
						registrarLogCambioClave(usuarioTO, false);
						String msg = "Error en el llamado de accion para cambio de clave";
						LOGGER.error(msg, e);
						return crearErrorRest(msg, Status.SERVER_ERROR_INTERNAL, e);
					}
				}

			}

		});
	}

	private DUsuarioTO obtenerUsuarioTO(String codigoUsuario) throws DExcepcion {
		DCmdAccConsUsuarios cmdAccConsUsuarios = getAccion("arquitectura.seguridad.DCmdAccConsUsuarios");
		DUsuarioAttTO usuarioAttTO = new DUsuarioAttTO();
		usuarioAttTO.setCodigo(codigoUsuario);
		DUsuarioTO usuarioTO = new DUsuarioTO();
		usuarioTO.setUsuarioAtt(usuarioAttTO);
		cmdAccConsUsuarios.iniciar(usuarioTO);
		cmdAccConsUsuarios.ejecutar();
		return cmdAccConsUsuarios.getUsuarioTO();
	}

	private void registrarLogCambioClave(DUsuarioTO usuarioTO, boolean cambioExitoso) {

		try {
			if (usuarioTO.getUsuarioAtt().getIdePersonaRut() == null) {
				String msg = "El usuario con codigo [" + usuarioTO.getUsuarioAtt().getCodigo() + "] tiene un idePersonaRut nulo";
				LOGGER.error(msg);
				throw new DExcepcion("Error consultando los datos del usuario", msg);
			}
			DLogContrasenaUsuarioAttTO attLogContrasena = new DLogContrasenaUsuarioAttTO();
			attLogContrasena.setCodActividad(DLogContrasenaUsuarioTO.COD_ACTIVIDAD_CAMBIAR_CLAVE);
			if (cambioExitoso) {
				attLogContrasena.setCodEstado(DLogContrasenaUsuarioTO.COD_ESTADO_EXITOSO);
			} else {
				attLogContrasena.setCodEstado(DLogContrasenaUsuarioTO.COD_ESTADO_FALLIDO);
			}

			attLogContrasena.setIdeOrganizacion(IDConstantesAplicacion.CODIGO_ORGANIZACION_DECLARANTE);
			attLogContrasena.setIdePersonaRut(usuarioTO.getUsuarioAtt().getIdePersonaRut());
			attLogContrasena.setValFecha(new Date(System.currentTimeMillis()));

			DCmdAccCrearLogContrasenaUsuario comandoLog = (DCmdAccCrearLogContrasenaUsuario) getAccion("arquitectura.logs.DCmdAccCrearLogContrasenaUsuario");
			comandoLog.inicializar(new DLogContrasenaUsuarioTO(attLogContrasena));
			comandoLog.ejecutar();

		} catch (DExcepcion e) {
			LOGGER.error("Error en el registro de log del cambio de clave", e);
		}
	}

	/**
	 * 
	 * @param tipoDocumento
	 * @param numIdentificacion
	 * @return
	 * @throws DExcepcion
	 */
	private DRegistroRutTO obtenerDatosregistroRut() throws DExcepcion {
		// Se consulta el registro de la persona para obtener el ide_persona_rut
		DPersonaRutTO toPersonaRut = consultarPersonaRut();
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
	 * Consulta el TO de la Persona
	 * 
	 * @param tipoDocumento Integer
	 * @param numDocumento  String
	 * @return DPersonaTO
	 * @throws DExcepcion
	 */
	private DPersonaRutTO consultarPersonaRut() throws DExcepcion {
		Integer tipoDocInterno = getIdeTipoDocumento();
		String numDocumento = getNumeroIdentificacion();
		DCmdAccConsPersonaRut comando = (DCmdAccConsPersonaRut) getAccion("rut.DCmdAccConsPersonaRut");
		comando.inicializarConsPersoMasConfi(tipoDocInterno, numDocumento);
		comando.ejecutar();
		comando.getMascaraRut();
		return comando.getPersonaRut();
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
