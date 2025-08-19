package co.gov.dian.muisca.identidad.admin.rest.resources.auth.config2fa.preguntas;


import java.sql.Timestamp;
import java.util.List;

import org.apache.log4j.Logger;
import org.restlet.data.CharacterSet;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import com.fasterxml.jackson.databind.ObjectMapper;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.IRESTScriptlet;
import co.gov.dian.muisca.identidad.acciones.auth.preguntas.DCmdAccConsultarPreguntasUsuario;
import co.gov.dian.muisca.identidad.acciones.auth.preguntas.DCmdAccCrearPreguntasUsuario;
import co.gov.dian.muisca.identidad.admin.rest.api.auth.DRecursoIdentidadAuth;
import co.gov.dian.muisca.identidad.admin.rest.resources.auth.helper.IDConstantesAuth;
import co.gov.dian.muisca.inventario.acciones.api.analiticaservicios.general.constantes.DValoresDominio;
import co.gov.dian.muisca.inventario.acciones.api.analiticaservicios.general.to.DServicioEvento;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.to.DRespuestaPregunta;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.helper.impl.DConvertidorFechaISO8601;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.helper.impl.DUtilAuth;



public class DPreguntasUsuarioConfig2faResourceImpl extends DRecursoIdentidadAuth implements IDConsultarPreguntasUsuarioConfig2faResource,IDCrearPreguntasUsuarioResource {

	private static final Logger logger = Logger.getLogger(DPreguntasUsuarioConfig2faResourceImpl.class);

	
	@Override
	public Representation consultarPreguntas() throws Exception {
		return ejecutarScriptlet(new IRESTScriptlet() {


			@Override
			public Representation ejecutar(DRecurso rs) throws Exception {
				rs.getResponse().setAccessControlAllowOrigin("*");
				
				DServicioEvento servicioEvento = new DServicioEvento();
				servicioEvento.setFechaInicio(DConvertidorFechaISO8601.toFechaISO8601Local(new Timestamp(System.currentTimeMillis())));
				servicioEvento.setIdServicio(DValoresDominio.servConsultarPreguntasUsuario);
				servicioEvento.setClientId(getClientIdFromHeader());
				servicioEvento.setIdPersona(getContextoSeguridad().getIdePersona());
								
				try {
					DCmdAccConsultarPreguntasUsuario cmdAccConsultarPreguntas = getAccion(IDConstantesAuth.comandoAccionConsultarPreguntasUsuario);
					cmdAccConsultarPreguntas.inicializarConsultaConfiguracion();
					cmdAccConsultarPreguntas.ejecutar();
					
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
					return crearErrorRest(msg,Status.SERVER_ERROR_INTERNAL,e);
				}

			}});
	}
	
	@Override
	public Representation crearPreguntas(Representation contenido) throws Exception {

		return ejecutarScriptlet(new IRESTScriptlet() {

			@Override
			public Representation ejecutar(DRecurso recurso) throws Exception {
				
				recurso.getResponse().setAccessControlAllowOrigin("*");
				List<DRespuestaPregunta> respuestasPreguntas=null;
				
				DServicioEvento servicioEvento = new DServicioEvento();
				servicioEvento.setFechaInicio(DConvertidorFechaISO8601.toFechaISO8601Local(new Timestamp(System.currentTimeMillis())));
				servicioEvento.setIdServicio(DValoresDominio.servCrearPreguntasUsuario);
				servicioEvento.setClientId(getClientIdFromHeader());
				servicioEvento.setIdPersona(getContextoSeguridad().getIdePersona());
				
				if(contenido==null) {
					String msg = "No existe un contenido en la peticion";
					return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST);	
				}
				
				try {
					String jsonListaPreguntasRespuestas = contenido.getText();
					ObjectMapper objectMapper = new ObjectMapper();				
				    respuestasPreguntas = objectMapper.readValue(jsonListaPreguntasRespuestas,objectMapper.getTypeFactory().constructCollectionType(List.class, DRespuestaPregunta.class));

				}catch(Exception e) {
					String msg = "Error en el proceso de tranformacion de la lista de preguntas";
					return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST,e);	
				}
				
			    
				try {
					DUtilAuth.validarListaRespuestasPreguntas(respuestasPreguntas);		
				} catch (DExcepcion e) {
					String msg = "Error en la validacion de preguntas y respuestas.";

					return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST,e);	
				}
				
				try {
					DCmdAccCrearPreguntasUsuario cmdAccCrearPreguntasUsuario = getAccion(IDConstantesAuth.comandoAccionCrearPreguntasUsuario);
					cmdAccCrearPreguntasUsuario.inicializar(respuestasPreguntas);
					cmdAccCrearPreguntasUsuario.ejecutar();
					
					servicioEvento.setExitoso(true);
					registrarEventoServicioIdentidad(servicioEvento);
					
					return toJsonRepresentation("Ok");
				}catch(DExcepcion e) {
					String msg = "Error creando la configuracion de preguntas";
					
					servicioEvento.setExitoso(false);
					registrarEventoServicioIdentidad(servicioEvento);
					return crearErrorRest(msg,Status.SERVER_ERROR_INTERNAL,e);	
				}

			}
			

			
		});
	}
	



}
