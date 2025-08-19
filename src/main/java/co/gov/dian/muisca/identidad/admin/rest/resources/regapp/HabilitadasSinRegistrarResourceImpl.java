package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.restlet.data.Status;
import org.restlet.representation.Representation;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.identidad.acciones.administracion.DCmdAccGestionAplicaciones;
import co.gov.dian.muisca.identidad.admin.rest.helper.IConstantesWebIdentidad;
import co.gov.dian.muisca.identidad.general.administracion.to.DAplicacionesPKTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DAplicacionesTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DRegistroappTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DTercerosAplicacionTO;

public class HabilitadasSinRegistrarResourceImpl extends DRecurso implements HabilitadasSinRegistrarResource{

	@Override
	public Representation consultarAplicacion() throws Exception {
		Long nit;
		try {
			nit = Long.parseLong(getAttribute("nit"));	
		}catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					IConstantesWebIdentidad.MSG_ERROR_FORMATO_NIT,
					IConstantesWebIdentidad.MSG_ERROR_DETALLE_FORMATO_NIT));
		}
		
		
		DCmdAccGestionAplicaciones accion = (DCmdAccGestionAplicaciones)getAccion(IConstantesWebIdentidad.CMD_GESTION_APLICACIONES);
		
		try {
			accion.inicializarConsultaHabilitarAplicaciones(nit);
			accion.ejecutar();
		}catch(DExcepcion e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					e.getMessage(), e.getMensajeDetallado()));
		}
		
		Collection<DTercerosAplicacionTO> terceros = accion.getTercerosAplicacionTO();
		if(terceros == null || terceros.isEmpty()) {
			definirStatusRespuesta(Status.SUCCESS_NO_CONTENT);
			return toJsonRepresentation(Collections.emptyList());
		}

		accion.inicializarConsultaRegistroAplicaciones(nit);
		accion.ejecutar();
		Collection<DRegistroappTO> registradas = accion.getRegistrosAppTO();
		
		List<Map<String, Object>> apps = new ArrayList<Map<String, Object>>();
		Iterator<DTercerosAplicacionTO> iterador = terceros.iterator();
		
		while(iterador.hasNext()) {
			DTercerosAplicacionTO habilitada = iterador.next();
			
			long numRegistradas = 0l;
			

			if(registradas!=null) {
				numRegistradas = registradas.stream().filter(r->{
					return r.getAtt().getIdeAplicacion()==null || r.getAtt().getIdeAplicacion().equals(habilitada.getPK().getIdeAplicacion());
				}).count();
			}
			
			if(numRegistradas==0l) {
				DAplicacionesPKTO pk = new DAplicacionesPKTO();
				pk.setIdeAplicacion(habilitada.getPK().getIdeAplicacion());
				DAplicacionesTO app = new DAplicacionesTO(pk, null);
				accion.inicializarConsultaAplicacionGestion(app);
				accion.ejecutar();	
				Map<String,Object> mApp = new HashMap<String, Object>();
				mApp.put("idApp", accion.getAplicacionTO().getPK().getIdeAplicacion());
				mApp.put("nombreApp", accion.getAplicacionTO().getAtt().getNomAplicacion());
				apps.add(mApp);
			}
		}
		
		return toJsonRepresentation(apps);

	}
}
