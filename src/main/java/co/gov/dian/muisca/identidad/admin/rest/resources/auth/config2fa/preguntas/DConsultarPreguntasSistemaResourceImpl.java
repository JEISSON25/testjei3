package co.gov.dian.muisca.identidad.admin.rest.resources.auth.config2fa.preguntas;


import java.sql.Timestamp;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.IRESTScriptlet;
import co.gov.dian.muisca.identidad.acciones.auth.preguntas.DCmdAccConsultarPreguntasSistema;
import co.gov.dian.muisca.identidad.admin.rest.api.auth.DRecursoIdentidadAuth;
import co.gov.dian.muisca.identidad.admin.rest.resources.auth.helper.IDConstantesAuth;
import co.gov.dian.muisca.inventario.acciones.api.analiticaservicios.general.constantes.DValoresDominio;
import co.gov.dian.muisca.inventario.acciones.api.analiticaservicios.general.to.DServicioEvento;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.constantes.DPathServicios;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.helper.impl.DConvertidorFechaISO8601;



public class DConsultarPreguntasSistemaResourceImpl extends DRecursoIdentidadAuth implements IDConsultarPreguntasUsuarioConfig2faResource  {

	private static final Logger logger = Logger.getLogger(DConsultarPreguntasSistemaResourceImpl.class);

	
	@Override
	public Representation consultarPreguntas() throws Exception {
		return ejecutarScriptlet(new IRESTScriptlet() {


			@Override
			public Representation ejecutar(DRecurso rs) throws Exception {
				rs.getResponse().setAccessControlAllowOrigin("*");
				
				String strfecha    = rs.getQueryValue(DPathServicios.parametroFecha);
				
				DServicioEvento servicioEvento = new DServicioEvento();
				servicioEvento.setFechaInicio(DConvertidorFechaISO8601.toFechaISO8601Local(new Timestamp(System.currentTimeMillis())));
				servicioEvento.setIdServicio(DValoresDominio.servConsultarPreguntasSistema);
				servicioEvento.setClientId(getClientIdFromHeader());
				servicioEvento.setIdPersona(getContextoSeguridad().getIdePersona());
				Timestamp fecha=null;
				
				if(strfecha!=null && !strfecha.isEmpty()) {
					
					try {
						fecha= DConvertidorFechaISO8601.fromFechaISO8601Local(strfecha);
						
					}catch(Exception e) {
						String msg ="Error en el proceso de convertir fecha ISO.";
						return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST,e);
					}
				}
								
				try {
					DCmdAccConsultarPreguntasSistema cmdAccConsultarPreguntas = getAccion(IDConstantesAuth.comandoAccionConsultarPreguntasSistema);
					if(fecha==null) {
						cmdAccConsultarPreguntas.inicializar();
					}else {
						cmdAccConsultarPreguntas.inicializar(fecha);
					}
					
					cmdAccConsultarPreguntas.ejecutar();				

				    servicioEvento.setExitoso(true);
					registrarEventoServicioIdentidad(servicioEvento);
					return toJsonRepresentation(cmdAccConsultarPreguntas.getListaPreguntas());					
				}catch(DExcepcion e) {
					String msg = "Error consultando las preguntas del sistema.";
				    servicioEvento.setExitoso(false);
					registrarEventoServicioIdentidad(servicioEvento);
					return crearErrorRest(msg,Status.SERVER_ERROR_INTERNAL,e);
				}

			}});
	}
	



}
