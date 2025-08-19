package co.gov.dian.muisca.identidad.admin.rest.api.auth;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import com.fasterxml.jackson.core.JsonProcessingException;

import co.gov.dian.muisca.arquitectura.general.delegados.DBusDelegateFactory;
import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.interfaces.IDBusAccionesDelegate;
import co.gov.dian.muisca.arquitectura.interfaces.IDBusDelegateFactory;
import co.gov.dian.muisca.arquitectura.interfaces.implgenerica.comandos.DComandoAPI;
import co.gov.dian.muisca.arquitectura.web.buses.DContextoSeguridad;
import co.gov.dian.muisca.entradasalida.excepciones.DEntradaSalidaExcepcion;
import co.gov.dian.muisca.identidad.admin.rest.costantes.IDConstantesRecuperar;
import co.gov.dian.muisca.identidad.admin.rest.mfa.helper.DAuthMFAOTPUtils;
import co.gov.dian.muisca.identidad.admin.rest.resources.auth.DCambioClaveUsuarioAuthResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.util.DEnumTipoDocumento;
import co.gov.dian.muisca.identidad.general.administracion.util.DContextoSeguridadUtils;
import co.gov.dian.muisca.inventario.acciones.api.analiticaservicios.general.to.DServicioEvento;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.constantes.DPathServicios;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.enumeraciones.DCodigoTipoDocumento;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.DCmdApiAccAzureOtp;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DAzureOtp;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DAzureOtpConsumo;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DRespuestaSuccess;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.recuperacion.to.DRespuestaRecuperacion;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.helper.impl.DUtilAuth;
import co.gov.dian.muisca.inventario.acciones.api.identidad.general.to.DToken;

public class DRecursoIdentidadAuth extends DRecurso {

	protected static final String ESTADO_OTP_DISPONIBLE = "DISPONIBLE";
	protected static final String ORGANIZACION_A_NOMBRE_PROPIO = "2";

	protected Integer CODIGO_ORGANIZACION_DECLARANTE = new Integer(2);

	protected Integer tipoDocumento;
	protected String numeroIdentificacion;

	private static final Logger logger = Logger.getLogger(DCambioClaveUsuarioAuthResourceImpl.class);

	protected void cargarInformacionIdentificacion() throws Exception {

		String strIdentificacion = ((String) getRequestAttributes().get(DPathServicios.parametroIdentificacion)).trim();

		if (strIdentificacion == null || strIdentificacion.isEmpty()) {
			String msg = "La identificacion  es nula o vacia";
			throw new Exception(msg);
		}

		if (strIdentificacion == null || strIdentificacion.isEmpty()) {
			String msg = "La identificacion  es nula o vacia";
			throw new Exception(msg);
		}

		try {
			String[] tipoyNumeroIdentificacion = getInformacionIdentificacion(strIdentificacion);
			this.tipoDocumento = DCodigoTipoDocumento.valueOf(tipoyNumeroIdentificacion[0]).getCodTipoDoc();
			this.numeroIdentificacion = tipoyNumeroIdentificacion[1];

		} catch (Exception e) {
			String msg = "Error obteniendo la informacion de identificacion." + e.getLocalizedMessage();
			throw new Exception(msg);
		}

	}

	protected void cargarInformacionIdentificacionCifrada(String strIdentificacion) throws Exception {

		if (strIdentificacion == null || strIdentificacion.isEmpty()) {
			String msg = "La identificacion  es nula o vacia";
			throw new Exception(msg);
		}
		// El atributo esta cifrado se decodifica
		try {
			strIdentificacion = this.getTextoDecodificado(strIdentificacion);
		} catch (Exception e) {
			String msg = "Error desifrando la informacion de identificacion.";
			logger.error(msg);
			e.printStackTrace();
		}

		if (strIdentificacion == null || strIdentificacion.isEmpty()) {
			String msg = "La identificacion  es nula o vacia";
			throw new Exception(msg);
		}

		try {
			String[] tipoyNumeroIdentificacion = getInformacionIdentificacion(strIdentificacion);
			this.tipoDocumento = DCodigoTipoDocumento.valueOf(tipoyNumeroIdentificacion[0]).getCodTipoDoc();
			this.numeroIdentificacion = tipoyNumeroIdentificacion[1];

		} catch (Exception e) {
			String msg = "Error obteniendo la informacion de identificacion." + e.getLocalizedMessage();
			throw new Exception(msg);
		}

	}

	protected void cargarInformacionIdentificacionBase64(String strIdentificacion) throws Exception {

		if (strIdentificacion == null || strIdentificacion.isEmpty()) {
			String msg = "La identificacion  es nula o vacia";
			throw new Exception(msg);
		}
		try {
			strIdentificacion = this.getTextoDBase64(strIdentificacion);
		} catch (Exception e) {
			String msg = "Error obteniendo la informacion de identificacion.";
			e.printStackTrace();
			throw new Exception(msg);
		}
		if (strIdentificacion == null || strIdentificacion.isEmpty()) {
			String msg = "La identificacion  es nula o vacia";
			throw new Exception(msg);
		}

		try {
			String[] tipoyNumeroIdentificacion = getInformacionIdentificacion(strIdentificacion);
			this.tipoDocumento = DCodigoTipoDocumento.valueOf(tipoyNumeroIdentificacion[0]).getCodTipoDoc();
			this.numeroIdentificacion = tipoyNumeroIdentificacion[1];

		} catch (Exception e) {
			String msg = "Error obteniendo la informacion de identificacion." + e.getLocalizedMessage();
			throw new Exception(msg);
		}

	}

	protected String[] getInformacionIdentificacion(String identificacion) {
		boolean b = DUtilAuth.validarPatronIdentificacion(identificacion);
		if (!b) {
			throw new IllegalArgumentException("Identificacion " + identificacion + " inválido. No cumple el formato requerido");
		}
		String[] tipoyNumero = identificacion.split("-");
		if (tipoyNumero.length != 2) {
			throw new IllegalArgumentException("Identificacion " + identificacion + " inválido. No se identifica el el separador de la identificaicion o no tiene los elementos requeridos. ");
		}

		if (tipoyNumero[0] == null || tipoyNumero[0].isEmpty()) {
			throw new IllegalArgumentException("Identificacion " + identificacion + " inválido. Tipo de documento vacio o nulo. ");

		}

		if (tipoyNumero[1] == null || tipoyNumero[1].isEmpty()) {
			throw new IllegalArgumentException("Identificacion " + identificacion + " inválido. Numero de documento vacio o nulo. ");

		}

		return tipoyNumero;

	}

	protected String getCodigoUsuario() {
		return DUtilAuth.getCodigoUsuario(this.tipoDocumento, this.numeroIdentificacion);
	}

	protected Representation crearErrorRest(String msg, Status status, Exception e) throws JsonProcessingException, DEntradaSalidaExcepcion {
		logger.error(msg, e);
		getResponse().setStatus(status);
		DRESTErrorResponse respuestaError = new DRESTErrorResponse(e);
		respuestaError.setCodigo(status.getCode());
		respuestaError.setMensaje(msg + " : " + e.getMessage());
		return toJsonRepresentation(respuestaError);
	}

	protected Representation crearErrorRest(String msg, Status status) throws JsonProcessingException, DEntradaSalidaExcepcion {
		logger.error(msg);
		getResponse().setStatus(status);
		return toJsonRepresentation(new DRESTErrorResponse(status.getCode(), msg, msg));
	}

	protected void registrarEventoServicioIdentidad(DServicioEvento servicioEvento) {
		// Se comentarea el registro de eventos por que esta funcionalidad no esta en
		// produccion y no hay lineamientos para llevarlo a ese ambiente
		// DCmdApiRegistrarEvento cmdApiRegistrarEvento = null;
		//
		// servicioEvento.setFechaFin(DConvertidorFechaISO8601.toFechaISO8601Local(new
		// Timestamp(System.currentTimeMillis())));
		// try {
		// this.getContextoSeguridad().setdSeguridadTO(null);
		// cmdApiRegistrarEvento =
		// getAPI("inventario.api.eventos.metodos.DCmdApiRegistrarEvento");
		// cmdApiRegistrarEvento.inicializar(DTopicos.nombreTopicoServicioEventosApp,servicioEvento);
		// cmdApiRegistrarEvento.ejecutar();
		// String idEvento = cmdApiRegistrarEvento.getIdEvento();
		// logger.info("El id del evento registrado es: "+idEvento);
		// } catch ( Exception e) {
		// logger.error("Error en el registro del evento. ",e);
		// }
	}

	protected String getTextoDecodificado(String textoOriginal) throws Exception {
		// String key = IDConstantesRecuperar.DATE_FORMAT.
		SimpleDateFormat df = new SimpleDateFormat(IDConstantesRecuperar.DATE_FORMAT);
		String key = df.format(new Date());
		key = key + key;
		// key = Base64.getEncoder().encodeToString((key+key).getBytes());
		SecretKeySpec skeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), IDConstantesRecuperar.ALGORITMO_CIFRADO);
		byte[] iv = new byte[256 / 16];
		IvParameterSpec ivspec = new IvParameterSpec(iv);
		ivspec = new IvParameterSpec(new byte[16]);
		Cipher cipher = Cipher.getInstance(IDConstantesRecuperar.MODO_CIFRADO);
		cipher.init(Cipher.DECRYPT_MODE, skeySpec, ivspec);
		byte[] plainText = cipher.doFinal(Base64.getDecoder().decode(textoOriginal));
		String valor = new String(plainText).replace("\"", "");
		return valor;
	}

	protected String getTextoCodificadoParaFirma(String textoOriginal) throws Exception {
		SimpleDateFormat df = new SimpleDateFormat(IDConstantesRecuperar.DATE_FORMAT);
		String key = df.format(new Date());
		key = "-" + key + key;
		String valor = Base64.getEncoder().encodeToString((textoOriginal + key).getBytes());
		return valor;
	}

	protected String getTextoDBase64(String textoOriginal) throws Exception {
		byte[] bytes = Base64.getDecoder().decode(textoOriginal.trim().getBytes(StandardCharsets.UTF_8));
		String valor = new String(bytes, StandardCharsets.UTF_8);
		return valor;
	}

	protected DRespuestaRecuperacion generarRespuesta(Integer codigo, String msg) {
		logger.error(msg);
		return new DRespuestaRecuperacion(codigo, msg);
	}

	protected String getTipoDocumento() {
		return DCodigoTipoDocumento.getEnum(this.tipoDocumento).name();
	}

	protected int getTipoDocumentoInt() {
		return this.tipoDocumento;
	}

	protected int getIdeTipoDocumento() {
		return DEnumTipoDocumento.getEnumTipoDocumento(getTipoDocumento()).codInterno;
	}

	protected String getNumeroIdentificacion() {
		return this.numeroIdentificacion;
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

	protected boolean consultarOtpAzure(String otp, DToken token) throws DExcepcion {
		String strTipoDocumento = DCodigoTipoDocumento.getEnum(tipoDocumento).toString();
		DAzureOtpConsumo otpConsumo = DAuthMFAOTPUtils.getModelOtpConsumo(strTipoDocumento, this.numeroIdentificacion, otp);
		String idToken = token.getIdToken();
		String clientId = token.getClientId();

		DCmdApiAccAzureOtp cmdApiAccAzureOtp = (DCmdApiAccAzureOtp) getAPI("inventario.api.identidad.admin.general.otp.DCmdApiAccAzureOtp", token.getIdToken());
		cmdApiAccAzureOtp.inicializarConsultar(idToken, clientId, otpConsumo);
		cmdApiAccAzureOtp.ejecutar();
		DAzureOtp respuesta = cmdApiAccAzureOtp.getAzureOtp();
		if (respuesta != null) {
			if (respuesta.getEstado().equals(ESTADO_OTP_DISPONIBLE) && respuesta.getVigenteHasta().after(new Date())) {
				return true;
			} else {
				String titulo = "OTP no válido. Intente nuevamente. estado: " + respuesta.getEstado() + ", vigente hasta: " + respuesta.getVigenteHasta();
				logger.warn(titulo);
				return false;
			}
		} else {
			DRESTErrorResponse dRespuestaError = cmdApiAccAzureOtp.getdRespuestaError();
			String titulo = "OTP no válido. Intente nuevamente.";
			logger.warn(titulo, dRespuestaError.getExcepcion());
			return false;
		}
	}

	protected void consumirOtpAzure(String otp, DToken token, String organizacion) throws DExcepcion {
		String strTipoDocumento = DCodigoTipoDocumento.getEnum(tipoDocumento).toString();
		String idToken = token.getIdToken();
		String clientId = token.getClientId();
		DAzureOtpConsumo otpConsumo = DAuthMFAOTPUtils.getModelOtpConsumo(strTipoDocumento, this.numeroIdentificacion, organizacion, otp);

		DCmdApiAccAzureOtp cmdApiAccAzureOtp = (DCmdApiAccAzureOtp) getAPI("inventario.api.identidad.admin.general.otp.DCmdApiAccAzureOtp", token.getIdToken());
		cmdApiAccAzureOtp.inicializarConsumir(idToken, clientId, otpConsumo);
		cmdApiAccAzureOtp.ejecutar();
		DRespuestaSuccess respuesta = cmdApiAccAzureOtp.getdRespuesta();
		if (respuesta == null || respuesta.getCodigo() != 200) {
			DRESTErrorResponse dRespuestaError = cmdApiAccAzureOtp.getdRespuestaError();
			String titulo = "Error en la validación del código OTP para el usuario: " + this.numeroIdentificacion + " con organizacion: " + organizacion;
			logger.error(titulo, dRespuestaError.getExcepcion());
			throw new DExcepcion(dRespuestaError.getExcepcion(), titulo, dRespuestaError.getExcepcion().getMessage());
		}
		logger.info("OTP consumido exitosamente para el usuario: " + this.numeroIdentificacion + " con organizacion: " + organizacion);
	}
}
