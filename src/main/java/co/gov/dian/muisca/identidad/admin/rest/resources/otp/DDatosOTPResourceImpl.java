package co.gov.dian.muisca.identidad.admin.rest.resources.otp;

import java.time.format.DateTimeFormatter;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRespuesta;
import co.gov.dian.muisca.identidad.acciones.otp.DCmdAccConsultarOTP;
import co.gov.dian.muisca.identidad.admin.rest.resources.otp.helper.IConstantesOtp;
import co.gov.dian.muisca.identidad.general.constantes.otp.DConstantesOtp;
import co.gov.dian.muisca.identidad.general.to.otp.DOneTimePassword;
import co.gov.dian.muisca.identidad.general.to.otp.DOtpUsuarioPKTO;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DOtp;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DUsuario;

public class DDatosOTPResourceImpl extends DRecurso implements IDDatosOTPResource, IConstantesOtp {

	private static final Logger LOGGER = Logger.getLogger(DDatosOTPResourceImpl.class);

	
	
	/**
	 * Consulta Cadena OTP
	 */
	@Override
	public Representation consultar() throws Exception {

		getResponse().setAccessControlAllowOrigin("*");
		String otpConsulta;
		try {
			otpConsulta = getAttribute(ATT_OTP);
		} catch (Exception e) {
			String msg = "Error obteniendo otp en consulta.";
			LOGGER.error(msg, e);
			getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg,
					"Verificar Otp en la consulta"));
		}
		try {

			DCmdAccConsultarOTP dCmdAccConsultarOTP = getAccion(COMANDO_CONSULTAR_OTP);
			DOtpUsuarioPKTO dOtpUsuarioPKTO = new DOtpUsuarioPKTO();			
			dOtpUsuarioPKTO.setNumOtp(otpConsulta);			
			dCmdAccConsultarOTP.inicializarOTP(dOtpUsuarioPKTO);
			dCmdAccConsultarOTP.ejecutar();
			DOneTimePassword dOneTimePassword = dCmdAccConsultarOTP.getOtp();
			if(dOneTimePassword!=null) {
				DOtp dOtp = new DOtp();
				cargarRespuesta(dOneTimePassword, dOtp);
				return toJsonRepresentation(dOtp);	
			}else {
				String msg = "dOneTimePassword es nulo. No se encontró." + otpConsulta;
				LOGGER.error(msg);
				getResponse().setStatus(Status.SUCCESS_NO_CONTENT);				
				return toJsonRepresentation(new DRespuesta(Status.SUCCESS_NO_CONTENT.getCode(),msg));
			}		

		} catch (DExcepcion e) {
			if (e.getCodigo() == DConstantesOtp.CODIGO_ERROR_ROL) {
				definirStatusExcepcion(Status.CLIENT_ERROR_UNAUTHORIZED);
				LOGGER.error("--------------------->Error de configuración para ejecución -" + otpConsulta + e);
				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_UNAUTHORIZED.getCode(),DConstantesOtp.MSJ_EJECUCION, DConstantesOtp.MSJ_ERROR_ROL));
			}
			String msg = "Excepción consultando OTP";
			LOGGER.error(msg, e);
			getResponse().setStatus(Status.SERVER_ERROR_INTERNAL);
			return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(),e.getMessage(),e.getMensajeDetallado()));
		} catch (Exception e) {
			String msg = "Error consultando Otp.";
			LOGGER.error(msg, e);
			getResponse().setStatus(Status.SERVER_ERROR_INTERNAL);
			return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(),msg,"Se generó un error general al consultar el OTP"));
		}

	}

	/**
	 * Cargar respuesta obj Json
	 * 
	 * @param dOneTimePassword
	 * @param dOtp
	 */
	private void cargarRespuesta(DOneTimePassword dOneTimePassword, DOtp dOtp) {
		DateTimeFormatter dateTimeFormatter= DateTimeFormatter.ISO_DATE_TIME;
		dOtp.setDescripcion(dOneTimePassword.getDescripcion());
		dOtp.setEstado(dOneTimePassword.getEstado().name());
		dOtp.setTipo(dOneTimePassword.getTipo().name());
		dOtp.setFechaConsumo(dOneTimePassword.getFechaConsumo()!=null?dOneTimePassword.getFechaConsumo().format(dateTimeFormatter):"");
		dOtp.setFechaFinal(dOneTimePassword.getVigencia().getFechaFinal()!=null?dOneTimePassword.getVigencia().getFechaFinal().format(dateTimeFormatter) :"");
		dOtp.setFechaInicial(dOneTimePassword.getVigencia().getFechaInicial()!=null?dOneTimePassword.getVigencia().getFechaInicial().format(dateTimeFormatter):"");
		dOtp.setOtp(dOneTimePassword.getOtp());
		dOtp.setdUsuario(new DUsuario(""+dOneTimePassword.getTipoDocumentoUsuario(),
				dOneTimePassword.getUsuario().getNumDocumentoVigente(), ""+dOneTimePassword.getUsuario().getUnidadOrganizacional().getIdeOrganizacion()));
		dOtp.setURLSolicitante("");//temporal vacío 

	}

}
