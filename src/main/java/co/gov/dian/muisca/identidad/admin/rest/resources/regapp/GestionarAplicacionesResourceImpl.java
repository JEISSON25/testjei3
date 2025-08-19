package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

import java.util.stream.Collectors;

import org.restlet.data.CharacterSet;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.identidad.acciones.administracion.DCmdAccGestionAplicaciones;
import co.gov.dian.muisca.identidad.admin.rest.helper.IConstantesWebIdentidad;
import co.gov.dian.muisca.identidad.admin.rest.util.DMapeador;
import co.gov.dian.muisca.identidad.admin.rest.util.DValidadorRol;
import co.gov.dian.muisca.identidad.general.administracion.to.DAplicacionesTO;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.regapp.to.DAplicacion;

public class GestionarAplicacionesResourceImpl extends DRecurso implements GestionarAplicacionesResource {

	@Override
	public Representation consultarAplicacion() throws Exception {
		try {
			if(!DValidadorRol.validarRolUsuario(IConstantesWebIdentidad.PARAM_ROLES_GESTION_APP, getContextoSeguridad())) {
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
		
		DCmdAccGestionAplicaciones accion = (DCmdAccGestionAplicaciones)getAccion("identidad.administracion.DCmdAccGestionAplicaciones");
		
		try {
			accion.inicializarConsultaGestionAplicaciones(new DAplicacionesTO());
			accion.ejecutar();
		}catch(DExcepcion e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					e.getMessage(), e.getMensajeDetallado()));
		}
		
		return toJsonRepresentation(accion.getAplicacionesTO()
				.stream().map(app -> DMapeador.mapear(app)).collect(Collectors.toList()));
	}
	
	@Override
	public Representation registrarAplicacion(Representation rep) throws Exception {
		rep.setCharacterSet(CharacterSet.UTF_8);
		try {
			if(!DValidadorRol.validarRolUsuario(IConstantesWebIdentidad.PARAM_ROLES_GESTION_APP, getContextoSeguridad())) {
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
		
		DAplicacion aplicacion = null;
	
		try {
			aplicacion = fromJSON(rep.getText(), DAplicacion.class);
		} catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					IConstantesWebIdentidad.MSG_PARAM_OPER_FALL,
					"Formato de Objeto no válido. Error al ejecutar el registro de aplicación."));
		}
	
		DAplicacionesTO aplicacionTO = null;
		
		try {
			aplicacionTO = DMapeador.mapear(aplicacion);
		} catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					IConstantesWebIdentidad.MSG_PARAM_OPER_FALL,
					"Formato de fecha no válido (yyyy-MM-dd). Error al ejecutar el registro de aplicación."));
		}
		
		try {
			DCmdAccGestionAplicaciones accion = (DCmdAccGestionAplicaciones)getAccion(IConstantesWebIdentidad.CMD_GESTION_APLICACIONES);
			accion.inicializarRegistrarGestionAplicaciones(aplicacionTO);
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
		rep.setCharacterSet(CharacterSet.UTF_8);
		try {
			if(!DValidadorRol.validarRolUsuario(IConstantesWebIdentidad.PARAM_ROLES_GESTION_APP, getContextoSeguridad())) {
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
		
		DAplicacion aplicacion = null;
		
		try {
			aplicacion = fromJSON(rep.getText(), DAplicacion.class);
		} catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					IConstantesWebIdentidad.MSG_PARAM_OPER_FALL,
					"Formato de Objeto no válido. Error al ejecutar el registro de aplicación."));
		}
	
		DAplicacionesTO aplicacionTO = null;
		
		try {
			aplicacionTO = DMapeador.mapear(aplicacion);
		} catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					IConstantesWebIdentidad.MSG_PARAM_OPER_FALL,
					"Formato de fecha no válido (yyyy-MM-dd). Error al ejecutar el registro de aplicación."));
		}
		
		try {
			DCmdAccGestionAplicaciones accion = (DCmdAccGestionAplicaciones)getAccion(IConstantesWebIdentidad.CMD_GESTION_APLICACIONES);
			accion.inicializarActualizarGestionAplicaciones(aplicacionTO);
			accion.ejecutar();
			return toJsonRepresentation(aplicacion);
		}catch(DExcepcion e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					e.getMessage(), e.getMensajeDetallado()));
		}
	}

}
