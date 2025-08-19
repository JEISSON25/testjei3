package co.gov.dian.muisca.identidad.admin.rest.resources.auth.correo;

import java.sql.Timestamp;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;
import org.restlet.representation.StringRepresentation;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.IRESTScriptlet;
import co.gov.dian.muisca.identidad.admin.rest.api.auth.DRecursoIdentidadAuth;
import co.gov.dian.muisca.identidad.admin.rest.resources.auth.helper.IDConstantesAuth;
import co.gov.dian.muisca.inventario.acciones.api.analiticaservicios.general.constantes.DValoresDominio;
import co.gov.dian.muisca.inventario.acciones.api.analiticaservicios.general.to.DServicioEvento;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.helper.impl.DConvertidorFechaISO8601;
import co.gov.dian.muisca.identidad.acciones.auth.correo.DCmdAccSolicitarCorreoOTP;

public class DCorreoUsuarioAuthResourceImpl  extends DRecursoIdentidadAuth implements IDSolicitarCorreoAuthResource, IDConsultarCorreoAuthResource {

	
	private static final Logger logger = Logger.getLogger(DCorreoUsuarioAuthResourceImpl.class);
	@Override
	public Representation solicitarCorreo(Representation contenido) throws Exception {
		return ejecutarScriptlet(new IRESTScriptlet() {

			@Override
			public Representation ejecutar(DRecurso recurso) throws Exception {
				logger.info("Inicio de solicitud de autorizacion por correo");
				recurso.getResponse().setAccessControlAllowOrigin("*");
				
				
				DServicioEvento servicioEvento = new DServicioEvento();
				servicioEvento.setFechaInicio(DConvertidorFechaISO8601.toFechaISO8601Local(new Timestamp(System.currentTimeMillis())));
				servicioEvento.setIdServicio(DValoresDominio.servCambioRecuperacionPasswordCorreo);
				servicioEvento.setClientId(getClientIdFromHeader());
				servicioEvento.setIdPersona(getContextoSeguridad().getIdePersona());
				
				try {
					cargarInformacionIdentificacion();
				}catch(Exception e) {					
					String msg = "Error al momento de cargar la informacion de identificacion para solicitud de autorizacion de correo.";
					logger.error(msg,e);
					return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST, e);
				}
				
				
				try {
					DCmdAccSolicitarCorreoOTP cmdAccSolicitarCorreoOTP = getAccion(IDConstantesAuth.comandoAccionSolicitarCorreoUsuario);
					cmdAccSolicitarCorreoOTP.inicializarEnvioOTP(tipoDocumento, numeroIdentificacion);
					cmdAccSolicitarCorreoOTP.ejecutar();
					
					DRESTErrorResponse restError =  cmdAccSolicitarCorreoOTP.getRestError();
					if(restError!=null) {
						recurso.getResponse().setStatus(Status.valueOf(restError.getCodigo()));
						servicioEvento.setExitoso(false);
						registrarEventoServicioIdentidad(servicioEvento);
						return toJsonRepresentation(restError);
					}else {
						servicioEvento.setExitoso(true);
						registrarEventoServicioIdentidad(servicioEvento);
						return new StringRepresentation("Solicitud de autorizacion enviada a:"+cmdAccSolicitarCorreoOTP.getCorreoUsuario());
					}

				}catch(DExcepcion e) {
					
					String msg = "Error ejecutando comando de solicitud de autorizacion.";		
					logger.error(msg,e);
					servicioEvento.setExitoso(false);
					registrarEventoServicioIdentidad(servicioEvento);
					return crearErrorRest(msg,Status.SERVER_ERROR_INTERNAL, e);
				}
				
				
			}
			
		});
	}
	@Override
	public Representation consultarCorreo(Representation contenido) throws Exception {
		return ejecutarScriptlet(new IRESTScriptlet() {

			@Override
			public Representation ejecutar(DRecurso recurso) throws Exception {
				logger.info("Inicio de consulta de correo del usuario.");
				recurso.getResponse().setAccessControlAllowOrigin("*");
				
				DServicioEvento servicioEvento = new DServicioEvento();
				servicioEvento.setFechaInicio(DConvertidorFechaISO8601.toFechaISO8601Local(new Timestamp(System.currentTimeMillis())));
				servicioEvento.setIdServicio(DValoresDominio.servConsultarCorreoOfuscado);//51090022
				servicioEvento.setClientId(getClientIdFromHeader());
				servicioEvento.setIdPersona(getContextoSeguridad().getIdePersona());
				
				try {
					cargarInformacionIdentificacion();
				}catch(Exception e) {					
					String msg = "Error al momento de cargar la informacion de identificacion para consulta de correo del usuario.";
					logger.error(msg,e);
					return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST, e);
				}
				
				
				try {
					DCmdAccSolicitarCorreoOTP cmdAccSolicitarCorreoOTP = getAccion(IDConstantesAuth.comandoAccionSolicitarCorreoUsuario);
					cmdAccSolicitarCorreoOTP.inicializarConsultaCorreo(tipoDocumento, numeroIdentificacion);
					cmdAccSolicitarCorreoOTP.ejecutar();
										
					DRESTErrorResponse restError =  cmdAccSolicitarCorreoOTP.getRestError();
					if(restError!=null) {
						recurso.getResponse().setStatus(Status.valueOf(restError.getCodigo()));
						servicioEvento.setExitoso(false);
						registrarEventoServicioIdentidad(servicioEvento);
						return toJsonRepresentation(restError);
					}else {
						servicioEvento.setExitoso(true);
						registrarEventoServicioIdentidad(servicioEvento);
						return new StringRepresentation(cmdAccSolicitarCorreoOTP.getCorreoUsuario());
					}

				}catch(DExcepcion e) {
					
					String msg = "Error ejecutando comando de consulta de correo del usuario.";		
					logger.error(msg,e);
					servicioEvento.setExitoso(false);
					registrarEventoServicioIdentidad(servicioEvento);
					return crearErrorRest(msg,Status.SERVER_ERROR_INTERNAL, e);
				}
				
			}
			
		});
	}

}
