package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

import static co.gov.dian.muisca.identidad.general.administracion.constantes.IConstantesRegistroAplicaciones.IDE_POLITICA;
import static co.gov.dian.muisca.identidad.general.administracion.constantes.IConstantesRegistroAplicaciones.PARAMETRO_CLAVE_CIFRADO_AES;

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
import co.gov.dian.muisca.identidad.admin.rest.util.DValidadorRol;
import co.gov.dian.muisca.identidad.general.administracion.helper.DPoliticasHelper;
import co.gov.dian.muisca.identidad.general.administracion.helper.DUtilCipher;
import co.gov.dian.muisca.identidad.general.administracion.to.DAplicacionesPKTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DAplicacionesTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DRegistroappTO;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.regapp.to.DRegistroAplicacion;
import co.gov.dian.muisca.rut.general.to.DRegistroRutTO;

public class RegistroAdministradorUnaAplicacionResourceImpl extends DRecurso implements RegistroAdministradorUnaAplicacionResource {
	
	
	@Override
	public Representation consultarAplicacionPorNit() throws Exception{		
		
		try {
			if(!DValidadorRol.validarRolUsuario(IConstantesWebIdentidad.PARAM_ROLES_REGISTRO_APP, getContextoSeguridad())) {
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
		
		if(!DValidadorRol.validarNit(nit, getContextoSeguridad())) {
			definirStatusExcepcion(Status.CLIENT_ERROR_FORBIDDEN);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_FORBIDDEN.getCode(),
					IConstantesWebIdentidad.MSG_ERROR_PRIVILEGIO,
					IConstantesWebIdentidad.MSG_ERROR_DETALLE_PRIVILEGIO));
		}
		
		DCmdAccGestionAplicaciones accion = (DCmdAccGestionAplicaciones)getAccion(IConstantesWebIdentidad.CMD_GESTION_APLICACIONES);
		try {
			accion.inicializarConsultaRegistroAplicaciones(nit);
		} catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					IConstantesWebIdentidad.MSG_PARAM_OPER_FALL,
					"Formato de NIT no válido. Error al ejecutar la consulta de aplicación."));
		}
		
		try {
			accion.ejecutar();
		}catch(DExcepcion e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					e.getMessage(), e.getMensajeDetallado()));
		}
		Collection<DRegistroappTO> registros = accion.getRegistrosAppTO();
		
		if(registros==null || registros.isEmpty()) {
			definirStatusRespuesta(Status.SUCCESS_NO_CONTENT);
		}
		
		
		Optional<DRegistroAplicacion> optRegistros = registros.stream()
		.filter(registro -> {
			return idApp.equals(registro.getAtt().getIdeAplicacion());
		})
		.map(registro->{			
			DRegistroAplicacion regApp = DMapeador.mapearRegToReg(registro);
			regApp.setNitTercero(nit);
			
			DAplicacionesPKTO pk = new DAplicacionesPKTO();
			pk.setIdeAplicacion(registro.getAtt().getIdeAplicacion());
			DAplicacionesTO app = new DAplicacionesTO(pk, null);
			accion.inicializarConsultaAplicacionGestion(app);
			try{
				accion.ejecutar();
				app = accion.getAplicacionTO();
				regApp.setNombreApp(app.getAtt().getNomAplicacion());
			}catch(DExcepcion e) {
				
			}
			
			accion.inicializarConsultaRUT(nit);
			try{
				accion.ejecutar();
				DRegistroRutTO rut = accion.getRegistroRutTO();
				regApp.setNombreTercero(rut.getAtt().getNomRazonSocial());
			}catch(DExcepcion e) {				
			}
			
			accion.inicializarConsultaHabilitarAplicaciones(nit);
			try {
				accion.ejecutar();
				regApp.setAccesoEncriptado(
				accion.getTercerosAplicacionTO().stream()
				.filter(tercero -> {
					return registro.getAtt().getIdeAplicacion().equals(tercero.getPK().getIdeAplicacion());
				})
				.findFirst().get().getAtt().getValAccesoEncriptado());
				
				String claveCifrado = DPoliticasHelper.obtenerParametroPolitica(IDE_POLITICA, PARAMETRO_CLAVE_CIFRADO_AES);
				regApp.setAccesoEncriptado(DUtilCipher.decipher(claveCifrado, regApp.getAccesoEncriptado(), false));
				
			}catch(Exception e) {
				
			}
			
			accion.inicializarConsultaPersona(registro.getAtt().getIdePersonaRut());
			try {
				accion.ejecutar();
				regApp.setUsuarioSistema(accion.getPersonaRutTO().getAtt().getNumIdentVigente());
			}catch(Exception e) {
				
			}
			return regApp;
		}).findFirst();
		
		if(optRegistros.isPresent()) {
			return toJsonRepresentation(optRegistros.get());
		}
		
		definirStatusRespuesta(Status.SUCCESS_NO_CONTENT);
		return toJsonRepresentation(Collections.emptyList());
	}	
}
