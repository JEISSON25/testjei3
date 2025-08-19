package co.gov.dian.muisca.identidad.admin.rest.resources.otp;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccConsUsuarios;
import co.gov.dian.muisca.arquitectura.acciones.valoresdominio.DCmdAccConsValorDominioDAO;
import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DPersonaAttTO;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DUsuarioTO;
import co.gov.dian.muisca.arquitectura.general.to.tablasbasicas.DValorDominioTO;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRespuesta;
import co.gov.dian.muisca.identidad.acciones.administracion.otp.DCmdAccConsumirOTP;
import co.gov.dian.muisca.identidad.admin.rest.resources.otp.helper.IConstantesOtp;
import co.gov.dian.muisca.identidad.general.constantes.otp.DConstantesOtp;
import co.gov.dian.muisca.identidad.general.to.otp.DOtpUsuarioPKTO;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.enumeraciones.DCodigoTipoDocumento;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DOtpConsumo;

public class DConsumoOTPResourceImpl extends DRecurso implements IDConsumoOTPResource, IConstantesOtp {

	private static final Logger LOGGER = Logger.getLogger(DConsumoOTPResourceImpl.class);

	public Representation consumo(Representation representation) throws Exception {
		getResponse().setAccessControlAllowOrigin("*");
		DOtpConsumo dOtpConsumo = null;
		if (representation == null) {
			String msg = "No existe un contenido en la petición";
			LOGGER.error(msg);
			getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg, msg));
		} else {

			try {
				dOtpConsumo = fromJSON(representation.getText(), DOtpConsumo.class);

			} catch (Exception e) {
				String msg = "Error en el proceso mapeo de solicitud";
				LOGGER.error(msg, e);
				getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
				DRESTErrorResponse dRespuesta = new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg, "Error interpretando objeto de la solicitud");
				return toJsonRepresentation(dRespuesta);
			}

			if (!dOtpConsumo.getOtp().equals(getAttribute(ATT_OTP))) {
				String msg = "Datos de la petición no autorizados para " + dOtpConsumo.getOtp();
				LOGGER.error(msg);
				getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg, "Datos de petición inválidos"));
			}
			try {
				DUsuarioTO usuarioTO = null;
				try {
					usuarioTO = this.consultarDatosUsuario(dOtpConsumo.getdUsuario().getTipoDocumento(), dOtpConsumo.getdUsuario().getIdentificacion());
					if (usuarioTO == null) {
						String msg = "Información de usuario no encontrado: " + dOtpConsumo.getdUsuario().getTipoDocumento() + "-" + dOtpConsumo.getdUsuario().getIdentificacion();
						LOGGER.error(msg);
						getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
						return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg, "Datos de petición inválidos"));
					}
				} catch (DExcepcion e) {
					if (e.getCodigo() == 400) {
						String msg = "Datos de la petición no autorizados para " + dOtpConsumo.getOtp();
						LOGGER.error(msg);
						getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
						return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg, "Datos de petición inválidos"));
					} else {
						throw e;
					}
				}
				
				DCmdAccConsumirOTP cmdAccConsumirOTP = getAccion(COMANDO_CONSUMIR_OTP);
				DOtpUsuarioPKTO dOtpUsuarioPKTO = new DOtpUsuarioPKTO();
				dOtpUsuarioPKTO.setNumOtp(dOtpConsumo.getOtp());
				dOtpUsuarioPKTO.setIdeAutorizacion(dOtpConsumo.getIdAutorizacion());
				dOtpUsuarioPKTO.setIdeUsuario(usuarioTO.getUsuarioPK().getId());
				cmdAccConsumirOTP.inicializar(dOtpUsuarioPKTO);
				cmdAccConsumirOTP.ejecutar();
				if (cmdAccConsumirOTP.esConsumoExitoso()) {
					setStatus(Status.SUCCESS_OK);
					return toJsonRepresentation(new DRespuesta(Status.SUCCESS_OK.getCode(), "Consumo de OTP exitoso"));

				} else {
					setStatus(Status.CLIENT_ERROR_UNAUTHORIZED);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_UNAUTHORIZED.getCode(), "Consumo de OTP no exitoso", "Otp no ha sido consumido exitosamente. Estado OTP: " + cmdAccConsumirOTP.getEstadoError().name()));
				}

			} catch (DExcepcion e) {

				if (e.getCodigo() == DConstantesOtp.CODIGO_ERROR_ROL) {
					definirStatusExcepcion(Status.CLIENT_ERROR_UNAUTHORIZED);
					LOGGER.error("--------------------->Error de configuración para ejecución -" + dOtpConsumo.getOtp() + e);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_UNAUTHORIZED.getCode(), DConstantesOtp.MSJ_EJECUCION, DConstantesOtp.MSJ_ERROR_ROL));
				}
				String msg = "Excepción consumiendo OTP";
				LOGGER.error(msg, e);
				getResponse().setStatus(Status.SERVER_ERROR_INTERNAL);
				return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(), e.getMessage(), e.getMensajeDetallado()));
			} catch (Exception e) {
				String msg = "Error consumiendo OTP";
				LOGGER.error(msg, e);
				getResponse().setStatus(Status.SERVER_ERROR_INTERNAL);
				return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(), msg, "Se generó un error general al consumir el OTP"));
			}

		}
	}

	private boolean validarUsuarioConsumoOtp(DOtpConsumo dOtpConsumo) throws Exception {
		if (this.getContextoSeguridad() != null) {
			return (dOtpConsumo.getdUsuario() != null && dOtpConsumo.getdUsuario().getIdentificacion().equals(this.getContextoSeguridad().getNumIdentVigente())
					&& (dOtpConsumo.getdUsuario().getOrganizacion().equals(this.getContextoSeguridad().getNitOrganizacion() != null ? this.getContextoSeguridad().getNitOrganizacion().toString() : "")
							|| dOtpConsumo.getdUsuario().getOrganizacion().equals(this.getContextoSeguridad().getNumIdentVigente())));
		}
		return false;

	}

	/**
	 * Método para consultar el usuario Muisca dado sus datos de identificación.<br>
	 * 
	 * @param tipoIdentificacionStr
	 * @param numIdentificacion
	 * @return
	 * @throws DExcepcion
	 */
	private DUsuarioTO consultarDatosUsuario(String tipoIdentificacionStr, String numIdentificacion) throws DExcepcion {
		Integer tipoIdentificacion = null;
		try {
			DCodigoTipoDocumento tipoDocumentoEnum = DCodigoTipoDocumento.valueOf(tipoIdentificacionStr);
			if (tipoDocumentoEnum == null) {
				throw new DExcepcion(400,"Tipo de identificación no válido: " + tipoIdentificacionStr, "Tipo de identificación no válido: " + tipoIdentificacionStr);
			}

			tipoIdentificacion = this.homologarValorDominio(tipoDocumentoEnum.getCodTipoDoc().toString());
			if (tipoIdentificacion == null) {
				throw new DExcepcion(400,"Tipo de identificación no válido: " + tipoIdentificacionStr, "Tipo de identificación no válido: " + tipoIdentificacionStr);
			}
		} catch (Exception e) {
			LOGGER.error("Error decodificando el tipo de identificación " + tipoIdentificacionStr, e);
			throw new DExcepcion(400,"Tipo de identificación no válido: " + tipoIdentificacionStr, "Tipo de identificación no válido: " + tipoIdentificacionStr);
		}

		DPersonaAttTO attPersona = new DPersonaAttTO();
		attPersona.setIdeTipoDocumento(tipoIdentificacion);
		attPersona.setNumIdentVigente(numIdentificacion);
		DCmdAccConsUsuarios cmdAccConsUsuarios = (DCmdAccConsUsuarios) this.getAccion("arquitectura.seguridad.DCmdAccConsUsuarios");
		cmdAccConsUsuarios.inicializarConsultaPorDocumentoPersona(attPersona);
		cmdAccConsUsuarios.ejecutar();
		return cmdAccConsUsuarios.getUsuarioTO();
	}

	/**
	 * Método para homologar.<br>
	 * 
	 * @param tipoDocumento
	 * @return
	 * @throws DExcepcion
	 */
	protected Integer homologarValorDominio(String valDominio) throws DExcepcion {
		LOGGER.debug("Se va a homologar el valDominio: " + valDominio);
		DValorDominioTO vd = new DValorDominioTO();
		vd.getValorDominioAtt().setCodDominio(109);
		vd.getValorDominioAtt().setValor(valDominio);

		DCmdAccConsValorDominioDAO cmdAccConsValorDominioDAO = getAccion("arquitectura.valoresdominio.DCmdAccConsValorDominioDAO");
		cmdAccConsValorDominioDAO.inicializarConsultaPorGenerica(vd);
		cmdAccConsValorDominioDAO.ejecutar();
		if (cmdAccConsValorDominioDAO.getValorDominio() != null) {
			return cmdAccConsValorDominioDAO.getValorDominio().getValorDominioPK().getIdValorDominio();
		} else {
			return null;
		}
	}
}
