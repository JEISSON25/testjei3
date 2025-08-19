package co.gov.dian.muisca.identidad.admin.rest.resources.otp;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import com.auth0.jwt.internal.org.apache.commons.lang3.Validate;

import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccConsPersona;
import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccConsUsuarios;
import co.gov.dian.muisca.arquitectura.acciones.tablasbasicas.DCmdAccConsCatalogoOrganizaciones;
import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DPersonaAttTO;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DPersonaTO;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DUsuarioTO;
import co.gov.dian.muisca.arquitectura.general.to.tablasbasicas.DOrganizacionAttTO;
import co.gov.dian.muisca.arquitectura.general.to.tablasbasicas.DOrganizacionTO;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.general.tipos.DPersonaSistema;
import co.gov.dian.muisca.general.tipos.DUnidadOrganizacional;
import co.gov.dian.muisca.identidad.acciones.otp.DCmdAccGenerarOTP;
import co.gov.dian.muisca.identidad.admin.rest.resources.otp.helper.DHelperAdministracion;
import co.gov.dian.muisca.identidad.admin.rest.resources.otp.helper.IConstantesOtp;
import co.gov.dian.muisca.identidad.admin.rest.util.DEnumTipoDocumento;
import co.gov.dian.muisca.identidad.general.constantes.otp.DConstantesOtp;
import co.gov.dian.muisca.identidad.general.constantes.otp.DEnumEstadoOTP;
import co.gov.dian.muisca.identidad.general.to.otp.DOneTimePassword;
import co.gov.dian.muisca.identidad.general.to.otp.DOneTimePasswordSolicitud;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.enumeraciones.DEnumTipoOTP;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DOtp;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DOtpSolicitud;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DUsuario;

public class DDatosOTPsResourceImpl extends DRecurso implements IDDatosOTPsResource, IConstantesOtp {

	private static final Logger LOGGER = Logger.getLogger(DDatosOTPsResourceImpl.class);

	
	/**
	 * Registra OTP
	@Override
	 */
	public Representation crear(Representation representation) throws Exception {

		getResponse().setAccessControlAllowOrigin("*");
		DOtpSolicitud dotpSolicitud = null;	
		if (representation == null) {
			String msg = "No existe un contenido en la petición";
			LOGGER.error(msg);
			getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status. CLIENT_ERROR_BAD_REQUEST.getCode(), msg, msg));
		} else {
				
			try {
				dotpSolicitud = fromJSON(representation.getText(), DOtpSolicitud.class);

			} catch (Exception e) {
				String msg = "Error en el proceso mapeo de solicitud";
				LOGGER.error(msg, e);
				getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),msg,"Error interpretando objeto de la solicitud"));
			}

			try {
				//
				if(dotpSolicitud==null || dotpSolicitud.getdUsuario()==null ||
						dotpSolicitud.getdUsuario().getIdentificacion()==null ||dotpSolicitud.getdUsuario().getIdentificacion().isEmpty()
						||dotpSolicitud.getdUsuario().getOrganizacion()==null || dotpSolicitud.getdUsuario().getOrganizacion().isEmpty() 
						|| dotpSolicitud.getdUsuario().getTipoDocumento() ==null || dotpSolicitud.getdUsuario().getTipoDocumento().isEmpty()) {
					String msg = "Error obteniendo los datos del usuario para el que se genera el OTP";
					LOGGER.error(msg);
					getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg,"Datos de usuario  inválidos"));
				}
				Long organizacionUsuario=0L;
				
				try {
					organizacionUsuario=Long.parseLong(dotpSolicitud.getdUsuario().getOrganizacion());				
					
				}catch (Exception e) {
					String msg = "Error manejando organización del usuario para el que se genera el OTP";
					LOGGER.error(msg);
					getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(), msg,"Datos de usuario  inválidos"));
				}
				DUsuarioTO dUsuarioTO=validarDatosUsuario(dotpSolicitud.getdUsuario());		
				Validate.notNull(dUsuarioTO,"Datos de Usuario inválidos .");
				DPersonaSistema dPersonaSistema = new DPersonaSistema(dUsuarioTO.getUsuarioAtt().getIdePersonaRut(),dUsuarioTO.getUsuarioPK().getId(),new DUnidadOrganizacional(organizacionUsuario));
				
				DCmdAccGenerarOTP cmdAccGenerarOTP = getAccion(COMANDO_GENERAR_OTP);
			

					
					LOGGER.info("----------------> Usuario en la petición de creación OTP -" + dotpSolicitud.getdUsuario().getId());

					DOneTimePasswordSolicitud dOneTimePasswordSolicitud = new DOneTimePasswordSolicitud(dPersonaSistema,dotpSolicitud.getIdAutorizacion(), dotpSolicitud.getDescripcion(), dUsuarioTO.getUsuarioPK().getId()+"");
					dOneTimePasswordSolicitud.setCorreo(dotpSolicitud.getCorreo());
					dOneTimePasswordSolicitud.setTipo(dotpSolicitud.getTipo());
					dOneTimePasswordSolicitud.setEnviarPorCorreo(dotpSolicitud.isEnviarPorCorreo());
					dOneTimePasswordSolicitud.setUnidad(dotpSolicitud.getUnidad());
					dOneTimePasswordSolicitud.setDuracion(dotpSolicitud.getDuracion());
					
					cmdAccGenerarOTP.inicializar(dOneTimePasswordSolicitud,dUsuarioTO);
					cmdAccGenerarOTP.ejecutar();
					if (cmdAccGenerarOTP.isOk() && cmdAccGenerarOTP.esGeneracionExitosa()&& cmdAccGenerarOTP.getOneTimePassword()!=null) {
						DOtp dOtp= new DOtp();
						cmdAccGenerarOTP.getOneTimePassword().setTipo(dotpSolicitud.getTipo().equals(DEnumTipoOTP.NORMAL.name())?DEnumTipoOTP.NORMAL:DEnumTipoOTP.VIGENCIA);
					this.cargarRespuesta(cmdAccGenerarOTP.getOneTimePassword(), dOtp);
						return toJsonRepresentation(dOtp);
					} else {						
						LOGGER.error(cmdAccGenerarOTP.getMensajeError());
						getResponse().setStatus(Status.CLIENT_ERROR_PRECONDITION_FAILED);						
						return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_PRECONDITION_FAILED.getCode(),cmdAccGenerarOTP.getMensajeError(), cmdAccGenerarOTP.getMensajeErrorDetallado()));
					}


			} catch (DExcepcion e) {
				if (e.getCodigo() == DConstantesOtp.CODIGO_ERROR_ROL) {
					definirStatusExcepcion(Status.CLIENT_ERROR_UNAUTHORIZED);
					LOGGER.error("--------------------->Error de configuración para ejecución -"+ dotpSolicitud + e);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_UNAUTHORIZED.getCode(),DConstantesOtp.MSJ_EJECUCION, DConstantesOtp.MSJ_ERROR_ROL));
				}								
				String msg = "Excepción generando OTP";
				LOGGER.error(msg, e);
				getResponse().setStatus(Status.SERVER_ERROR_INTERNAL);
				return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(),e.getMessage(),e.getMensajeDetallado()));
			} catch (Exception e) {
				String msg = "Error generando OTP";
				LOGGER.error(msg, e);
				getResponse().setStatus(Status.SERVER_ERROR_INTERNAL);
				return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(),msg,"Se generó un error general al generar el OTP"));
			}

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
		dOtp.setEstado(DEnumEstadoOTP.LIBRE.name());
		dOtp.setTipo(dOneTimePassword.getTipo().name());
		dOtp.setFechaConsumo(dOneTimePassword.getFechaConsumo()!=null?dOneTimePassword.getFechaConsumo().format(dateTimeFormatter):"");
		dOtp.setFechaFinal(dOneTimePassword.getVigencia().getFechaFinal()!=null?dOneTimePassword.getVigencia().getFechaFinal().format(dateTimeFormatter) :"");
		dOtp.setFechaInicial(dOneTimePassword.getVigencia().getFechaInicial()!=null?dOneTimePassword.getVigencia().getFechaInicial().format(dateTimeFormatter):"");
		dOtp.setOtp(dOneTimePassword.getOtp());
		dOtp.setdUsuario(new DUsuario(""+dOneTimePassword.getTipoDocumentoUsuario(),
				dOneTimePassword.getUsuario().getNumDocumentoVigente(), ""+dOneTimePassword.getUsuario().getUnidadOrganizacional().getIdeOrganizacion()));
		dOtp.setURLSolicitante("");//temporal vacío 

	}
	
	private DUsuarioTO validarDatosUsuario(DUsuario dUsuario) throws DExcepcion {
		DUsuarioTO dUsuarioTO=null;
		DEnumTipoDocumento dEnumTipoDocumento=DHelperAdministracion.consultarTipoDocumento(dUsuario.getTipoDocumento());
		if (dEnumTipoDocumento!=null){	
			
			Integer ideOrganizacion=Integer.parseInt(dUsuario.getOrganizacion());
			DPersonaTO to=consultarPersona(dEnumTipoDocumento.codInterno, dUsuario.getIdentificacion(),ideOrganizacion);
			Validate.notNull(to,"Los datos del usuario no son válidos");
			DOrganizacionTO  dOrganizacionTO=	consultarOrganizacion(to.getPersonaAtt().getNumNit());
			Validate.notNull(dOrganizacionTO, "Organización inválida");
			if(to.getPersonaAtt().getNumNit().equals(dOrganizacionTO.getOrganizacionAtt().getNumNit())) {
			 dUsuarioTO= consultarUsuario(dUsuario, dEnumTipoDocumento.codInterno);
			Validate.notNull(dOrganizacionTO, "Datos de usuario inválidos");			
			}
			
		}else {
			throw new DExcepcion("Datos de usuario no validos", "Verifique el tipo de identificación enviado");
		}
		return dUsuarioTO;
	}

	public DPersonaTO consultarPersona(Integer ideTipoDocumento, String numIdentVigente,int ideOrganizacion) throws DExcepcion {	
		
		DCmdAccConsPersona accConsPersona=(DCmdAccConsPersona) getAccion("arquitectura.seguridad.DCmdAccConsPersona");
		DPersonaTO dPersonaTO= new DPersonaTO();
		dPersonaTO.setPersonaAtt(new DPersonaAttTO());
		dPersonaTO.getPersonaAtt().setIdeOrganizacion(ideOrganizacion);
		dPersonaTO.getPersonaAtt().setNumIdentVigente(numIdentVigente);
		dPersonaTO.getPersonaAtt().setIdeTipoDocumento(ideTipoDocumento);
		accConsPersona.inicializar(dPersonaTO);
		accConsPersona.ejecutar();
		return accConsPersona.getPersonaTO();

	}
	private DUsuarioTO  consultarUsuario(DUsuario dUsuario, int ideTipoDocumento) throws DExcepcion {
		DPersonaAttTO attTO = new DPersonaAttTO();
		attTO.setIdeTipoDocumento(ideTipoDocumento);
		attTO.setNumIdentVigente(dUsuario.getIdentificacion());
		DCmdAccConsUsuarios cmdAccConsUsuarios = (DCmdAccConsUsuarios) getAccion("arquitectura.seguridad.DCmdAccConsUsuarios");
		cmdAccConsUsuarios.inicializarConsultaPorDocumentoPersona(attTO);
		cmdAccConsUsuarios.ejecutar();
		return cmdAccConsUsuarios.getUsuarioTO();
	}
	
	private final DOrganizacionTO consultarOrganizacion(Long nit) throws DExcepcion {
		DOrganizacionAttTO	attOrganizacion= new DOrganizacionAttTO();
		attOrganizacion.setNumNit(nit);
		DOrganizacionTO toOrganizacion = null;
		DCmdAccConsCatalogoOrganizaciones comando = (DCmdAccConsCatalogoOrganizaciones) getAccion(
				"arquitectura.tablasbasicas.DCmdAccConsCatalogoOrganizaciones");
		comando.inicializarConsultaGenerica(attOrganizacion);
		comando.ejecutar();
		List organizaciones = new ArrayList(comando.getOrganizaciones());

		if (organizaciones != null && !organizaciones.isEmpty()) {
			toOrganizacion = (DOrganizacionTO) organizaciones.get(0);
		}

		return toOrganizacion;
	}

}
