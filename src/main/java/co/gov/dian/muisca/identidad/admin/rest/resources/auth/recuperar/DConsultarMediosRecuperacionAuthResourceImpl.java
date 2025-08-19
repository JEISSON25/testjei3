package co.gov.dian.muisca.identidad.admin.rest.resources.auth.recuperar;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.IRESTScriptlet;
import co.gov.dian.muisca.identidad.admin.rest.api.auth.DRecursoIdentidadAuth;
import co.gov.dian.muisca.identidad.admin.rest.resources.auth.helper.IDConstantesAuth;
import co.gov.dian.muisca.inventario.acciones.api.analiticaservicios.general.constantes.DValoresDominio;
import co.gov.dian.muisca.inventario.acciones.api.analiticaservicios.general.to.DServicioEvento;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.recuperacion.to.DRespuestaRecuperacion;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.helper.impl.DConvertidorFechaISO8601;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.metodos.recuperacion.DCmdAccMetodosRecuperacion;

public class DConsultarMediosRecuperacionAuthResourceImpl  extends DRecursoIdentidadAuth implements IDConsultarMediosAuthResource {

	
	private static final Logger logger = Logger.getLogger(DConsultarMediosRecuperacionAuthResourceImpl.class);
	
	@Override
	public Representation consultarMedios(Representation contenido) throws Exception {
		return ejecutarScriptlet(new IRESTScriptlet() {

			@Override
			public Representation ejecutar(DRecurso recurso) throws Exception {
				logger.info("Inicio de consulta de medios de recuperacion del usuario.");
				recurso.getResponse().setAccessControlAllowOrigin("*");
				DDocumento documento = null;	
				if (contenido == null) {
					String msg = "No existe un contenido en la petición";
					logger.error(msg);
					getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
					return toJsonRepresentation(new DRESTErrorResponse(Status. CLIENT_ERROR_BAD_REQUEST.getCode(), msg, msg));
				} 
					try {
						String valIdentificacion = contenido.getText();
						documento = fromJSON(valIdentificacion, DDocumento.class);
					} catch (Exception e) {
						String msg = "Los datos no son correctos";
						logger.error(msg, e);
						getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
						return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),msg,"Error interpretando objeto de la solicitud"));
					}
				if(documento==null) {
					String msg = "Los datos no son correctos";
					getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),msg,"Error interpretando objeto de la solicitud"));
				}
				DServicioEvento servicioEvento = new DServicioEvento();
				servicioEvento.setFechaInicio(DConvertidorFechaISO8601.toFechaISO8601Local(new Timestamp(System.currentTimeMillis())));
				servicioEvento.setIdServicio(DValoresDominio.servConsultarCorreoOfuscado);//51090022
				servicioEvento.setClientId(getClientIdFromHeader());
				servicioEvento.setIdPersona(getContextoSeguridad().getIdePersona());
				//servicioEvento.setIdPersona(602627839l);//Para pruebas
				try {
					cargarInformacionIdentificacionBase64(documento.getDocumento());
				}catch(Exception e) {					
					String msg = "Los datos no son correctos";
					logger.error(msg,e);
					return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST, e);
				}
				
				
				try {
					DCmdAccMetodosRecuperacion cmdAccMetodosRecuperacion = getAccion(IDConstantesAuth.comandoAccionRecuperacion);
					cmdAccMetodosRecuperacion.inicializarConsultaOpcionesEnvioOPT(tipoDocumento, numeroIdentificacion);
					cmdAccMetodosRecuperacion.ejecutar();
					DRespuestaRecuperacion respuesta =  cmdAccMetodosRecuperacion.getRespuesta();					
						servicioEvento.setExitoso(true);
					if(respuesta.getStatus().intValue()!=200) {
						recurso.getResponse().setStatus(Status.valueOf(respuesta.getStatus()));
						servicioEvento.setExitoso(false);
					}
					registrarEventoServicioIdentidad(servicioEvento);
					return toJsonRepresentation(respuesta);
					//SE CREA UNA RESPUESTA PARA PROBAR
//					List<DMedioRecuperacion> medios=new ArrayList<DMedioRecuperacion>(0);
//					medios.add(new DMedioRecuperacion("Correo",this.ocultarCorreo("aguamana@dian.gov.co")));
//					medios.add(new DMedioRecuperacion("Telefono1",this.ocultarTelefono("3167777654")));
//					medios.add(new DMedioRecuperacion("Telefono2",this.ocultarTelefono("3124543557")));
//					DDatos datos=new DDatos(medios);
//					DRespuestaRecuperacion respuesta= new DRespuestaRecuperacion(200,"",datos);
//					respuesta.setMensaje("");
//					return toJsonRepresentation(respuesta);
				}catch(DExcepcion e) {
					
					String msg = "Error ejecutando comando de consulta.";		
					logger.error(msg,e);
					servicioEvento.setExitoso(false);
					registrarEventoServicioIdentidad(servicioEvento);
					return crearErrorRest(msg,Status.SERVER_ERROR_INTERNAL, e);
				}
				
			}
	
		});
	}

}
