package co.gov.dian.muisca.identidad.admin.rest.cuentausuario.helper;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.ext.json.JsonRepresentation;
import org.restlet.ext.servlet.ServletUtils;
import org.restlet.representation.Representation;
import org.restlet.resource.ServerResource;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import co.gov.dian.muisca.arquitectura.general.delegados.DBusDelegateFactory;
import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.excepcion.DSeguridadExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.helper.DUtilidadesMuiscaIP;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.IDRecurso;
import co.gov.dian.muisca.arquitectura.interfaces.IDBusAccionesDelegate;
import co.gov.dian.muisca.arquitectura.interfaces.IDBusDelegateFactory;
import co.gov.dian.muisca.arquitectura.interfaces.implgenerica.comandos.DComandoAPI;
import co.gov.dian.muisca.arquitectura.interfaces.implgenerica.comandos.DComandoAccion;
import co.gov.dian.muisca.arquitectura.web.IDConstantesWeb;
import co.gov.dian.muisca.arquitectura.web.buses.DBusServiciosARQDelegate;
import co.gov.dian.muisca.arquitectura.web.buses.DContextoSeguridad;
import co.gov.dian.muisca.entradasalida.excepciones.DEntradaSalidaExcepcion;
import co.gov.dian.muisca.identidad.admin.rest.costantes.IDConstantesRecuperar;

public abstract class DRecursoIdentidadAdminCtaUsu extends ServerResource implements IDRecurso {

	private Status statusError = Status.SERVER_ERROR_INTERNAL;
	private Status statusExito = Status.SUCCESS_OK;

	private IDBusAccionesDelegate miDelegado;

	private static Logger logger = Logger.getLogger(DRecursoIdentidadAdminCtaUsu.class);

	private HttpServletRequest getServletRequest() {
		return ServletUtils.getRequest(getRequest());
	}

	@SuppressWarnings("unused")
	private HttpServletResponse getServletResponse() {
		return ServletUtils.getResponse(getResponse());
	}

	private HttpSession getSesion() {
		return getServletRequest().getSession(true);
	}

	/**
	 * Obtiene la direccion IP Fuente, de donde proviene la peticion
	 * 
	 * @return
	 */
	protected String obtenerDirIP(HttpServletRequest miHttpRequest) {
		return DUtilidadesMuiscaIP.obtenerIPRemota(miHttpRequest);
	}

	/**
	 * Metodo que ejecuta un scriptlet, que es el bloque de código que implementa el
	 * servicio REST.
	 * 
	 * @param scriptlet La definición de clase anónima que encierra el bloque de
	 *                  código que implementa el servicio
	 * @return El objeto Representation de representación genérica retornado por
	 *         todos los servicios REST.
	 * @throws Exception En caso de ocurrir problemas que impidan enmascarar el
	 *                   error
	 */
	protected Representation ejecutarScriptlet(IDRESTScriptletIdentidad scriptlet) throws Exception {
		Representation respuesta;
		try {
			respuesta = scriptlet.ejecutar(this);
		} catch (Exception e) {
			getResponse().setStatus(this.statusError);
			respuesta = getErrorResponse(e);
			logger.error("Error..ejecutarScriptlet", e);
		}

		return respuesta;
	}

	/**
	 * Metodo que define un estado de error HTTP para una excepcion a disparar
	 * 
	 * @param status El nuevo estado de error. Si status es null, se define como
	 *               Status de retorno de excepcion el codigo HTTP 500 (Error
	 *               interno de Servidor)
	 * @throws Exception
	 */
	protected void definirStatusExcepcion(Status status) throws Exception {

		if (status != null) {
			this.statusError = status;
		} else {
			this.statusError = Status.SERVER_ERROR_INTERNAL;
		}
		getResponse().setStatus(this.statusError);
	}

	/**
	 * Metodo que define un estado de respuesta HTTP , para una respuesta del
	 * servicio que se va a retornar
	 * 
	 * @param status El nuevo estado de respuesta HTTP. Si status es null, se define
	 *               como Status de retorno de la respuesta el codigo HTTP 200
	 *               (Exito)
	 * @throws Exception
	 */
	protected void definirStatusRespuesta(Status status) throws Exception {

		if (status != null) {
			this.statusExito = status;
		} else {
			this.statusExito = Status.SUCCESS_OK;
		}

		getResponse().setStatus(this.statusExito);
	}

	/**
	 * Método que obtiene una respuesta de servicio REST, basada en la información
	 * de una excepci{on
	 * 
	 * @param e La excepción
	 * @return La representación de la respuesta REST
	 * @throws JsonProcessingException
	 * @throws DEntradaSalidaExcepcion
	 */
	protected Representation getErrorResponse(Exception e) throws JsonProcessingException {
		DRESTErrorResponse detalles = new DRESTErrorResponse(e);
		return new JsonRepresentation(toJSON(detalles));
	}

	/**
	 * Devuelve el key del Comando de Acción que protege la JSP a la sesión.
	 * 
	 * @return String
	 * @see En na primera instancia del WBO, cuando cambia de contexto, no se
	 *      encuentra un Comando que proteja la JSP.
	 */
	protected final String getNombreCmdProtector() {
		Object atributo = getSesion().getAttribute(IDConstantesWeb.NOM_COMANDO_EMISOR);

		return (atributo != null) ? atributo.toString() : null;
	}

	/**
	 * Método que extrae del Header de la solicitud de servicio REST el Token JWT.
	 */
	protected String getTokenFromHeader() {
		String jwtEncabezado = (String) getServletRequest().getHeader("Authorization");
		String jwtEncriptado = jwtEncabezado.split("Bearer")[1].substring(1);
		return jwtEncriptado;
	}

	/**
	 * Metodo que permite obtener un comando de API
	 * 
	 * @param nombreComando el nombre del comando a obtener
	 * @return El objeto del comando invocado
	 * @throws DExcepcion
	 */
	@SuppressWarnings("unchecked")
	protected <T extends DComandoAPI> T getAPI(String nombreComando) throws DExcepcion {

		try {

			DBusServiciosARQDelegate bus = new DBusServiciosARQDelegate();
			bus.setTransaccional(true);
			return (T) bus.getComando(nombreComando);

		} catch (DExcepcion ex) {
			logger.error("Error..getAPI", ex);
			throw ex;
		} catch (Exception ex) {
			logger.error("Error..getAPI", ex);
			throw new DExcepcion(ex);
		}

	}

	/**
	 * Metodo que permite obtener un comando de Accion
	 * 
	 * @param nombreComando el nombre del comando a obtener
	 * @return El objeto del comando invocado
	 * @throws DExcepcion
	 */
	@SuppressWarnings("unchecked")
	protected <T extends DComandoAccion> T getAccion(String nombreComando) throws DExcepcion {
		T miComando;
		IDBusDelegateFactory fac = DBusDelegateFactory.getInstance();

		try {
			miDelegado = fac.getDelegadoAcciones(nombreComando);
			DContextoSeguridad miContextoSeguridad = getContextoSeguridad();
			miDelegado.setContextoSeguridad(miContextoSeguridad);
			miComando = (T) miDelegado.getComando(nombreComando);
			miComando.addEmisorComando(this.getNombreCmdProtector());
		} catch (DExcepcion ex) {
			logger.error("Error..getAccion", ex);
			throw ex;
		} catch (Exception ex) {
			logger.error("Error..getAccion", ex);
			throw new DExcepcion(ex);
		}

		return miComando;
	}

	/**
	 * Metodo que permite obtener un comando de Accion
	 * 
	 * @param nombreComando   el nombre del comando a obtener
	 * @param esTransaccional indica si el comando se obtiene en un contexto
	 *                        transaccional
	 * @return El objeto del comando invocado
	 * @throws DExcepcion
	 */
	@SuppressWarnings("unchecked")
	protected <T extends DComandoAccion> T getAccion(String nombreComando, boolean esTransaccional) throws DExcepcion {
		T miComando;
		IDBusDelegateFactory fac = DBusDelegateFactory.getInstance();

		try {
			miDelegado = fac.getDelegadoAcciones(nombreComando);
			DContextoSeguridad miContextoSeguridad = getContextoSeguridad();
			miDelegado.setContextoSeguridad(miContextoSeguridad);
			miComando = (T) miDelegado.getComando(nombreComando, esTransaccional);
			miComando.addEmisorComando(this.getNombreCmdProtector());
		} catch (DExcepcion ex) {
			logger.error("Error..getAccion", ex);
			throw ex;
		} catch (Exception ex) {
			logger.error("Error..getAccion", ex);
			throw new DExcepcion(ex);
		}

		return miComando;
	}

	/**
	 * Obtiene el contexto de seguridad para un servicio REST
	 * 
	 * @return DContextoSeguridad el objeto de contexto de seguridad
	 * @throws Exception
	 */
	protected abstract DContextoSeguridad getContextoSeguridad() throws DSeguridadExcepcion, DExcepcion;

	/**
	 * Metodo para convertir un Objeto Java (que tiene anotaciones json de Jackson)
	 * o un IDDocumento (de EyS), en una cadena que representa un objeto JSON
	 * 
	 * @param to El objeto a convertir
	 * @return La cadena que representa el objeto JSON
	 * @throws JsonProcessingException En caso de errores en la conversion del
	 *                                 objeto anotado a JSON
	 * @throws DEntradaSalidaExcepcion En caso de errores en la conversion de un
	 *                                 objeto IDDocumento a JSON
	 */
	protected String toJSON(Object to) throws JsonProcessingException {
		if (to != null) {

			ObjectMapper mapper = new ObjectMapper();
			String jsonInString = mapper.writeValueAsString(to);
			return jsonInString;

		}
		return null;
	}

	/**
	 * Metodo para convertir un Objeto Java (que tiene anotaciones json de Jackson)
	 * o un IDDocumento (de EyS), en un objeto JsonRepresentation que sirve como
	 * retorno de un servicio web REST
	 * 
	 * @param to El objeto a convertir
	 * @return La cadena que representa el objeto JSON
	 * @throws JsonProcessingException En caso de errores en la conversion del
	 *                                 objeto anotado a JSON
	 * @throws DEntradaSalidaExcepcion En caso de errores en la conversion de un
	 *                                 objeto IDDocumento a JSON
	 */
	protected Representation toJsonRepresentation(Object to) throws JsonProcessingException {
		return new JsonRepresentation(toJSON(to));
	}

	/**
	 * Metodo para convertir una cadena que representa un objeto JSON en un Objeto
	 * Java (que tiene anotaciones json de Jackson)
	 * 
	 * @param jsonInString La cadena que representa el objeto JSON
	 * @param clase        La clase a la que pertenece el objeto java a ser
	 *                     convertido
	 * @return El objeto Java convertido
	 * @throws IOException
	 * @throws DEntradaSalidaExcepcion
	 */
	protected <T> T fromJSON(String jsonInString, Class<T> clase) throws IOException {
		if (jsonInString != null) {
			ObjectMapper mapper = new ObjectMapper();
			T objeto = mapper.readValue(jsonInString, clase);
			return objeto;
		}
		return null;
	}

	/**
	 * Convierte una representacion JSON en un Objeto Java (que tiene anotaciones
	 * json de Jackson) o a un IDDocumento (si el objeto a convertir es de una clase
	 * que extienda de IDDocumento)
	 * 
	 * @param jsonRep el objeto representacion que contiene la representacion JSON
	 * @param clase   Clase a la que se va a realizar la conversion
	 * @return Una instancia de la clase especificada
	 * @throws IOException             En caso de fallas de lectura
	 * @throws DEntradaSalidaExcepcion En caso de fallas de conversion
	 */
	protected <T> T fromJsonRepresentation(Representation jsonRep, Class<T> clase) throws IOException {
		if (jsonRep != null) {
			JsonRepresentation rep = (JsonRepresentation) jsonRep;
			return fromJSON(rep.getText(), clase);
		}
		return null;
	}

	/**
	 * Convierte un objeto (que usa anotaciones JAXB) o un IDDocumento a formato
	 * XML, usando encoding ISO-8859-1.
	 * 
	 * @param to El objeto a convertir
	 * @return La cadena con el objeto en formato XML
	 * @throws Exception
	 */
	protected String toXml(Object to) throws Exception {
		if (to != null) {
			JAXBContext contextObj = JAXBContext.newInstance(to.getClass());

			Marshaller marshallerObj = contextObj.createMarshaller();
			marshallerObj.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
			marshallerObj.setProperty(Marshaller.JAXB_ENCODING, "ISO-8859-1");
			StringWriter sw = new StringWriter();
			marshallerObj.marshal(to, sw);
			return sw.toString();

		}
		return null;
	}

	/**
	 * Convierte el Objeto Java (con anotaciones JAXB) o un IDDocumento a XML, y el
	 * encoding especificado. NOTA: En caso que el objeto java sea una instancia de
	 * IDDocumento, se convierte usando el manejador SAX propio de IDDocumento, y no
	 * se toma en cuenta el encoding.
	 * 
	 * @param to       El Objeto Java a convertir
	 * @param encoding El nombre del encoding a utilizar
	 * @return La cadena con el objeto en formato XML
	 * @throws Exception
	 */
	protected String toXml(Object to, String encoding) throws Exception {
		JAXBContext contextObj = JAXBContext.newInstance(to.getClass());

		Marshaller marshallerObj = contextObj.createMarshaller();
		marshallerObj.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
		marshallerObj.setProperty(Marshaller.JAXB_ENCODING, encoding);
		StringWriter sw = new StringWriter();
		marshallerObj.marshal(to, sw);

		return sw.toString();

	}

	/**
	 * Convierte una cadena de objeto XML a Objeto Java usando anotaciones JAXB. Si
	 * va a convertir a un objeto IDDocumento, usar el metodo fromXML(IDDocumento
	 * ddoc, IDFormato form)
	 * 
	 * @param xmlRep La representación xml del Objeto Java
	 * @param clase  El objeto que representa la clase del Objeto Java
	 * @return El objeto Java convertido
	 * @throws Exception
	 */
	@SuppressWarnings("unchecked")
	protected <T> T fromXml(String xmlRep, Class<T> clase) throws Exception {
		if (xmlRep != null) {
			JAXBContext contextObj = JAXBContext.newInstance(clase);
			Unmarshaller unmarshallerObj = contextObj.createUnmarshaller();
			StringReader sr = new StringReader(xmlRep);
			T objeto = (T) unmarshallerObj.unmarshal(sr);
			return objeto;
		}
		return null;
	}

	protected String getClientIdFromHeader() {
		String clientId = this.getServletRequest().getHeader("ClientId");
		return clientId;
	}
	
	protected String getTextoCodificadoParaFirma(String textoOriginal) throws Exception {
		SimpleDateFormat df = new SimpleDateFormat(IDConstantesRecuperar.DATE_FORMAT); 
		String key=df.format(new Date());
		key="-"+key+key;
		String valor = Base64.getEncoder().encodeToString((textoOriginal+key).getBytes());
		return valor;
	}
	
}
