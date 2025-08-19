package co.gov.dian.muisca.identidad.admin.rest.helper;

public interface IConstantesWebIdentidad {

	/**
	 *  Query Parameters
	 */
	String PARAMETER_GRAND_TYPE = "grant_type"; 
	String PARAMETER_CLIENT_SECRET = "client_secret";
	String PARAMETER_CLIENT_ID = "client_id";	
	String PARAMETER_MENSAJE_RSA = "mensaje";
	String PARAMETER_VALIDACION_RSA = "validacion";
	String PARAMETER_USERNAME = "username";
	String PARAMETER_PASSWORD = "password";
	String PARAMETER_NAME_APP = "nombreApp";
	String PARAMETER_DESC_APP = "descApp";
	String PARAMETER_TIPO_DOC = "tipoDocumento";
	String PARAMETER_U_US = "US";//Usuario de sistema
	String PARAMETER_U_NIT = "NIT";//Usuario tmp
	String PARAMETER_U_CC = "CC";//Usuario tmp
	String PARAMETER_NRO_DOC = "nroDocumento";
	String PARAMETER_GUEST_AES = "auth";
	String PARAMETER_CLIENT_ID_APP = "clientId";
	
	String PARAMETER_NIT = "nit";
	String ID_ORG_DIAN="1";
	String PARAMETER_TIPO_ORGANIZACION = "tipoOrganizacion";
	String PARAMETER_CODTIPO_UNDADM = "codTipoUndAdm";

	/**
	 *Especificación de comandos 	
	 */
	String CMD_CONS_REG_APP="identidad.DCmdAccConsRegistroApp";
	String CMD_CONS_AUT_USUARIO_APP="identidad.DCmdAccConsAutusuarioApp";
	String CMD_CONS_USUARIO_APP = "identidad.DCmdAccConsUsuarioApp";
	String CMD_CONS_TOKEN_APP = "identidad.DCmdAccObtenerToken";
	String CMD_CREAR_REGIS_APP = "identidad.DCmdAccCrearRegistroApp";
	String CMD_GESTION_APLICACIONES = "identidad.administracion.DCmdAccGestionAplicaciones";
	
	/**
	 * Mensajes
	 */
	String MSG_INVALIDO= " no v\u00e1lido/s ";
	String MSG_DATOS_AUTENTICA= "Autenticaci\u00F3n fallida";
	String PARAMETRO=" Par\u00e1metro/s ";
	String MSG_OBLIGATORIO=" Debe especificar un valor para el par\u00e1metro ";
	String MSG_DATOS_VALIDACION_SEGURIDAD	=" Datos en validaci\u00F3n ";
	String MSG_SIN_AUTORIZACION	=" Sin autorizaci\u00F3nn para el sistema relacionado  ";
	String MSG_PARAM_Q	= " No se encontr\u00F3 correctamente definido alguno de los campos: ";
	String MSG_PARAM_QUERY	=" { tipoDocumento -- nroDocumento -- nit }";
	String MSG_PARAM_QUERY_USER	=" { username -- password }";
	String MSG_PARAM_CONSULTA_USU	= " Consulta del usuario fallida";
	String MSG_PARAM_OPER_FALL	=" Operaci\u00F3n fallida";
	String MSG_SIN_RESULTADOS	=" No existen registros";
	String MSG_SIN_RESULTADOS_DETALLE	=" No existen registros relacionados con la consulta";
	String MSG_DATOS_INVALIDOS	=" Datos de autenticaci\u00F3n inv\u00e1lidos";
	String MSG_AUTENTICADOR_DISPONIBLE= "Autenticador no disponible.";
	String MSG_SERVER_DISPONIBLE= "Autenticador no disponible.";
	String MSG_DATOS_USUARIO	=" para el usuario especificado";
	String MSG_FALLOS	= "Error en el autenticador para la generación de token.";
	
	String MSG_DATOS_USUARIOAPPS= "Validaci\u00F3n datos fallida";
	
	String MSG_DATOS_INVALIDOS_USUARIOAPPS= "Datos de  validaci\u00F3n incorrectos";
	
	//***
	byte CANTIDAD_VAL_KEY=16;
	
	//Politica de roles para asegurar aplicaion
	Integer IDE_POLITICA_MFA_HABILITADO = 370;
	Integer IDE_POLITICA_ROLES_GESTION_APLICACIONES = 503;
	String PARAM_ROLES_GESTION_APP = "ROLES_GESTION_APP";
	String PARAM_ROLES_REGISTRO_APP = "ROLES_REGISTRO_APP";
	String PARAM_ROLES_HABILITAR_APP = "ROLES_HABILITAR_APP";
	String PARAM_MFA_HABILITADO = "habilitarMFA";
	String MSG_ERROR_PRIVILEGIO = "Sin autorizaci\u00f3n";
	String MSG_ERROR_FORMATO_NIT = "Valor incorrecto de parametros";
	String MSG_ERROR_DETALLE_FORMATO_NIT = "Dato incorrecto en los parametros de la URL";
	String MSG_ERROR_DETALLE_PRIVILEGIO = "El usuario no cuenta con los permisos necesarios";
	String MSG_ERROR_NO_CONTEXTO_SEGURIDAD = "No fue posible consultar el rol del usuario";
	
}
