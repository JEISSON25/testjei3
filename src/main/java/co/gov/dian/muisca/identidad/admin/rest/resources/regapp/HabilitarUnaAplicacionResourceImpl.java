package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

import org.restlet.data.Status;
import org.restlet.representation.Representation;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.identidad.acciones.administracion.DCmdAccGestionAplicaciones;
import co.gov.dian.muisca.identidad.admin.rest.helper.IConstantesWebIdentidad;
import co.gov.dian.muisca.identidad.admin.rest.util.DMapeador;
import co.gov.dian.muisca.identidad.general.administracion.to.DAplicacionesPKTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DAplicacionesTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DTercerosAplicacionTO;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.regapp.to.DAplicacionTercero;
import co.gov.dian.muisca.rut.general.to.DRegistroRutTO;

public class HabilitarUnaAplicacionResourceImpl extends DRecurso implements HabilitarUnaAplicacionResource{

	@Override
	public Representation consultarAplicacion() throws Exception {
		Long nit;
		Long idApp;
		try {
			nit = Long.parseLong(getAttribute("nit"));	
			idApp = Long.parseLong(getAttribute("idApp"));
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
		}
		
		Optional<DAplicacionTercero> optTerceros = terceros.stream()
		.filter(tercero -> {
			return idApp.equals(tercero.getPK().getIdeAplicacion());
		})
		.map(tercero->{			
			DAplicacionTercero aplicacionTercero = DMapeador.mapear(tercero);

			DAplicacionesPKTO pk = new DAplicacionesPKTO();
			pk.setIdeAplicacion(tercero.getPK().getIdeAplicacion());
			
			
			DAplicacionesTO app = new DAplicacionesTO(pk, null);
			accion.inicializarConsultaAplicacionGestion(app);
			try{
				accion.ejecutar();
				app = accion.getAplicacionTO();
				aplicacionTercero.setNombreApp(app.getAtt().getNomAplicacion());
			}catch(DExcepcion e) {
				
			}
			
			accion.inicializarConsultaRUT(nit);
			try{
				accion.ejecutar();
				DRegistroRutTO rut = accion.getRegistroRutTO();
				aplicacionTercero.setNombreTercero(rut.getAtt().getNomRazonSocial());
			}catch(DExcepcion e) {				
			}
			
			aplicacionTercero.setNitTercero(nit);
			return aplicacionTercero;
		}).findFirst();
		
		if(optTerceros.isPresent()) {
			return toJsonRepresentation(optTerceros.get());
		}
		
		definirStatusRespuesta(Status.SUCCESS_NO_CONTENT);
		return toJsonRepresentation(Collections.emptyList());
	}
}
