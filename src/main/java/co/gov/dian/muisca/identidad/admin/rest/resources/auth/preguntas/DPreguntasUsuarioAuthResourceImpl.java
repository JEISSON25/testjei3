package co.gov.dian.muisca.identidad.admin.rest.resources.auth.preguntas;

import java.sql.Timestamp;
import java.util.List;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import com.fasterxml.jackson.databind.ObjectMapper;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DUsuarioTO;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.IRESTScriptlet;
import co.gov.dian.muisca.identidad.acciones.auth.preguntas.DCmdAccConsultarPreguntasUsuario;
import co.gov.dian.muisca.identidad.acciones.auth.preguntas.DCmdAccValidarPreguntasUsuario;
import co.gov.dian.muisca.identidad.admin.rest.api.auth.DRecursoIdentidadAuth;
import co.gov.dian.muisca.identidad.admin.rest.resources.auth.helper.IDConstantesAuth;
import co.gov.dian.muisca.inventario.acciones.api.analiticaservicios.general.constantes.DValoresDominio;
import co.gov.dian.muisca.inventario.acciones.api.analiticaservicios.general.to.DServicioEvento;
import co.gov.dian.muisca.inventario.acciones.api.eventos.helper.DConvertidorFechaISO8601;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.to.DRespuestaPregunta;


public class DPreguntasUsuarioAuthResourceImpl extends DRecursoIdentidadAuth implements IDConsultarPreguntasUsuarioAuthResource, IDValidarPreguntasUsuarioAuthResource  {

	private static final Logger logger = Logger.getLogger(DPreguntasUsuarioAuthResourceImpl.class);
	private List<DRespuestaPregunta> respuestasPreguntas=null;
	
	@Override
	public Representation consultarPreguntas() throws Exception {

		return ejecutarScriptlet(new IRESTScriptlet() {


			@Override
			public Representation ejecutar(DRecurso rs) throws Exception {
				rs.getResponse().setAccessControlAllowOrigin("*");
				
				
				try {
					cargarInformacionIdentificacion();
				}catch(Exception e) {	
					String msg = "Error al momento de cargar la informacion de identificacion para consulta de preguntas.";
					return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST, e);
				}
				
				
				DServicioEvento servicioEvento = new DServicioEvento();
				servicioEvento.setFechaInicio(DConvertidorFechaISO8601.toFechaISO8601Local(new Timestamp(System.currentTimeMillis())));
				servicioEvento.setIdServicio(DValoresDominio.servConsultaPreguntasAutenticacion);
				servicioEvento.setClientId(getClientIdFromHeader());
				servicioEvento.setIdPersona(getContextoSeguridad().getIdePersona());
				
				
				try {
					DCmdAccConsultarPreguntasUsuario cmdAccConsultarPreguntas = getAccion(IDConstantesAuth.comandoAccionConsultarPreguntasUsuario);
					cmdAccConsultarPreguntas.inicializarConsultaAutenticacion(tipoDocumento, numeroIdentificacion);
					cmdAccConsultarPreguntas.ejecutar();
					
					DUsuarioTO  usuario = cmdAccConsultarPreguntas.getUsuarioTo();
					if(usuario !=null && usuario.getUsuarioPK() !=null && usuario.getUsuarioPK().getId()!=null) {
						servicioEvento.setIdPersona(usuario.getUsuarioPK().getId());
					}
					DRESTErrorResponse restError =  cmdAccConsultarPreguntas.getRestError();
					if(restError!=null) {
						rs.getResponse().setStatus(Status.valueOf(restError.getCodigo()));
						servicioEvento.setExitoso(false);
						registrarEventoServicioIdentidad(servicioEvento);
						return toJsonRepresentation(restError);
					}else {
						servicioEvento.setExitoso(true);
						registrarEventoServicioIdentidad(servicioEvento);
						return toJsonRepresentation(cmdAccConsultarPreguntas.getListaPreguntas());
					}

				}catch(DExcepcion e) {
					String msg = "Error consultando las preguntas en el sistema.";	
					servicioEvento.setExitoso(false);
					registrarEventoServicioIdentidad(servicioEvento);
					return crearErrorRest(msg,Status.SERVER_ERROR_INTERNAL, e);
				}

			}


			
		
		});
	}
	

	@Override
	public Representation validarPreguntas(Representation contenido) throws Exception {
		return ejecutarScriptlet(new IRESTScriptlet() {

			@Override
			public Representation ejecutar(DRecurso recurso) throws Exception {
				recurso.getResponse().setAccessControlAllowOrigin("*");
				
				DServicioEvento servicioEvento = new DServicioEvento();
				servicioEvento.setFechaInicio(DConvertidorFechaISO8601.toFechaISO8601Local(new Timestamp(System.currentTimeMillis())));
				servicioEvento.setIdServicio(DValoresDominio.servValidarPreguntasAuth);
				servicioEvento.setClientId(getClientIdFromHeader());
				servicioEvento.setIdPersona(getContextoSeguridad().getIdePersona());
				
				try {
					cargarInformacionIdentificacion();
				}catch(Exception e) {				
					String msg = "Error al momento de cargar la informacion de identificacion para consulta de preguntas.";
					return crearErrorRest(msg, Status.CLIENT_ERROR_BAD_REQUEST , e);
				}
				
				
				
				if(contenido==null) {
					String msg = "No existe un contenido en la peticion";
					return crearErrorRest(msg, Status.CLIENT_ERROR_BAD_REQUEST);
				}
				
				try {
					String jsonListaPreguntasRespuestas = contenido.getText();
					ObjectMapper objectMapper = new ObjectMapper();				
					respuestasPreguntas = objectMapper.readValue(jsonListaPreguntasRespuestas, objectMapper
							.getTypeFactory().constructCollectionType(List.class, DRespuestaPregunta.class));
					if (respuestasPreguntas == null || respuestasPreguntas.isEmpty()) {
						String msg = "No fue posible validar las respuestas";
						return crearErrorRest(msg, Status.CLIENT_ERROR_BAD_REQUEST);
					}

				}catch(Exception e) {
					String msg = "Error en el proceso de tranformacion de la lista de preguntas";
					return crearErrorRest(msg, Status.CLIENT_ERROR_BAD_REQUEST,e);
				}
				
				
				
				try {
					DCmdAccValidarPreguntasUsuario cmdAccValidarPreguntasUsuario = getAccion(IDConstantesAuth.comandoAccionValidarPreguntasUsuario);
					cmdAccValidarPreguntasUsuario.inicializar(tipoDocumento, numeroIdentificacion,respuestasPreguntas);
					cmdAccValidarPreguntasUsuario.ejecutar();
					
					DRESTErrorResponse restError =  cmdAccValidarPreguntasUsuario.getRestError();
					if(restError!=null) {
						servicioEvento.setExitoso(false);
						registrarEventoServicioIdentidad(servicioEvento);
						recurso.getResponse().setStatus(Status.valueOf(restError.getCodigo()));
						return toJsonRepresentation(restError);
					}else {
						servicioEvento.setExitoso(true);
						registrarEventoServicioIdentidad(servicioEvento);
						return toJsonRepresentation(cmdAccValidarPreguntasUsuario.getOtpAuth());
					}

				}catch(DExcepcion e) {
					String msg = "Error consultando las preguntas en el sistema.";
					servicioEvento.setExitoso(false);
					registrarEventoServicioIdentidad(servicioEvento);
					return crearErrorRest(msg, Status.SERVER_ERROR_INTERNAL,e);
				}

			}


			
		});
	}
	


}
