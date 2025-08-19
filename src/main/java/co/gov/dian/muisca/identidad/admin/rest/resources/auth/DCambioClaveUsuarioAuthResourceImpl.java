package co.gov.dian.muisca.identidad.admin.rest.resources.auth;

import java.sql.Timestamp;
import java.util.Base64;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import com.fasterxml.jackson.databind.ObjectMapper;

import co.gov.dian.muisca.arquitectura.acciones.logs.DCmdAccCrearLogContrasenaUsuario;
import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccCambiarClaveUsuario;
import co.gov.dian.muisca.arquitectura.acciones.seguridad.DCmdAccConsUsuarios;
import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.to.logs.DLogContrasenaUsuarioAttTO;
import co.gov.dian.muisca.arquitectura.general.to.logs.DLogContrasenaUsuarioTO;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DUsuarioAttTO;
import co.gov.dian.muisca.arquitectura.general.to.seguridad.DUsuarioTO;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRespuesta;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.IRESTScriptlet;
import co.gov.dian.muisca.arquitectura.mensajes.IDConstantesAplicacion;
import co.gov.dian.muisca.identidad.admin.rest.api.auth.DRecursoIdentidadAuth;
import co.gov.dian.muisca.inventario.acciones.api.analiticaservicios.general.constantes.DValoresDominio;
import co.gov.dian.muisca.inventario.acciones.api.analiticaservicios.general.to.DServicioEvento;
import co.gov.dian.muisca.inventario.acciones.api.eventos.helper.DConvertidorFechaISO8601;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.enumeraciones.DCodigoTipoDocumento;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.to.DSolicitudCambioContrasena;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DOtpConsumo;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.otp.to.DUsuario;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.metodos.otp.DCmdApiAccConsumirOTP;


public class DCambioClaveUsuarioAuthResourceImpl extends DRecursoIdentidadAuth
		implements IDCambioClaveUsuarioAuthResource {
	
	private static final Logger logger = Logger.getLogger(DCambioClaveUsuarioAuthResourceImpl.class);
    private static final String PASSWORD_PATTERN = "^(?=.*[^A-Za-z]|[0-9]{1,})(?=.*[a-zA-Z]{2,})(?!.*(.)\\1{4})(?=\\S+$)\\S{6,15}$";
    private Pattern pattern = Pattern.compile(PASSWORD_PATTERN);
    private DRESTErrorResponse respuestaErrorValidacionOPT;
    
 
	
	@Override
	public Representation cambioContrasena(Representation contenido) throws Exception {
		return ejecutarScriptlet(new IRESTScriptlet() {

			@Override
			public Representation ejecutar(DRecurso rs) throws Exception {
				
				logger.debug("Iniciando ejecucion de cambio de contrasena.");
				rs.getResponse().setAccessControlAllowOrigin("*");
				
				if(contenido==null ) {
					String msg = "No existe un contenido en la peticion";
					return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST);
				}
				
				String contenidoTxtPeticionBase64 = contenido.getText();
				
				if(contenidoTxtPeticionBase64==null || contenidoTxtPeticionBase64.isEmpty()) {
					String msg = "No existe un contenido en la peticion por que es nulo o vacio.";
					return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST);
				}
				contenidoTxtPeticionBase64 = contenidoTxtPeticionBase64.replaceAll("\"", "");
				byte[] asBytes = Base64.getDecoder().decode(contenidoTxtPeticionBase64);
				String strJsonPeticion = new String(asBytes, "UTF-8");
				logger.debug(strJsonPeticion);
				ObjectMapper objectMapper = new ObjectMapper();				
			    DSolicitudCambioContrasena cambioContrasenaTO = objectMapper.readValue(strJsonPeticion,DSolicitudCambioContrasena.class);
			    
			    if(cambioContrasenaTO==null || cambioContrasenaTO.getAutorizacion() == null || cambioContrasenaTO.getAutorizacion().isEmpty() ||
			    		cambioContrasenaTO.getPassword() ==null || 	cambioContrasenaTO.getPassword().isEmpty()	) {
					String msg = "La peticion no contiene los elementos requeridos para su procesamiento.";
					return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST);
			    }
			    

				try {
					cargarInformacionIdentificacion();
				}catch(Exception e) {	
					String msg = "Error al momento de cargar la informacion de identificacion para el cambio de contrasena";
					return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST, e);
				}
				
			    /**
			     * Validar opt
			     */
			    
				try {
					boolean isOptValido = validarOTP(cambioContrasenaTO.getAutorizacion().trim());
					 if(!isOptValido) {
					    	String msg="Error validando la petición.";
					    	if(respuestaErrorValidacionOPT!=null) {
					    		logger.error(msg+":"+respuestaErrorValidacionOPT.getCodigo()+":"+respuestaErrorValidacionOPT.getMensaje()+":"+respuestaErrorValidacionOPT.getDescripcion(),respuestaErrorValidacionOPT.getExcepcion());
						    	getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
						    	return toJsonRepresentation(respuestaErrorValidacionOPT);
					    	}else {
					    		logger.error(msg+". No fue posible obtener una respuesta del error del servicio OTP.");
						    	return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST);
					    	}
					    	
					 }
				}catch(DExcepcion e) {
					String msg="Error validando la petición.";
					logger.error(msg,e);
			    	return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST,e);
				}
			    
			    
			   
			    
			    if(!validarContrasena(cambioContrasenaTO.getPassword())) {
			    	String msg="La clave no cumple los parametros requeridos.";
			    	logger.error(msg);
			    	return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST);
			    }
			    
			    
			    logger.debug("Finalizando  ejecucion de cambio de contrasena.");
			    String codigoUsuario = getCodigoUsuario();
			    
			    DUsuarioTO usuarioTO =obtenerUsuarioTO(codigoUsuario);
				
				if(usuarioTO ==null || usuarioTO.getUsuarioAtt()==null) {
					String msg = "El usuario con codigo ["+codigoUsuario+"] no es valido.";
					logger.error(msg);
					return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST);
				}
			    
			    try {
			    	
				    DCmdAccCambiarClaveUsuario cmdAccCambiarClaveUsuario = getAccion("arquitectura.seguridad.DCmdAccCambiarClaveUsuario");
				    logger.debug("acción: "+codigoUsuario + "_"+new String(cambioContrasenaTO.getPassword().getBytes()));
				    cmdAccCambiarClaveUsuario.inicializarEstablecerContrasena(codigoUsuario, cambioContrasenaTO.getPassword().getBytes());
				    cmdAccCambiarClaveUsuario.ejecutar();				    
				    registrarLogCambioClave(usuarioTO,true);
				    
				    return toJsonRepresentation("Ok");
			    }catch(DExcepcion e) {
			    	registrarLogCambioClave(usuarioTO,false);
			    	String msg="Error en el llamado de accion para cambio de clave";
			    	logger.error(msg,e);
			    	return crearErrorRest(msg,Status.SERVER_ERROR_INTERNAL,e);
			    }
						
			}
			
		});
	}
	
	private boolean validarOTP(String codigoOTP) throws DExcepcion {
		
		DCmdApiAccConsumirOTP cmdApiAccConsumirOTP = (DCmdApiAccConsumirOTP)getAPI("inventario.api.identidad.admin.metodos.otp.DCmdApiAccConsumirOTP");
		
		String strTipoDocumento = DCodigoTipoDocumento.getEnum(tipoDocumento).toString();
		DOtpConsumo otpConsumo = new DOtpConsumo();
		DUsuario usuario = new DUsuario(strTipoDocumento,this.numeroIdentificacion,IDConstantesAplicacion.CODIGO_ORGANIZACION_DECLARANTE.toString());				
		otpConsumo.setdUsuario(usuario );
		otpConsumo.setIdAutorizacion("identidad/auth:"+strTipoDocumento+"-"+numeroIdentificacion);
		otpConsumo.setOtp(codigoOTP);
		cmdApiAccConsumirOTP.inicializar(otpConsumo );
		cmdApiAccConsumirOTP.ejecutar();
		DRespuesta respuesta = cmdApiAccConsumirOTP.getdRespuesta();
		respuestaErrorValidacionOPT = cmdApiAccConsumirOTP.getdRespuestaError();
		if(respuesta!=null && respuesta.getCodigo().intValue()==Status.SUCCESS_OK.getCode()) {
			return true;
		}else {
			return false;
			
		}
			
	}
	
	private boolean validarContrasena(String contrasena) {
		Matcher matcher = pattern.matcher(contrasena);
		if(matcher.matches()) {
			return true;
		}else {
			return matcher.lookingAt();
		}
		
	}
	
	private DUsuarioTO obtenerUsuarioTO(String codigoUsuario) throws DExcepcion {
		DCmdAccConsUsuarios cmdAccConsUsuarios =  getAccion("arquitectura.seguridad.DCmdAccConsUsuarios");
	    DUsuarioAttTO usuarioAttTO = new DUsuarioAttTO();
	    usuarioAttTO.setCodigo(codigoUsuario);
	    DUsuarioTO usuarioTO = new DUsuarioTO();
	    usuarioTO.setUsuarioAtt(usuarioAttTO);	    
	    cmdAccConsUsuarios.iniciar(usuarioTO); 
	    cmdAccConsUsuarios.ejecutar();
	    return cmdAccConsUsuarios.getUsuarioTO();
	}
	
	private void registrarLogCambioClave(DUsuarioTO usuarioTO,boolean cambioExitoso) {
		
		try {
			
			
			if(usuarioTO.getUsuarioAtt().getIdePersonaRut()==null) {
				String msg = "El usuario con codigo ["+usuarioTO.getUsuarioAtt().getCodigo()+"] tiene un idePersonaRut nulo";
				logger.error(msg);
				throw new DExcepcion("Error consultando los datos del usuario",msg);
			}
			
			
			DLogContrasenaUsuarioAttTO attLogContrasena = new DLogContrasenaUsuarioAttTO();
			attLogContrasena.setCodActividad(DLogContrasenaUsuarioTO.COD_ACTIVIDAD_CAMBIAR_CLAVE);
			if(cambioExitoso) {
				attLogContrasena.setCodEstado(DLogContrasenaUsuarioTO.COD_ESTADO_EXITOSO);
			}else {
				attLogContrasena.setCodEstado(DLogContrasenaUsuarioTO.COD_ESTADO_FALLIDO);
			}
			
			attLogContrasena.setIdeOrganizacion(IDConstantesAplicacion.CODIGO_ORGANIZACION_DECLARANTE);
			attLogContrasena.setIdePersonaRut(usuarioTO.getUsuarioAtt().getIdePersonaRut());
			attLogContrasena.setValFecha(new Date(System.currentTimeMillis()));
			
			DCmdAccCrearLogContrasenaUsuario comandoLog = (DCmdAccCrearLogContrasenaUsuario)getAccion("arquitectura.logs.DCmdAccCrearLogContrasenaUsuario");
			comandoLog.inicializar(new DLogContrasenaUsuarioTO(attLogContrasena));
            comandoLog.ejecutar();
			
		}catch(DExcepcion e) {
			logger.error("Error en el registro de log del cambio de clave", e);
		}
		 
	}

}
