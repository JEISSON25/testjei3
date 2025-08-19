package co.gov.dian.muisca.identidad.admin.rest.resources.nuevacuenta;

import java.util.List;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import co.gov.dian.muisca.arquitectura.general.to.segmentacion.DSegmentoAplicacionPKTO;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.identidad.acciones.administracion.DCmdAccCrearDocumentoNoObligadoRut;
import co.gov.dian.muisca.identidad.acciones.administracion.DCmdAccCrearNoObligadoRutNatural;
import co.gov.dian.muisca.identidad.acciones.administracion.DCmdAccRegPersonaNoObligadoRut;
import co.gov.dian.muisca.identidad.admin.rest.cuentausuario.constantes.IDConstantesCuentaUsuario;
import co.gov.dian.muisca.identidad.admin.rest.cuentausuario.to.DEnumTipoRta;
import co.gov.dian.muisca.identidad.general.administracion.constantes.IDConstantesNuevaCuenta;
import co.gov.dian.muisca.identidad.general.administracion.util.DValNuevaCuentaUtil;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.to.nuevacuenta.DCodigoRespuestaTO;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.to.nuevacuenta.DNuevaCuentaTO;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.to.nuevacuenta.DRespuestaNuevaCuentaTO;

public class DCuentaNoObligadoRutOperacionesImpl extends DRecurso implements IDCuentaNoObligadoRutOperaciones{

	
	private static final Logger logger = Logger.getLogger(DCuentaNoObligadoRutOperacionesImpl.class);
	Boolean isExiste = false;
	private DNuevaCuentaTO toNuevaCuenta;
	
	@Override
	public Representation nuevacuenta(Representation contenido) throws Exception {
		String mensajeError = "";
		String mensajeExitoso = "";
		DRespuestaNuevaCuentaTO rtaNuevaCta = null;
		DCodigoRespuestaTO codigoRta = new DCodigoRespuestaTO();
		
		getResponse().setAccessControlAllowOrigin("*");

		String valConfNuevaCuenta = contenido.getText();
		logger.info("Contenido de petición recibida: " + System.lineSeparator() + valConfNuevaCuenta);
//		DNuevaCuentaTO toNuevaCuenta = null;
		try {
			toNuevaCuenta = fromJSON(valConfNuevaCuenta, DNuevaCuentaTO.class);
			if (toNuevaCuenta == null) {
				logger.error("Error de datos enviados para Registro de Persona Nueva");
				mensajeError = IDConstantesCuentaUsuario.RESOURCE_BUNDLE_CUENTA_USUARIO
						.getString("Error de datos enviados para Registro de Persona Nueva"); // cambiar mensaje
				logger.debug(mensajeError);
				codigoRta = new DCodigoRespuestaTO();
				codigoRta.setTipoRta(DEnumTipoRta.RTA_NO_EXITOSA.getValue());
				codigoRta.setMensaje(mensajeError);
				rtaNuevaCta = new DRespuestaNuevaCuentaTO();
				rtaNuevaCta.setCodigoRta(codigoRta);
				rtaNuevaCta.setMensajeCuenta(mensajeError);
				definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			} else {
				DValNuevaCuentaUtil valDatos = new DValNuevaCuentaUtil(this.fromTO(toNuevaCuenta));
				List<String> validaCasillas = valDatos.validarDatos();				
				if (!validaCasillas.isEmpty()) {
					logger.error("datos enviado no cumplen obligatoriedad " + validaCasillas.toString());
					mensajeError = IDConstantesCuentaUsuario.RESOURCE_BUNDLE_CUENTA_USUARIO
							.getString("mensaje_error_existe_rut"); // cambiar mensaje
					logger.debug(mensajeError);
					codigoRta = new DCodigoRespuestaTO();
					codigoRta.setTipoRta(DEnumTipoRta.RTA_NO_EXITOSA.getValue());
					codigoRta.setMensaje(mensajeError);
					rtaNuevaCta = new DRespuestaNuevaCuentaTO();
					rtaNuevaCta.setCodigoRta(codigoRta);
					rtaNuevaCta.setMensajeCuenta(mensajeError);
					definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
				} 
				else {

					logger.debug("pasa validacion de casillas...:");
					
					DCmdAccRegPersonaNoObligadoRut regPersonaNoObligadoRut = (DCmdAccRegPersonaNoObligadoRut) getAccion("identidad.administracion.DCmdAccRegPersonaNoObligadoRut");
					regPersonaNoObligadoRut.inicializarRegPersonaNoObligadaRut(this.fromTO(toNuevaCuenta));
					regPersonaNoObligadoRut.ejecutar();
					
					if (regPersonaNoObligadoRut.getMsgRespuesta()!=null) {
						if(regPersonaNoObligadoRut.getCodMsgRespuesta()==IDConstantesNuevaCuenta.USUARIO_EXISTE && regPersonaNoObligadoRut.getCodMsgRespuesta()!=null) {
							codigoRta = new DCodigoRespuestaTO();
							codigoRta.setTipoRta(DEnumTipoRta.RTA_NO_EXITOSA.getValue());
							codigoRta.setMensaje(regPersonaNoObligadoRut.getMsgRespuesta());
							rtaNuevaCta = new DRespuestaNuevaCuentaTO();
							rtaNuevaCta.setCodigoRta(codigoRta);
							rtaNuevaCta.setMensajeCuenta(regPersonaNoObligadoRut.getMsgRespuesta());
							definirStatusExcepcion(Status.CLIENT_ERROR_FORBIDDEN);
						}else {
							definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
						}
					} else {
						
						DCmdAccCrearNoObligadoRutNatural crearNoObligadoRutNatural = (DCmdAccCrearNoObligadoRutNatural) getAccion("identidad.administracion.DCmdAccCrearNoObligadoRutNatural");
						crearNoObligadoRutNatural.setPkSegmentoApp(new DSegmentoAplicacionPKTO(9869L));
						crearNoObligadoRutNatural.inicializarCrearPersonaNoObligadaRut(this.fromTO(toNuevaCuenta),regPersonaNoObligadoRut.getToPersonaCreada(),regPersonaNoObligadoRut.getToMascaraRutCreada());
						crearNoObligadoRutNatural.ejecutar();
						
						logger.debug("getUsuarioTOCreado().getUsuarioPK().getId() " + crearNoObligadoRutNatural.getUsuarioTOCreado().getUsuarioPK().getId());
						
						DCmdAccCrearDocumentoNoObligadoRut crearDocumentoNoObligadoRut = (DCmdAccCrearDocumentoNoObligadoRut) getAccion("identidad.administracion.DCmdAccCrearDocumentoNoObligadoRut");
						crearDocumentoNoObligadoRut.inicializarCrearDocumento(this.fromTO(toNuevaCuenta), crearNoObligadoRutNatural.getToMascaraRutCreada(),crearNoObligadoRutNatural.getUsuarioTOCreado(),crearNoObligadoRutNatural.getListaRoles());
						crearDocumentoNoObligadoRut.ejecutar();
						
						mensajeExitoso = IDConstantesCuentaUsuario.RESOURCE_BUNDLE_CUENTA_USUARIO
								.getString("mensaje_ok_creacion_no_obligado_rut");
						logger.debug(mensajeExitoso);
						codigoRta.setTipoRta(DEnumTipoRta.RTA_EXITOSA.getValue());
						codigoRta.setMensaje(mensajeExitoso);
						rtaNuevaCta = new DRespuestaNuevaCuentaTO();
						rtaNuevaCta.setCodigoRta(codigoRta);
						rtaNuevaCta.setMensajeCuenta(mensajeExitoso);
						logger.debug(mensajeExitoso);
						definirStatusExcepcion(Status.SUCCESS_OK);
					}
				}
			}
		} catch (Exception e) {
//			logger.error("error:  ",e);
			
			String mensajeE = e.toString();
			
			codigoRta = new DCodigoRespuestaTO();
			codigoRta.setTipoRta(DEnumTipoRta.RTA_NO_EXITOSA.getValue());
			codigoRta.setMensaje(mensajeError);
			rtaNuevaCta = new DRespuestaNuevaCuentaTO();
			rtaNuevaCta.setCodigoRta(codigoRta);
			rtaNuevaCta.setMensajeCuenta(mensajeE);
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(rtaNuevaCta);
	    } 
		
		return toJsonRepresentation(rtaNuevaCta);
	}
	
	private co.gov.dian.muisca.identidad.general.administracion.to.DNuevaCuentaTO fromTO(DNuevaCuentaTO to) {
		co.gov.dian.muisca.identidad.general.administracion.to.DNuevaCuentaTO respuesta = new co.gov.dian.muisca.identidad.general.administracion.to.DNuevaCuentaTO();
		respuesta.setTipoIdentificacion(to.getTipoIdentificacion());
		respuesta.setNumIdentificacion(to.getNumIdentificacion());
		respuesta.setPriApellido(to.getPriApellido());
		respuesta.setSegApellido(to.getSegApellido());
		respuesta.setPriNombre(to.getPriNombre());
		respuesta.setOtrNombres(to.getOtrNombres());
		respuesta.setCorreo(to.getCorreo());
		respuesta.setNuevoUsuPws(to.getNuevoUsuPws());
		respuesta.setFechaExpDoc(to.getFechaExpDoc());
		respuesta.setPaisExp(to.getPaisExp());
		respuesta.setDeptoConsuladoExp(to.getDeptoConsuladoExp());
		respuesta.setCiudadMunicipioExp(to.getCiudadMunicipioExp());
		respuesta.setCodigoPais(to.getCodigoPais());
		respuesta.setDireccion(to.getDireccion());
		respuesta.setNumeroTelefonico1(to.getNumeroTelefonico1());
		respuesta.setNumeroTelefonico2(to.getNumeroTelefonico2());
		respuesta.setApartadoAereo(to.getApartadoAereo());
		respuesta.setCodigoDepartamento(to.getCodigoDepartamento());
		respuesta.setCodigoCiudad(to.getCodigoCiudad());

		return respuesta;
	}
}

