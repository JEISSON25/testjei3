package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

import java.util.Collection;
import java.util.stream.Collectors;

import org.restlet.data.Status;
import org.restlet.representation.Representation;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.identidad.acciones.administracion.DCmdAccGestionAplicaciones;
import co.gov.dian.muisca.identidad.admin.rest.helper.IConstantesWebIdentidad;
import co.gov.dian.muisca.identidad.admin.rest.util.DMapeador;
import co.gov.dian.muisca.identidad.admin.rest.util.DValidadorRol;
import co.gov.dian.muisca.identidad.general.administracion.to.DAplicacionesPKTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DAplicacionesTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DTercerosAplicacionTO;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.regapp.to.DAplicacionTercero;
import co.gov.dian.muisca.rut.general.to.DPersonaRutTO;
import co.gov.dian.muisca.rut.general.to.DRegistroRutTO;

public class HabilitarAplicacionesResourceImpl extends DRecurso implements HabilitarAplicacionesResource{

	@Override
	public Representation consultarAplicacion() throws Exception {
		try {
			if(!DValidadorRol.validarRolUsuario(IConstantesWebIdentidad.PARAM_ROLES_HABILITAR_APP, getContextoSeguridad())) {
				definirStatusExcepcion(Status.CLIENT_ERROR_FORBIDDEN);
				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_FORBIDDEN.getCode(),
						IConstantesWebIdentidad.MSG_ERROR_PRIVILEGIO, 
						IConstantesWebIdentidad.MSG_ERROR_DETALLE_PRIVILEGIO));
			}
		}catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					e.getMessage(),IConstantesWebIdentidad.MSG_ERROR_NO_CONTEXTO_SEGURIDAD));
		}
		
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
		}
		
		return toJsonRepresentation(terceros.stream().map(tercero->{			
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
			
			accion.inicializarConsultaPersona(tercero.getPK().getIdePersonaUsuario());
			try{
				accion.ejecutar();
				DPersonaRutTO persona = accion.getPersonaRutTO();
				aplicacionTercero.setUsuarioSistema(persona.getAtt().getNumIdentVigente());
			}catch(DExcepcion e) {		
			}		
			aplicacionTercero.setNitTercero(nit);
			return aplicacionTercero;
		}).collect(Collectors.toList()));
	}

	@Override
	public Representation registrarAplicacion(Representation rep) throws Exception {
		try {
			if(!DValidadorRol.validarRolUsuario(IConstantesWebIdentidad.PARAM_ROLES_HABILITAR_APP, getContextoSeguridad())) {
				definirStatusExcepcion(Status.CLIENT_ERROR_FORBIDDEN);
				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_FORBIDDEN.getCode(),
						IConstantesWebIdentidad.MSG_ERROR_PRIVILEGIO, 
						IConstantesWebIdentidad.MSG_ERROR_DETALLE_PRIVILEGIO));
			}
		}catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					e.getMessage(),IConstantesWebIdentidad.MSG_ERROR_NO_CONTEXTO_SEGURIDAD));
		}
		
		DAplicacionTercero aplicacion = null;
		String nit = getAttribute("nit");

		try {
			aplicacion = fromJSON(rep.getText(), DAplicacionTercero.class);
		} catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					IConstantesWebIdentidad.MSG_PARAM_OPER_FALL,
					"Formato de Objeto no válido. Error al ejecutar el registro de aplicación."));
		}
	
		try {
			DCmdAccGestionAplicaciones accion = (DCmdAccGestionAplicaciones)getAccion(IConstantesWebIdentidad.CMD_GESTION_APLICACIONES);
			accion.inicializarRegistrarHabilitarAplicaciones(Long.parseLong(nit), DMapeador.mapear(aplicacion));
			accion.ejecutar();
			return toJsonRepresentation(DMapeador.mapear( accion.getAplicacionTO()));
		}catch(DExcepcion e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					e.getMessage(), e.getMensajeDetallado()));
		}	
	}

	@Override
	public Representation actualizarAplicacion(Representation rep) throws Exception {
		try {
			if(!DValidadorRol.validarRolUsuario(IConstantesWebIdentidad.PARAM_ROLES_HABILITAR_APP, getContextoSeguridad())) {
				definirStatusExcepcion(Status.CLIENT_ERROR_FORBIDDEN);
				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_FORBIDDEN.getCode(),
						IConstantesWebIdentidad.MSG_ERROR_PRIVILEGIO, 
						IConstantesWebIdentidad.MSG_ERROR_DETALLE_PRIVILEGIO));
			}
		}catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					e.getMessage(),IConstantesWebIdentidad.MSG_ERROR_NO_CONTEXTO_SEGURIDAD));
		}
		
		DAplicacionTercero aplicacion = null;
		String nit = getAttribute("nit");

		try {
			aplicacion = fromJSON(rep.getText(), DAplicacionTercero.class);
		} catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					IConstantesWebIdentidad.MSG_PARAM_OPER_FALL,
					"Formato de Objeto no válido. Error al ejecutar el registro de aplicación."));
		}
	
		try {
			DCmdAccGestionAplicaciones accion = (DCmdAccGestionAplicaciones)getAccion(IConstantesWebIdentidad.CMD_GESTION_APLICACIONES);
			accion.inicializarActualizarHabilitarAplicaciones(Long.parseLong(nit), DMapeador.mapear(aplicacion));
			accion.ejecutar();
			return toJsonRepresentation(DMapeador.mapear( accion.getAplicacionTO()));
		}catch(DExcepcion e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					e.getMessage(), e.getMensajeDetallado()));
		}	
	}

}
